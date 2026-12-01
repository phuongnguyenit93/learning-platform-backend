# MySQL application schema

These scripts create the same logical tables used by the Oracle JPA model.
Use an **empty MySQL 8.0.16+ database**, not the production Oracle SQL scripts.
MySQL must use InnoDB and a case-sensitive utf8mb4 collation: the application
uses case-sensitive slugs, codes and Google subject identifiers.

For example, as a privileged MySQL account (database name is illustrative):

```sql
CREATE DATABASE learning_platform
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs;
```

From a shell with the MySQL client, run each script once:

```bash
mysql -u SCHEMA_OWNER -p --database=learning_platform < sql/mysql/01_schema.sql
mysql -u SCHEMA_OWNER -p --database=learning_platform < sql/mysql/02_seed.sql
```

- `01_schema.sql`: 20 JPA / Spring Session tables, foreign keys, checks,
  uniqueness rules and indexes. Do not run this on a database with existing tables.
- `02_seed.sql`: initial languages (vi/en) and USER/ADMIN role codes.
- Application domain data (categories, topics, modules, menu and content) must
  be imported independently through a separate reviewed MySQL data set.
- For Oracle data migration, preserve primary-key references across all parent
  and child tables; then advance each MySQL AUTO_INCREMENT sequence above its
  imported maximum ID to avoid future admin-write collisions.
- `APP_USER` and `APP_USER_ROLE` in MySQL are independent from the Oracle DB;
  grants are not automatically copied across. Spring Session data is separate.
- The Java app uses `ddl-auto: none`; it never initializes or migrates schema
  automatically. Provision a MySQL account with SELECT/INSERT/UPDATE/DELETE on
  these tables before enabling the Docker Compose MySQL service.

Note: the older Oracle files `sql/03_module_structure.sql` through
`sql/08_module_knowledge_menu.sql` represent earlier schema designs. This
MySQL schema follows the newer `MODULE`, `TOPIC_GROUP`, `MODULE_MENU` and
related tables in `sql/09.sql`–`sql/20.sql` and the current JPA entities.
