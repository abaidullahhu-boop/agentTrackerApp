# CRM API contract — Call Collector Android app

This document describes the **HTTP endpoints your CRM backend must implement** so the Call Collector app can log in and upload call logs. The app prepends your **CRM base URL** (configured in the app, e.g. `https://crm.example.com`) to each path.

All paths below are relative to that base URL (no trailing slash on the base).

---

## 1. Login — `POST /api/auth/login`

Authenticates the user and returns a bearer token used for call sync.

### Request

- **Method:** `POST`
- **Headers:**
  - `Content-Type: application/json`
  - `Accept: */*`
- **Body (JSON):**

```json
{
  "email": "user@example.com",
  "password": "plain-text-password"
}
```

### Success response — HTTP `200`

Body must be JSON containing:

| Field    | Type   | Required | Description |
|----------|--------|----------|-------------|
| `token`  | string | **Yes**  | JWT or opaque token; sent as `Authorization: Bearer …` on upload. |
| `user`   | object | **Yes**  | Must include `name` (string) for display in the app. |

The app resolves the CRM **user id** from the first match in this order:

1. Root: `user_id` or `userId`
2. Inside `user`: `user_id`, `userId`, or `id`

At least one of these must be present and non-empty so queued calls can be matched to the logged-in user (see sync).

**Example:**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "42",
    "name": "Jane Agent",
    "email": "user@example.com"
  }
}
```

### Error responses

Any non-`200` status is shown to the user as a login failure (status code and body snippet).

---

## 2. Upload call log (sync) — `POST /api/call-logs`

After each call (and when retrying failed rows), the app **POSTs one JSON object per call**. There is no batch endpoint in the app today.

### Request

- **Method:** `POST`
- **Headers:**
  - `Authorization: Bearer <token>` — same `token` from login
  - `Content-Type: application/json`
  - `Accept: */*`
- **Body (JSON):**

| Field           | Type   | Description |
|-----------------|--------|-------------|
| `user_id`       | string | CRM user id (must match id resolved at login / JWT `user_id` or `userId` if used). |
| `phone_number`  | string | Other party’s number (or `"unknown"` if missing). |
| `call_duration` | number | Duration in **seconds** (Android `CallLog.Calls.DURATION`). |
| `call_time`     | string | Start/end time as **ISO-8601** UTC instant, e.g. `2026-05-20T14:32:01.234Z` (from `java.time.Instant`). |
| `call_type`     | string | Direction/category: `INCOMING`, `OUTGOING`, `MISSED`, or `UNKNOWN` (unmapped Android type). |

**`call_type` values** (from Android `CallLog.Calls.TYPE`):

| `call_type` | Android constant | Meaning |
|-------------|------------------|---------|
| `INCOMING`  | `1`              | Answered or received inbound call |
| `OUTGOING`  | `2`              | Placed outbound call |
| `MISSED`    | `3`              | Missed / not answered inbound |
| `UNKNOWN`   | other            | Voicemail, rejected, blocked, etc. — treat as generic if needed |

**Examples:**

Incoming call:

```json
{
  "user_id": "42",
  "phone_number": "+15551234567",
  "call_duration": 125,
  "call_time": "2026-05-20T14:30:00.000Z",
  "call_type": "INCOMING"
}
```

Outgoing call:

```json
{
  "user_id": "42",
  "phone_number": "+15559876543",
  "call_duration": 45,
  "call_time": "2026-05-20T15:10:22.000Z",
  "call_type": "OUTGOING"
}
```

Missed call (duration is often `0`):

```json
{
  "user_id": "42",
  "phone_number": "+15551112222",
  "call_duration": 0,
  "call_time": "2026-05-20T16:05:00.000Z",
  "call_type": "MISSED"
}
```

### Success response

HTTP status **2xx** (`200`–`299`) is treated as success; the response body is logged for debugging only.

### Failure / retry

- Non-2xx: the app marks the row as failed and will retry on a later sync (with other pending rows).
- Timeouts: connect and read timeout are **10 seconds** per request.

---

## 3. What the CRM does **not** receive from this app

- Raw numeric Android `CallLog.Calls.TYPE` (only the mapped string in `call_type` is sent).

---

## 4. Security notes for CRM implementers

- Use **HTTPS** for the base URL.
- Return short-lived tokens if possible; the app stores the token in app-private preferences.
- Validate `user_id` on `/api/call-logs` matches the authenticated user for that bearer token (do not trust client-supplied user id without server-side checks).

---

## 5. Quick checklist for your CRM developer

- [ ] `POST /api/auth/login` — JSON `email` / `password` → `200` + `token` + `user` (+ resolvable user id).
- [ ] `POST /api/call-logs` — Bearer auth, JSON body as in section 2 → `2xx` on success.
- [ ] CORS is **not** required for this native Android client (only if you add a web client).

If your CRM uses different paths or field names, the Android app must be updated to match; this file reflects the **current** implementation in `LoginActivity.kt` and `CallDetectionService.kt`.
