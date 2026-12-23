# SkillBank — Time-Credit Based Peer-to-Peer Skill Exchange and Collaborative Learning Platform

College Java full-stack project. Students teach skills to earn time credits and spend credits to learn from one another. One minute of a session costs one credit.

## Technology stack (only the requested application technologies)

- HTML5, CSS3, plain JavaScript, Bootstrap 5.3.3 and Thymeleaf
- Java 17 target (JDK 21 recommended for running and development), Spring Boot 3.3.13, Spring MVC, Spring Security, Spring Data JPA, Hibernate
- Maven project with Maven Wrapper (3.9.9)
- MySQL 8.x only for stored application data

No separate frontend server, npm, React, Angular, Vue or Node.js is needed. Thymeleaf renders HTML in Spring MVC. Bootstrap files are included locally, so the packaged application can run without internet. This is a local college demo, not a public production deployment. Passwords are hashed with BCrypt; CSRF protection is enabled; demo credentials are intentionally public.

## A. Run immediately in VS Code on Windows (recommended first)

1. Stop the previous SkillBank app and any process still using port 8080. If an older frontend is running on port 5173, stop it too.
2. Extract the entire ZIP into a new folder. In VS Code choose **File > Open Folder** and open `SkillBank_MVC` (the folder that contains `pom.xml` and `Start-SkillBank.cmd`). Do not overwrite the previous project.
3. Have JDK 17 or JDK 21 installed; JDK 21 is recommended. Check `java -version`. The launcher looks for compatible JDKs in common Windows locations, JAVA_HOME and PATH. If your terminal reports a newer Java release, the launcher can still select an installed 17 or 21.
4. In MySQL Workbench, open `Local instance MySQL80`, using your own MySQL password. Ensure MySQL Server is running. If not: Win+R, type `services.msc`, locate your MySQL service (usually MySQL80), and click Start.
5. In VS Code open Terminal > New Terminal. From the root of the extracted project execute:

   ```powershell
   .\Start-SkillBank.cmd
   ```

6. Enter your MySQL username (`root` is the default; press Enter), MySQL port (`3306` is the default; press Enter), then your real MySQL password (hidden while typing). No source-code changes are needed.
7. Wait for `SkillBank MVC ready! Open http://127.0.0.1:8080`. The first run creates the database `skillbank_mvc`, the tables, and six demo accounts. The previously used SkillBank databases are not changed.
8. Open `http://127.0.0.1:8080` directly in your browser. Do not use Live Server or port 5173. Keep the terminal running. Press Ctrl+C to stop.

The launcher uses the included `runtime/skillbank.jar` and its `runtime/lib` dependencies. It is provided for convenience so you can start without downloading Maven dependencies. It still runs the actual Java/Spring MVC/JPA/Thymeleaf application, not a mock frontend.

## B. Run or rebuild the Maven source project (for development)

Install JDK 17 or 21. Make sure the VS Code terminal uses that JDK. If it points at another version, set JAVA_HOME to the actual installed JDK folder and restart VS Code, or set it for this terminal. Verify `java -version` and `javac -version`. The Maven Wrapper downloads Maven and dependencies on its first run, requiring internet access. Open the root folder containing `pom.xml`.

```powershell
.\mvnw.cmd -v
$env:DB_USER = "root"
$env:DB_PASSWORD = Read-Host "Enter your MySQL password"
.\mvnw.cmd spring-boot:run
```

For a different MySQL port, set `DB_URL` to the real JDBC URL, e.g. `jdbc:mysql://127.0.0.1:3307/skillbank_mvc?createDatabaseIfNotExist=true&connectionTimeZone=LOCAL&allowPublicKeyRetrieval=true&useSSL=false`. Default is 3306.

After stopping the server remove the password from the terminal environment with `Remove-Item Env:DB_PASSWORD`. The packaged launcher in section A is preferable if you do not want password input echoed. Do not run both methods at once, because both use port 8080.

Optional Maven build:

```powershell
.\mvnw.cmd clean package
java -jar target\skillbank-mvc-1.0.0.jar
```

These commands use the same environment variables and MySQL connection. If Maven is installed system-wide, `mvn` can replace `.\mvnw.cmd`. The prebuilt launcher does not automatically incorporate source changes; use the Maven method after modifying the source.

## C. Demo login and functional walkthrough

