# Oracle + MySQL from one Docker image

`compose.yaml` runs two separate Spring Boot containers from the same
`BACKEND_IMAGE`. The Oracle service is the default production backend; MySQL is
enabled explicitly only after its schema and secret files are provisioned.

| Compose service | Spring profile | Host listener | Start policy |
| --- | --- | --- | --- |
| `backend-oracle` | `oracle` | `127.0.0.1:8080` | Default |
| `backend-mysql` | `mysql` | `127.0.0.1:8081` | `--profile mysql` |

Both containers listen on port `8080` **inside** Docker. Their host ports,
datasource connections, users and Spring JDBC session tables are independent.
Both use the exact image tag supplied in `BACKEND_IMAGE` (or its Compose default).
No database server is provisioned in this Compose setup: the MySQL database
must be reachable from the VM and contain the migrated application schema.

## File-backed database credentials

The secret file names **inside each container** are identical because Spring
reads `configtree:/run/secrets/`. The host files are separate:

| Container | Host secret directory | Container secret names |
| --- | --- | --- |
| Oracle | `/opt/learning-platform/secrets/` | `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password` |
| MySQL | `/opt/learning-platform/secrets/mysql/` | `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password` |

`compose.yaml` maps the MySQL source secrets to the expected mount targets
using Docker Compose `secrets[].target`. Their values are never added to the
image or container environment. The optional `compose.oauth.yaml` overlay
continues using the existing Google OAuth client secret files in the parent
Oracle secret directory. When the MySQL profile is enabled, that overlay also
enables Google OAuth for `backend-mysql`. Its login/session tables must already
be present in the MySQL database. Google redirect URIs, public routing and
cookie host scope must be configured for whichever backend serves actual users;
simultaneously exposing both under the same cookie host can cause session
conflicts. Ports `8080` and `8081` are localhost-only until a reverse proxy is
configured deliberately.

On the Ubuntu host, run the setup script interactively as root:

```bash
cd /opt/learning-platform/backend
sudo bash scripts/setup-mysql-docker-secrets.sh
```

This prompts for a full `jdbc:mysql://...` URL, username and password without
echoing them. Files are `root:10001` with permissions `0440` so the non-root
Spring Boot process (UID/GID `10001`) can read their Docker mounts. The
directory is `0750`. If a nondefault location is required, pass
`LEARNING_MYSQL_SECRETS_DIR=/absolute/path` through `sudo env` when running
the setup script and Compose. The automated GitHub deploy expects the default
location documented above.

The existing Oracle credential script `scripts/setup-docker-secrets.sh` still
updates only the parent directory's three Oracle files.

## One-time transition from the old Oracle Compose service

On existing VMs, the original Compose service is called `backend` and uses
`127.0.0.1:8080`. Renaming a service causes Docker Compose to create a new
container; the old container remains and holds port `8080`. CI intentionally
does not remove it. Schedule a brief maintenance window for this migration.

1. Back up the current VM `compose.yaml` and `compose.oauth.yaml`. Install the
   **matching** new versions of both files and the MySQL secret helper on the
   VM. Ensure the updated backend image has the `mysql` Spring profile. Confirm
   the existing Oracle secret and OAuth secret files are still present.
2. Validate the new configuration using `docker compose -f compose.yaml -f
   compose.oauth.yaml config --quiet`. It succeeds without enabling MySQL.
3. Find the legacy Compose container using its Compose project/service labels,
   then stop/remove only that container:

   ```bash
   legacy_ids="$(sudo docker ps -aq \
     --filter label=com.docker.compose.project=learning-platform-backend \
     --filter label=com.docker.compose.service=backend)"
   if [ -n "$legacy_ids" ]; then
     sudo docker stop $legacy_ids
     sudo docker rm $legacy_ids
   fi
   ```

4. Start the renamed Oracle service and verify the existing APIs and OAuth:

   ```bash
   sudo docker compose -f compose.yaml -f compose.oauth.yaml \
     up -d --no-deps backend-oracle
   curl -fsS http://127.0.0.1:8080/api/v1/categories
   curl -fsS http://127.0.0.1:8080/api/auth/config
   ```

   The OAuth config response must contain `"googleLoginEnabled":true` when
   the OAuth overlay is used. If migration fails, recover with the backed-up
   Compose files and prior image as part of the maintenance procedure.

The GitHub workflow handles an **unmigrated** VM by continuing to deploy the
old `backend` service. It refuses to start `backend-oracle` while a labeled
legacy container is still running, preventing an unexpected port collision.
It does not copy Compose files to the VM.

## Provision MySQL and opt in

1. Provision a reachable MySQL server and database, run reviewed DDL/data
   migrations equivalent to the Oracle schema, and provision the Spring JDBC
   session/auth tables. Confirm the application `mysql` profile contains the
   MySQL driver and required SQL dialect/function compatibility.
2. Run `sudo bash scripts/setup-mysql-docker-secrets.sh` as above. Verify the
   three resulting files exist without displaying their contents.
3. Validate and start the MySQL container explicitly:

   ```bash
   sudo docker compose -f compose.yaml -f compose.oauth.yaml \
     --profile mysql config --quiet
   sudo docker compose -f compose.yaml -f compose.oauth.yaml \
     --profile mysql up -d --no-deps backend-mysql
   curl -fsS http://127.0.0.1:8081/api/v1/categories
   curl -fsS http://127.0.0.1:8081/api/auth/config
   ```

4. After verifying schema, credentials and API readiness on the VM, opt in to
   ongoing CI deployment. Create the readiness marker and set a GitHub Actions
   **repository variable** named `DEPLOY_MYSQL` to `true`:

   ```bash
   cd /opt/learning-platform/backend
   sudo touch .mysql-deploy-ready
   ```

   The marker contains no credentials; it records the operator's explicit
   decision that schema provisioning is complete. The workflow still validates
   that all three MySQL secret files are present and nonempty, that the MySQL
   Compose service exists, and that `8081` responds after deployment.

On every push, Actions builds **one** multi-architecture image, deploys and
checks Oracle first, then deploys MySQL only when `DEPLOY_MYSQL=true`. Without
that variable, nothing in the workflow starts or updates `backend-mysql`.
After all enabled backends pass readiness checks, Actions runs
`sudo -n docker image prune -a -f` on the VM. This removes **all** unused Docker
images, without retaining a previous version for rollback. Images referenced
by existing containers (including a MySQL container when rollout is disabled)
are preserved by Docker. This cleanup does not remove containers or volumes.
If a backend fails readiness, cleanup is skipped.
If MySQL opt-in is misconfigured, Actions reports failure after Oracle has
passed readiness. To turn off future MySQL updates, set the variable to
`false` or remove it; a previously running MySQL container stays running until
an operator stops it explicitly.

If you run only `docker compose up -d` without `--profile mysql`, Docker Compose
selects the Oracle service. For routine inspection, use:

```bash
sudo docker compose -f compose.yaml -f compose.oauth.yaml ps
sudo docker compose -f compose.yaml -f compose.oauth.yaml \
  --profile mysql ps
sudo docker compose -f compose.yaml -f compose.oauth.yaml \
  --profile mysql logs --tail=100 backend-mysql
```

Do not display secret file contents or database credentials in CI logs.
