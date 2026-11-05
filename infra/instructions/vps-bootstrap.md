# VPS one-time setup

What has to be done by hand on the VPS before the deploy workflow can run, and
what to do when the VPS is rebuilt. Everything else on the cluster is applied
by the workflow from this repository — see [What CI applies](#what-ci-applies).

Run each command on the machine named in its heading. `ssh vps` is the
shortcut from [ssh-connection.md](ssh-connection.md); replace `YOUR_VPS_IP`
with the server's IP address.

## A. Node checks (on the VPS)

```bash
kubectl get ingressclass,storageclass        # traefik (default); local-path (default)
kubectl describe node | grep -A6 Allocatable # memory ≳ 7.5Gi (8126144Ki = 7.75 GiB)
kubectl -n kube-system get deploy traefik -o jsonpath='{.spec.template.spec.containers[0].image}'
```

- The chart routes through the `traefik` ingress class and stores its data on
  `local-path` volumes. If either is missing, k3s was installed with it
  turned off.
- The stack reserves about 4.5 GiB. Much less than 7.5 GiB allocatable and
  some pods never start.
- The Traefik version decides the spelling in
  [../cluster/addons/traefik-config.yaml](../cluster/addons/traefik-config.yaml), written
  for Traefik 3.7. A different major version may need the file changed.

Also check the firewalls — see [Firewall](#firewall).

## B. DNS (Hostinger DNS zone editor for `buralek.com`)

Already in place: `A @ → YOUR_VPS_IP` and `CNAME www → buralek.com`. Add:

| Type | Name | Content | TTL |
| --- | --- | --- | --- |
| A | `api` | `YOUR_VPS_IP` | 300 |
| A | `grafana` | `YOUR_VPS_IP` | 300 |

**No AAAA (IPv6) records**, even though the VPS has an IPv6 address: k3s
here serves IPv4 only (`kubectl -n kube-system get svc traefik -o
jsonpath='{.spec.ipFamilies}'` → `["IPv4"]`), so nothing answers on IPv6.
With an AAAA record, Let's Encrypt — which prefers IPv6 — would fail to
validate the certificate, and IPv6 visitors would stall before falling back.
IPv4 reaches everyone. If an AAAA record exists for any of these names,
delete it.

Use the DNS zone editor, not Hostinger's *Subdomains* page, which points names
at Hostinger's shared hosting. Leave every mail record as it is (MX, SPF
`TXT @`, `_dmarc`, the `hostingermail-*._domainkey` CNAMEs, `autodiscover`,
`autoconfig`).

Check from the Mac — each name returns the VPS IP (`www` shows
`buralek.com.` first, then the IP):

```bash
dig +short buralek.com www.buralek.com api.buralek.com grafana.buralek.com
```

The records must resolve before the first deploy: Let's Encrypt reaches the
VPS by name, over port 80, before it issues the certificate.

## C. Deploy user with a tunnel-only key

### Why CI needs its own way in

On every push, a GitHub Actions machine somewhere on the internet runs
`helm upgrade` against the cluster. The cluster's API (port 6443) is closed to
the internet on purpose — `ufw` blocks it. So CI gets in the same way you do
in [ssh-connection.md](ssh-connection.md): an **SSH tunnel**. It connects over
SSH (port 22, which is open), and SSH carries its `kubectl`/`helm` traffic to
port 6443 inside the VPS:

```
GitHub runner ──SSH (port 22)──► VPS ──► 127.0.0.1:6443 (Kubernetes API)
      │                                         ▲
      └── kubectl / helm talk through the tunnel ┘
```

CI can't simply use your key. Yours logs in as `root` with a full shell; kept
in GitHub as a secret, anyone who obtained that secret — through a hijacked
action or a compromised GitHub account — could do anything on the VPS over
plain SSH. So this section creates a second, much weaker way in, for CI only:

| | Your key (`ssh vps`) | CI's key (made here) |
| --- | --- | --- |
| Logs in as | `root` | `deploy`, a new user with no privileges |
| Shell | yes | **no** — the user's shell is `nologin` |
| Run commands (`ssh … 'rm -rf …'`) | yes | **no** — `command="/bin/false"` replaces any command with one that exits at once |
| Forward ports | any | **only to `127.0.0.1:6443`**, the Kubernetes API (`permitopen`) |
| Lives in | your Mac | a GitHub repository secret (`VPS_SSH_KEY`) |

A key that opens one door and nothing else: through it CI reaches the
Kubernetes API, not the VPS. `restrict` turns off everything else SSH would
allow by default. A tunnel opened with `-N` runs no command, so the forced
`/bin/false` doesn't stop it.

SSH only gets CI *to* the door. Inside, Kubernetes asks who's calling — that's
[D](#d-the-deployer-and-its-kubeconfig): a Kubernetes identity and a
kubeconfig holding its token, deciding what CI may do *in* the cluster. Two
separate credentials, both GitHub secrets: this key (`VPS_SSH_KEY`) and that
kubeconfig (`KUBECONFIG_DEPLOYER`). Your own key and kubeconfig stay on your
Mac and aren't involved.

### What to do

**1. Create the key (on the Mac).** No passphrase: CI can't type one, so the
key's power is limited instead.

```bash
ssh-keygen -t ed25519 -f ~/.ssh/personal-site-deploy -N '' -C personal-site-deploy
```

This makes two files:

- `~/.ssh/personal-site-deploy` — the **private** key. Secret; it becomes the
  `VPS_SSH_KEY` repository secret and never goes anywhere else.
- `~/.ssh/personal-site-deploy.pub` — the **public** key. Safe to share; it
  goes on the VPS. `cat` it and you see one line:
  `ssh-ed25519 AAAAC3Nza… personal-site-deploy` — type, key, comment.

**2. Create the `deploy` user (on the VPS, `ssh vps`).**

```bash
adduser --disabled-password --gecos '' --shell /usr/sbin/nologin deploy
install -d -m 700 -o deploy -g deploy /home/deploy/.ssh
sshd -T | grep -i allowtcpforwarding        # must not be "no"
```

**3. Authorize the key, with its restrictions (on the Mac).** The Mac builds
the line and writes it on the VPS, so nothing is pasted by hand:

```bash
echo "restrict,port-forwarding,permitopen=\"127.0.0.1:6443\",command=\"/bin/false\" $(cat ~/.ssh/personal-site-deploy.pub)" \
  | ssh vps 'cat > /home/deploy/.ssh/authorized_keys && chown deploy:deploy /home/deploy/.ssh/authorized_keys && chmod 600 /home/deploy/.ssh/authorized_keys'
```

- `$(cat …pub)` inserts the public key; the `\"` keep the quotes around
  `127.0.0.1:6443` and `/bin/false` inside the text.
- `ssh vps '…'` writes the file on the VPS, owned by `deploy`, readable only
  by it.

`authorized_keys` lists the keys allowed to log in as `deploy`, **one key per
line**: `[options] type key comment`. The options apply only to the key on
the same line — split them onto a line of their own and the key is accepted
with **no** restrictions. Check that it's exactly one line, starting with
`restrict,` and ending with `personal-site-deploy`:

```bash
ssh vps 'cat /home/deploy/.ssh/authorized_keys'
```

**4. Check the key does exactly one thing (on the Mac).**

```bash
ssh -i ~/.ssh/personal-site-deploy deploy@YOUR_VPS_IP
# → no shell: the connection closes at once
ssh -i ~/.ssh/personal-site-deploy deploy@YOUR_VPS_IP 'cat /etc/hostname'
# → prints nothing: commands don't run either
ssh -i ~/.ssh/personal-site-deploy -N -L 16443:127.0.0.1:6443 deploy@YOUR_VPS_IP
# → stays connected with no output: the tunnel works (leave it open for D)
```

Port 16443 on the Mac, not 6443: Rancher Desktop's own cluster holds 6443
there. CI has no such clash and tunnels on 6443.

## D. The deployer and its kubeconfig

[../cluster/bootstrap/deployer.yaml](../cluster/bootstrap/deployer.yaml) creates the ServiceAccount the
workflow authenticates as, its token, and its `cluster-admin` binding. Then
you build the kubeconfig that holds that token — what CI will log in with.

**1. Create the deployer (on the Mac, then on the VPS).**

```bash
scp infra/cluster/bootstrap/deployer.yaml root@YOUR_VPS_IP:/root/   # on the Mac, from the repo root
kubectl apply -f /root/deployer.yaml                     # on the VPS
```

**2. Build its kubeconfig (on the VPS, as root).**

A kubeconfig is the "who am I and where is the cluster" file `kubectl` and
`helm` read. You already have one for yourself (`~/.kube/vps.yaml`, which logs
in as k3s's admin); this one logs in as `personal-site-deployer` instead.

`ssh vps` (the prompt shows `root@…:~#`), then paste the **whole block at
once**, from `S=` to the final `EOF`, and press Enter — the shell keeps
reading until the closing `EOF`, so it is one unit:

```bash
S=personal-site-deployer-token
TOKEN=$(kubectl -n kube-system get secret $S -o jsonpath='{.data.token}' | base64 -d)
CA=$(kubectl -n kube-system get secret $S -o jsonpath='{.data.ca\.crt}')
umask 077; cat > /root/deployer.kubeconfig <<EOF
apiVersion: v1
kind: Config
clusters:
  - name: personal-site-prod
    cluster: { server: https://127.0.0.1:6443, certificate-authority-data: $CA }
users:
  - name: personal-site-deployer
    user: { token: $TOKEN }
contexts:
  - name: personal-site-prod
    context: { cluster: personal-site-prod, user: personal-site-deployer, namespace: personal-site }
current-context: personal-site-prod
EOF
```

| Line | What it does |
| --- | --- |
| `S=personal-site-deployer-token` | The token Secret's name, kept in a variable so the next two lines stay short |
| `TOKEN=$(… '{.data.token}' \| base64 -d)` | Reads the deployer's **login token** from that Secret; Kubernetes stores it base64-encoded, so `base64 -d` decodes it |
| `CA=$(… '{.data.ca\.crt}')` | Reads the cluster's **CA certificate**, which lets `kubectl` verify it's talking to the real API; left base64-encoded, as kubeconfig expects |
| `umask 077;` | Makes the file created next readable by root only (`-rw-------`): it holds a password-equivalent token |
| `cat > … <<EOF … EOF` | Writes everything between the two `EOF`s into the file, with `$CA` and `$TOKEN` replaced by their values |

Inside the file: `clusters` says the API is at `https://127.0.0.1:6443` — the
far end of the tunnel — with this CA; `users` says log in with this token;
`contexts` and `current-context` combine the two under the name
`personal-site-prod`, which the workflow uses. `127.0.0.1` is in k3s's
serving certificate, so TLS verifies through the tunnel.

The block prints **nothing**. Check what it wrote:

```bash
ls -l /root/deployer.kubeconfig                          # -rw------- 1 root root …
grep -c 'token: ey' /root/deployer.kubeconfig            # 1
kubectl --kubeconfig /root/deployer.kubeconfig get nodes # the node, Ready
```

- `rw-r--r--` instead of `-rw-------`: the `umask` didn't apply — run
  `chmod 600 /root/deployer.kubeconfig`.
- `0` from `grep`: the token came out empty, usually because the Secret
  didn't exist yet. Apply `deployer.yaml` again, wait a few seconds, and
  re-run the block.
- `get nodes` works right on the VPS, where `127.0.0.1:6443` *is* the API —
  no tunnel needed. It proves the token and the CA are right.

Don't `cat` the whole file into chats or screenshots: the `token:` line is
CI's full admin password to the cluster.

**3. Move it to the Mac (on the Mac).** Copy it, then delete both files from
the VPS:

```bash
scp root@YOUR_VPS_IP:/root/deployer.kubeconfig ~/
ssh vps "rm /root/deployer.kubeconfig /root/deployer.yaml"
```

**4. Check it through the tunnel (on the Mac).** With the tunnel from C still
open. The kubeconfig names port 6443, as CI uses it; `--server` points it at
the Mac's 16443 for this check only:

```bash
kubectl --kubeconfig ~/deployer.kubeconfig --server https://127.0.0.1:16443 auth can-i '*' '*'   # yes
kubectl --kubeconfig ~/deployer.kubeconfig --server https://127.0.0.1:16443 get nodes            # the VPS, Ready
```

`~/deployer.kubeconfig` and `~/.ssh/personal-site-deploy` become GitHub
repository secrets next (`KUBECONFIG_DEPLOYER`, `VPS_SSH_KEY`). Never commit
either. Close the tunnel with Ctrl+C.

## What CI applies

On every deploy the workflow applies, in this order, so nobody runs them by
hand:

1. cert-manager, from its official Helm chart, version pinned in the workflow.
2. [../cluster/addons/](../cluster/addons/) — the Let's Encrypt issuers and Traefik's
   HTTP → HTTPS redirect.
3. The `personal-site` namespace and the `ghcr-pull` Secret, from the
   `GHCR_PULL_TOKEN` repository secret.
4. The site's Helm release.

After D, `kubectl get ns` on the VPS shows no `cert-manager` or
`personal-site` namespace — the first workflow run creates both.

## Firewall

Port 6443 (the Kubernetes API) must never be reachable from the internet; the
tunnel is the only way in. Expected `ufw status verbose` on the VPS:

```
Default: deny (incoming), allow (outgoing), deny (routed)

22/tcp (OpenSSH)   ALLOW IN   Anywhere
80/tcp             ALLOW IN   Anywhere
443/tcp            ALLOW IN   Anywhere
Anywhere           ALLOW IN   10.42.0.0/16     # k3s pod network
Anywhere           ALLOW IN   10.43.0.0/16     # k3s service network
(and the same three ports for v6)
```

[ssh-connection.md](ssh-connection.md), step 2, sets this up. Hostinger's own
firewall (hPanel → *VPS → Security → Firewall*) sits in front of `ufw`: if it
is enabled, it must allow 22, 80 and 443, and not 6443.

Check from the Mac — this must time out or be refused:

```bash
nc -vz -w 5 YOUR_VPS_IP 6443
```

`ufw` doesn't filter ports Kubernetes exposes itself (NodePort, `hostPort`).
The chart's Services are all internal and everything public goes through
Traefik on 80/443 — keep it that way.

## Certificates

cert-manager renews the certificate about 30 days before it expires, with no
email warning either way. To check:

```bash
kubectl get certificate -n personal-site                      # READY True, and when it renews
kubectl describe certificate personal-site-tls -n personal-site   # the reason, if not Ready
```

While debugging issuance, set the Ingress annotation in
[../helm/personal-site/values-prod.yaml](../helm/personal-site/values-prod.yaml)
to `letsencrypt-staging` — failed attempts there don't count against Let's
Encrypt's production rate limits — and back to `letsencrypt-prod` once it
works.

## Rotating the deployer token

On the VPS: `kubectl -n kube-system delete secret personal-site-deployer-token`,
copy and apply `deployer.yaml` again as in D, rebuild the kubeconfig as in D, and replace the
`KUBECONFIG_DEPLOYER` repository secret. The old token stops working the
moment its Secret is deleted.

## Rebuilding the VPS

If the VPS is compromised or lost:

1. Reinstall the OS in hPanel and install k3s.
2. Set up access and the firewall: [ssh-connection.md](ssh-connection.md).
3. Run A–D above. The SSH host key changes with the reinstall, so the
   `VPS_KNOWN_HOSTS` repository secret must be replaced too; replace
   `KUBECONFIG_DEPLOYER` with the new kubeconfig and, if it was exposed,
   `VPS_SSH_KEY` with a new key.
4. Run the deploy workflow (*Actions → deploy → Run workflow*). It installs
   everything in [What CI applies](#what-ci-applies).

The database comes back empty: there are no backups yet.
