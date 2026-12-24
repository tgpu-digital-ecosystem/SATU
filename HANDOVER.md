# SATU 2.0 — Engineering Handover Report

**Date:** 2026-12-24  
**App Name:** SATU (`com.aistudio.satu.tgpymz`)  
**Version:** `2.0.0-alpha.1` (`versionCode = 2`)  
**Product Tagline:** *"Nota. Kira. Reka. Jual. AI. Semua dalam SATU."*  
**Campaign Tagline:** *"Bisnes kecil. Impian besar. Semua dalam SATU."*

---

## 1. Status Summary (Honest Verification Ledger)

| Area | Status | Notes |
| --- | --- | --- |
| TEMAN decoupling | **Implemented & Compiled** | Removed `ui/teman/`, `TemanModels.kt`, `TemanStaticContent.kt`, location permissions, and all TEMAN routes. |
| Approved brand assets | **Preserved** | Reused recovered `img_satu_logo.png` & `img_satu_banner.png`; custom adaptive launcher icon with monochrome layer preserved. |
| Typography (`Noto Kufi Arabic`) | **Implemented & Compiled** | Genuine `noto_kufi_arabic.ttf` installed via `font-util` into `app/src/main/res/font/`; RTL layout direction enabled for Arabic. |
| 5 Primary Modules (`Nota`, `Kira`, `Reka`, `Jual`, `SATU AI`) + `Dokumen` + `Tetapan` | **Implemented & Compiled** | Adaptive `NavigationBar` (`< 600.dp`) & `NavigationRail` (`>= 600.dp`), Light/Dark/System Material 3 theming. |
| Decimal-safe `BigDecimal` math | **Implemented & Unit Tested** | `MoneyMath` handles costing, discount, margin vs markup separation, break-even units, document totals, and balance due. |
| Offline-first persistence (JSON v3 + CSV) | **Implemented & Unit Tested** | Atomic writes, v1–v3 backward compatibility, 5 MB / 10,000 record caps, deduplication, `android:allowBackup="false"`, SATU-only wipe. |
| AI Layer & Safeguards | **Implemented & Unit Tested** | `OfflineLocalAiAssistant` active by default; `BedrockGatewayProvider` disabled by default (`awsBedrockEnabled = false`); prompt-injection guard, PII redaction, budget reservation checks. |
| AWS Bedrock live pilot | **Proposal Only (NOT Deployed)** | No live AWS calls, accounts, or billable resources invoked. See `docs/aws-architecture.md`, `docs/aws-template.yaml`, `docs/aws-iam-policy.json`. |
| Multilingual eval dataset | **Created (Needs Native Review)** | `docs/ai_evaluation_dataset.json` contains **225 scenarios** (220 across 11 Malaysian/Arabic variants + 5 security red-team fixtures). |
| External services (GitHub PR, Cloudflare, Supabase, Notion, live AWS, Play Console) | **Unavailable in Build Container** | Cannot inspect or update live external services from this environment. Listed below for founder/Dot follow-up. |

---

## 2. Build Artifact & Signing Verification

Verified directly from Gradle build output and CLI tools on 2026-12-24:

- **Debug APK path:** `app/build/outputs/apk/debug/app-debug.apk`
- **APK size:** `22,055,578` bytes (~22 MB)
- **APK SHA-256:** `12d86499efc355c7a28ac19086264ddc5e940574ae9d496cdf659a45b1ff46d3`
- **Debug Keystore (`debug.keystore`, alias `androiddebugkey`):**
  - Owner: `CN=Android Debug, O=Android, C=US`
  - Valid: `2026-12-23` to `2054-05-11`
  - **SHA-1:** `1A:57:C0:C9:4D:33:9F:A6:EB:A2:36:9A:15:71:60:B0:62:FB:3E:97`
  - **SHA-256:** `BE:54:63:C1:D1:EF:8B:2F:63:F7:0B:FE:2E:DF:C4:FA:B3:FC:12:8D:7F:3A:79:8A:5D:77:80:F1:EB:2E:65:50`
- **Release keystore / AAB signing:** Not provisioned in this environment; required before Google Play upload.

---

## 3. Automated Test Verification

Executed `./gradlew :app:testDebugUnitTest` (XML report: `app/build/test-results/testDebugUnitTest/TEST-com.example.SatuCoreUnitTest.xml`):

