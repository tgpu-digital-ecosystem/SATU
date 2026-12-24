# Privacy, Security & PDPA-Oriented Checklist (SATU 2.0)

**Status:** Draft engineering checklist (not legal advice). Legal counsel should review before public launch.

## OWASP Mobile Security Checklist
- [x] **No hardcoded secrets/API keys** in Kotlin source, XML, or Gradle files.
- [x] **Offline-first minimal attack surface** — `android:allowBackup="false"` prevents silent cloud backup leakage.
- [x] **Least-privilege permissions** — only `ACCESS_NETWORK_STATE`; zero broad storage (`READ_MEDIA_*`), location, camera, or microphone permissions.
- [x] **Safe sharing via `FileProvider`** (`pdfs/` and `images/` cache subdirectories only).
- [x] **Atomic JSON writes + 5 MB / 10,000 record validation** on backup import to guard against memory exhaustion and partial corruption.
- [x] **Prompt-injection regex guard & PII redaction** (`IC`, `card`, `phone`) in `AiSafetyGuard`.
- [x] **No fabricated auth or silent cloud sync** — cloud features behind disabled-by-default `FeatureFlags`.

## `satu-account-email` & Shared TGPU Identity Review Checklist
- [ ] Review Supabase (`mpidjwjghtpeybedmbkd`) RLS policies before enabling cloud sync (cannot inspect live from this build container).
- [ ] Enforce per-app deletion isolation: **"Padam Data SATU Tempatan Sahaja"** deletes only SATU local storage (`satu_store_v3.json`, `satu_v2.json`), never affecting shared TGPU identity or sibling apps (TEMAN, NIAGA, TEMPAH, BAKES).
- [ ] Never accept unsigned client-side admin toggles for live billing or AWS spend.

## PDPA-Oriented Data Safety Matrix (Play Console Draft)
| Data Category | Collected Off-Device (Alpha) | Stored On-Device | Purpose |
| --- | --- | --- | --- |
| Business Profile & SSM | No | Yes (local JSON) | Printed on user-generated ordinary docs |
| Customer Names / Phones | No | Yes (local JSON) | Order tracking & user-initiated WhatsApp deep links |
| Invoices / Expenses / Notes | No | Yes (local JSON) | Offline business records & CSV/JSON export |
| Location / Contacts / Photos | No | No | Not requested |
| Crash / Ad Tracking SDKs | No | No | Not included in alpha |

## Disclaimer Copy (In-App & PDF)
*"Dokumen biasa dijana dengan SATU · Bukan e-Invois LHDN."* / *"Ordinary document generated with SATU · Not an LHDN-validated e-Invoice."*
