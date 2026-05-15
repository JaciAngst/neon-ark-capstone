# Neon Ark Capstone

A REST API and CLI client for tracking creatures at a fictional containment facility. Capstone project for ITSE 2459: Modern Programming at Austin Community College District.

## Structure

- `backend/` — Spring Boot 4 REST API (Java 26, Gradle, PostgreSQL via Docker, Flyway migrations)
- `cli/` — Java command-line client (Maven, java.net.http.HttpClient, Jackson)
- `docs/` — Technical documentation (see `neon-ark-technical-document.docx`)

## Quick Start

1. Clone the repo: `git clone https://github.com/JaciAngst/neon-ark-capstone.git`
2. Start the database: `cd backend && docker compose up -d`
3. Run the backend in IntelliJ (open the `backend` folder, run `NeonArkIntakeTrackerApplication`)
4. Run the CLI in a separate IntelliJ window (open the `cli` folder, run `Main`)

Full setup instructions, troubleshooting, and tips are in `docs/neon-ark-technical-document.docx`.

## Tech Stack

**Backend:** Spring Boot 4.0.4, Java 26, PostgreSQL 16, Flyway 11.14.1, Gradle, Lombok, Docker Compose

**CLI:** Java 26, Maven, java.net.http.HttpClient, Jackson Databind

## Author

Jacquelynn Angst — Austin Community College District

## AI Tool Acknowledgment

This project was developed with assistance from Claude (Anthropic's AI assistant) used as a pair-programming and documentation partner. Claude helped with design discussions, debugging, code review, and drafting the technical documentation. All architectural decisions, code review, testing, and final implementation choices were made by the author. The technical document includes Claude.ai in its References section per APA 7 guidelines.
