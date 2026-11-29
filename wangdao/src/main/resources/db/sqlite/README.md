# SQLite schema migrations

This directory is the single source of schema changes for the personal SQLite edition.

- Version is stored in the SQLite database header via `PRAGMA user_version`.
- No migration-history table is created (no Flyway/Liquibase metadata table).
- `V1` is the legacy 54-table baseline already shipped in `pkg/db/app.db`.
- Migration files are applied in ascending numeric order and must never be edited after release.
- Existing databases with `user_version = 0` are treated as the legacy V1 baseline, then newer
  migrations are applied automatically on application startup.
- A backup is created with `VACUUM INTO` immediately before pending migrations run.

Adding a migration:

```text
V3__short_description.sql
V4__another_change.sql
```

Use SQLite syntax only. Keep DDL transactional where possible, and add a regression test for both
an empty/fresh seed database and an existing database copy.
