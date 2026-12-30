# Local infrastructure

The whole site — FE, backend, PostgreSQL and an observability stack (Grafana,
Prometheus, Loki, Alloy, kube-state-metrics) — as one Helm release,
`personal-site`, in one namespace, `personal-site`, on the k3s cluster that
Rancher Desktop runs. One command brings it up, one tears it down.

The chart is [helm/personal-site/](helm/personal-site/). The [Makefile](../Makefile)
at the repo root wraps every command and prints each before running it, so any
step can be run by hand.

Production — the same chart on the k3s cluster of the Hostinger VPS — is
deployed by GitHub Actions, never from this Makefile. Its one-time setup and
how to reach it are in [instructions/](instructions/). Deploying, stopping and
rolling back are in
[instructions/deploy-and-rollback.md](instructions/deploy-and-rollback.md).

## Prerequisites — installed by you

Nothing in this repo installs software on your machine.

- **[Rancher Desktop](https://rancherdesktop.io/)**, with these preferences:
  - *Kubernetes* → enabled, **Traefik** enabled (the default).
  - *Container Engine* → **dockerd (moby)**. k3s then runs containers through
    dockerd, so `docker build` puts images exactly where the cluster looks —
    no registry involved.
  - *Virtual Machine* → memory **≥ 8 GB**. The stack requests about 4 GB.
  - *Application → General* → **Administrative Access** on. It creates
    `/var/run/docker.sock`, which the backend's Testcontainers tests and
    IntelliJ find without configuration (see below for the alternative).
  - *Application → Environment* → PATH configuration **Automatic**, so
    `~/.rd/bin` — Helm 4, `kubectl`, `docker`, buildx and compose, all bundled
    — wins over any older install.
- **JDK 26** and **Maven 3.9+** — `backend/` has no Maven wrapper.
- **Node 26** and **npm 12**.
- **make** — `/usr/bin/make` comes with the Xcode Command Line Tools
  (`xcode-select --install` if `make --version` fails).
- The chart repositories, once:

  ```bash
  helm repo add grafana https://grafana.github.io/helm-charts
  helm repo add grafana-community https://grafana-community.github.io/helm-charts
  helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
  helm repo update
  ```

  `grafana-community` serves the open-source Loki chart and the Grafana chart;
  `grafana` serves Alloy.

`make local-check` confirms docker, the `rancher-desktop` context and Helm 4
are all reachable, and says what to change if one isn't.

### Coming from Docker Desktop

- Its plugin links in `~/.docker/cli-plugins/` (buildx, compose) and its
  `docker`/`kubectl` in `/usr/local/bin` shadow Rancher Desktop's. Re-point the
  plugins at `~/.rd/bin/`, and don't run both apps at once — Docker Desktop
  rewrites the links when it starts. If Docker Desktop is set to start at
  login, turn that off.
- Remove any `"credHelpers"` entry naming `desktop` from
  `~/.docker/config.json`. It routes Docker Hub credentials to
  `docker-credential-desktop`, which only Docker Desktop installs, so every
  pull fails with `error getting credentials`. Rancher Desktop's
  `"credsStore": "osxkeychain"` covers Docker Hub too.

## First run

```bash
cp infra/helm/personal-site/values-local.secrets.yaml.example \
   infra/helm/personal-site/values-local.secrets.yaml
# edit it: set real passwords

make local-deps     # download the dependency charts
make local-images   # build the backend and frontend images
make local-up       # install the release, wait until every pod is Ready
make local-test     # helm test: backend, CORS, config.json, www redirect, observability
```

`values-local.secrets.yaml` is gitignored. `make local-up` refuses to run
without it.

## URLs

| What | URL |
| --- | --- |
| Site | <http://buralek.localhost> — `www.` redirects here |
| Swagger UI | <http://api.buralek.localhost/swagger-ui> — the spec is at `/openapi`. Reads need nothing; for a write, click *Authorize* and paste `secrets.backend.adminToken` |
| Grafana | <http://grafana.localhost> — *Dashboards → Personal site*: *Lifecheck* for the pods, *Email transmissions* for the visitors' messages |

Grafana's login is `secrets.grafana.adminUser` / `adminPassword` from the
secrets file.

Chrome, Firefox and curl resolve `*.localhost` to your machine on their own.
**Safari doesn't** — add this line to `/etc/hosts`:

```
127.0.0.1 buralek.localhost www.buralek.localhost api.buralek.localhost grafana.localhost
```

## Day to day

| You changed | Run | What restarts |
| --- | --- | --- |
| Backend or frontend code | `make local-images local-up` | only the pods whose image changed |
| `values-local.yaml` | `make local-up` | only the pods whose config changed |
| Nothing | `make local-up` | nothing — Helm records a new revision |

| Target | Does |
| --- | --- |
| `make local-status` | `helm status` and the pods |
| `make local-template` | prints the manifests `local-up` would apply |
| `make local-lint` | lints the chart with the local values |
| `make local-test` | runs the test pods and prints their logs |
| `make local-why` | which pods aren't Ready, and why — `local-up` prints it on failure |
| `make local-stop` | stops every pod, **keeping the data** — frees the VM's CPU and memory |
| `make local-start` | starts them again and waits until every one is Ready |
| `make local-db-reset` | deletes **only the database**, then reinstalls — for an edited migration |
| `make local-down` | uninstalls and deletes the namespace — see Teardown |

Every target pins the `rancher-desktop` context, whatever `kubectl` currently
points at.

### Reaching what has no ingress

Prometheus, Loki and Alloy are read through Grafana; their own UIs, the
actuator and Postgres are a port-forward away:

```bash
kubectl -n personal-site port-forward svc/prometheus 9090    # http://localhost:9090
kubectl -n personal-site port-forward svc/loki 3100          # http://localhost:3100/ready
kubectl -n personal-site port-forward svc/alloy 12345        # http://localhost:12345 — the pipeline graph
kubectl -n personal-site port-forward svc/backend 8081       # http://localhost:8081/actuator/health
kubectl -n personal-site port-forward svc/postgres 5432
```

### The backend from the IDE, against the cluster's Postgres

Port-forward `svc/postgres 5432` as above. Then set these variables in the
`BackendApplication` run configuration. The backend has no defaults for them,
so it refuses to start without any one:

- `DB_URL` to `jdbc:postgresql://localhost:5432/personal_site`.
- `DB_USERNAME` to `personal_site`.
- `DB_PASSWORD` to `secrets.postgres.appPassword`, from the secrets file.
- `SITE_CORS_ALLOWED_ORIGINS` to `http://localhost:4200`, the `ng serve`
  origin.
- `SITE_ADMIN_TOKEN` to `secrets.backend.adminToken`, from the secrets file.
- `SITE_GITHUB_OWNER` to `buralek`, and `SITE_GITHUB_REPOSITORY` to
  `personal-site`, as in `values-local.yaml`.
- `SITE_GITHUB_TOKEN` to `secrets.backend.githubToken`, from the secrets file.
- `SITE_MAIL_USERNAME`, `SITE_MAIL_PASSWORD` and `SITE_MAIL_RECIPIENT` to
  `username`, `password` and `recipient` under `secrets.backend.mail`, from the
  secrets file. Local runs send real e-mail.

## Backend tests and Docker

`mvn test` in `backend/` starts PostgreSQL through Testcontainers, which needs
a Docker socket at `/var/run/docker.sock` — what *Administrative Access*
creates. Without it, Testcontainers fails with *Could not find a valid Docker
environment*; either turn it on, or export these in your shell profile **and**
in IntelliJ's *Settings → Build Tools → Maven → Runner → Environment
variables* (IntelliJ doesn't read your shell profile, and doesn't expand
`$HOME` there — write the full path):

```
DOCKER_HOST=unix://$HOME/.rd/docker.sock
TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock
```

The second one is the socket's path *inside* Rancher Desktop's VM, which
Testcontainers' cleanup container mounts.

### IntelliJ's Docker connection

With *Administrative Access* on, IntelliJ's *Docker for Mac* connection works.
Without it, use a *TCP socket* connection with Engine API URL
`unix:///Users/<you>/.rd/docker.sock` — *Docker for Mac* looks for Docker
Desktop's socket, which Rancher Desktop doesn't create.

## Teardown

```bash
make local-down
```

Uninstalls the release and deletes the namespace — and with it **the
database, Grafana's state and all metrics and logs**. The next `make local-up`
starts from empty volumes.

Passwords in the secrets file only take effect on a fresh volume: Postgres
creates its roles once, on first start. To change one, edit the file, then
`make local-down` and `make local-up`.

## Troubleshooting

| Symptom | Cause |
| --- | --- |
| `ErrImagePull` on a `localhost/personal-site/…` image | The images aren't built — `make local-images`. The `localhost/` prefix means a missing image never falls through to Docker Hub. |
| Backend fails with `Migration checksum mismatch` | An applied migration script changed. Locally, run `make local-images` and `make local-db-reset`. Never edit a migration that production has applied; add a new one. |
| Backend stuck at `Init:0/1` | It waits for Postgres. `kubectl -n personal-site get pod postgres-0` and its logs. |
| A red Lifecheck panel | The pod's logs usually name the cause: *Explore → Loki*, `{app="<app>"}`, or `kubectl -n personal-site logs <pod>`. `NO DATA` in red means the metrics pipeline itself (Alloy or kube-state-metrics) is down. |
| `make local-deps` says *no repository definition* | The chart repositories aren't added — see Prerequisites. |
| Rancher Desktop fails to start right after enabling *Administrative Access*, with `socket_vmnet` in the error | The VM started before its network helper was up. Quit Rancher Desktop fully and start it again. |
| Pulls fail with `error getting credentials` | A leftover Docker Desktop credential helper — see *Coming from Docker Desktop*. |
