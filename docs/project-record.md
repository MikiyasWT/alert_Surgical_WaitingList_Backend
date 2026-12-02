# Surgical Waiting List – Project Record

As of 30 Nov 2026

## About this record

This is a record of the Surgical Waiting List OpenMRS module work from 20 Nov to 30 Nov 2026: what you asked, what was built, and what was decided. Piece 1 (setup lists) is written and builds, but it hasn't been deployed or tested on Vagrant yet.

The work was done in two places:

- **claude.ai chat (20–25 Nov):** the requirements, the review of the old system, the machine setup and the module skeleton. Those prompts aren't saved on this machine, so they're summarized here from the project notes (`CLAUDE.md`). To get them word for word, open that chat in your claude.ai history.
- **Claude Code in the project folder (25 Nov onward):** these prompts are saved on this machine, so they're copied word for word in the Prompts section.

## Timeline: what you asked and what was done

The newest step is at the top.

| Date | Where | What you asked | What was done |
| --- | --- | --- | --- |
| 30 Nov 2026 | Claude Code | Whether I remember our last conversation, and a document recording your prompts and our work | Recapped from `CLAUDE.md` and wrote this record |
| 25 Nov 2026 | Claude Code | Build piece 1, the setup lists, step by step; departments are the module's own list | Wrote liquibase tables, entities, DAO, service, validators and REST resources for departments, categories, procedures and reasons. `mvn clean package` passes. Test calls are in `docs/piece1-setup-lists-tests.md` |
| 25 Nov 2026 | claude.ai | Agree the next step | Agreed to build piece 1 (setup lists) next |
| 25 Nov 2026 | claude.ai | Build and deploy the skeleton | Module runs on the Vagrant Bahmni, and `/ws/rest/v1/surgicalwaitinglist/ping` responds |
| 20–25 Nov 2026 | claude.ai | Create the module project | SDK 6.9.0 `create-project` failed because it needs platform 2.5.0 or later. The skeleton was hand-written for 2.1.1: parent pom, `api`, `omod`, Activator, privileges, empty liquibase, `PingController` |
| 20–25 Nov 2026 | claude.ai | Set up the developer machine | Ubuntu 24.04, OpenJDK 1.8.0_514 as default with JAVA_HOME, Maven 3.8.7, OpenMRS SDK |
| 20–25 Nov 2026 | claude.ai | Check the Bahmni versions (screenshot of Manage Modules) | OpenMRS 2.1.1, webservices.rest 2.24.0, Bahmni modules 0.93-SNAPSHOT. Web upload of modules is disabled |
| 20–25 Nov 2026 | claude.ai | Review the old system for features | Reviewed the NestJS + Prisma + Postgres backend and React frontend for reference. Gaps found: no real contact log, no postponement records, no OT handover, header-only auth |
| 20–25 Nov 2026 | claude.ai | Turn three old hospital requirement documents into one short document | Wrote `docs/Surgical_Waiting_List_Requirements.docx`: R1–R37, a status table, reports and 8 assumptions. A longer earlier version was dropped at your request |

## Decisions made

The main decision: the waiting list becomes one OpenMRS module for OpenMRS 2.1.1 and Java 8. It handles both elective and day-care surgery, and it hands patients over to the hospital's own OT module.

| Area | Decision |
| --- | --- |
| Scope | One module, two surgery types stored on each entry: `ELECTIVE` (Liaison Office) and `DAYCARE` (Day-care Unit). Same workflow for both. Officers see only their own type |
| Core job | Record every contact with the patient up to surgery day: call attempts, outcomes, call-backs, postponements, cancellations and removals, each with who, when and why |
| OT handover | Hand over to the hospital's rewritten OT module, not Bahmni OT. OT sends back booked, cancelled or operated |
| Backend | This OpenMRS module replaces the old NestJS + Postgres service |
| Frontend | A separate React microfrontend in Bahmni that calls this module's REST endpoints |
| Platform | OpenMRS 2.1.1, REST Web Services 2.24.0 (minimum), Java 8, Maven 3.8. No APIs newer than 2.1.x |
| Tooling | No OpenMRS SDK. The project is hand-written because SDK 6.x doesn't support 2.1.1 |
| Deploy | Copy the .omod into Vagrant by hand, because web upload is disabled |
| Departments | The module keeps its own list |
| Reasons | One table, `swl_reason`, with `reason_type`: PRIORITY, NOT_READY, POSTPONEMENT, CANCELLATION, REMOVAL |
| REST style | webservices.rest resource framework: `?v=full`, `?includeAll=true`, DELETE retires, `?purge=true` deletes |
| Database | JPA annotations; entity names start with `Swl`, table names with `swl_`. Never edit a liquibase changeSet that already ran |
| Validation | `@Handler` validators. REST returns 400 with a message for duplicates, missing fields, or a category type that doesn't match the procedure type |
| Privileges | `View Surgical Waiting List`, `Manage Elective Waiting List`, `Manage Day-care Waiting List`, `Manage Surgical Waiting List Setup` |
| Categories | `sortOrder` (1 = most urgent), used later to move a patient up one category |
| Way of working | One small piece at a time: write it, build, deploy to Vagrant, test, then move on |

