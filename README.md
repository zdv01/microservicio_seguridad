# ms-security

## Docker

Build the image from the repository root:

```sh
docker build -t ms-security .
```

The container listens on port `8181`. Configure its MySQL connection with
`DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. When using Docker Compose, `DB_URL`
must use the database service name as its host (for example,
`jdbc:mysql://mysql:3306/security_ms_db`), not `localhost`. Set `JWT_SECRET` in
the container environment as well. For local runs, provide `JWT_SECRET` as an
environment variable or in an ignored `application-local.properties` file with
the `local` profile active.

```sh
docker run --rm -p 8181:8181 \
  -e DB_URL=jdbc:mysql://mysql:3306/security_ms_db \
  -e DB_USERNAME=root \
  -e DB_PASSWORD=your-database-password \
  -e JWT_SECRET=replace-with-a-secure-secret \
  ms-security
```
