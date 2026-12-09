# Design system

Approved: Jetpack Compose with a custom design system based on Material 3. Calm Technology, functional minimalism and evidence-driven visual identity. A modern professional diagnostic tool, accessible to ordinary users rather than a corporate console, antivirus or cleaner. Use BRAND.md and the [design-token reference](assets/brand/design-tokens.json). No implementation yet.

## Themes and typography

System / Light / Dark; brand palette by default, optional dynamic color only if diagnostic semantics and contrast are preserved. Light example: background #F4F7FB, surface #FFFFFF, on-surface #152337, primary #2856B8, on-primary #FFFFFF, secondary text #52647A. Dark example: background #101722, surface #1B2839, on-surface #E5EDF8, primary #8CACFF, on-primary #102349, secondary text #94A3B8, signal #5ED9BC. These are approved visual direction and illustrative role values, not an exhaustive tested Material color scheme.

Use Android system typography for UI, including Cyrillic and adaptive text scaling. Medium/Semibold headings (500/600), Regular body (400), tabular numerals where supported for measurements, monospace only where useful for diagnostic details. Individual geometric wordmark for branding; no mandatory bundled font. Maintain consistent hierarchy, concise labels, readable line lengths and adaptive layouts.

## Diagnostic semantics

| State | Light-theme reference |
| --- | --- |
| Observed normal behavior | #16845B |
| Information | #2856B8 |
| Deviation / warning | #B7791F |
| Confirmed violation | #C24138 |
| Unknown | #64748B |
| Insufficient observation coverage | #7956B5 |
| Active diagnostics | #087F76 |

Separate contrast-appropriate variants for dark theme and each text/icon/surface role must be selected and validated during implementation. Reference colors are not blanket foreground colors. Pair color with text and a meaningful symbol. A green check only describes the specific observed and supported result, never unobserved device-wide health. Unknown and insufficient coverage are distinct; hypotheses are not confirmed violations.

## Components and layout

4 dp grid; main spacing 8/12/16/24/32 dp; 16 dp card radius and 12 dp control radius as defaults. Minimal elevation, short functional animations with reduced-motion support, no decorative gradients in the main UI. Consistent outlined icon family; avoid mixing visual styles or decorative 3D assets. Choose actual icon sources and verify their licenses during implementation. Proposed icon semantics: overview, monitoring, contracts, incidents, history, analytics, coverage, diagnostics, network, events, resources and settings.

Keep Simple and Expert modes independent from permissions, monitoring intensity and purchase entitlement; both are available in Free. Present coverage, freshness, observed outcomes and limitations clearly. Adapt to screen sizes, text scaling, orientation and input needs; support TalkBack, meaningful content descriptions, accessible focus and touch targets. Verify contrast against applicable accessibility criteria rather than assuming palette compliance.

## Product navigation

Five primary destinations: Overview, Contracts, Incidents, History and Diagnostics. Settings are separately accessible. Overview presents contract outcomes, incident attention, source availability, coverage and freshness separately; no overall health score. Contracts provide templates and a visual editor; Incidents link chronology, evidence and recovery; History supports search, filters and bookmarks; Diagnostics exposes bounded sessions, own network/background checks and advanced tools according to FEATURES.md. Simple mode provides plain explanations and templates; Expert mode exposes detailed evidence and parameters available within the user's tier. Basic diagnostic results and explanations never depend on Pro. The previous dashboard sketch is illustrative, not an accepted implementation or screenshot.

## Data visualization

Use readable timelines, normal-range bands, incident markers and explicitly marked observation gaps. Do not interpolate missing data as measured values. Show context and units, distinguish raw evidence and derived interpretation, include textual summaries and accessible alternatives to charts. Avoid misleading global health scores and decorative dashboard metrics.

## Launcher, widgets and notifications

Use the locked canonical U-Signal in assets/brand/u-signal.svg in adaptive icon layers and Android themed monochrome icon. Preserve the original U and zigzag signal paths, relative geometry and stroke-width ratio. Do not flatten, smooth, simplify, redraw or reinterpret the mark. Scale and position uniformly to fit safe zones; test masks, sizes and backgrounds. Platform-required monochrome variants must derive from the same geometry. Notifications use suitable monochrome small icons and concise, non-alarmist status descriptions. Widgets present specific observed state, freshness and coverage without implying continuous observation; follow system widget sizing and theme behavior. Final layouts and assets require implementation and validation within the approved product scope.

## Acceptance

Validate light/dark and optional dynamic themes, contrast, readable typography, TalkBack, large text, small screens and accessible chart alternatives. Validate canonical mark rendering at small sizes, grayscale and Android masks without changing its approved geometry. Compare all derived full-color marks and banners against the canonical vector; any geometry or full-color palette change requires explicit owner approval. Keep assets and tokens consistent with the brand specification. Current SVG banners and token reference are documentation assets; no final app UI or icon package has been produced.