**Assumptions still to confirm with the client**

1. Only senior physicians request surgery, for their own department, for both types.
2. Day-care categories: Cat 1 is 90 days or less, Cat 2 is 91 days to 1 year. The hospital still has to set the elective categories.
3. Backlog means past the category's target date.
4. No VIP or short list. Priority only comes from a senior physician, and it moves the patient up one category.
5. Call-backs: 3 attempts, 2 weeks apart, before removal is suggested.
6. Consent: fingerprint if a scanner is available, otherwise a signature.
7. If a patient declines after OT handover: a cancellation if they want a later date, a removal if they refuse surgery.
8. Procedures more than one year away aren't listed.

## Status and next steps

The skeleton is done, and piece 1 is built but not yet tested. The next job is to deploy piece 1 to Vagrant and run its Postman tests.

- [x] Skeleton module builds and runs on Bahmni (the ping endpoint works)
- [ ] Piece 1 – setup lists: departments, categories, procedures, reason lists. Code builds; deploy and test on Vagrant still to do
- [ ] Piece 2 – waiting-list entry: request, review, status history, duplicate block (R1–R14)
- [ ] Piece 3 – contact log, postponement, cancellation, removal (R15–R25)
- [ ] Piece 4 – readiness and OT handover (R26–R31)
- [ ] Piece 5 – history, audit, reports, import of the old list (R32–R37)
- [ ] React screens, once the endpoints work

## Prompts (Claude Code, word for word)

Three prompts were sent from the project folder before this file was written. They're copied exactly as you typed them. The earlier claude.ai prompts are in your claude.ai chat history.

**25 Nov 2026, piece 1 session**

> Read CLAUDE.md (and docs/ if needed). We're continuing from the Session history. Departments should be the module's own list. Let's build piece 1, the setup lists, step by step, then I'll build and deploy to Vagrant and test

**30 Nov 2026**

> do you rememebr our last conversation

> okay can you prepare some docuemnt about what i aksed what we did our prompots i just want to make sure i have it one me

> dput it inside this project

**A prompt to start the next session**

Paste this to continue from where you stopped:

> Read CLAUDE.md. Piece 1 is built but not tested. Walk me through deploying it to Vagrant and running the tests in docs/piece1-setup-lists-tests.md, step by step.

## Reference: setup, files and commands

The project lives in `~/projects/openmrs-module-surgicalwaitinglist`, and Bahmni runs in Vagrant at `https://192.168.10.6`.

| Item | Value |
| --- | --- |
| Machine | Ubuntu 24.04, HP EliteBook, user `kai` |
| Java | OpenJDK 1.8.0_514, `/usr/lib/jvm/java-8-openjdk-amd64` |
| Maven | 3.8.7 |
| Requirements | `docs/Surgical_Waiting_List_Requirements.docx` |
| Piece 1 tests | `docs/piece1-setup-lists-tests.md` |
| Project notes for Claude | `CLAUDE.md` (keep it updated) |
| Old system (reference only) | `/home/kai/Documents/surgical_waiting_list` |

**Build and deploy**

```bash
# in the project folder
mvn clean package
cp omod/target/*.omod <vagrant-folder>/

# in the Vagrant folder
cd <vagrant-folder> && vagrant ssh

# inside Vagrant
sudo cp /vagrant/surgicalwaitinglist-1.0.0-SNAPSHOT.omod /opt/openmrs/modules/
sudo chown bahmni:bahmni /opt/openmrs/modules/surgicalwaitinglist-1.0.0-SNAPSHOT.omod
sudo service openmrs restart
sudo tail -f /var/log/openmrs/openmrs.log
```

To check it's running, open `https://192.168.10.6/openmrs/ws/rest/v1/surgicalwaitinglist/ping`.
