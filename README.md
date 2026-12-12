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
`admin`/`admin`, `user`/`user`, and `superuser`/`user`. These passwords are for
local development only.

Use a firewall or VPN to restrict access to the MariaDB server. Replace this
development password before using the database outside the team environment.
