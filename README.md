# ClassRescue — AI-Powered Intelligent Timetable Recovery System

> **Unexpected disruption? Rescue your timetable in seconds.**

Built for **AIgnite 2026**, organised by **ACES, Department of Computer Engineering, JSPM's RSCOE, Pune**.

**Created by Yash Marathe | SY A**

---

## Live Deployment

- **Frontend (Vercel):** https://classrescue-alpha.vercel.app
- **Backend API (Render):** https://classrescue-backend.onrender.com
- **Health Check:** https://classrescue-backend.onrender.com/api/health
- **GitHub Repository:** https://github.com/yashmarathe0333/ClassRescue

> **Demo Persistence Note:** The deployed backend currently uses an atomic in-memory repository seeded with the official AIgnite 2026 baseline timetable. Changes persist across page refreshes while the server is running, and reset on backend restarts or redeployments.

---

## Problem Statement

Unexpected college timetable disruptions — sudden faculty leave, classroom maintenance, or laboratory PC outages — force coordinators to manually search for replacements while risking double-booked teachers, overlapping student batches, double-booked rooms, or assigning lab practicals to ordinary classrooms.

**ClassRescue** combines **natural-language disruption understanding** (Gemini API with a clearly labelled deterministic rule-based NLP fallback) and a **deterministic Java Spring Boot scheduling engine** to identify affected sessions, find conflict-free replacements, validate all three clash levels atomically, update the live timetable, and generate copy-ready student notices.

---

## Key Features

- **AI Disruption Assistant**: Parses plain-English messages (e.g., *"Patil sir is on leave after 11."*, *"Patil sir won't be available post 11."*, *"Lab 2 PCs are down today."*, *"DBMS lab is unavailable today."*) into validated structured JSON.
- **Transparent AI Fallback**: Works seamlessly without an external API key using **`Demo AI Mode – Rule-based language understanding`** (never pretends rule-based parsing came from a live LLM).
- **Deterministic Java Scheduling Engine**:
  1. Preserves original lecture time whenever possible
  2. Preserves original teacher when only the room/lab is unavailable
  3. Assigns a compatible replacement teacher with **explicitly listed free availability**
  4. Explores alternative time periods only when necessary
  5. Strictly forbids replacing a laboratory with an ordinary classroom
  6. Never invents unlisted resource availability
- **Independent Three-Level Clash Validation**: Teacher, Class, Room clashes + Lab compatibility + Resource availability checked atomically before every commit.
- **Sequential Multi-Disruption Management**: Processes each disruption against the **latest committed timetable** while preserving earlier changes. Includes **Undo** and **Reset Demo**.
- **Student Notice Generator**: Creates concise, copy-ready class announcements strictly from committed changes.
- **Live Timetable & Dashboard**: Dynamic KPIs, Recharts analytics, period × class matrix grid, table view, original vs. rescued comparison, filters, and disruption audit history.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | React 18, Vite, JavaScript, Tailwind CSS, Framer Motion, Recharts, Lucide React |
| Backend | Java 21, Spring Boot 3.3.6, Spring Web, Spring Validation, Maven |
| AI Layer | Gemini API (via `GEMINI_API_KEY` env var) + clearly labelled rule-based NLP fallback |
| State / DB | Thread-safe atomic in-memory repository seeded with the official AIgnite 2026 dataset (no DB blocker for demo; `PERSISTENCE_MODE` ready) |
| Deployment | Frontend: Vercel (`frontend/vercel.json`) • Backend: Render + Docker (`render.yaml`, `backend/Dockerfile`) |

---

## Official Sample Dataset

### Initial Timetable
| Time | Class | Subject | Faculty | Room |
|---|---|---|---|---|
| 10–11 | SY-A | DSA | Patil | 301 |
| 11–12 | SY-A | DBMS Lab | Kulkarni | Lab 2 |
| 11–12 | SY-B | DSA | Patil | 302 |
| 12–1 | SY-B | Maths | Joshi | 302 |

### Listed Resource Availability (Free Periods)
| Resource | Type | Free Period |
|---|---|---|
| Joshi | Teacher | 10–12 |
| Deshmukh | Teacher | 11–1 |
| Kulkarni | Teacher | 12–1 |
| Room 303 | Classroom | 10–1 |
| Lab 1 | Laboratory | 12–1 |

> Unlisted resource availability is treated as unknown and is **never** assumed free.

---

## Verified Official Demo Scenarios

### Scenario 1 — Teacher Leave
Input:
```
Patil sir is on leave after 11.
```
- **Affected**: `SY-B | DSA | 11 AM–12 PM | Patil | Room 302`
- **Replacement**: `Deshmukh` (free 11–1), `Room 303` (free 10–1), `11 AM–12 PM`
- **Notice**: *"Notice for SY-B: Today's DSA lecture from 11 AM to 12 PM will be conducted by Deshmukh sir in Room 303 instead of Patil sir in Room 302."*

### Scenario 2 — Sequential Lab Failure (run right after Scenario 1)
Input:
```
Lab 2 PCs are down today.
```
- **Affected**: `SY-A | DBMS Lab | 11 AM–12 PM | Kulkarni | Lab 2`
- **Replacement**: `Kulkarni` (free 12–1), `Lab 1` (compatible lab, free 12–1), shifted to `12 PM–1 PM`
- **Earlier change preserved**: `SY-B | DSA | 11–12 | Deshmukh | Room 303` remains intact.
- **Notice**: *"Notice for SY-A: Today's DBMS Lab has been shifted from 11 AM–12 PM to 12 PM–1 PM. The session will now take place in Lab 1."*

