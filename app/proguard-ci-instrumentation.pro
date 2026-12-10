# The external AndroidJUnitRunner references tracing APIs after app shrinking.
-keep class androidx.tracing.Trace { public *; }
