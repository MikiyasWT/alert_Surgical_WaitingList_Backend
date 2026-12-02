# Surgical Waiting List – OpenMRS module (context for AI assistants)

Read this first. It summarizes decisions already made with the developer (abenezer).
The full business requirements are in `docs/Surgical_Waiting_List_Requirements.docx` (R1–R37).

## Session history (what was already done, in order)

This continues a conversation held in Claude (claude.ai) on 20–25 Nov 2026. Pick up exactly here.

1. **Requirements.** Three old hospital requirement documents (written over ~3 years) were read and rewritten into one short business requirements doc: `docs/Surgical_Waiting_List_Requirements.docx` (37 requirements R1–R37, a status table, reports, 8 assumptions). A longer earlier consolidation was dropped at the developer's request.
2. **Existing system reviewed** (for feature reference only, not reused): `/home/kai/Documents/surgical_waiting_list` = NestJS + Prisma + Postgres backend and a React (Vite) frontend copied into Bahmni at `openmrs-module-bahmniapps-alert/ui/app/surgical/`. It already had categories with target days, request → active → backlog, basic call outcomes, status history, removal reasons, surgeryType. Gaps: no real contact log, no postponement records, no OT handover, header-only auth. The client wants the project redone properly under a new contract, as an OpenMRS module.
3. **Bahmni versions checked** from Admin → Manage Modules (screenshot): OpenMRS **2.1.1**, webservices.rest **2.24.0**, Bahmni modules 0.93-SNAPSHOT. Module upload via web is disabled (`module.allow_web_admin` false). Note: a Bahmni "Operation Theater 1.3.0" module is installed, but the hospital uses its own rewritten OT module.
4. **Developer machine set up:** Ubuntu 24.04 (HP EliteBook, user `kai`), OpenJDK **1.8.0_514** at `/usr/lib/jvm/java-8-openjdk-amd64` (set as default, JAVA_HOME in ~/.bashrc), Maven **3.8.7**. OpenMRS SDK was installed with `setup-sdk`.
5. **SDK `create-project` failed:** SDK 6.9.0 requires platform ≥ 2.5.0 and its archetype could not be found. Decision: do not use the SDK for this project.
6. **Module skeleton hand-written for 2.1.1** (this repo): parent pom + `api` + `omod`, maven-openmrs-plugin 1.0.1, openmrs-api/openmrs-web 2.1.1 as provided deps, an Activator, three privileges in config.xml, empty liquibase.xml, and a `PingController`.
7. **Built and deployed successfully** on 25 Nov 2026: the module runs on the Vagrant Bahmni and `/ws/rest/v1/surgicalwaitinglist/ping` responds.
8. **Next step agreed:** build piece 1 (setup lists).
9. **25 Nov 2026 (Claude Code): piece 1 written and builds** (`mvn clean package` OK). Not yet deployed/tested on Vagrant.
   Decisions made:
   - Departments are the **module's own list** (confirmed by developer).
   - The five coded reason lists are **one table** `swl_reason` with a `reason_type` (PRIORITY, NOT_READY, POSTPONEMENT, CANCELLATION, REMOVAL).
   - REST uses the **webservices.rest resource framework** (`MetadataDelegatingCrudResource`), so endpoints behave like standard OpenMRS ones (`?v=full`, `?includeAll=true`, DELETE = retire, `?purge=true`). Module now requires webservices.rest ≥ 2.24.0.
   - Entities use JPA annotations (`packagesWithMappedClasses` in config.xml), Hibernate entity names prefixed `Swl` to avoid clashes, tables prefixed `swl_`.
   - Validation in `@Handler` validators → REST returns 400 with a message (duplicates, missing fields, category type ≠ procedure type).
   - New privilege `Manage Surgical Waiting List Setup` for editing setup lists; reading needs `View Surgical Waiting List`.
   - Category has `sortOrder` (1 = most urgent) for "move up one category" later.
   - Test calls: `docs/piece1-setup-lists-tests.md`.