| Name | Email | Password |
|---|---|---|
| Charan | charan@skillbank.test | Student@123 |
| Maya | maya@skillbank.test | Student@123 |
| Arjun | arjun@skillbank.test | Student@123 |
| Neha | neha@skillbank.test | Student@123 |
| Dev | dev@skillbank.test | Student@123 |
| Admin | admin@skillbank.test | Admin@123 |

Each demo student starts with 60 credits. On the login page you may click a demo button to autofill the login form. New registrations also receive 60 credits.

1. Sign in as Charan. Browse Discover and select Maya's UI/UX design with Figma. Book a 30-minute session in the future. Charan has 30 available credits and 30 reserved credits.
2. Sign out. Sign in as Maya (or use a separate browser/private window). Open My sessions and accept Charan's request; provide a meeting link or room. Use the session message form to exchange details. 
3. After the scheduled session ends, both participants must independently confirm completion. Charan's reserved credits are paid to Maya only after both confirmations. Maya's balance becomes 90 credits if she began with 60.
4. Charan can review Maya after completion. The Wallet shows all credit transactions; Notifications shows new booking updates; Leaderboard compares members.
5. Use My teaching to publish or edit a skill. Create an account to test student registration.
6. Sign in as admin to see users, skills, bookings and disputes. Admin can suspend students, hide listings, and resolve a reported dispute with a refund or teacher payout. Declining or cancelling an eligible booking refunds reserved credits.

For a quick demonstration use a session scheduled shortly ahead of the current time. Completion is intentionally restricted until the session end. Demo accounts are only for local testing, not a public website.

## D. Check stored data in MySQL Workbench

Open the connected MySQL instance, paste and run with the yellow lightning button:

```sql
USE skillbank_mvc;
SHOW TABLES;
SELECT id, name, email, role, balance, active FROM users;
SELECT * FROM skills;
SELECT * FROM bookings;
SELECT * FROM ledger;
SELECT * FROM messages;
SELECT * FROM reviews;
SELECT * FROM notifications;
```

`users.password_hash` is a BCrypt password hash, not plaintext; demo passwords are listed above. All seven tables are created by Hibernate. `database/setup.sql` is an optional manual database creation script. Run it only if automatic creation fails due to database creation permissions. Use an account with permission to create and update tables in this schema.

## E. Architecture and project structure

```text
SkillBank_MVC/
  pom.xml                            Maven project / dependency versions
  mvnw.cmd and .mvn/                 Maven Wrapper
  Start-SkillBank.cmd                Windows launcher
  src/main/java/com/skillbank/
    SkillBankApplication.java       Spring Boot entry point
    config/                         Security and demo initialization
    controller/                     Spring MVC routes and model attributes
    service/                        Transactional business logic
    repository/                     Spring Data JPA interfaces
    entity/                         Hibernate entity mappings and relationships
  src/main/resources/
    application.properties          MySQL / server configuration
    templates/                      Thymeleaf HTML pages and fragments
    static/css/                     CSS3 styling
    static/js/                      Vanilla JavaScript
    static/vendor/                  Local Bootstrap 5 files
  database/setup.sql                Optional manual MySQL schema creation
  runtime/                          Precompiled app and dependencies
  TEST_STATUS.md                    Verification results and limitations
```

Web browser -> Spring Security -> MVC Controller -> Service -> Repository -> Hibernate/JPA -> MySQL. The controller returns a model and Thymeleaf template; Thymeleaf renders HTML on the server. Spring Security maintains login sessions; application records are stored only in MySQL. The service layer uses transactions so reserved credits are refunded or transferred once, without double payout. The original database is not migrated.

## Troubleshooting

- MySQL connection refused: start MySQL Server and verify port using Workbench.
- Access denied: use the actual MySQL username/password, not the demo website password. Ensure database permissions are granted.
- Address already in use: stop your old Spring Boot project on port 8080 and start again.
- Missing compatible Java: install or select Java 17 or 21. For Maven development use a full JDK, not only a JRE.
- Blank or unavailable browser page: wait for the `SkillBank MVC ready!` message and visit the correct URL. Health endpoint: `http://127.0.0.1:8080/health`.
- If manual startup failed, do not disable security or skip schema initialization. Read the first ERROR / Caused by line in the terminal.
- If Maven download fails, use the provided offline launcher; the separate Maven development path needs internet for its initial dependencies.
