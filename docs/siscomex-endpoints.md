# Siscomex API Endpoints

This document summarizes which endpoints in `logistics-platform` should be exposed for Siscomex integration, how they are routed through `api-gateway`, and their authentication requirements.

## 1. Exposed to Siscomex (Public / External Ingress)

Only the webhook endpoint needs to be reachable by Siscomex itself:

| Method | Path | Gateway Route | Auth | Controller |
|---|---|---|---|---|
| `POST` | `/api/webhooks/siscomex/duimp` | `siscomex-integration-service-webhooks` (`/api/webhooks/siscomex/**`) | Shared `secret` header (`permitAll()` at gateway/resource server) | `SiscomexDuimpWebhookController` |

### Request & Security Details

- **Required headers:**
  - `secret`: Must match `siscomex.webhook.secret` (validated with constant-time comparison).
  - `event-type`: Must equal `dimp-situacao-import`.
- **Body:** JSON object payload.
- **Responses:**
  - `202 Accepted` — `QUEUED` (new notification accepted) or `DUPLICATE` (already received).
  - `400 Bad Request` — unsupported `event-type`, invalid JSON, or non-object payload.
  - `401 Unauthorized` — missing or invalid `secret`.
  - `503 Service Unavailable` — webhook secret not configured.

> **Edge / Reverse Proxy recommendation:** Only expose `POST /api/webhooks/siscomex/duimp` publicly without JWT (over HTTPS). Do not expose `siscomex-integration-service` directly; route all external traffic through `api-gateway`.

---

## 2. Exposed to Authenticated Clients (via API Gateway)

These endpoints wrap outbound Siscomex Portal Único calls and require a valid **Keycloak JWT** (`USER` authorization via `@serviceAuthorization.isUser(authentication)`):

### DUIMP Consultation, Models & Diagnostics

Base path: `/api/customs-declarations` (routed by `siscomex-integration-service-declarations`: `/api/customs-declarations/**`)

| Method | Path | Parameters | Purpose |
|---|---|---|---|
| `GET` | `/api/customs-declarations/{id}/consult` | Path: `id` (UUID), Query: `version` | Consult a registered declaration in Siscomex |
| `GET` | `/api/customs-declarations/siscomex/model` | Query: `number`, `version` | Fetch DUIMP full model from Siscomex |
| `GET` | `/api/customs-declarations/siscomex/model/items` | Query: `number`, `version` | Fetch DUIMP items model from Siscomex |
| `GET` | `/api/customs-declarations/siscomex/model/registration` | Query: `number`, `version` | Fetch DUIMP registration model from Siscomex |
| `POST` | `/api/customs-declarations/siscomex/{number}/{version}/diagnostics` | Path: `number`, `version` | Request asynchronous DUIMP diagnostics (`202 Accepted`) |
| `GET` | `/api/customs-declarations/siscomex/{number}/{version}/diagnostics` | Path: `number`, `version` | Retrieve DUIMP diagnostics result (`202 Accepted`) |

Related declaration registry endpoints in `CustomsDeclarationController`:

| Method | Path | Auth | Purpose |
|---|---|---|---|
| `POST` | `/api/customs-declarations` | `isUser` | Register a customs declaration (`201 Created`) |
| `GET` | `/api/customs-declarations/{id}` | `canReadCustomsDeclaration` | Fetch a registered customs declaration by ID |

### CCT Aquaviário

Base path: `/api/cct/aquaviary` (routed by `siscomex-integration-service-cct`: `/api/cct/**`)

| Method | Path | Parameters | Purpose |
|---|---|---|---|
| `GET` | `/api/cct/aquaviary/stock` | Query: `numeros` (list of strings) | Consult CCT Aquaviário stock in Siscomex |

---

## 3. Not Exposed Externally

- **Direct `siscomex-integration-service` port:** Keep internal to the Docker/cluster network; only `api-gateway` should be exposed.
- **Actuator endpoints:** Keep `/actuator/**` internal (except `/actuator/health` if needed by a load balancer).
- **Outbound-only client methods:** `SiscomexDuimpClient` also implements DUIMP registration (`REGISTRATION_PATH`), which is not currently exposed via an HTTP controller.

---

## 4. Lifecycle Coverage (Full-Cycle Status)

- **Implemented end-to-end:**
  - **Inbound status sync:** `POST /api/webhooks/siscomex/duimp` → persisted & queued to Kafka → `SiscomexNotificationConsumer` → `ReceiveDuimpStatusNotificationService` → `CustomsDeclarationStatusChanged` → `import-management-service` (`CustomsDeclarationEventListener` / `ProcessCustomsDeclarationStatusChangedService`).
  - **Outbound read/diagnostics:** DUIMP consultation, DUIMP models (full, items, registration), DUIMP diagnostics, and CCT Aquaviário stock.
