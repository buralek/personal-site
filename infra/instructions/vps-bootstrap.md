# VPS one-time setup

This runbook covers what you set up by hand on the VPS before the deploy
workflow can run. It also covers what you do when you rebuild the VPS. The
deploy workflow applies everything else on the cluster from this repository.
See [What the deploy workflow applies](#what-the-deploy-workflow-applies).

You run each command on the machine its heading names. `ssh vps` is the
shortcut from [ssh-connection.md](ssh-connection.md). Replace `YOUR_VPS_IP`
with the VPS's IP address.

## A. Node checks (on the VPS)

```bash
kubectl get ingressclass,storageclass        # traefik (default); local-path (default)
kubectl describe node | grep -A6 Allocatable # memory ≳ 7.5Gi (8126144Ki = 7.75 GiB)
kubectl -n kube-system get deploy traefik -o jsonpath='{.spec.template.spec.containers[0].image}'
```

- The chart routes traffic through the `traefik` ingress class. The chart
  stores its data on `local-path` volumes. If either one is missing, someone
  installed k3s with it turned off.
- The stack reserves about 4.5 GiB of memory. With much less than 7.5 GiB
  allocatable, some pods never start.
- The Traefik version decides the spelling in
  [../cluster/addons/traefik-config.yaml](../cluster/addons/traefik-config.yaml).
  That file targets Traefik 3.7. A different major version may need changes
  there.

Also check the firewalls. See [Firewall](#firewall).

## B. DNS (Hostinger DNS zone editor for `buralek.com`)

The zone already holds `A @ → YOUR_VPS_IP` and `CNAME www → buralek.com`. Add
these records:

| Type | Name | Content | TTL |
| --- | --- | --- | --- |
| A | `api` | `YOUR_VPS_IP` | 300 |
| A | `grafana` | `YOUR_VPS_IP` | 300 |

**Add no AAAA (IPv6) records.** The VPS has an IPv6 address, but k3s here
serves IPv4 only. This command shows it: `kubectl -n kube-system get svc
traefik -o jsonpath='{.spec.ipFamilies}'` prints `["IPv4"]`. Nothing on the
VPS answers on IPv6. Let's Encrypt prefers IPv6. With an AAAA record, Let's
Encrypt would fail to validate the certificate. IPv6 visitors would also stall
before they fall back to IPv4. IPv4 reaches everyone. If an AAAA record exists
for any of these names, delete it.

Use the DNS zone editor. Don't use Hostinger's *Subdomains* page. That page
points names at Hostinger's shared hosting. Leave every mail record as it is:
MX, SPF `TXT @`, `_dmarc`, the `hostingermail-*._domainkey` CNAMEs,
`autodiscover` and `autoconfig`.

Check the records from the Mac. Each name returns the VPS's IP. For `www`,
`dig` prints `buralek.com.` first, then the IP:

```bash
dig +short buralek.com www.buralek.com api.buralek.com grafana.buralek.com
```

The records must resolve before the first deploy. Let's Encrypt reaches the
VPS by name, over port 80. It does this before it issues the certificate.

## C. Deploy user with a tunnel-only key

### Why the deploy workflow needs its own way in

On every deploy, a GitHub Actions runner runs `helm upgrade` against the cluster.
The runner sits somewhere on the internet. The Kubernetes API listens on port
6443, and `ufw` blocks that port from the internet on purpose. So the deploy
workflow gets in the way you do in [ssh-connection.md](ssh-connection.md):
through an **SSH tunnel**. The runner connects over SSH on port 22, which `ufw`
allows. SSH then carries the runner's `kubectl` and `helm` traffic to port
6443 inside the VPS:

```
GitHub runner ──SSH (port 22)──► VPS ──► 127.0.0.1:6443 (Kubernetes API)
      │                                         ▲
      └── kubectl / helm talk through the tunnel ┘
```

The deploy workflow can't use your own SSH key. Your key logs in as `root`,
with a full shell. The key would sit in GitHub as a secret. Someone could
steal that secret through a hijacked action or a compromised GitHub account.
With your key, that person could do anything on the VPS over plain SSH. So
this section creates a second, much weaker way in: the deploy key.

| | Your own SSH key (`ssh vps`) | The deploy key (you make it here) |
| --- | --- | --- |
| Logs in as | `root` | `deploy`, a new user with no privileges |
| Shell | yes | **no** — the `deploy` user's shell is `nologin` |
| Run commands (`ssh … 'rm -rf …'`) | yes | **no** — `command="/bin/false"` replaces any command with one that exits at once |
| Forward ports | any | **only to `127.0.0.1:6443`**, the Kubernetes API (`permitopen`) |
| Lives in | your Mac | the `VPS_SSH_KEY` environment secret |

The deploy key opens one door and nothing else. Through it, the deploy
workflow reaches the Kubernetes API, not the VPS. `restrict` turns off
everything else SSH allows by default. A tunnel opened with `-N` runs no
command. So the forced `/bin/false` doesn't stop the tunnel.

SSH only brings the deploy workflow *to* the door. Inside, Kubernetes asks who
is calling. [D](#d-the-deployer-and-its-kubeconfig) answers that question. It
creates a Kubernetes identity, the deployer, and a kubeconfig holding its
token. The deployer decides what the deploy workflow may do *in* the cluster.
So the deploy workflow holds two separate credentials, both environment
secrets:

- the deploy key, in `VPS_SSH_KEY`;
- the deployer kubeconfig, in `KUBECONFIG_DEPLOYER`.

Your own SSH key and kubeconfig stay on your Mac. The deploy workflow never
uses them.

### What to do

**1. Create the deploy key (on the Mac).** Give it no passphrase. The deploy
workflow can't type one, so the key's limits protect it instead.

```bash
ssh-keygen -t ed25519 -f ~/.ssh/personal-site-deploy -N '' -C personal-site-deploy
```

`ssh-keygen` makes two files:

- `~/.ssh/personal-site-deploy` holds the **private** key. It's secret. It
  becomes the `VPS_SSH_KEY` environment secret and goes nowhere else.
- `~/.ssh/personal-site-deploy.pub` holds the **public** key. You can share
  it safely. It goes on the VPS. `cat` shows one line:
  `ssh-ed25519 AAAAC3Nza… personal-site-deploy`. The three parts are the
  type, the key and the comment.

**2. Create the `deploy` user (on the VPS, `ssh vps`).**

```bash
adduser --disabled-password --gecos '' --shell /usr/sbin/nologin deploy
install -d -m 700 -o deploy -g deploy /home/deploy/.ssh
sshd -T | grep -i allowtcpforwarding        # must not be "no"
```

**3. Authorize the deploy key, with its restrictions (on the Mac).** The Mac
builds the line and writes it on the VPS. You paste nothing by hand:

```bash
echo "restrict,port-forwarding,permitopen=\"127.0.0.1:6443\",command=\"/bin/false\" $(cat ~/.ssh/personal-site-deploy.pub)" \
  | ssh vps 'cat > /home/deploy/.ssh/authorized_keys && chown deploy:deploy /home/deploy/.ssh/authorized_keys && chmod 600 /home/deploy/.ssh/authorized_keys'
```

- `$(cat …pub)` inserts the public key.
- The `\"` sequences keep the quotes around `127.0.0.1:6443` and `/bin/false`.
- `ssh vps '…'` writes the file on the VPS. The `deploy` user owns the file,
  and only that user can read it.

`authorized_keys` lists the keys that may log in as `deploy`. Each line holds
one key: `[options] type key comment`. The options apply only to the key on
the same line. If you split the options onto their own line, SSH accepts the
key with **no** restrictions. Check that the file holds exactly one line. The
line starts with `restrict,` and ends with `personal-site-deploy`:

```bash
ssh vps 'cat /home/deploy/.ssh/authorized_keys'
```

**4. Check that the deploy key does exactly one thing (on the Mac).**

```bash
ssh -i ~/.ssh/personal-site-deploy deploy@YOUR_VPS_IP
# → no shell: the connection closes at once
ssh -i ~/.ssh/personal-site-deploy deploy@YOUR_VPS_IP 'cat /etc/hostname'
# → prints nothing: commands don't run either
ssh -i ~/.ssh/personal-site-deploy -N -L 16443:127.0.0.1:6443 deploy@YOUR_VPS_IP
# → stays connected with no output: the tunnel works (leave it open for D)
```

The tunnel uses port 16443 on the Mac, not 6443. Rancher Desktop's own cluster
holds 6443 there. The runner has no such clash, so the deploy workflow tunnels
on 6443.

## D. The deployer and its kubeconfig

[../cluster/bootstrap/deployer.yaml](../cluster/bootstrap/deployer.yaml)
creates three things:

- the deployer, a ServiceAccount the deploy workflow authenticates as;
- the deployer's token;
- the deployer's `cluster-admin` binding.

Then you build the deployer kubeconfig, which holds that token. The deploy
workflow logs in with it.

**1. Create the deployer (on the Mac, then on the VPS).**

```bash
scp infra/cluster/bootstrap/deployer.yaml root@YOUR_VPS_IP:/root/   # on the Mac, from the repository root
kubectl apply -f /root/deployer.yaml                     # on the VPS
```

**2. Build the deployer kubeconfig (on the VPS, as root).**

`kubectl` and `helm` read a kubeconfig to learn who you are and where the
cluster is. You already have one for yourself: `~/.kube/vps.yaml`. Yours logs
in as k3s's admin. The deployer kubeconfig logs in as `personal-site-deployer`
instead.

Run `ssh vps`. The prompt shows `root@…:~#`. Paste the **whole block at
once**, from `S=` to the final `EOF`, and press Enter. The shell keeps reading
until the closing `EOF`. So the shell treats the block as one unit:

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
| `S=personal-site-deployer-token` | Stores the token Secret's name in a variable. The next two lines stay short. |
| `TOKEN=$(… '{.data.token}' \| base64 -d)` | Reads the deployer's **login token** from that Secret. Kubernetes stores the token base64-encoded. `base64 -d` decodes it. |
| `CA=$(… '{.data.ca\.crt}')` | Reads the cluster's **CA certificate**. `kubectl` uses it to verify that it talks to the real Kubernetes API. The kubeconfig expects it base64-encoded, so the line leaves it encoded. |
| `umask 077;` | Makes the next file readable by root only (`-rw-------`). The file holds a token that works like a password. |
| `cat > … <<EOF … EOF` | Writes everything between the two `EOF`s into the file. The shell replaces `$CA` and `$TOKEN` with their values. |

Here is what the file says:

- `clusters` puts the Kubernetes API at `https://127.0.0.1:6443`, the far end
  of the tunnel, with this CA.
- `users` logs in with the deployer's token.
- `contexts` and `current-context` combine the two under the name
  `personal-site-prod`. The deploy workflow uses that name.

k3s's serving certificate includes `127.0.0.1`. So TLS verifies through the
tunnel.

The block prints **nothing**. Check what it wrote:

```bash
ls -l /root/deployer.kubeconfig                          # -rw------- 1 root root …
grep -c 'token: ey' /root/deployer.kubeconfig            # 1
kubectl --kubeconfig /root/deployer.kubeconfig get nodes # the node, Ready
```

- `ls` shows `rw-r--r--` instead of `-rw-------`? The `umask` didn't apply.
  Run `chmod 600 /root/deployer.kubeconfig`.
- `grep` prints `0`? The token came out empty. Usually the Secret didn't exist
  yet. Apply `deployer.yaml` again, wait a few seconds, and re-run the block.
- `get nodes` works on the VPS without a tunnel. There, `127.0.0.1:6443` *is*
  the Kubernetes API. The check proves that the token and the CA are right.

Don't `cat` the whole file into chats or screenshots. The `token:` line is the
deploy workflow's full admin password to the cluster.

**3. Move the deployer kubeconfig to the Mac (on the Mac).** Copy it. Then
delete both files from the VPS:

```bash
scp root@YOUR_VPS_IP:/root/deployer.kubeconfig ~/
ssh vps "rm /root/deployer.kubeconfig /root/deployer.yaml"
```

**4. Check the deployer kubeconfig through the tunnel (on the Mac).** Keep the
tunnel from C open. The deployer kubeconfig names port 6443, as the deploy
workflow uses it. For this check only, `--server` points it at the Mac's port
16443:

```bash
kubectl --kubeconfig ~/deployer.kubeconfig --server https://127.0.0.1:16443 auth can-i '*' '*'   # yes
kubectl --kubeconfig ~/deployer.kubeconfig --server https://127.0.0.1:16443 get nodes            # the VPS, Ready
```

Next, you store `~/deployer.kubeconfig` and `~/.ssh/personal-site-deploy` as
secrets of the `production` environment. They become `KUBECONFIG_DEPLOYER` and `VPS_SSH_KEY`. See
[github-secrets.md](github-secrets.md). Never commit either file. Close the
tunnel with Ctrl+C.

## E. AppArmor profile for containers (on the VPS)

### Why this section exists

Ubuntu 26.04 turns on `kernel.apparmor_restrict_unprivileged_unconfined=1` by
default. With it on, the kernel *stacks* containerd's AppArmor profile instead
of switching to it. Every container process then carries the label
`cri-containerd.apparmor.d//&unconfined`.

containerd's own profile lets container processes signal only peers labelled
exactly `cri-containerd.apparmor.d`. The stacked label doesn't match. So inside
every container, AppArmor refuses signals between processes. Postgres can't
wake its own processes, and never finishes starting. Go programs, such as
`gosu`, Grafana and Loki, hang or start slowly. The kernel log shows each
refusal:

```
apparmor="DENIED" operation="signal" profile="cri-containerd.apparmor.d" … peer="cri-containerd.apparmor.d//&unconfined"
```

containerd tracks the bug in
[containerd#14485](https://github.com/containerd/containerd/issues/14485). No
released k3s carries a fix yet. k3s `v1.36.5+k3s1` with containerd `v2.3.4`
is affected.

### How the fix works

containerd loads its profile only if no profile named
`cri-containerd.apparmor.d` is loaded yet. So you load your own copy first:
containerd's exact profile, plus two rules that also allow the stacked peer.
Everything else in AppArmor stays enforced. Ubuntu's hardening setting stays
on too.

The profile below is containerd `v2.3.4`'s template, filled in the way
containerd fills it for k3s. The two lines marked `ADDED` are the fix.

### What to do

**1. Check that the bug applies (on the VPS).**

```bash
sysctl kernel.apparmor_restrict_unprivileged_unconfined   # = 1: stacking is on
ls /etc/apparmor.d/abi/3.0                                # must exist
dmesg -T | grep 'apparmor="DENIED"' | grep -c 'operation="signal"'
```

The last command counts the refused signals. Above 0 means containers hit the
bug. On a VPS without any pods yet, it prints 0, and you apply the fix anyway.

**2. Write the profile (on the VPS, as root).** Paste the whole block, from
`cat` to the final `EOF`:

```bash
cat > /etc/apparmor.d/cri-containerd.apparmor.d <<'EOF'
# containerd v2.3.4's default container profile, as containerd generates it
# for k3s, plus the two ADDED rules. Ubuntu 26.04 stacks container labels as
# cri-containerd.apparmor.d//&unconfined, and the stock rules don't match that.
# See https://github.com/containerd/containerd/issues/14485.
# Delete this file once a k3s release ships the upstream fix.
abi <abi/3.0>,
#include <tunables/global>

profile cri-containerd.apparmor.d flags=(attach_disconnected,mediate_deleted) {
  #include <abstractions/base>

  network,
  capability,
  file,
  umount,
  # Host (privileged) processes may send signals to container processes.
  signal (receive) peer=unconfined,
  # runc may send signals to container processes.
  signal (receive) peer=runc,
  # crun may send signals to container processes.
  signal (receive) peer=crun,
  # Manager may send signals to container processes.
  signal (receive) peer=unconfined,
  # Container processes may send signals amongst themselves.
  signal (send,receive) peer=cri-containerd.apparmor.d,
  # ADDED: the same, for the stacked label Ubuntu 26.04 gives containers.
  signal (send,receive) peer=cri-containerd.apparmor.d//&unconfined,

  deny @{PROC}/* w,   # deny write for all files directly in /proc (not in a subdir)
  # deny write to files not in /proc/<number>/** or /proc/sys/**
  deny @{PROC}/{[^1-9/],[^1-9/][^0-9/],[^1-9s/][^0-9y/][^0-9s/],[^1-9/][^0-9/][^0-9/][^0-9/]*}/** w,
  deny @{PROC}/sys/[^k]** w,  # deny /proc/sys except /proc/sys/k* (effectively /proc/sys/kernel)
  deny @{PROC}/sys/kernel/{?,??,[^s][^h][^m]**} w,  # deny everything except shm* in /proc/sys/kernel/
  deny @{PROC}/sysrq-trigger rwklx,
  deny @{PROC}/kcore rwklx,

  deny mount,

  deny /sys/[^f]*/** wklx,
  deny /sys/f[^s]*/** wklx,
  deny /sys/fs/[^c]*/** wklx,
  deny /sys/fs/c[^g]*/** wklx,
  deny /sys/fs/cg[^r]*/** wklx,
  deny /sys/firmware/** rwklx,
  deny /sys/devices/virtual/powercap/** rwklx,
  deny /sys/kernel/security/** rwklx,

  # allow processes within the container to trace each other,
  # provided all other LSM and yama setting allow it.
  ptrace (trace,tracedby,read,readby) peer=cri-containerd.apparmor.d,
  # ADDED: the same, for the stacked label.
  ptrace (trace,tracedby,read,readby) peer=cri-containerd.apparmor.d//&unconfined,
}
EOF
```

The quoted `'EOF'` stops the shell from changing anything inside the block.
The `@{PROC}` and `&` characters reach the file as written.

**3. Load it (on the VPS).** `-r` replaces the profile containerd loaded:

```bash
apparmor_parser -r /etc/apparmor.d/cri-containerd.apparmor.d
grep cri-containerd /sys/kernel/security/apparmor/profiles   # cri-containerd.apparmor.d (enforce)
```

- `apparmor_parser` prints nothing on success. An error names the line it
  rejected. Paste it, and don't go on.
- Running containers switch to the new rules at once.
- At every boot, Ubuntu's `apparmor` service loads all files in
  `/etc/apparmor.d/`. It runs before k3s starts. So containerd always finds
  this profile loaded, and never loads its own.

**4. Check that signals work (on the Mac, with your tunnel open).** This starts
a throw-away pod, which sends a signal to its own child:

```bash
kubectl --context vps run sigtest --rm -i --restart=Never --image=busybox:1.37 -- \
  sh -c 'sleep 100 & p=$!; kill -TERM $p; wait $p; echo "exit=$?"'
```

It must print `exit=143` at once, then delete the pod. If it prints
`Permission denied`, the profile didn't take effect.

**5. Check the kernel log (on the VPS).** Wait a minute, then:

```bash
journalctl -k --since '-2 min' | grep -c 'apparmor="DENIED".*operation="signal"'   # 0
```

**6. Restart what started before the fix.** Pods already stuck in a hang may not
recover on their own. Postgres on a first install leaves a half-initialised
volume behind. Follow
[deploy-and-rollback.md — A failed first install](deploy-and-rollback.md#a-failed-first-install).

### Removing the fix later

Once a k3s release ships the upstream fix, and you've upgraded k3s:

1. Delete the file: `rm /etc/apparmor.d/cri-containerd.apparmor.d`.
2. Reboot the VPS: `sudo reboot`. containerd then finds no profile loaded, and
   loads its own fixed one.
3. Run step 4's `sigtest` again. It must still print `exit=143`.

## What the deploy workflow applies

The deploy workflow applies these on every deploy, in this order. Nobody runs
them by hand:

1. cert-manager, from its official Helm chart. The deploy workflow pins the
   version.
2. [../cluster/addons/](../cluster/addons/): the Let's Encrypt issuers and
   Traefik's HTTP → HTTPS redirect.
3. The `personal-site` namespace and the `ghcr-pull` Kubernetes Secret. The
   deploy workflow builds that Secret from the `GHCR_PULL_TOKEN` environment
   secret.
4. The site's Helm release.

After D, `kubectl get ns` on the VPS shows no `cert-manager` or
`personal-site` namespace. The first run of the deploy workflow creates both.

## Firewall

Port 6443, the Kubernetes API, must never be reachable from the internet. The
tunnel is the only way in. On the VPS, `ufw status verbose` should print:

```
Default: deny (incoming), allow (outgoing), deny (routed)

22/tcp (OpenSSH)   ALLOW IN   Anywhere
80/tcp             ALLOW IN   Anywhere
443/tcp            ALLOW IN   Anywhere
Anywhere           ALLOW IN   10.42.0.0/16     # k3s pod network
Anywhere           ALLOW IN   10.43.0.0/16     # k3s service network
(and the same three ports for v6)
```

Step 2 of [ssh-connection.md](ssh-connection.md) sets up these rules.
Hostinger's own firewall sits in front of `ufw`. You find it in hPanel under
*VPS → Security → Firewall*. If you enable it, it must allow 22, 80 and 443. It
must not allow 6443.

Check from the Mac. This command must time out, or the VPS must refuse it:

```bash
nc -vz -w 5 YOUR_VPS_IP 6443
```

`ufw` doesn't filter ports that Kubernetes exposes itself, such as NodePort
and `hostPort`. The chart's Services are all internal. Everything public goes
through Traefik on 80 and 443. Keep it that way.

## Certificates

cert-manager renews the certificate about 30 days before it expires. It sends
no email either way. To check the certificate:

```bash
kubectl get certificate -n personal-site                      # READY True, and when it renews
kubectl describe certificate personal-site-tls -n personal-site   # the reason, if not Ready
```

While you debug issuance, set the Ingress annotation in
[../helm/personal-site/values-prod.yaml](../helm/personal-site/values-prod.yaml)
to `letsencrypt-staging`. Let's Encrypt doesn't count failed staging attempts
against its production rate limits. Once issuance works, set the annotation
back to `letsencrypt-prod`.

## Rotating the deployer token

1. On the VPS, run
   `kubectl -n kube-system delete secret personal-site-deployer-token`. The
   old token stops working the moment you delete its Secret.
2. Copy and apply `deployer.yaml` again, as in D.
3. Rebuild the deployer kubeconfig, as in D.
4. Replace the `KUBECONFIG_DEPLOYER` environment secret.

## Rebuilding the VPS

If someone compromises the VPS, or you lose it:

1. Reinstall the OS in hPanel, and install k3s.
2. Set up access and the firewall: [ssh-connection.md](ssh-connection.md).
   That includes turning off SSH password login.
3. Run A–E above. The reinstall changes the SSH host key. So you must replace
   the `VPS_KNOWN_HOSTS` environment secret. Replace `KUBECONFIG_DEPLOYER` with
   the new deployer kubeconfig. If the deploy key was exposed, replace
   `VPS_SSH_KEY` with a new deploy key.
4. Run the deploy workflow: *Actions → deploy → Run workflow*. It installs
   everything in
   [What the deploy workflow applies](#what-the-deploy-workflow-applies).

The database comes back empty. No backups exist yet.
