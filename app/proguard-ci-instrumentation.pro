# The external AndroidJUnitRunner references tracing APIs after app shrinking.
-keep class androidx.tracing.Trace { public *; }
# Shared Kotlin runtime is excluded from the separately shrunk test APK.
-keep class kotlin.** { *; }
