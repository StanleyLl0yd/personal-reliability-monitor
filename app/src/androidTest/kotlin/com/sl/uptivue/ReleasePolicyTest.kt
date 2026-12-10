package com.sl.uptivue

import android.content.pm.ApplicationInfo
import android.security.NetworkSecurityPolicy
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.xmlpull.v1.XmlPullParser

@RunWith(AndroidJUnit4::class)
class ReleasePolicyTest {
    @Test
    fun installedReleaseRejectsBackupAndCleartext() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val flags = context.applicationInfo.flags
        assertEquals(0, flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
        assertEquals(0, flags and ApplicationInfo.FLAG_DEBUGGABLE)
        assertEquals(0, flags and ApplicationInfo.FLAG_TEST_ONLY)
        assertFalse(NetworkSecurityPolicy.getInstance().isCleartextTrafficPermitted)
        val resource = context.resources.getIdentifier("data_extraction_rules", "xml", context.packageName)
        assertTrue("Packaged extraction rules required", resource != 0)
        val expected =
            setOf(
                "root",
                "file",
                "database",
                "sharedpref",
                "external",
                "device_root",
                "device_file",
                "device_database",
                "device_sharedpref",
            )
        val sections = mutableMapOf<String, MutableSet<String>>()
        var section: String? = null
        context.resources.getXml(resource).use { parser ->
            while (parser.eventType != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.START_TAG) {
                    when (parser.name) {
                        "data-extraction-rules" -> {
                            Unit
                        }

                        "cloud-backup", "device-transfer" -> {
                            section = parser.name
                            assertTrue("Duplicate extraction section", section !in sections)
                            sections[parser.name] = mutableSetOf()
                        }

                        "exclude" -> {
                            assertEquals(".", parser.getAttributeValue(null, "path"))
                            val domain = requireNotNull(parser.getAttributeValue(null, "domain"))
                            assertTrue(sections.getValue(requireNotNull(section)).add(domain))
                        }

                        else -> {
                            error("Unexpected extraction rule")
                        }
                    }
                }
                if (parser.eventType == XmlPullParser.END_TAG && parser.name == section) section = null
                parser.next()
            }
        }
        assertEquals(setOf("cloud-backup", "device-transfer"), sections.keys)
        assertEquals(expected, sections["cloud-backup"])
        assertEquals(expected, sections["device-transfer"])
    }
}
