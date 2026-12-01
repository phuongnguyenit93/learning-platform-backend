# Oracle default / MySQL demo API routing

Frontend `learning-platform` uses the **presence** of the `demoMode` URL query
parameter (`?demoMode`, `?demoMode=`, `?demoMode=false`) to select **all** API
traffic, including Google OAuth, sessions, CSRF and admin endpoints:

| Site URL | API origin | VM container | Database |
| --- | --- | --- | --- |
| Without `demoMode` | `https://api.nguyendodinhphuong.name.vn` | `127.0.0.1:8080` | Oracle |
| With `demoMode` | `https://api-demo.nguyendodinhphuong.name.vn` | `127.0.0.1:8081` | MySQL HeatWave |

The frontend domain stays `https://nguyendodinhphuong.name.vn`. Each backend
owns its own `SESSION` cookie scoped by its API hostname and its own DB-backed
Spring Session tables. A login to one environment does **not** log into the
other. The MySQL backend redirects back to `/?demoMode` after successful Google
login, and to `/?demoMode&auth=error` after failure.

## Production setup (one-time)

1. In Cloudflare DNS, add a **proxied** `A` record `api-demo` pointing to the
   Oracle A1 VM public IP `217.142.232.206`; retain the existing `api` record.
2. In Cloudflare **SSL/TLS > Origin Server**, issue an Origin CA certificate
   covering **`api-demo.nguyendodinhphuong.name.vn`**, with its matching private
   key. The old Origin CA certificate contains only `api.nguyendodinhphuong.name.vn`
   in its SAN, so it cannot be used for `api-demo` under Full (strict).
3. Install the newly issued certificate and key on the VM as
   `/etc/nginx/ssl/cloudflare-origin-demo.pem` and
   `/etc/nginx/ssl/cloudflare-origin-demo.key` with restrictive permissions.
   **Do not commit the key or paste it into chat.** The Nginx template is
   `deploy/nginx/learning-platform-api-demo.conf`.
4. Install and enable that Nginx site on the VM, verify `sudo nginx -t`, then
   `sudo systemctl reload nginx`. Test:

   ```bash
   curl -fsS https://api-demo.nguyendodinhphuong.name.vn/api/v1/categories
   curl -fsS https://api-demo.nguyendodinhphuong.name.vn/api/auth/config
   curl -fsS https://api.nguyendodinhphuong.name.vn/api/v1/categories
   ```

5. In Google Cloud Console for the existing OAuth web client, add the exact
   **Authorized redirect URI**
   `https://api-demo.nguyendodinhphuong.name.vn/login/oauth2/code/google`.
   Keep the existing Oracle callback URI unchanged.
6. Test login/logout in both modes separately. Check `SESSION` cookies are
   host-only and OAuth redirects return to the correct frontend URL. Check
   `/api/admin` permissions independently against each database.

Cloudflare DNS and Origin CA issuance require access to the Cloudflare zone.
Google redirect-URI management requires access to that OAuth client. Do not
enable the new Nginx TLS site until its valid matching certificate is present.

## Operational notes

- Containers already bind only to `127.0.0.1:8080/8081`; no public opening of
  those ports is needed. Nginx terminates TLS and forwards requests locally.
- Backend deployment uses the same image for both profiles. OAuth remains
  enabled on both; the login redirect targets differ based on profile.
- Keep the existing Oracle `api` Nginx configuration intact. The demo vhost
  adds a separate hostname without altering Oracle traffic.
- The MySQL API hostname is a public endpoint, **not** a security boundary.
  Protect admin writes using authentication, role authorization and CSRF.
