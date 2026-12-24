# SATU 2.0 (Android — Kotlin & Jetpack Compose)

**Tagline:** *"Nota. Kira. Reka. Jual. AI. Semua dalam SATU."*  
**Campaign:** *"Bisnes kecil. Impian besar. Semua dalam SATU."*

Native offline-first Android workspace for Malaysian micro-entrepreneurs, rebuilt from the SATU web PWA into Kotlin + Jetpack Compose + Material 3. **TEMAN is fully decoupled** and excluded from this build.

## Modules
- **Home:** Real-record analytics KPIs, Compose `Canvas` sales chart, and 5-module quick actions.
- **Nota:** Categories, search, tags, pin/archive, reminders, checklists, invoice conversion, and AI summarize hook.
- **Kira:** Decimal-safe `BigDecimal` costing (ingredients, packaging, delivery, fixed cost, discount, margin vs markup, break-even), coach guidance, and expense ledger.
- **Reka:** 11 editable promo templates, color palette picker, and 1080×1080 PNG/JPEG export.
- **Jual:** Orders (7 statuses with explicit confirmation dialog), Customers (repeat reminders & WhatsApp deep links), and Products (stock steppers & low-stock alerts).
- **Dokumen (QTN → INV → RCP):** Multi-item ordinary business documents with partial payment balance due, WhatsApp share, PDF export, and print support. Includes LHDN disclaimer.
- **SATU AI:** Provider-independent assistant (`OfflineLocalAiAssistant` active by default; `BedrockGatewayProvider` disabled pending founder approval), prompt-injection guard, PII redaction, and deterministic `BigDecimal` draft validation.

## Languages & Theming
- Active languages: **Bahasa Melayu**, **English**, **العربية (RTL with bundled Noto Kufi Arabic)**.
- Planned (inactive in UI): Mandarin, Tamil, Bahasa Indonesia.
- Theme modes: **Light**, **Dark**, **System**.
- Adaptive layout: `NavigationBar` on compact width, `NavigationRail` on wide/tablet screens (`>= 600.dp`).

## Local Verification Commands
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

## Documentation
- `HANDOVER.md` — Final handover report, checksums, test results, and unverified external resources.
- `docs/aws-architecture.md`, `docs/aws-template.yaml`, `docs/aws-iam-policy.json` — Disabled-by-default AWS Bedrock pilot proposal.
- `docs/ai_evaluation_dataset.json` — 200+ multilingual Malaysian/Arabic evaluation fixtures (awaiting native-speaker review).
- `docs/competitor-matrix.md`, `docs/privacy-security-pdpa.md`, `docs/play-store-listing.md`.
