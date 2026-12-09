# Compatibility matrix

Required supported API coverage; all results pending.

| Android | API | Emulator | Physical |
| --- | --- | --- | --- |
| 13 | 33 | Required, pending | Required, pending |
| 14 | 34 | Required, pending | Required, pending |
| 15 | 35 | Required, pending | Required, pending |
| 16 | 36 | Required, pending | Required, pending |
| 17 | 37 | Required, pending | Required, pending |

Verify availability of stable SDK 37 before bootstrap. No Android 12 or earlier legacy edition. Risk-oriented OEM matrix: Pixel, Samsung One UI, Xiaomi/Redmi/POCO HyperOS, OPPO/OnePlus, vivo, Honor, compatible Huawei/no-GMS environments and AOSP/GrapheneOS. Not every OEM/API combination is mandatory; disclose untested combinations. No implied support for non-Android or incompatible Huawei systems.

ARM64 mandatory; x86-64 supported. No dedicated 32-bit native support. Test 4 KB and 16 KB page environments, inspect all bundled native libraries and APKs generated from AAB. Validate GMS-independent operation, permissions, background restrictions, OEM-specific coverage and recovery. Device access and actual results are not yet established.
