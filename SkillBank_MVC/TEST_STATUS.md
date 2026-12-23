# Verification

The packaged Java application was compiled for Java 17 (ECJ in the available build environment) and launched on OpenJDK 21 against an isolated, real MySQL Community Server 8.4.5. All live HTTP tests used rendered Spring MVC/Thymeleaf routes, cookies and form CSRF tokens. Database queries verified the actual records and balances.

Passed:
- MySQL schema creation and startup; six seeded demo accounts and demo skill listings
- Restart with existing schema and demo seed data
- Student and administrator sign-in, role restrictions and primary Thymeleaf pages
- Registration, 60 welcome credits, publishing a skill, discovering a skill and editing profile
- Booking, reserving credits, denying access by unrelated student, teacher acceptance, session messages
- Rejecting early completion, requiring both confirmations, correct payout, no double credit transfer
- Review creation and notification read state
- Declining a booking with credit refund, dispute and admin resolution, admin skill visibility, logout
- Bootstrap CSS served locally and seven persistent MySQL tables

For testing the completion flow, an isolated test booking's scheduled timestamps were moved into the past using SQL. No such test data is included in the delivered project. Demo accounts and skills are generated normally when you run it.

Limitations: the packaged app was tested on Linux with Java 21 and MySQL 8.4.5, not on the user's Windows PC. The Windows launcher and Maven Wrapper are included, but the Maven build could not be verified because this environment could not resolve Maven Central from Maven (and has only a Java runtime, not javac); the Windows launcher has not been executed in this environment. The application's HTTP behavior was tested rather than visually inspecting each page in a browser. This is a local educational application, not a production deployment; demo credentials and the localhost-only setup must be changed before any public deployment.