10. **30 Nov 2026:** wrote `docs/project-record.md`, a record for the developer of prompts, timeline, decisions and status. Add new prompts and steps to it as work continues.
11. **30 Nov 2026:** piece 1 deployed. Ping works. Setup-list calls failed with `Unknown resource: v1/surgicalwaitinglist` because REST 2.24 matches only one path segment. Fixed by `SwlResourceController`, which sets the namespace to `v1/surgicalwaitinglist`. Bahmni on this machine is `https://192.168.57.10` (Vagrantfile), not 192.168.10.6. Departments tested and passing.
12. **30 Nov 2026:** piece 2 started. Doctors do not type a date. `swl_entry.appointment_date` = today + the procedure category's target days. VIP and payment type are columns on the entry. Patient name, MRN, sex and date of birth are not copied. The consultation screen still calls the old Nest service; this module now has `POST /entry` for that request.
13. **1 Dec 2026:** `GET /entry` returns an empty list (the service is registered). The React app at `/bahmni/surgical` stays on this module: home counts, departments, categories, procedures, reasons, and the request/active/backlog/short-list screens. It no longer redirects to the old service. The consultation disposition now reads departments and procedures from this module and posts the request to `/entry`. Data tools still use the old service.

## How the developer likes to work

- Step-by-step, with exact terminal commands and which folder to run them in.
- One small piece at a time: write it, build, deploy to Vagrant, test (browser/Postman), then move on.
- Plain, short explanations. Business requirements over technical jargon when discussing scope.
- Keep this file updated: tick the status list and add decisions as they are made.

## What we are building

A Surgical Waiting List for Alert Comprehensive Specialized Hospital's Bahmni EMR.
It manages every patient waiting for planned surgery, from the doctor's request
until the patient is handed over to the hospital's own OT (operating theatre) module.

- **One module, two surgery types**, stored as a field on each entry:
  - `ELECTIVE`: planned surgery needing admission. Managed by the Liaison Office.
  - `DAYCARE`: minor procedure, patient goes home the same day. Managed by the Day-care Unit.
  - Same workflow for both. Officers only see/manage their own type (privileges).
- **Core job: record all communication** between hospital and patient until the day of surgery:
  every call attempt (even with no status change), outcome, call-back dates,
  postponements, cancellations and removals, each with who/when/why.
- **Handover to OT**: the hospital rewrote its own OT module (NOT Bahmni OT scheduling).
  When a patient is fit and confirmed, the waiting list hands them to OT; OT sends back
  booked / cancelled / operated. Booking logic stays in OT.

## Tech decisions

- **Backend:** this OpenMRS module (OMOD). Replaces an older NestJS + Postgres service.
- **Frontend:** a React microfrontend added to the Bahmni app (separate project), calling this module's REST endpoints.
- **Target:** OpenMRS platform **2.1.1**, REST Web Services **2.24.0**, **Java 8**, Maven 3.8.
  Do not use APIs newer than OpenMRS 2.1.x. The current OpenMRS SDK (6.x) does not support 2.1.1, so the project was written by hand.
- Bahmni runs in **Vagrant** at `https://192.168.57.10` (see `bahmni-vagrant/Vagrantfile`). Module upload from the web UI is disabled, so deploy by copying the .omod.

## Project layout

| Path | Purpose |
| --- | --- |
| `api/src/main/java/org/openmrs/module/surgicalwaitinglist/` | Activator, `SwlConstants` (privilege names) |
| `api/src/main/java/.../surgicalwaitinglist/api/` | Services (`SetupService`), `model/` entities + enums, `db/` DAOs, `impl/`, `validator/` |
| `omod/src/main/java/.../web/resource/` | REST resources (`BaseSetupResource` + one per setup list) |
| `omod/src/main/java/.../web/controller/` | REST controllers, mapped under `/rest/v1/surgicalwaitinglist` → URL `/openmrs/ws/rest/v1/surgicalwaitinglist/...` |
| `omod/src/main/resources/config.xml` | Module definition, privileges |
| `omod/src/main/resources/liquibase.xml` | DB changeSets (never edit a changeSet that already ran; add new ones) |
| `omod/src/main/resources/moduleApplicationContext.xml` | Spring wiring (component-scan of `...surgicalwaitinglist.api`) |
| `omod/src/main/resources/webModuleApplicationContext.xml` | Spring MVC component-scan of `...surgicalwaitinglist.web` |

