# Duolingo Web Automation (Java + Selenium WebDriver + TestNG + Maven)

Automation of the manual test cases from the Duolingo manual testing project, for the **web version** (www.duolingo.com).
Selenium automates browsers, so Android-only checks (screen lock, push reminders, rotation) stay manual.

## Tools
Java 17, Maven, Selenium 4.47.0, TestNG 7.10.2, ExtentReports 5.1.2, Eclipse.

## Folder structure
```
duolingo-automation
|-- pom.xml                      Maven: libraries and plugins
|-- testng.xml                   Full suite (all 10 modules)
|-- testng-nologin.xml           Only tests that need no account
|-- src/main/java/.../
|   |-- base/    BasePage, DriverManager
|   |-- config/  ConfigReader
|   |-- pages/   LoginPage, SignUpPage, LearnPage, LessonPage, SettingsPage   (Page Object Model)
|   `-- utils/   ScreenshotUtil, NetworkUtil
|-- src/test/java/.../
|   |-- base/        BaseTest
|   |-- listeners/   TestListener  (report + screenshot on failure + CSV)
|   |-- utils/       ExtentManager
|   `-- tests/       10 test classes, one per module
|-- src/test/resources/config.properties
`-- reports/         ExtentReport.html, automation-results.csv, screenshots/  (created after a run)
```

## Run
```
mvn clean test                                  full suite
mvn test -DsuiteXmlFile=testng-nologin.xml      no account needed
mvn test -Dtest.email=you@example.com -Dtest.password=YourPassword
mvn test -Dbrowser=chrome
mvn test -Dtest=LoginTests                      one class
mvn test -Dtest=LoginTests#tcDu005_wrongPassword   one test
```
In Eclipse: right-click `testng.xml` > Run As > TestNG Suite.

## Before the first run
Every locator is a starting point written without access to the live site. Check each one with DevTools (F12) and fix it in the page class. See the guide, Section 6.

## Reports
- `reports/ExtentReport.html` - HTML report with pass/fail, categories and failure screenshots
- `reports/automation-results.csv` - one row per test with the manual TC ID, ready to copy into the Excel sheet "Automation Mapping"
- `reports/screenshots/` - PNG screenshots of failures

## Safety
Use a dedicated test account. Never commit a password. Do not run the suite in loops against the live site.
