# Local TrailTales database setup

This guide gives each teammate a separate local MariaDB database with the
same TrailTales schema and sample login accounts.

Local databases are not shared with other teammates. They start with the same
structure and sample data, but changes made on one computer stay on that
computer.

## 1. Prerequisites

- MariaDB installed locally.
- The repository cloned and opened at the project root.
- The MariaDB command-line client available as `mariadb`.

On macOS with Homebrew:

```bash
brew install mariadb
brew services start mariadb
```

If MariaDB is already installed, only the second command is needed.

## 2. Create the local database

The application initializes the tables and seed data automatically when it
starts. The database itself must exist before Spring Boot can connect to it.
Create it once using a local MariaDB administrator account:

```bash
mariadb -u root -p -e "CREATE DATABASE IF NOT EXISTS trailtales CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

On later starts, Spring Boot runs `src/main/resources/db/schema.sql` and the
Gradle-copied `database/seed-data.sql` automatically.

> `database/trailtales.sql` remains available as a destructive reset script.
> Run it only when you intentionally want to reset local data. Normal
> application startup uses the idempotent scripts under
> `src/main/resources/db/`.

## 3. Create the local application user

Connect as the local MariaDB administrator:

```bash
mariadb -u root -p
```

Run:

```sql
CREATE USER IF NOT EXISTS 'trailtale'@'127.0.0.1'
IDENTIFIED BY '<local-db-password>';

ALTER USER 'trailtale'@'127.0.0.1'
IDENTIFIED BY '<local-db-password>';

GRANT ALL PRIVILEGES
ON trailtales.*
TO 'trailtale'@'127.0.0.1';

FLUSH PRIVILEGES;
EXIT;
```

These credentials are for local development only.

## 4. Start the application

Run:

```bash
bash gradlew bootRun
```

On macOS, Gradle starts MariaDB through Homebrew. On Windows, it starts the
installed MariaDB Windows service. Gradle waits for MariaDB to accept TCP
connections before Spring Boot starts.

The application then creates the tables and populates the sample accounts and
waymarkers during startup. No separate seed command is required.

The sample accounts are:

| Username | Password | Group | Roles | Location |
|---|---|---|---|---|
| `admin` | `admin` | ADULT | ADMIN, USER | St Fagans |
| `roathadmin` | `admin` | ADULT | ADMIN, USER | Roath Park |
| `bayadmin` | `admin` | ADULT | ADMIN, USER | Cardiff Bay |
| `user` | `user` | CHILD | USER | none |
| `superuser` | `user` | ADULT | SUPERUSER | none |

## 5. Configure the application environment

Create a local environment file:

```bash
cp .env.example .env
```

The local `../.env` should contain:

```env
DB_HOST=127.0.0.1
DB_PORT=3306
DB_NAME=trailtales
DB_USERNAME=trailtale
DB_PASSWORD=<local-db-password>
```

Do not commit `../.env`. It is ignored by Git. Commit changes to `.env.example`
if the required environment variable names change.

## 6. Connect through IntelliJ IDEA

Open **View → Tool Windows → Database**, then choose **+ → Data Source →
MariaDB**.

Use:

```text
Host:     127.0.0.1
Port:     3306
Database: trailtales
User:     trailtale
Password: <local-db-password>
```

Click **Test Connection**, download the MariaDB driver if prompted, and then
attach SQL files to this data source from the SQL editor's data-source menu.

## Troubleshooting

Check whether MariaDB is running:

```bash
brew services list
mariadb-admin -h 127.0.0.1 -P 3306 -u trailtale -p ping
```

If IntelliJ reports that no data source is configured, create the MariaDB
data source above and select it from the SQL editor's data-source dropdown.
