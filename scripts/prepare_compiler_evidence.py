#!/usr/bin/env python3
"""Resolve three frozen compiler JARs as data, not executable build dependencies."""
import argparse
import hashlib
import json
from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
GROUP = "org.jetbrains.kotlin"
NAME = "kotlin-compiler-embeddable"
VERSIONS = {
    "2.4.0": "gradle/verification-metadata.xml",
    "2.4.20": "gradle/verification-metadata.xml",
    "2.0.21": "tools/static-analysis/gradle/verification-metadata.xml",
}
NS = {"g": "https://schema.gradle.org/dependency-verification"}
URI = NS["g"]


def require(condition, message):
    if not condition:
        raise ValueError(message)


def frozen_components():
    components = []
    for version, path in VERSIONS.items():
        root = ET.parse(ROOT / path).getroot()
        matches = [node for node in root.findall("g:components/g:component", NS)
                   if node.attrib == {"group": GROUP, "name": NAME, "version": version}]
        require(len(matches) == 1, "Missing or ambiguous compiler component")
        component = matches[0]
        expected = {NAME + "-" + version + suffix for suffix in (".jar", ".pom")}
        require({node.attrib["name"] for node in component.findall("g:artifact", NS)} == expected,
                "Unexpected compiler artifact inventory")
        for artifact in component:
            require(len(artifact.findall("g:sha256", NS)) == 1, "Expected single frozen SHA-256")
        components.append(component)
    return components


def prepare(path):
    path.mkdir(mode=0o700)
    (path / "gradle").mkdir()
    ET.register_namespace("", URI)
    root = ET.Element("{" + URI + "}verification-metadata")
    config = ET.SubElement(root, "{" + URI + "}configuration")
    ET.SubElement(config, "{" + URI + "}verify-metadata").text = "true"
    ET.SubElement(config, "{" + URI + "}verify-signatures").text = "false"
    components = ET.SubElement(root, "{" + URI + "}components")
    components.extend(frozen_components())
    ET.ElementTree(root).write(path / "gradle/verification-metadata.xml", encoding="utf-8", xml_declaration=True)
    (path / "settings.gradle").write_text("rootProject.name = 'compiler-evidence'\n", encoding="utf-8")
    lines = ["repositories { mavenCentral() }", "configurations {",
             *["    compiler" + str(i) + " { transitive = false }" for i in range(len(VERSIONS))],
             "}", "dependencies {"]
    for index, version in enumerate(VERSIONS):
        lines.append(f"    compiler{index} '{GROUP}:{NAME}:{version}'")
    lines.extend(["}", "tasks.register('acquire', Copy) {",
                  *[f"    from configurations.compiler{i}" for i in range(len(VERSIONS))],
                  "    into layout.buildDirectory.dir('acquired')", "}"])
    (path / "build.gradle").write_text("\n".join(lines) + "\n", encoding="utf-8")


def verify(path):
    expected = {}
    for component in frozen_components():
        for artifact in component.findall("g:artifact", NS):
            filename = artifact.attrib["name"]
            if filename.endswith(".jar"):
                expected[filename] = artifact.find("g:sha256", NS).attrib["value"]
    files = path / "build/acquired"
    require({item.name for item in files.iterdir()} == set(expected), "Unexpected acquired artifacts")
    report = []
    for name, digest in sorted(expected.items()):
        with (files / name).open("rb") as stream:
            actual = hashlib.file_digest(stream, "sha256").hexdigest()
        report.append({"artifact": name, "expected": digest, "actual": actual,
                       "source": "https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-compiler-embeddable/",
                       "status": "match" if actual == digest else "mismatch"})
    (path / "report.json").write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    require(all(row["status"] == "match" for row in report), "Compiler digest mismatch")
    print("Three actual compiler JAR digests matched the unchanged frozen inventory")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path)
    parser.add_argument("--verify", action="store_true")
    args = parser.parse_args()
    (verify if args.verify else prepare)(args.directory)
