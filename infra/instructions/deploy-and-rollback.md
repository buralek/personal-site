# Deploying, stopping and rolling back

This runbook covers everything you do with the site on the VPS after the
one-time setup. That setup lives in [vps-bootstrap.md](vps-bootstrap.md) and
[github-secrets.md](github-secrets.md).

Three workflows run in GitHub Actions:

| Workflow | Starts | Does |
| --- | --- | --- |
| *build* (`build.yml`) | On every push to `main` | Tests the code, checks the production chart, pushes both images to GHCR |
| *deploy* (`deploy.yml`) | Only when you run it | Deploys one commit to the VPS |
| *site-management* (`site-management.yml`) | Only when you run it | Stops or starts the site |

A push never changes the VPS. Only *deploy* and *site-management* do, and only
when you start them.

## Deploying

### What a push does

A push to `main` runs the build workflow. Its jobs run in this order:

1. `test-frontend`, `test-backend` and `render-prod` run side by side.
   `render-prod` lints and renders the production chart.
2. `build` runs once for each image, after all three pass. It pushes
   `ghcr.io/buralek/personal-site-backend:<sha>` and `…-frontend:<sha>`.

A push that changes only `**/*.md`, `.claude/**` or `graphify-out/**` starts no
build. That commit then has no images. So the newest commit you can deploy can
be older than `main`'s head.

### Running a deploy

1. Open *Actions → deploy → Run workflow*.
2. Leave *Use workflow from* at **`main`**. On any other branch, GitHub skips
   the job.
3. Fill in `sha`, or leave it empty:
   - **Empty:** the deploy workflow takes the newest commit on `main` with a
     successful build.
   - **A commit SHA**, 7–40 characters: the deploy workflow takes that commit.
     The commit needs a successful build on `main`, among the last 200.
4. Click *Run workflow*.

You can also run it from the GitHub mobile app.

### What the deploy does

The deploy workflow runs one job. Its steps run in this order:

1. Picks the commit, and checks out that exact commit.
2. Writes the secrets into files. It stops if any secret is empty.
3. Opens the SSH tunnel to the VPS.
4. Applies the cluster add-ons: cert-manager, the Let's Encrypt issuers,
   Traefik's redirect, the namespace and the `ghcr-pull` Kubernetes Secret.
5. Refuses to go on if *site-management* stopped the site.
6. Upgrades the `personal-site` Helm release with that commit's images.
7. Runs `helm test`.
8. If the upgrade or the tests failed: runs `why.sh`, then rolls back to the
   previous revision. The run stays red.
9. Writes the job summary, then deletes every credential file.

The **job summary** sits at the bottom of the run's page. It names the
commit, the Helm revision and whether a rollback happened.

One deploy runs at a time. GitHub queues a second one, and never cancels a
running one. A deploy of the commit that already runs changes no pod.

## Stopping and starting the site

1. Open *Actions → site-management → Run workflow*, on `main`.
2. Choose `stop` or `start`.
3. Click *Run workflow*.

The GitHub mobile app can run it too. That makes `stop` a kill switch you can
pull from anywhere.

| | `stop` | `start` |
| --- | --- | --- |
| Workloads | Scales every Deployment and StatefulSet to 0 | Scales them back to 1, and waits until each one is Ready |
| Data | The volumes stay, so the database keeps its data | The pods reuse the same volumes |
| Observability | Grafana, Prometheus and Loki stop too. Nothing records metrics or logs | They start again. The gap stays in the graphs |
| Visitors | See an error from Traefik | See the site again |

Keep these in mind:

- **No Helm revision records a stop or a start.** `helm history` doesn't show
  them.
- **The deploy workflow refuses while the site is stopped.** Run `start`
  first.
- **Start the site before a manual `helm rollback` too.** A rollback onto a
  stopped site faces the same problem as a deploy.
- **Both actions fail while nothing is deployed yet.** The error says so.
- **If `start` fails**, its log shows the `why.sh` output, which names the pod.

## Previewing the production render

The build workflow's `render-prod` job renders the production chart on every
push. To see the same manifests on the Mac, run this from the repository root:

```bash
helm template personal-site infra/helm/personal-site -n personal-site \
  -f infra/helm/personal-site/values-prod.yaml \
  -f infra/helm/personal-site/values-prod.secrets.yaml.example \
  --set backend.image.tag=preview --set frontend.image.tag=preview
```

The `.example` file's placeholders stand in for the real secrets. The command
talks to no cluster. The Makefile has no target for it, because the Makefile
is for the local cluster only.

## Reaching the cluster from the Mac

You reach the VPS cluster with your own SSH key and the admin kubeconfig,
under the `vps` context. [ssh-connection.md](ssh-connection.md) sets that up.

The deploy key and the deployer kubeconfig belong to the workflows. Don't use
them by hand.

