# Pet Hospital Appointment System | Course Final Project

**课程大作业 · Spring Boot coursework** · [中文说明](README.md)

This local teaching application covers pet records, appointments, clinical history and role-based administration. All seeded records are fictional. Do not enter personal information or use it to provide care.

## Run locally

Use JDK 21, Maven 3.9 and MySQL 8.0. Create an empty database named `phms_demo`. In a MySQL client opened from the project root, select it and run `SOURCE database/schema.sql` followed by `SOURCE database/demo-data.sql`. Create an application user with read and write access to this database only.

Set `DB_USERNAME`, `DB_PASSWORD` and a separate `DEMO_PASSWORD` of at least 12 characters in your shell. Run `mvn clean package` and `java -jar target/phms-1.0.jar`. Visit [the sign-in page](http://127.0.0.1:8086/index). The first start initializes the demo passwords. Subsequent runs preserve them.

Try `demo-user1` for booking, `demo-doctor1` for the clinical view or `demo-admin` for administration. Run `node scripts/smoke.mjs` with Node.js 22 against a disposable demo database to create and cancel a test booking. The UI is in Chinese.

Docker Compose is optional. Copy `.env.example` to `.env`, set distinct random passwords and run `docker compose up --build`. Keep the service on localhost. This legacy coursework has not been audited for production use. Third-party assets remain subject to their own terms.