---

## Folder Structure

```
hakethon/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/classrescue/
│       │   ├── ai/           (AIParsingService, RuleBasedDisruptionParser)
│       │   ├── config/       (CorsConfig)
│       │   ├── controller/   (Health, Timetable, Resource, Disruption, Notice)
│       │   ├── dto/
│       │   ├── exception/
│       │   ├── model/
│       │   ├── repository/   (TimetableRepository)
│       │   ├── scheduling/   (SchedulingEngine, ConflictValidationService, ResourceAvailabilityService)
│       │   └── service/
│       └── test/java/com/classrescue/SchedulingEngineTest.java
├── frontend/
│   ├── vercel.json
│   ├── .env.example
│   └── src/
│       ├── components/       (layout, dashboard, timetable, assistant, notices, disruptions, common)
│       ├── pages/            (LandingPage, Dashboard, Timetable, Assistant, History, About)
│       ├── services/api.js
│       └── utils/formatters.js
├── render.yaml
└── README.md
```

---

## Local Setup & Execution

### Prerequisites
- **Java 21** (or Java 17+) & **Maven 3.9+**
- **Node.js 18+** & **npm**

### 1. Start the Backend (`http://localhost:8080`)
```bash
cd backend
# Optional: enable live Gemini API parsing
# export GEMINI_API_KEY="your_api_key"
mvn spring-boot:run
```

### 2. Start the Frontend (`http://localhost:5173`)
```bash
cd frontend
npm install
npm run dev
```

Vite proxies `/api` requests directly to `http://localhost:8080` in development.

---

## Environment Variables

### Backend (Render)
| Variable | Required | Description |
|---|---|---|
| `PORT` | No (default `8080`) | Server port |
| `GEMINI_API_KEY` | Optional | Enables Live Gemini API parsing; falls back to Demo NLP if unset |
| `GEMINI_MODEL` | Optional | Defaults to `gemini-2.0-flash` |
| `CORS_ALLOWED_ORIGINS` | Yes (prod) | Comma-separated allowed frontend origins (e.g. your Vercel URL) |

### Frontend (Vercel)
| Variable | Required | Description |
|---|---|---|
| `VITE_API_BASE_URL` | Yes (prod) | Deployed Render backend URL (e.g. `https://classrescue-backend.onrender.com`) |

---

## REST API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/health` | Service, scheduler, and AI mode health |
| `GET` | `/api/timetable` | Current & original timetable, unavailabilities, validation |
| `GET` | `/api/timetable/summary` | Dynamic dashboard KPIs and chart data |
| `POST` | `/api/timetable/validate` | Independent 3-level clash validation |
| `POST` | `/api/timetable/sessions` | Add a validated lecture/lab session |
| `POST` | `/api/timetable/undo` | Safely revert the last committed change |
| `POST` | `/api/timetable/reset` | Reset to the official sample dataset |
| `GET` | `/api/resources` | Teachers, classrooms, labs, and availability |
| `POST` | `/api/resources` | Add a teacher, room, or lab |
| `POST` | `/api/disruptions/analyze` | Dry-run parse & recovery proposal preview |
| `POST` | `/api/disruptions/resolve` | Full parse, validate, atomic commit & notices |
| `GET` | `/api/disruptions/history` | Full disruption audit history |
| `GET` | `/api/disruptions/{id}` | Single disruption record details |
| `DELETE` | `/api/disruptions/history` | Clear disruption history |
| `POST` | `/api/notices/generate` | Generate student notices for committed changes |

---

## Testing

Run the JUnit 5 scheduling & validation suite (14 tests):
```bash
cd backend
mvn test
```

Tests verify:
1. Official Scenario 1 (Patil leave after 11 → Deshmukh + Room 303)
2. Natural language phrasing (`post 11`, `DBMS lab is unavailable today`)
3. Official Scenario 2 sequentially after Scenario 1 (Lab 2 down → Kulkarni + Lab 1 at 12–1, preserving Deshmukh/303)
4. Classroom outage replacement (preserving original teacher)
5. Strict laboratory-only rule (Room 303 rejected for DBMS Lab)
6. Teacher, Class, and Room clash detection
7. No-solution atomic rejection (both labs unavailable)
8. Ambiguous disruption & unknown teacher clarification
9. No-impact detection, Undo safety, and unlisted availability protection

---

## Deployment Instructions

### Deploy Backend on Render
1. Push this repository to GitHub.
2. In Render, create a new **Blueprint** (auto-detects `render.yaml`) or **Web Service** pointing to `backend/` with Docker runtime.
3. Add environment variable `CORS_ALLOWED_ORIGINS` set to your Vercel frontend URL (and optionally `GEMINI_API_KEY`).
4. Verify `GET https://<your-render-url>/api/health`.

### Deploy Frontend on Vercel
1. Import the repository in Vercel and set **Root Directory** to `frontend`.
2. Add environment variable `VITE_API_BASE_URL=https://<your-render-url>`.
3. Deploy — `frontend/vercel.json` handles SPA routing automatically.

---

**Created by Yash Marathe | SY A**
