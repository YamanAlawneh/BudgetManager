# Budget Manager

SE430 • Java 17, Swing, H2, JUnit 5 and JaCoCo

## Shared foundation

This branch supplies the application shell, database schema, test fixtures and build scripts. Feature tabs appear when the corresponding Java files are present. Authentication requires the Accounts module. Module tests use a separate in-memory database with a sample user.

| Branch | Requirements | Module |
| --- | --- | --- |
| Mahmoud | R01–R04 | Accounts |
| Yazan | R05–R10 | Categories |
| Y-Yacoub | R11–R15 | Transactions |
| YAM | R16–R20 | Reports |

## Windows setup

Use JDK 17 with JAVA_HOME or PATH configured. The libraries are included in lib. Run Run.bat for the desktop application or Test.bat for JUnit and JaCoCo. Open build/coverage/index.html after testing. The application stores its local data in data/budget.mv.db.

## Team workflow

1. Switch to your assigned branch and merge origin/main to obtain the shared foundation.
2. Extract your module archive into the repository root. Merge the src, test and docs folders. Keep the shared files.
3. Run Test.bat. Commit your module files, push your branch and open a pull request to main.

Use two decimal places for monetary amounts. Dates use YYYY-MM-DD. Select the working month using YYYY-MM and press Enter. The transaction date determines which month includes the entry. Registration and login are separate actions. Passwords require 8–20 characters, an uppercase letter, a digit and a special character.

## Shared data model

Db stores money as integer hundredths. Entries with a null category are additional income. Categories belong to a single user. Monthly income and budget keys use the first day of the month. Savings contributions track goal progress separately from the specified net balance formula. The database reserves no initial demo account.
