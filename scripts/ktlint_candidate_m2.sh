#!/usr/bin/env bash
set -euo pipefail

root="$(git rev-parse --show-toplevel)"
cd "$root"
tool="$(mktemp)"
trap 'rm -f "$tool"' EXIT
curl --fail --silent --show-error --location --retry 2 \
  https://github.com/ktlint/ktlint/releases/download/1.8.0/ktlint -o "$tool"
echo "a3fd620207d5c40da6ca789b95e7f823c54e854b7fade7f613e91096a3706d75  $tool" | sha256sum --check
chmod 700 "$tool"
options=(--reporter=plain)
if [[ "${1:-}" == "--candidate-format" ]]; then
    [[ "${GITHUB_ACTIONS:-}" == "true" && "${GITHUB_REF:-}" == "refs/heads/m2/static-analysis" ]]
    options+=(--format)
elif [[ $# != 0 ]]; then
    exit 2
fi
git ls-files -z -- '*.kt' '*.kts' | xargs -0 -r "$tool" "${options[@]}"