- **Gaps (not yet exposed via HTTP):**
  - **Siscomex DUIMP registration:** `SiscomexDuimpPort.requestRegistration(...)` / `SiscomexDuimpClient.requestRegistration(...)` exist, but no application service or controller calls them yet (`POST /api/customs-declarations` only registers declarations locally).
  - **DUIMP authoring / mutations:** No endpoints or client methods yet for creating/updating DUIMP drafts, adding or updating DUIMP items (only read-only `GET /api/customs-declarations/siscomex/model/items` exists), adding carrier/transport data, rectifying, or cancelling in Siscomex.
  - **Admin / notification replay:** `api-gateway.properties` routes `/api/admin/**` (`ROLE_OPERATOR`) and `ReplaySiscomexNotificationService` exists, but no `/api/admin/**` controller is implemented yet.

---

## 5. Reference: Siscomex Portal Único APIs for Full-Cycle Integration

In Siscomex Portal Único (`https://portalunico.siscomex.gov.br` / `https://val.portalunico.siscomex.gov.br`), a full import/logistics cycle spans multiple modules beyond `duimp-api`:

### 5.1 Catálogo de Produtos & Operador Estrangeiro (`/catp/api/ext/...`)

DUIMP items reference registered products and foreign manufacturers/exporters from CATP (`IMPEXP` profile):

| Operation | Siscomex Endpoint |
|---|---|
| Create product | `POST /catp/api/ext/produto/{cpfCnpjRaiz}` |
| Create new product version | `PUT /catp/api/ext/produto/{cpfCnpjRaiz}/{codigo}` |
| Rectify product version | `PUT /catp/api/ext/produto/{cpfCnpjRaiz}/{codigo}/{versao}` |
| Create foreign operator (exporter/manufacturer) | `POST /catp/api/ext/operador-estrangeiro/{cpfCnpjRaiz}` |
| Update foreign operator | `PUT /catp/api/ext/operador-estrangeiro/{cpfCnpjRaiz}/{codigoPais}/{codigo}` |
| Link manufacturer to product | `POST /catp/api/ext/fabricante/{cpfCnpjRaiz}` |
| Query manufacturers | `GET /catp/api/ext/fabricante/{cpfCnpjRaiz}` |

### 5.2 DUIMP Lifecycle (`/duimp-api/api/ext/...`)

| Operation | Siscomex Endpoint | Repo Status |
|---|---|---|
| Create DUIMP draft (general data & cargo link) | `POST /duimp-api/api/ext/duimp` | Not implemented |
| Start rectification draft | `POST /duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}` | Not implemented |
| Update DUIMP draft / rectification | `PUT /duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}` | Not implemented |
| Save / update DUIMP items | `POST /duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}/itens` | Not implemented |
| Get DUIMP items | `GET /duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}/itens` | Not implemented (only `/modelo/.../itens` exists) |
| Get calculated taxes/values (declaration) | `GET /duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}/valores-calculados` | Not implemented |
| Get calculated taxes/values (per item) | `GET /duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}/itens/{numeroItem}/valores-calculados` | Not implemented |
| Request / get diagnostics | `POST` / `GET /duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}/diagnosticos` | Implemented |
| Request DUIMP registration | `POST /duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}/registros` | Client only (`SiscomexDuimpClient.requestRegistration`), no HTTP endpoint |
| Cancellation | *No self-service API* — requires RFB customs inspection via electronic dossier; monitored via webhook events | Webhook receiver implemented |

### 5.3 Carrier, Transport & Cargo (`/cct/api/ext/...`, `/ccta/api/ext/...`)

Siscomex does not have a `/carrier` endpoint inside `duimp-api`. Carrier, manifest, and cargo custody are handled by **CCT** (requiring Carrier / Freight Forwarder / Depositary profiles) and linked to DUIMP via cargo identifiers (CE Mercante, AWB, CRT):

- **Aquaviário (Import/Export):** Stock consultation (implemented in `CctStockController`), cargo reception by DUIMP, container deconsolidation (`desunitização`), and cargo delivery by DUIMP.
- **Aéreo & Rodoviário (`ccta/api/ext/...`):**
  - `GET /ccta/api/ext/conhecimentos` — Query air/road cargo waybills
  - `GET /ccta/api/ext/viagens/...` — Query flight arrivals/departures and manifests
  - `POST /ccta/api/ext/rodoviario/manifestacao/conhecimento` — Submit/update road CRT manifest
  - `GET /ccta/api/ext/check/received-files/{protocolNumber}` — Check async file processing status

### 5.4 Electronic Dossier & LPCO Document Attachment (`/edocex/api/ext/...`)

Used when anuentes (LPCO) or customs processes (such as DUIMP cancellation requests) require supporting documents:

- `GET /edocex/api/ext/tipos-documentos-operacao/{tipoOperacao}` — List allowed document types for an operation
- Dossier creation/linking and Base64 file upload endpoints (via `edocex`)

### 5.5 Official Siscomex API Docs

- General portal: `https://docs.portalunico.siscomex.gov.br/`
- DUIMP Swagger: `https://docs.portalunico.siscomex.gov.br/swagger/duimp-api.html`
- CATP Swagger: `https://docs.portalunico.siscomex.gov.br/swagger/catp.html`
