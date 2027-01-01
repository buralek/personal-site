# GitHub secrets and Actions settings

This file lists the secrets the deploy workflow reads from GitHub.
For each secret, it says where the value comes from and how you replace it.
You do the first-time setup once, after [vps-bootstrap.md](vps-bootstrap.md).
That runbook produces three of the fifteen values. Later, you rotate one secret at
a time.

You run each command on the Mac, from the repository root. If a heading names
the VPS, you run its commands there. Replace `YOUR_VPS_IP` with the VPS's IP
address.

## The fifteen secrets

All fifteen are secrets of the `production` environment. GitHub gives them only
to a job that names this environment and runs on `main`. Create no repository
secret: a workflow on any branch can read those.

### Connection secrets

The deploy workflow uses these five to reach the VPS and the cluster.

| Secret | Content | Source |
| --- | --- | --- |
| `VPS_HOST` | The VPS's IPv4 address. | The Hostinger panel. The IP keeps the deploy workflow's SSH connection independent of DNS. |
| `VPS_SSH_KEY` | The deploy key's private file, whole. | `~/.ssh/personal-site-deploy`, from [vps-bootstrap.md C](vps-bootstrap.md#c-deploy-user-with-a-tunnel-only-key). |
| `VPS_KNOWN_HOSTS` | The VPS's host key line. | `ssh-keyscan`, which you check against the VPS ([5](#5-get-and-verify-the-host-key)). |
| `KUBECONFIG_DEPLOYER` | The deployer kubeconfig, whole file. | `~/deployer.kubeconfig`, from [vps-bootstrap.md D](vps-bootstrap.md#d-the-deployer-and-its-kubeconfig). |
| `GHCR_PULL_TOKEN` | The GHCR pull token: a classic personal access token with `read:packages` only. | You create it in GitHub's developer settings ([1](#1-create-the-ghcr-pull-token)). |

`VPS_KNOWN_HOSTS` stops a man-in-the-middle attack. The deploy workflow checks
the VPS's host key against this line, with `StrictHostKeyChecking=yes`. The
deploy workflow never runs `ssh-keyscan` itself. If it fetched the host key at
run time, it would trust any answer.

**Copy each file-based secret byte for byte.** Text selected in an editor can
drop a private key's trailing newline. That mistake breaks the deploy workflow.
The resulting error doesn't name the secret. Both ways in
[6](#6-set-the-secrets) copy the file exactly.

### Application secrets

These ten hold the site's passwords, the Grafana login, the API's admin
token, the backend's GitHub token and the mail account. Each holds one value.

| Secret | Content | Source |
| --- | --- | --- |
| `PROD_POSTGRES_SUPERUSER_PASSWORD` | The `postgres` superuser's password. | `openssl rand -base64 32` ([4](#4-generate-the-application-values)). |
| `PROD_POSTGRES_APP_PASSWORD` | The password of role `personal_site`. The backend and Flyway log in with it. | `openssl rand -base64 32`. |
| `PROD_POSTGRES_READER_PASSWORD` | The password of role `grafana_reader`. Grafana's read-only datasource logs in with it. | `openssl rand -base64 32`. |
| `PROD_GRAFANA_ADMIN_USER` | The Grafana login name. | You choose it. Don't use `admin`. |
| `PROD_GRAFANA_ADMIN_PASSWORD` | The Grafana login password. | `openssl rand -base64 32`. |
| `PROD_SITE_ADMIN_TOKEN` | The owner's bearer token. Every write to the API, such as `PUT /contacts/{contact-id}`, needs it. Only `POST /transmissions` doesn't. At least 32 characters. | `openssl rand -hex 32`. |
| `PROD_SITE_GITHUB_TOKEN` | The backend's GitHub token. The control panel reads build status, test counts and commits from GitHub with it. | You create it in GitHub's developer settings ([2](#2-create-the-github-api-token)). |
| `PROD_SITE_MAIL_USERNAME` | The address of the site's own Gmail account. The backend sends the visitors' messages from it. | You create the account ([3](#3-create-the-sites-mail-account)). |
| `PROD_SITE_MAIL_PASSWORD` | An app password of that account, without spaces. | You create it in the Google account ([3](#3-create-the-sites-mail-account)). |
| `PROD_SITE_MAIL_RECIPIENT` | Your own address. Every visitor's message goes there. | You choose it. It is a secret only to keep the address out of the repository. |

The deploy workflow builds a secrets file from these ten values on every
deploy. It passes the file to Helm and deletes it afterwards. You never write
that file yourself.
[values-prod.secrets.yaml.example](../helm/personal-site/values-prod.secrets.yaml.example)
shows its shape.

If a secret is missing or misspelled, GitHub hands the deploy workflow an
empty value. The deploy workflow checks for that. It stops with an error that
names the empty secret.

## First-time setup

### 1. Create the GHCR pull token

The VPS uses the GHCR pull token to download the private images. The VPS uses
it for nothing else.

In GitHub, open your avatar → *Settings → Developer settings → Personal access
tokens → Tokens (classic)*. Click *Generate new token (classic)*. Fill in:

- *Note*: `personal-site GHCR pull`
- *Expiration*: one year.
- *Scopes*: **`read:packages` only**.

Add a calendar reminder for a week before the expiry date. Copy the token now.
GitHub shows the token only once. GHCR doesn't accept fine-grained tokens, so
you need a classic one.

The job's `GITHUB_TOKEN` can't replace the GHCR pull token. GitHub expires
`GITHUB_TOKEN` when the job ends. A pod that Kubernetes restarts at 3 a.m.
still has to pull its image.

### 2. Create the GitHub API token

The backend reads GitHub with this token for the control panel. It reads
the `personal-site` repository's builds, branches and commits. The repository
is public, but the backend still needs the token. Without a token, GitHub
allows 60 calls an hour, and its GraphQL API refuses every call.

In GitHub, open your avatar → *Settings → Developer settings → Personal access
tokens → Fine-grained tokens*. Click *Generate new token*. Fill in:

- *Token name*: `personal-site control panel`
- *Expiration*: one year, the longest GitHub allows.
- *Repository access*: **Only select repositories** → `personal-site`.
- *Repository permissions*:
  - **Actions: Read-only**, for the build runs behind the panel's status.
  - **Contents: Read-only**, for the branches and commits behind
    `commits_this_week`.
  - **Commit statuses: Read-only**, for the `test-counts` status that holds
    the test counts.
  - **Metadata: Read-only**, which GitHub adds on its own.

The heatmap shows your contribution calendar and needs no permission.

Check the token before you save it. Each call must answer `200`:

```bash
export GITHUB_TOKEN=…   # paste the token
H=(-H "Authorization: Bearer $GITHUB_TOKEN" -H "X-GitHub-Api-Version: 2022-11-28")
curl -s -o /dev/null -w "runs %{http_code}\n" "${H[@]}" "https://api.github.com/repos/buralek/personal-site/actions/workflows/build.yml/runs?branch=main&per_page=1"
curl -s -o /dev/null -w "statuses %{http_code}\n" "${H[@]}" "https://api.github.com/repos/buralek/personal-site/commits/main/status"
curl -s -o /dev/null -w "graphql %{http_code}\n" "${H[@]}" -X POST https://api.github.com/graphql -d '{"query":"{ viewer { login } }"}'
unset GITHUB_TOKEN
```

The `statuses` call reads the test counts. If any call fails, the control
panel's station state and commit activity show `SIGNAL LOST`.

Add a calendar reminder for a week before the expiry date. Copy the token now.
GitHub shows the token only once. Save it in the password manager, under
`PROD_SITE_GITHUB_TOKEN`.

Use a second token for local runs, with the same settings. GitHub never shows a
secret's value back, so you can't read the production token for local use.

### 3. Create the site's mail account

The backend e-mails the visitors' messages to you. It logs in to Gmail with an
account made only for the site.

**Never use your own Gmail account here.** An app password opens the whole
mailbox, and it skips 2-Step Verification.

1. Create a new Gmail account.
2. In that account, open *Google Account → Security*. Turn on *2-Step
   Verification*. Google offers app passwords only after that.
3. Set your own Gmail address as the recovery e-mail.
4. Open <https://myaccount.google.com/apppasswords>. Create two app passwords:
   `personal-site production` and `personal-site local`.
5. Copy each app password at once. Google shows it only once, in four groups.
   Remove the spaces between the groups.

Save the production one in the password manager, under
`PROD_SITE_MAIL_PASSWORD`. The local one goes into
`values-local.secrets.yaml`. With two app passwords, you can revoke one and
keep the other working.

Check on the VPS (`ssh vps`) that it can reach Gmail's mail server:

```bash
nc -vz -w 5 smtp.gmail.com 587
```

The command must report success. If it times out, a firewall blocks port 587,
and production can't send e-mail.

### 4. Generate the application values

Generate the four passwords:

```bash
openssl rand -base64 32   # run once per password
```

Save each password in the password manager, under its secret's name. Then
choose a Grafana admin username other than `admin`. Save it too. Reuse nothing
from `values-local.secrets.yaml`.

Generate the admin token, and save it the same way:

```bash
openssl rand -hex 32
```

Unlike the passwords, the token can change at any time. Update
`PROD_SITE_ADMIN_TOKEN` and deploy: the backend pod restarts with the new
token.

**The password manager holds the only readable copy.** Postgres reads these
passwords only once, on its first start with an empty volume. GitHub never
shows a secret's value back.

Use generated passwords only. `openssl rand -base64 32` produces letters,
digits, `+`, `/` and `=`. Every tool on the way handles those characters
safely.

### 5. Get and verify the host key

On the Mac:

```bash
ssh-keyscan -t ed25519 YOUR_VPS_IP > /tmp/vps_known_hosts
ssh-keygen -lf /tmp/vps_known_hosts
```

On the VPS (`ssh vps`):

```bash
ssh-keygen -lf /etc/ssh/ssh_host_ed25519_key.pub
```

Both commands print `256 SHA256:… (ED25519)`. **The two `SHA256:` fingerprints
must match.** A match proves that `/tmp/vps_known_hosts` holds the VPS's own
host key. If the fingerprints differ, stop. Something between the Mac and the
VPS answered `ssh-keyscan`.

Your own `ssh vps` session already trusts the host key from your first login.
That trust lets the check on the VPS confirm what `ssh-keyscan` returned.

### 6. Set the secrets

First, create the `production` environment:

1. Open *Settings → Environments* and click *New environment*.
2. Type `production` and click *Configure environment*.
3. Under *Deployment branches*, choose *Selected branches and tags*.
4. Click *Add deployment branch or tag rule*. Keep *Ref type* at *Branch*, type
   `main` and click *Add rule*.

Create it before the first deploy. GitHub creates a missing environment on its
own, but without the branch rule.

Then choose one of two ways. Both produce the same fifteen secrets.

#### Option A: with `gh`

```bash
gh secret set VPS_HOST --env production --body YOUR_VPS_IP
gh secret set VPS_SSH_KEY --env production < ~/.ssh/personal-site-deploy
gh secret set VPS_KNOWN_HOSTS --env production < /tmp/vps_known_hosts
gh secret set KUBECONFIG_DEPLOYER --env production < ~/deployer.kubeconfig
gh secret set GHCR_PULL_TOKEN --env production                    # paste each value at the prompt
gh secret set PROD_POSTGRES_SUPERUSER_PASSWORD --env production
gh secret set PROD_POSTGRES_APP_PASSWORD --env production
gh secret set PROD_POSTGRES_READER_PASSWORD --env production
gh secret set PROD_GRAFANA_ADMIN_USER --env production
gh secret set PROD_GRAFANA_ADMIN_PASSWORD --env production
gh secret set PROD_SITE_ADMIN_TOKEN --env production
gh secret set PROD_SITE_GITHUB_TOKEN --env production
gh secret set PROD_SITE_MAIL_USERNAME --env production
gh secret set PROD_SITE_MAIL_PASSWORD --env production
gh secret set PROD_SITE_MAIL_RECIPIENT --env production
```

`gh` picks the repository from the checkout's `origin` remote. Without a file
or `--body`, `gh` prompts you for the value. Prompting keeps the value out of
your shell history.

Then check:

```bash
gh secret list --env production    # exactly the fifteen names, each with today's date
gh secret list                     # no secrets
```

#### Option B: on the GitHub website

1. Open the repository on github.com.
2. Open *Settings → Environments → production*.
3. Click *Add environment secret*.
4. Type the secret's name in *Name*, for example `VPS_SSH_KEY`.
5. Paste the value in *Secret*. The table below says how to get each value.
6. Click *Add secret*.
7. Repeat steps 3–6 for each of the fifteen secrets.

Copy each file with `pbcopy`, not by selecting text in an editor. `pbcopy`
copies the file byte for byte, including the last newline. Run each `pbcopy`
right before its paste. The next `pbcopy` replaces the clipboard.

| Secret | On the Mac, run | Then paste into *Secret* |
| --- | --- | --- |
| `VPS_HOST` | nothing | The VPS's IP, typed by hand. |
| `VPS_SSH_KEY` | `pbcopy < ~/.ssh/personal-site-deploy` | The clipboard. |
| `VPS_KNOWN_HOSTS` | `pbcopy < /tmp/vps_known_hosts` | The clipboard. |
| `KUBECONFIG_DEPLOYER` | `pbcopy < ~/deployer.kubeconfig` | The clipboard. |
| `GHCR_PULL_TOKEN` | nothing | The token from [1](#1-create-the-ghcr-pull-token). |
| `PROD_POSTGRES_SUPERUSER_PASSWORD` | nothing | The value from the password manager. |
| `PROD_POSTGRES_APP_PASSWORD` | nothing | The value from the password manager. |
| `PROD_POSTGRES_READER_PASSWORD` | nothing | The value from the password manager. |
| `PROD_GRAFANA_ADMIN_USER` | nothing | The value from the password manager. |
| `PROD_GRAFANA_ADMIN_PASSWORD` | nothing | The value from the password manager. |
| `PROD_SITE_ADMIN_TOKEN` | nothing | The value from the password manager. |
| `PROD_SITE_GITHUB_TOKEN` | nothing | The token from [2](#2-create-the-github-api-token). |
| `PROD_SITE_MAIL_USERNAME` | nothing | The site account's address, typed by hand. |
| `PROD_SITE_MAIL_PASSWORD` | nothing | The app password from [3](#3-create-the-sites-mail-account). |
| `PROD_SITE_MAIL_RECIPIENT` | nothing | Your own address, typed by hand. |

Watch for three things:

- **Paste each file whole.** The private key starts with
  `-----BEGIN OPENSSH PRIVATE KEY-----`. It ends with
  `-----END OPENSSH PRIVATE KEY-----`.
- **Paste each value exactly.** A leading or trailing space becomes part of
  the secret.
- **Clear the clipboard at the end.** Run `pbcopy < /dev/null`. If you use a
  clipboard manager, delete the copied entries there too.

GitHub never shows a value again after you save it. To fix a wrong value,
click the secret's pencil icon and enter the value again.

Then check: the *Environment secrets* list on the same page shows exactly the
fifteen names.

### 7. Remove the local copies

First, save each file in the password manager. Then delete the local copies:

```bash
rm ~/deployer.kubeconfig \
   /tmp/vps_known_hosts \
   ~/.ssh/personal-site-deploy ~/.ssh/personal-site-deploy.pub
```

All these files belong to the deploy workflow. You reach the cluster with your
own SSH key and kubeconfig ([ssh-connection.md](ssh-connection.md)).

### 8. Actions settings

In the repository, open *Settings → Actions → General*:

- *Workflow permissions* → **Read repository contents and packages
  permissions**, the default. A job that needs more access asks for it in its
  own `permissions:` block. Pushing images to GHCR is one example. The
  workflow file then states what each job may do. A new job starts read-only.
- *Allow GitHub Actions to create and approve pull requests* → **off**.
- *Approval for running fork pull request workflows from contributors* →
  **Require approval for all external contributors**.

### 9. Public repository settings

Anyone can read the repository. These settings keep everyone else from writing
to it. In *Settings → General → Features*:

- *Pull requests* → **Collaborators only**.
- *Issues* → *Creation allowed by* → **Collaborators only**.
- *Wikis* → on, with **Restrict editing to collaborators only** checked.
- *Discussions* → **off**.
- *Projects* → on. Set each project board to **Private** in the board's own
  settings.

Under the security section of *Settings*, turn on *Secret scanning* and *Push
protection*. GitHub then refuses a push that holds a known secret format.

In *Settings → Rules → Rulesets*, keep one active branch ruleset for the default
branch. It has *Restrict deletions* and *Block force pushes* on, and an empty
bypass list.

Anyone can read the Actions logs too. GitHub masks secret values there. Never
print anything else that must stay private.

### 10. Billing

On your personal account, open *Settings → Billing and licensing → Payment
information*. Leave **no payment method** on file. Actions on GitHub's standard
runners is free for a public repository. The private GHCR images still count
against the included storage. Without a payment method, GitHub stops at the
included amount instead of billing you. GitHub shows the usage under *Billing
and licensing → Usage*.

## Rotating a secret

Every rotation follows four steps:

1. Make the new value. The table below says how for each secret.
2. Set the secret with either way in [6](#6-set-the-secrets). On the website,
   open *Settings → Environments → production*. Click the secret's pencil icon
   to replace its value.
3. Update the password manager.
4. Run the deploy workflow to check the new value: *Actions → deploy → Run
   workflow*.

| Secret | When | New value |
| --- | --- | --- |
| `VPS_HOST` | The VPS moves to a new IP. | Use the new IP. Also update the DNS records ([vps-bootstrap.md B](vps-bootstrap.md#b-dns-hostinger-dns-zone-editor-for-buralekcom)). |
| `VPS_SSH_KEY` | The deploy key is exposed, or a year has passed. | Make a new deploy key and its `authorized_keys` line: [vps-bootstrap.md C](vps-bootstrap.md#c-deploy-user-with-a-tunnel-only-key), steps 1, 3 and 4. C step 3 overwrites `authorized_keys`. The old deploy key stops working at once. |
| `VPS_KNOWN_HOSTS` | You reinstall the VPS or regenerate its host keys. | Repeat [5](#5-get-and-verify-the-host-key). Until you replace the secret, every deploy fails at the tunnel with `Host key verification failed`. That failure is the protection working. |
| `KUBECONFIG_DEPLOYER` | The deployer kubeconfig is exposed, or you rebuild the VPS. | Follow [vps-bootstrap.md — Rotating the deployer token](vps-bootstrap.md#rotating-the-deployer-token). |
| `GHCR_PULL_TOKEN` | The GHCR pull token expires within a week, or is exposed. | Create a new GHCR pull token as in [1](#1-create-the-ghcr-pull-token). The next deploy rewrites the `ghcr-pull` Kubernetes Secret. Then delete the old token in *Developer settings*. |
| `PROD_POSTGRES_*_PASSWORD` | The password is exposed. | See below. Don't change the passwords casually. |
| `PROD_GRAFANA_ADMIN_*` | The login is exposed. | See below. |
| `PROD_SITE_ADMIN_TOKEN` | The token is exposed, or you want a new one. | `openssl rand -hex 32`. Nothing else keeps the old token: the deploy restarts the backend with the new one, and the old token stops working. |
| `PROD_SITE_GITHUB_TOKEN` | The token expires within a week, or is exposed. | Create a new token as in [2](#2-create-the-github-api-token). The deploy restarts the backend with the new token. Then delete the old token in *Developer settings*. |
| `PROD_SITE_MAIL_USERNAME` | You move to another mail account. | Repeat [3](#3-create-the-sites-mail-account). Replace `PROD_SITE_MAIL_PASSWORD` in the same go. |
| `PROD_SITE_MAIL_PASSWORD` | The app password is exposed, or you changed the account's Google password. That change revokes every app password. | Create a new app password as in [3](#3-create-the-sites-mail-account). The deploy restarts the backend with it. Then delete the old one in the Google account. |
| `PROD_SITE_MAIL_RECIPIENT` | You want the messages at another address. | Use the new address. |

**The Postgres passwords need the most care.** Postgres created its roles
from these passwords on its first start. The roles keep those passwords. If you
change only the secret, the backend can't log in.

To keep the data, change a Postgres password in the database first. As the
`postgres` superuser, run `ALTER ROLE … PASSWORD …`. Then set the same value in
that secret.

Grafana also keeps its admin login in its own volume. Change the login in
Grafana first: *Profile → Change password*. Then set the same value in the
secret.

**If the GHCR pull token expires before you replace it**, the site keeps
running. The node still holds the images it already pulled. The next pull
fails with `ImagePullBackOff`. A pull happens at the next deploy, or when a pod
needs an image the node lacks. To fix it, replace the secret and run the
deploy workflow again.

**If the GitHub API token expires before you replace it**, the rest of the
site keeps running. `GET /control-panels` answers with no station state and
no commit activity, and those two Home instruments show `SIGNAL LOST`. To
fix it, replace the secret and run the deploy workflow
again.

**If Gmail refuses the app password**, the backend keeps running and the rest
of the site works. `POST /transmissions` answers `502`, and no message reaches
you. To fix it, replace the secret and run the deploy workflow again.
