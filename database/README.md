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

## 2. Create the database and tables

From the project root, run the schema script using a local MariaDB
administrator account:

```bash
mariadb -u root -p < database/trailtales.sql
```

The script creates the `trailtales` database, users, roles, adult/child
groups, user-role relationships, waymarkers, issue reports, and the
`user_authorities` view.

> The schema script drops and recreates TrailTales tables. Run it only during
> initial setup or when you intentionally want to reset local data.

## 3. Create the local application user

Connect as the local MariaDB administrator:

```bash
mariadb -u root -p
```

Run:

```sql
CREATE USER IF NOT EXISTS 'trailtale'@'127.0.0.1'
IDENTIFIED BY 'team-4';

ALTER USER 'trailtale'@'127.0.0.1'
IDENTIFIED BY 'team-4';

GRANT SELECT, INSERT, UPDATE, DELETE
ON trailtales.*
TO 'trailtale'@'127.0.0.1';

FLUSH PRIVILEGES;
EXIT;
```

These credentials are for local development only.

## 4. Load sample login accounts

Run:

```bash
mariadb -h 127.0.0.1 -P 3306 \
  -u trailtale -p trailtales \
  < database/seed-data.sql
```

When prompted, enter `team-4`.

The sample accounts are:

| Username | Password | Group | Roles |
|---|---|---|---|
| `admin` | `admin` | ADULT | ADMIN, USER |
| `user` | `user` | CHILD | USER |
| `superuser` | `user` | ADULT | SUPERUSER |

## 5. Configure the application environment

Create a local environment file:

```bash
cp .env.example .env
```

The local `../.env` should contain:

```env
DB_HOST=localhost
DB_PORT=3306
DB_NAME=trailtales
DB_USERNAME=trailtale
DB_PASSWORD=team-4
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
Password: team-4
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
