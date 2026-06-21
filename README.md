# SERDS — Smart Emergency Response and Dispatch System

**SMU — OOP Course Project**
A prototype emergency coordination system modeled on the Addis Ababa Emergency
Coordination Center (AAECC). Built in Java (Swing) with a MySQL backend.

---

## What the system does

A citizen emergency (phone call or silent alert) is logged by a **Call Operator**,
seen and triaged by a **Dispatcher**, assigned to a **Responder unit** (ambulance,
fire, or police), and — if medical attention is needed — a nearby **hospital** is
notified. An **Admin** manages users, views all incidents, and audits system
activity. A **Coordinator** account combines both Call Operator and Dispatcher
duties in one dashboard.

The dispatch suggestion logic uses real Addis Ababa coordinates and a simple
scoring algorithm (incident type match + distance) to recommend the best unit
for each incident. Addresses are geocoded using the free OpenStreetMap
Nominatim API, with a sub-city coordinate fallback when geocoding fails.

---

## File structure

```
Group 1/
├── SERDS-1.0.0.exe          ← Windows installer (double-click to install)
├── serds-1.0.0.jar          ← Universal runnable JAR (any OS with Java 11+)
├── run.bat                  ← Launches the JAR on Windows
├── run.sh                   ← Launches the JAR on Linux/macOS
│
└── serds_final/             ← Full source code (NetBeans / Maven project)
    ├── src/main/java/com/serds/
    │   ├── model/            Domain classes (User, Incident, Hospital, ...)
    │   ├── interfaces/       Notifiable interface
    │   ├── db/               DBConnection, DBHelper, DatabaseInitializer
    │   ├── util/             GeocoderUtil, DispatchAdvisor, IncidentLogger, exceptions
    │   └── ui/                Swing frames (Login, CallOperator, Dispatcher, Responder, Admin, Coordinator)
    ├── src/main/resources/
    │   ├── schema.sql        Database table definitions
    │   └── seed.sql          Demo data (users, units, hospitals, citizens)
    ├── assets/                Application icons (.ico / .png)
    ├── pom.xml                Maven build configuration
    └── installer/             Build output for the Windows installer
```

---

## Requirements to run

- **Java 11 or later** installed on the machine
- **MySQL Server 8.0+** running and reachable at `localhost:3306`
- An internet connection (optional) — used only for live address geocoding;
  the system falls back to built‑in sub‑city coordinates if offline

---

## Database setup (one-time)

1. Start MySQL (locally installed, XAMPP, or via Docker).
2. Create the database and user:

```sql
CREATE DATABASE IF NOT EXISTS serds_lite
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'serds'@'localhost' IDENTIFIED BY 'serds123';
GRANT ALL PRIVILEGES ON serds_lite.* TO 'serds'@'localhost';
FLUSH PRIVILEGES;
```

3. That's it — no need to manually create tables. On first launch, the app
   automatically runs `schema.sql` then `seed.sql` and fills the database
   with all demo data below. It's safe to run the app multiple times; existing
   data is never duplicated or erased.

To start over with a clean database at any point:
```sql
DROP DATABASE serds_lite;
CREATE DATABASE serds_lite CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

---

## How to run

**Windows** — double-click `SERDS-1.0.0.exe` to install, then launch SERDS
from the Start Menu. Or just double-click `run.bat` to run the JAR directly
without installing.

**Linux / macOS** — open a terminal in this folder and run:
```bash
./run.sh
```
(Requires Java 11+ already installed — check with `java -version`.)

Either way, make sure MySQL is running first.

---

## Demo accounts

All passwords below are intentionally simple plain text for grading purposes.

| Username     | Password      | Role(s)                          | Dashboard               |
|--------------|---------------|-----------------------------------|--------------------------|
| `admin`      | `admin123`    | Admin                             | User management, all incidents, audit log |
| `coordinator`| `coord123`    | Call Operator **+** Dispatcher    | Both tabs combined |
| `operator`   | `operator123` | Call Operator                     | Incident intake form |
| `dispatcher` | `dispatch123` | Dispatcher                        | Dispatch dashboard |
| `amb1`       | `resp123`     | Responder — AAFDRMC Ambulance A‑01 | Responder dashboard |
| `amb2`       | `resp123`     | Responder — Red Cross Ambulance RC‑01 | Responder dashboard |
| `fire1`      | `resp123`     | Responder — AAFDRMC Central Fire  | Responder dashboard |
| `fire2`      | `resp123`     | Responder — Kolfe Fire Station    | Responder dashboard |
| `fire3`      | `resp123`     | Responder — Akaki Kality Fire F‑03| Responder dashboard |
| `fire4`      | `resp123`     | Responder — Gullele Fire Station  | Responder dashboard |
| `police1`–`police6` | `resp123` | Responder — Police units (Arada, Bole, Kirkos, Yeka, Kolfe, Akaki) | Responder dashboard |

The login screen's **Role** dropdown is for convenience only — select
**"Any Role"** to skip the role check entirely if unsure.

---

## Seeded demo data

- **2 ambulance units**, **4 fire units**, **6 police units** — all placed at
  real Addis Ababa sub-city coordinates
- **5 hospitals** (Tikur Anbessa, St. Paul, Yekatit 12, Zewditu, Amanuel) with
  mock bed-availability counts, as if received from an external Hospital
  Management System
- **5 citizen profiles** (mock Fayda national ID lookup, searchable by phone
  number) used by the Call Operator's "Lookup" feature

---

## Quick first-time test

1. Launch SERDS, log in as `coordinator` / `coord123`.
2. Go to the **Incident Form** tab → enter a phone number from the citizen
   table above (e.g. `0911001001`) → click **Lookup** → confirm the popup →
   submit the incident.
3. Switch to the **Dispatch Dashboard** tab → select the new incident →
   review the suggested unit → click **Dispatch**.
4. Log out, log back in as the responder unit you dispatched (e.g. `amb1` /
   `resp123`) → accept the assignment → update its status → submit a field
   report.
5. Log in as `admin` / `admin123` → check the **Audit Log** and **Incident
   Reports** tabs to see everything just recorded.
