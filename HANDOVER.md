# SATU 2.0 — Engineering Handover Report (`2.0.0-alpha.2`)

**Date:** 2026-12-24  
**App Name:** SATU (`com.aistudio.satu.tgpymz`)  
**Version:** `2.0.0-alpha.2` (`versionCode = 3`)  
**Product Tagline:** *"Nota. Kira. Reka. Jual. AI. Semua dalam SATU."*  
**Campaign Tagline:** *"Bisnes kecil. Impian besar. Semua dalam SATU."*

---

## 1. Status Summary (Honest Verification Ledger)

| Requirement | Status | Verified Details |
| --- | --- | --- |
| All 6 languages active (`MS`, `EN`, `AR`, `ZH`, `TA`, `ID`) | **Implemented, Compiled & Unit Tested** | Zero `Planned` labels anywhere. Centralized `SatuStrings` catalog (`100+` keys) with 100% key parity across all 6 languages; persists across restarts in JSON v3. |
| Genuine static **Noto Kufi Arabic** (400/500/600/700) + OFL | **Implemented, Audited & Compiled** | Replaced previous broken 21 KB Latin-only subset (`ar=0`!). Bundled official Google Fonts static TTFs (`178 KB` each, OS/2 `wt=400/500/600/700`, `AR=5/5` incl. fatha `U+064E`). Also bundled `Noto Sans Tamil` (400–700), `Noto Sans SC` (400/700), `Outfit` (400–700 — fixed old `Outfit Thin`), and `Plus Jakarta Sans` (400–700). OFL licenses stored in `docs/licenses/`. |
| Script-aware mixed-script typography | **Implemented & Compiled** | Full 15-style M3 `Typography` scale with zero Arabic letter spacing, enlarged readable sizes, and generous line heights (`1.38×` Arabic, `1.24×` Tamil, `1.18×` SC). `scriptAwareText()` enforces `Noto Kufi Arabic` on every Arabic run even inside Malay/English strings. PDF/PNG/JPEG exports use `ResourcesCompat.getFont()` + `StaticLayout`. |
| Arabic RTL & RM currency isolation | **Implemented, Compiled & Unit Tested** | `LocalLayoutDirection` switches to `Rtl` for Arabic; `AutoMirrored` directional icons (`ArrowBack`, `ArrowForward`, `Chat`, `OpenInNew`); `Formatters.money()` wraps amounts with Unicode LTR isolate `\u2066RM …\u2069` so numbers never flip. |
| Original approved SATU logo, launcher icons & splash | **Implemented, Visually Verified (Icon PNGs) & Compiled** | Removed Turn 1 generated `satu_launcher_fg_*.jpg`. Cropped exact original emerald-and-gold S-ribbon emblem from `img_satu_logo.png` (zero redrawing, zero halo) into `ic_satu_emblem_alpha.png`, adaptive foreground (`64dp` safe zone on `#063B25`), monochrome vector, legacy square & circular-masked PNGs across all 5 `mipmap-*` folders, and Android 12+ + Compose branded splash (`img_satu_logo.png` on `#FAF9F5`). |
| Premium fintech-inspired Dashboard | **Implemented & Compiled** | Removed promotional hero banner from `SatuHomeScreen` (original `img_satu_banner.png` retained only as separate marketing asset). Built warm ivory (`#FAF9F5`) + deep emerald (`#063B25`/`#0B5D3B`) + restrained champagne-gold (`#C5A059`) overview card, real-record KPIs, 5+1 quick-action tiles, Compose `Canvas` chart, recent activity, responsive tablet layout (`>= 600.dp`), Light & Dark modes. |
| SATU AI 6-language + dialect support | **Implemented & Unit Tested** | `OfflineLocalAiAssistant` supports MS, EN, AR, ZH, TA, ID plus dialect detection & parsing (Kedah, Kelantan, Terengganu, Johor, Manglish, Standard & Gulf Arabic). `BedrockGatewayProvider` remains disabled by default (zero paid calls). |
| Device / Emulator Screenshots & Honor Pad 10 QA | **NOT Executed (No Emulator/ADB)** | This cloud build container has **no Android Emulator and no ADB**. Do **not** treat raw font specimen images (`docs/font-specimen-verified.png`) as device screenshots. Complete visual verification on the Streaming Emulator & Honor Pad 10 is still required. |
| Isolated Git branch commit & external infra | **NOT Executed (No `.git` / No Connectors)** | Workspace is not a Git repository and has no GitHub, Supabase, Cloudflare, Notion, AWS, or Play Console credentials. No web deployment or live infrastructure was altered. |

