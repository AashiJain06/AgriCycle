# 🌾 AgriLoop - Agricultural Waste Exchange Platform

A web platform that connects **farmers** who have crop residue (rice straw, wheat straw, bagasse, husk ...)
with **industries** that use it as raw material (biofuel, biomass, paper, packaging ...).
Instead of burning the residue, the farmer lists it, receives purchase requests and earns money -
reducing stubble burning and promoting a circular economy.

**Stack:** React 18 (Vite) · Spring Boot 3.3 (Java 17+) · Spring Security + JWT · Spring Data JPA · **MySQL**

---
## 1. How to run

### Prerequisites
JDK 17 or 21, Maven 3.9+, Node 18+, MySQL 8 running on `localhost:3306`.

### Backend
```bash
cd backend
# edit src/main/resources/application.properties  ->  MySQL username / password
# (or set env vars DB_USER and DB_PASSWORD)
mvn spring-boot:run
```
The database `agriloop` and all tables are created automatically on first start
(`database/setup.sql` is optional - it only creates the empty database).
API runs on **http://localhost:8080**.

### Frontend
```bash
cd frontend
npm install
npm run dev
```
Open **http://localhost:5173**.

### Demo accounts (created automatically)
| Role | Email | Password |
|---|---|---|
| Admin | admin@agriloop.com | admin123 |
| Farmer | farmer@demo.com | demo123 |
| Industry | industry@demo.com | demo123 |

New registrations must be **verified by the admin** (Admin → Users → Verify) before they can list waste or send requests.

### Run the automated tests
```bash
cd backend
mvn test
```
`FullFlowTest` runs the complete business flow (register → verify → list → request → counter → accept →
pickup → OTP → transaction → review → analytics + security rules) against an in-memory H2 database.

---
## 2. Features

### Farmer
| Feature | What it does |
|---|---|
| List Waste | Type, title, description, photo URL |
| Set Quantity & Price | kg + ₹/kg, with **Smart Price Suggestion** |
| Location | Pick farm/waste location on a map (Leaflet) or use GPS |
| View Requests | Accept / Reject / **Counter-offer** a price |
| Handover OTP | 6-digit code shown only to the farmer; confirms pickup |
| Transaction History | Earnings, quantity, CO₂ avoided |
| Dashboard | Earnings, **Green Score & level**, seasonal "in season now" tips, waste-use hub |

### Industry
| Feature | What it does |
|---|---|
| Search Waste | Keyword search |
| Filter by Type/Location | Type, state, city, min qty, max price, sort by nearest/price/quantity |
| Recommended | Listings matching the waste types the industry needs (also notified on new matches) |
| Distance + Transport Cost | Haversine distance and estimated freight; landed-cost preview on the request form |
| Send Purchase Request | Quantity + offered price + message; accept farmer's counter-offer |
| Schedule Pickup | Date, slot, vehicle, payment method; confirm with farmer's OTP |
| Transaction History | Purchases and CO₂ avoided |

### Admin
Verify/unverify and block users · manage (remove) listings · monitor all requests and transactions ·
analytics dashboard (waste by type, monthly value, by state, totals, CO₂).

### Extra "outstanding" features
Carbon/pollution tracker + Green Score · smart price suggestion · smart matching + notifications ·
transport cost estimator · counter-offer negotiation · OTP-confirmed pickup · ratings & reviews ·
seasonal calendar · waste-use knowledge hub · Hindi/English toggle (navigation and main headings) ·
phone numbers revealed to the other party only after a request is accepted.

---
## 3. Project structure
```
backend/   Spring Boot (controller → service → repository → entity)
  model/       User, Listing, PurchaseRequest, Pickup, TradeTransaction, Review, Notification
  service/     business rules (RequestService has the deal workflow)
  controller/  REST endpoints under /api
  security/    JWT service + filter, config/SecurityConfig (roles, CORS)
frontend/  React app (pages per role, shared RequestCard, LocationPicker)
database/  setup.sql
```
**Deal workflow:** `PENDING → (COUNTERED) → ACCEPTED → pickup scheduled → OTP confirmed → COMPLETED` (or REJECTED / CANCELLED).
Accepting a request reserves the quantity in the listing; the listing becomes `SOLD` when nothing is left.

## 4. REST API (all under `/api`, JWT `Authorization: Bearer <token>`)
| Method | Path | Who |
|---|---|---|
| POST | /auth/register, /auth/login | public |
| GET/PUT | /me | any |
| POST | /listings | farmer |
| GET | /listings (filters: type,state,city,q,minQty,maxPrice,sort,recommended) | any |
| GET | /listings/mine · /listings/{id} | farmer · any |
| PUT/DELETE | /listings/{id} | farmer (owner) |
| GET | /insights/price?type=&quantityKg= | any |
| POST | /requests | industry |
| GET | /requests/incoming · /requests/outgoing | farmer · industry |
| POST | /requests/{id}/accept · reject · counter | farmer |
| POST | /requests/{id}/accept-counter · cancel · pickup · confirm-pickup | industry |
| POST | /requests/{id}/review | farmer/industry |
| GET | /transactions · /dashboard · /notifications | any |
| POST | /notifications/read-all | any |
| GET | /public/stats · /public/waste-types | public |
| GET/PUT/POST | /admin/users, /admin/users/{id}/verified, /blocked, /admin/listings, /admin/requests, /admin/transactions, /admin/analytics | admin |

## 5. Important notes (read before presenting)
* **CO₂ factors, base prices and the freight rate are illustrative demo values**
  (`WasteCatalog.java`, `InsightService.java`). Replace them with figures from a cited source before presenting them as facts.
* Payments are **simulated** (recorded as PAID on OTP confirmation); no real payment gateway.
* Verification is manual by the admin (no real GST / land-record API).
* Change `app.jwt.secret` and the admin password before any real deployment.
* Not implemented in the UI: editing a listing (the `PUT /listings/{id}` API exists), email/SMS (notifications are in-app only).
