# SATU 2.0 AWS Bedrock Pilot Architecture (Proposal — Disabled by Default)

**Status:** Proposal & IaC template only. **No live AWS resources or billable API calls have been created or invoked.**

## Credit & Safeguard Governance
- **Ecosystem promotional credit balance (user-stated, unverified live):** USD 5,120 (shared across TGPU apps).
- **Proposed SATU pilot allocation:** **USD 500** hard cap.
- **Default state in app:** `FeatureFlags.awsBedrockEnabled = false`, `FeatureFlags.awsImageGenEnabled = false`, `FeatureFlags.globalAiKillSwitch = true` available in Founder Admin.
- **Never bundle AWS keys in the Android APK.**

## Target Architecture (When Approved)
```
Android App (SATU 2.0)
   └─ Authenticated Request (JWT) ─► Amazon API Gateway (HTTP API + throttling)
                                         └─ AWS Lambda (Node 22 / Kotlin)
                                               ├─ Prompt-injection & PII redaction
                                               ├─ Atomic monthly quota & USD reservation (DynamoDB / Supabase)
                                               ├─ Deterministic BigDecimal arithmetic validation
                                               └─ Amazon Bedrock (ap-southeast-1)
                                                     ├─ amazon.nova-micro-v1:0 (default low-cost)
                                                     └─ amazon.nova-lite-v1:0 (fallback / structured)
```

## Model Benchmarking Plan (Not Yet Executed)
Run `docs/ai_evaluation_dataset.json` (200+ Malaysian & Arabic scenarios) against:
- Latency (p50 / p95 ms)
- Cost per 1,000 requests (USD)
- Exact JSON extraction accuracy (quantity, unit cost, price, date-confirmation flags)
- Dialect robustness (BM Standard, Kedah, Kelantan, Terengganu, Johor, Manglish, English, Mandarin, Tamil, Standard/Gulf Arabic)
- Prompt-injection block rate

## Shutdown & Kill-Switch Procedure
1. Toggle `globalAiKillSwitch = true` remotely (or locally in Founder Admin) — app immediately falls back to `OfflineLocalAiAssistant`.
2. Disable the API Gateway stage route or set Lambda reserved concurrency to `0`.
3. Confirm AWS Budgets alert & CloudWatch usage metrics return to zero.