- **Total tests:** `14`
- **Passed:** `14`
- **Failed:** `0`
- **Errors:** `0`
- **Skipped:** `0`
- **Duration:** `0.222s`

Coverage highlights:
1. `BigDecimal` zero-drift addition, margin vs markup separation, break-even calculation, negative/zero rejection.
2. Invoice line-item totals, discount clamping, partial payment `balanceDue`, `QTN`/`INV`/`RCP` display codes.
3. Deterministic `evaluateQuickCoach` loss/break-even/profit/review states.
4. `SatuRepository` v3 JSON export/restore deduplication, invalid version/language/5 MB rejection, CSV sales export.
5. `OfflineLocalAiAssistant` brownies scenario (`30 × RM15 = RM450`, direct cost `RM240`, gross profit `RM210`, date-confirmation warning).
6. `AiSafetyGuard` prompt-injection blocking, IC/phone/card PII redaction, and budget reservation checks (kill-switch, disabled flag, monthly quota, pilot cap).
7. `BedrockGatewayProvider` offline fallback when disabled.

**Not yet executed (requires Android device/emulator):** Manual UI walkthrough on Streaming Emulator, Arabic RTL visual spacing audit, PDF/PNG/JPEG visual inspection, and TalkBack accessibility pass.

---

## 4. Unavailable External References & Required Follow-Up

The following references provided in the mandate are **not accessible** from this offline build container and were **not** modified or queried:
- GitHub repo `tgpu-digital-ecosystem/SATU` (commit `b80d030898b558d6c154027709f5d299bd61a7ec`, PR #35)
- Production site `https://satu.tgpu.my` & AI pilot worker `https://tgpu-satu-ai-pilot.moesaffin.workers.dev/`
- Cloudflare Pages `tgpu-satu-major-preview` (`mamduh@tgpu.my`)
- Supabase project `mpidjwjghtpeybedmbkd` (RLS review still required)
- AWS live account / credit balance verification (user-stated USD 5,120 ecosystem balance, proposed USD 500 SATU pilot cap)
- Notion pages (`3ebf7c2e3c0e8161bec1fff1e97a19ce`, `3fcf7c2e3c0e8162999dff6af79dc20c`, `3f8f7c2e3c0e81bc8bbed4f50a916253`)

### Required Secret Names (Do Not Commit Values)
If/when approved for future cloud stages:
- `AWS_BEDROCK_GATEWAY_URL` (server-side endpoint only — no raw AWS keys in APK)
- `SUPABASE_URL`, `SUPABASE_ANON_KEY` (only if cloud sync is approved after RLS audit)
- `PLAY_UPLOAD_KEYSTORE`, `PLAY_UPLOAD_KEY_ALIAS`, `PLAY_UPLOAD_STORE_PASSWORD`, `PLAY_UPLOAD_KEY_PASSWORD` (CI/CD only)

---

## 5. Independent Acceptance Checklist (for Dot / Founder QA)

- [ ] Verify launcher icon, adaptive monochrome icon, and top bar logo match approved SATU artwork.
- [ ] Verify **zero** TEMAN screens, strings, or location permissions remain.
- [ ] Toggle Light / Dark / System themes and confirm contrast across all 5 modules.
- [ ] Switch language to **العربية** and verify RTL mirroring + genuine **Noto Kufi Arabic** rendering.
- [ ] Create a Note → convert to Invoice → edit line item/discount/delivery/partial payment → export PDF → verify LHDN ordinary-document disclaimer.
- [ ] Run Kira with brownies example → verify Margin % ≠ Markup % and Break-Even units.
- [ ] Export a Reka promo card as PNG and JPEG (`1080×1080`) via share sheet.
- [ ] Create a Jual order → change status (confirm dialog appears) → adjust product stock below threshold → verify low-stock badge.
- [ ] Run **SATU AI** brownies demo prompt → confirm `30 × RM15 = RM450`, cost `RM240`, gross profit `RM210`, date warning → confirm draft saves to Jual.
- [ ] Toggle **Global AI Kill-Switch** in Settings → verify AI remains offline and never attempts a cloud call.
- [ ] Export JSON v3 & CSV, wipe SATU local data only, and restore JSON v3.
- [ ] Review `docs/ai_evaluation_dataset.json` with native speakers and decide whether to approve any AWS Bedrock pilot budget.