---

## 2. Build Artifact & Signing Verification

Verified directly on 2026-12-24:
- **Debug APK:** `app/build/outputs/apk/debug/app-debug.apk`
- **APK size:** `36,705,349` bytes (~36 MB — includes genuine full-glyph static `Noto Sans SC Regular + Bold`, ~21 MB total; optimize via App Bundle splits/subsetting before Play Store launch if desired)
- **APK SHA-256:** `ea57106911b861695072c80a1d434a9aaae834a9f429ec8ca2552ec36c764a95`
- **Package / Application ID:** `com.aistudio.satu.tgpymz` (preserved unchanged)
- **Debug Keystore (`debug.keystore`, alias `androiddebugkey` — preserved unchanged):**
  - Owner: `CN=Android Debug, O=Android, C=US`
  - Valid: `2026-12-23` to `2054-05-11`
  - **SHA-1:** `1A:57:C0:C9:4D:33:9F:A6:EB:A2:36:9A:15:71:60:B0:62:FB:3E:97`
  - **SHA-256:** `BE:54:63:C1:D1:EF:8B:2F:63:F7:0B:FE:2E:DF:C4:FA:B3:FC:12:8D:7F:3A:79:8A:5D:77:80:F1:EB:2E:65:50`

---

## 3. Automated Test Verification

Executed `./gradlew :app:testDebugUnitTest` (`app/build/test-results/testDebugUnitTest/TEST-com.example.SatuCoreUnitTest.xml`):
- **Tests run:** `16` | **Passed:** `16` | **Failed:** `0` | **Errors:** `0` | **Skipped:** `0` (`0.311s`)

Verified suites:
1. Complete 6-language key parity (non-blank, zero `Planned` labels, RTL flag check).
2. Language switching & JSON v3 persistence for all 6 codes (`ms`, `en`, `ar`, `zh`, `ta`, `id`).
3. Raw TTF binary audit: `OS/2` weight classes (`400/500/600/700` for Noto Kufi Arabic, `400` for Outfit) and `cmap` glyph probes (Arabic letters + fatha diacritic `U+064E`, Tamil, Mandarin, Latin).
4. LTR-isolated RM currency formatting (`\u2066RM 150.50\u2069`).
5. `BigDecimal` zero-drift math, margin vs markup separation, break-even, discounts, document lifecycle codes, backup validation/deduplication/CSV, safety guards, Bedrock fallback, and 6-language/dialect offline AI extraction.

---

## 4. Bundled Font Licenses (`docs/licenses/`)
- `OFL-NotoKufiArabic.txt`
- `OFL-NotoSansTamil.txt`
- `OFL-NotoSansSC.txt`
- `OFL-Outfit.txt`
- `OFL-PlusJakartaSans.txt`

---

## 5. Font Specimen Verification (NOT a Device Screenshot)
- `docs/font-specimen-verified.png` — Rasterized directly from the bundled static TTF files in `app/src/main/res/font/` confirming authentic Arabic, Mandarin, Tamil, and Latin glyph coverage. *(Note: ImageMagick `-annotate` does not run HarfBuzz RTL shaping; real connected Arabic shaping & Tamil vowel reordering occur via Android HarfBuzz/Compose/`StaticLayout` on-device.)*

---

## 6. Required Manual Device / External Follow-Up
1. Capture actual device screenshots on phone & **Honor Pad 10** (portrait & landscape) for all 6 languages, Light & Dark modes, installed launcher icon, splash screen, and exported Arabic/Mandarin/Tamil PDF & PNG/JPEG files.
2. Confirm Arabic HarfBuzz shaping, connected glyphs, zero clipped diacritics, and RTL icon mirroring on the Streaming Emulator / real device.
3. Commit this isolated native Android codebase to a dedicated native development branch in `tgpu-digital-ecosystem/SATU` without overwriting the existing web app or deployment workflows.
4. Keep AWS Bedrock, cloud image gen, MyInvois, SATU Kids, and paid billing disabled until separately approved.
