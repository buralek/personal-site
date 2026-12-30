# Backend Environment Variables

Every `${VAR}` in [application.yaml](../../backend/src/main/resources/application.yaml)
gets its value from an env file of the Helm chart. This holds for local and
for production. It holds for a variable with a default too.

## Where the value lives

| The value is | It lives in                                              | It reaches the pod through |
| ------------ | -------------------------------------------------------- | -------------------------- |
| not a secret | `values-local.yaml` and `values-prod.yaml`               | a ConfigMap                |
| a secret     | `values-local.secrets.yaml` and the prod secrets file    | a Secret                   |

All files sit in [infra/helm/personal-site/](../../infra/helm/personal-site/).

- **Not a secret.** `values.yaml` declares the key as `null`, with "Set by the
  env file". Both env files set it. The ConfigMap reads it through `required`,
  so a missing value fails the render.
- **A secret.** The `.example` secrets files show the key. In production,
  [deploy.yml](../../.github/workflows/deploy.yml) builds the secrets file from
  a GitHub Actions secret. The Secret reads the key through `required`.
- **Values are named per concern**, in the chart's style:
  `backend.datasource.url`, not `DB_URL`. The ConfigMap maps the name to the
  variable.

## The Deployment only references

The backend Deployment sets each such variable with `valueFrom`:
`configMapKeyRef` or `secretKeyRef`. It never writes a `value:` for one, and
no template computes one.

```yaml
# right
- name: DB_URL
  valueFrom:
    configMapKeyRef:
      name: backend-env
      key: DB_URL

# wrong: the value is built in the template, not set in an env file
- name: DB_URL
  value: {{ printf "jdbc:postgresql://postgres:5432/%s" .Values.postgres.database | quote }}
```

A changed ConfigMap or Secret reaches a running pod only through a restart.
So each one has a `checksum/…` annotation on the pod template.

## Adding a variable

One change does all of these:

1. `application.yaml` names the variable.
2. The value goes into both env files, or both secrets files.
3. `values.yaml` declares a non-secret key as `null`.
4. A ConfigMap or Secret carries it, and the Deployment references it.
5. A secret also needs a line in `deploy.yml` and a GitHub Actions secret.

A variable the chart sets but `application.yaml` does not name is outside this
rule. `LOGGING_STRUCTURED_FORMAT_CONSOLE` is one: it stays a literal in the
Deployment.