Privileges defined: `View Surgical Waiting List`, `Manage Elective Waiting List`, `Manage Day-care Waiting List`, `Manage Surgical Waiting List Setup`, `Request Surgical Waiting List`.

## Build and deploy

From the project folder, `./deploy.sh` builds the module, copies it into the Bahmni VM, restarts OpenMRS, and follows the log. Ctrl+C stops the log. OpenMRS keeps running.

Test: `https://192.168.57.10/openmrs/ws/rest/v1/surgicalwaitinglist/ping`

## Status (25 Nov 2026)

- [x] Skeleton module builds and runs on Bahmni (ping endpoint works).
- [ ] Piece 1 – setup lists: deployed. Departments tested. Categories, procedures and reasons have screens in the React app; still to test in the browser while logged in.
- [ ] Piece 2 – waiting-list entry: deployed, `GET /entry` returns 200. React lists read it. Officer accept/return/remove written (`EntryService` + `EntryActionController`). Deploy and test next.
- [ ] Piece 3 – contact log, postponement, cancellation, removal
- [ ] Piece 4 – readiness and OT handover
- [ ] Piece 5 – history, reports, import of old list

Work one piece at a time: tables (liquibase) → entities → DAO/service → REST → build, deploy, test with Postman. React screens after the endpoints work.

## Build plan

1. **Setup lists:** Department, Category (name, surgery type, target days), Procedure (department, default surgery type, default category), coded reason lists (priority, not-ready, postponement, cancellation, removal). The module keeps its own department list (confirmed).
2. **Waiting-list entry:** patient (OpenMRS Patient), encounter/visit link, procedure, side (left/right/both/NA), surgery type, category, diagnosis, preferred date range, priority flag + reason, listing date, target date, status, status history. Request → review (accept with consent / return with note / remove). Duplicate block: same patient + procedure + side while open (R1–R14).
3. **Contact log:** ContactAttempt (date/time, officer, method phone/SMS/in person, number, outcome answered/no answer/wrong number/switched off, response ready/not ready + reason, call-back date, notes). Loggable without a status change. "Due for call today" list. 3 failed attempts 2 weeks apart → suggest removal. Postponement record (old date, new date, requested by patient/hospital, reason, count). Cancellation (by whom, reason). Removal with coded reason (R15–R25).
4. **Readiness + OT:** pre-anaesthesia fit/unfit (fit valid 7 days), handover to OT, OT callbacks booked/cancelled/operated (R26–R31).
5. **History, audit, lists, reports, import** keeping original listing date (R32–R37).

## Statuses

Open: Requested, Returned, Active, Backlog (past category target date), Not ready, Ready, Unfit, Fit, Handed to OT, Cancelled.
Closed: Operated, Removed (with reason). Priority and not-ready reason are labels, not statuses.

## Assumptions still to confirm with the client

1. Only senior physicians request, for their own department, both types.
2. Day-care categories: Cat 1 ≤ 90 days, Cat 2 91 days–1 year. Elective categories TBD by hospital.
3. Backlog = past category target date (not "unreachable").
4. No VIP/short list; priority only via senior physician (moves up one category).
5. Call-backs: 3 attempts, 2 weeks apart, before suggesting removal.
6. Consent: fingerprint if scanner available, else signature.
7. Decline after OT handover: cancellation if later date wanted, removal if refusing surgery.
8. Procedures more than one year away are not listed.
