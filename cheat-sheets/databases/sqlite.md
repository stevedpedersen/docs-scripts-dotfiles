# SQLite Cheat-Sheet

## Connect to SQLite

| Command | Description |
| --- | --- |
| `sqlite3 <db>` | Connect to a SQLite database |

## SQLite CLI Commands

| Command | Description |
| --- | --- |
| `.databases` | List all databases |
| `.tables` | List all tables in the current database |
| `.schema <table>` | Show the schema of a table |
| `.indexes <table>` | List all indexes in a table |
| `.show` | Show the current settings |
| `.help` | Show help information |
| `.shell <command` | Run a shell command |
| `.exit` | Quit SQLite |

## Backup and Restore

| Command | Description |
| --- | --- |
| `.backup <file>` | Backup the current database to a file |
| `.restore <file>` | Restore a database from a file |
| `.dump` | Dump the database as SQL statements |


# SQLite Cheat-Sheet

SQLite is a relational database contained in a C library. In contrast to many other databases, SQLite is not a client-server database engine. Rather, it's embedded into an end program.

SQLite generally follows the [PostgreSQL](databases/postgres.md) syntax but does not enforce type checking.

You can open a SQLite Database with `sqlite3 <filename>` directly.

## Commands

`.help` Shows all commands `.databases` Show all existing databases `.quit` Exists `.tables` Shows all tables `.backup` Backups current database