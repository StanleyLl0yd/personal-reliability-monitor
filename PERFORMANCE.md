# Performance policy

Resource-Efficiency by Design, Adaptive Resource Governor, Performance Budgeting, Measurement-Driven Optimization and Performance Regression Testing. Monitor must not materially impair the device. Event-driven first, no busy waiting, bounded queues/cache, incremental analysis, batch I/O, lazy initialization, adaptive sampling and scheduling. Consider battery, thermal state, metered network, foreground use and system restrictions. Prefer temporary bounded incident diagnostics and defer noncritical heavy work. Record reduced coverage; never report false health because of resource limits.

| Metric | Initial engineering target |
| --- | --- |
| Incremental battery usage Eco | <= 0.5 percentage points/day |
| Incremental battery usage Balanced | <= 1 percentage point/day |
| Incremental battery usage Enhanced | <= 3 percentage points/day |
| Mean background CPU Balanced | <= 0.5% of one core |
| Background PSS | <= 60 MB |
| Open UI PSS | <= 120 MB |
| Download size | <= 10 MB |
| Cold UI launch | <= 1 s |
| UI action response | <= 100 ms |
| Default diagnostic database | <= 100 MB |
| Permanent foreground service / wakelock | Not required / prohibited |

These are unverified targets under defined representative scenarios, not claims for all devices. Diagnostic Sessions measured separately. Establish reproducible workloads, baseline/control, device and OS, ambient conditions, duration and methodology. Physical energy measurement mandatory; emulator evidence is insufficient. Report variability and regressions.

Internal priorities P0 evidence/integrity/critical contracts, P1 active incidents, P2 routine probes/analysis, P3 aggregation/baselines, P4 maintenance. No system scheduler bypass. Use Android Microbenchmark/Macrobenchmark, Baseline Profiles, Perfetto, Android Studio Profiler, Battery Historian or suitable supported equivalent, debug-only LeakCanary and StrictMode. Track CPU, memory, startup, UI latency, wakeups, energy, traffic, throughput, app/database size. No premature native optimization or correctness/security tradeoff.
