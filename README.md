One sentence of what we are building and why:

An application to digitise and display educational trail walk leaflets for various locations in a fun and educational way.

## MariaDB setup

The TrailTales database schema is in [`database/trailtales.sql`](database/trailtales.sql).
Sample login data is in [`database/seed-data.sql`](database/seed-data.sql).
For teammate setup instructions, see [`database/README.md`](database/README.md).
It creates the `trailtales` database and these tables:

- `users`: login credentials and each user's group.
- `user_groups`: the `ADULT` and `CHILD` user groups.
- `roles`: the `USER`, `ADMIN`, and `SUPERUSER` roles.
- `user_roles`: the many-to-many relationship between users and roles.
- `waymarker_issue_reports`: authenticated reports of missing or damaged QR waymarkers.
- `waymarker_scans`: one row for every time a waymarker's QR code is scanned
  (guests included), used to show admins how many scans each waymarker gets.

It also creates the `user_authorities` view, which exposes authorities in the
`ROLE_USER` format expected by Spring Security.

Run the script with MariaDB:

```bash
mariadb -u <admin-username> -p < database/trailtales.sql
```

Create a local `.env` from [`.env.example`](.env.example) and set the shared
database host and credentials. The local `.env` is ignored by Git and must not
be committed.

The local `.env` is configured with the requested development username and
password. Share those credentials with the team through your approved secret
manager; do not commit `.env`.

An administrator must create that MariaDB account on the shared server before
the team can connect:

```sql
CREATE USER 'trailtale'@'%' IDENTIFIED BY '<password-from-.env>';
GRANT SELECT, INSERT, UPDATE, DELETE ON trailtales.* TO 'trailtale'@'%';
FLUSH PRIVILEGES;
```

Replace `<password-from-.env>` before running the SQL command.

The sample accounts and waymarkers in `database/seed-data.sql` are loaded
automatically when the application starts. The sample accounts are
`admin`/`admin`, `roathadmin`/`admin`, `bayadmin`/`admin`, `user`/`user`, and
`superuser`/`user`. These passwords are for local development only.

Each admin only sees the trails and waymarkers at their own location: `admin` has
St Fagans, `roathadmin` has Roath Park and `bayadmin` has Cardiff Bay.

Use a firewall or VPN to restrict access to the MariaDB server. Replace this
development password before using the database outside the team environment.

## Waymarker scans (story #98)

Every time someone opens a waymarker through its QR code or typed access code
(`/waymarker/{accessCode}`), one row is saved in the `waymarker_scans` table.

- Guests are counted too. Their scans are saved with no user (`NULL`).
- Opening a waymarker from the menus (`/waymarkers/{id}`) is **not** a scan.
- An unknown access code is **not** recorded.
- Scanning the same waymarker again counts again. This is different from
  collecting, which only happens once per user.

Admins see two numbers for each waymarker:

- **Scans**: every scan, guests included.
- **Unique users**: how many different logged-in users scanned it. A user who
  scans twice counts once, and guests are not included because they can't be
  told apart.

They are shown in two places:

- **Admin trail details** (`/admin/trails/{id}`), under **Scans per waymarker**:
  the waymarkers on that trail, in trail order.
- **Waymarker scans** (`/admin/waymarker-scans`, linked from the admin panel):
  every waymarker at the admin's location, including ones that are not on any
  trail, most scanned first. Superusers see every location.

The code is in `WaymarkerScanRepository` (SQL), `WaymarkerScanService`
(guest/user logic), `WaymarkerController.showWaymarker` (where a scan is
recorded) and `AdminWaymarkerScanController` (the Waymarker scans page).