The port-forward commands from
[../README.md](../README.md#reaching-what-has-no-ingress) work against the
VPS too. Add `--context vps`:

```bash
kubectl --context vps -n personal-site port-forward svc/prometheus 9090
```

A port-forward to `svc/postgres 5432` clashes with a local port-forward on the
same port. Pick another local port: `port-forward svc/postgres 15432:5432`.

## Rolling back

### A failed deploy rolls back on its own

When the upgrade or `helm test` fails, the deploy workflow runs `why.sh`. Then
it rolls back to the previous revision. You only read the log and fix the
cause.

A first install has no earlier revision. The failed release then stays for
inspection. See [A failed first install](#a-failed-first-install).

### A failed first install

A failed first install can leave a half-initialised Postgres volume behind.
Every new Postgres pod then finds that volume and fails again. So a retry
starts clean. This deletes the database, which is empty on a first install.

On the Mac, with your tunnel open:

1. Find and fix the cause first. Otherwise the retry fails the same way.
2. Remove the failed release:
   ```bash
   helm uninstall personal-site --kube-context vps -n personal-site --wait
   ```
3. Delete the Postgres volume. `helm uninstall` keeps a StatefulSet's volumes,
   so this needs its own command:
   ```bash
   kubectl --context vps -n personal-site delete pvc data-postgres-0
   ```
4. Check that `data-postgres-0` is gone:
   ```bash
   kubectl --context vps -n personal-site get pvc
   ```
   Loki's volume may stay. The next install reuses it.
5. Run *deploy* again.

**Never do this after the site has real data.** It deletes the database for
good, and no backups exist yet.

### Going back from a deploy that worked

Sometimes a deploy passes its tests but shows a bug. Two ways lead back:

**1. Deploy the last good commit.** Run *deploy* with that commit's SHA in
`sha`. The deploy workflow deploys that commit's chart, values and images
together.

**2. Roll back the Helm release.** On the Mac, with the tunnel open:

```bash
helm history personal-site --kube-context vps -n personal-site   # find the last good revision
helm rollback personal-site <rev> --kube-context vps -n personal-site --wait
```

Every command names `--kube-context vps`. A shell pointed at the local cluster
then never answers by mistake.

**After either way, revert the bad commit on `main`.** Otherwise the next
deploy with an empty `sha` ships the bad commit again.

**Database migrations don't roll back.** Flyway applies a migration once, and
neither way back undoes it. So the older code must still work with the newer
schema. Check that before you roll back past a migration.

## Troubleshooting

| Symptom | Cause and fix |
| --- | --- |
| The deploy job shows as *skipped* | *Run workflow* used a branch other than `main`. Run it again with *Use workflow from* set to `main`. |
| `no successful build.yml run on main for …` | That commit's build failed, the commit changed only docs, or it's older than the last 200 successful builds. Deploy another commit. |
| `environment secret … is empty or missing` | The secret's name is misspelled, or the `production` environment doesn't hold it. See [github-secrets.md](github-secrets.md). |
| *Site is running* fails | *site-management* stopped the site. Run it with `start`, then deploy. |
| The *Tunnel* step fails with `Host key verification failed` | The VPS's host key changed, usually after a reinstall. Replace `VPS_KNOWN_HOSTS`, as [github-secrets.md](github-secrets.md) describes. |
| The *Tunnel* step fails with `Permission denied (publickey)` | `VPS_SSH_KEY` doesn't match the key in `/home/deploy/.ssh/authorized_keys`. Redo [vps-bootstrap.md C](vps-bootstrap.md#c-deploy-user-with-a-tunnel-only-key), steps 1, 3 and 4. |
| The *Cluster add-ons* step fails | Its log names the failing command. Usually the cert-manager version doesn't exist, or k3s rejected a Traefik setting. |
| `ImagePullBackOff` | The GHCR pull token expired or lacks `read:packages`. Replace `GHCR_PULL_TOKEN`, then deploy again. |
| The certificate isn't Ready | Run `kubectl --context vps describe challenge -n personal-site`. Usually DNS or port 80 is the cause. While you debug, switch to the staging issuer, as [vps-bootstrap.md](vps-bootstrap.md#certificates) describes. |
| Postgres never gets Ready. `dmesg` on the VPS shows `apparmor="DENIED" operation="signal"`. | AppArmor blocks signals inside containers on Ubuntu 26.04. Apply [vps-bootstrap.md E](vps-bootstrap.md#e-apparmor-profile-for-containers-on-the-vps). |
| *site-management* `start` fails | Its log shows the `why.sh` output. That output names the pod and the reason. |
| A run named after a file path, like `.github/workflows/deploy.yml`, fails in 0 seconds on every push | GitHub can't parse that workflow file. Open the run to read the error. Fix the file, and push again. |
