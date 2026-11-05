# Reaching the VPS cluster from the Mac

`kubectl` on the Mac talks to the k3s cluster on the VPS through an SSH
tunnel. The Kubernetes API port (6443) is never open to the internet; SSH
carries the traffic instead.

Run each command on the machine named in its heading. Replace `YOUR_VPS_IP`
with the server's IP address, and `root` with your VPS username if you log in
as someone else.

**Local port:** Rancher Desktop's local cluster already uses port 6443 on the
Mac, so the tunnel uses **16443** on the Mac instead.

This is personal admin access. The deploy workflow doesn't use it: it opens
its own tunnel as the `deploy` user, with its own credentials.

## Step 1: Check the cluster (on the VPS)

```bash
ssh root@YOUR_VPS_IP
sudo k3s kubectl get nodes
```

The node should show `Ready`. Type `exit` to go back to the Mac.

## Step 2: Make sure port 6443 isn't open to the internet (on the VPS)

The tunnel only protects anything if the API port is closed to everyone else.
Check the firewall:

```bash
sudo ufw status
```

If it says `inactive`, set it up. Run these in this exact order: allowing SSH
first keeps you from locking yourself out.

```bash
sudo ufw allow OpenSSH
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw allow from 10.42.0.0/16 to any   # k3s pod network
sudo ufw allow from 10.43.0.0/16 to any   # k3s service network
sudo ufw default deny incoming
sudo ufw enable
sudo ufw status
```

6443 must not appear in the list. Also check Hostinger's firewall in hPanel
(*VPS → Security → Firewall*): if it has rules, make sure 6443 isn't allowed.

## Step 3: Create SSH shortcuts (on the Mac)

Open your SSH config:

```bash
mkdir -p ~/.ssh && touch ~/.ssh/config && chmod 600 ~/.ssh/config
open -e ~/.ssh/config
```

Add the following and save:

```
Host vps
    HostName YOUR_VPS_IP
    User root
    IdentityFile ~/.ssh/id_ed25519

Host vps-k8s
    HostName YOUR_VPS_IP
    User root
    IdentityFile ~/.ssh/id_ed25519
    LocalForward 16443 127.0.0.1:6443
    ServerAliveInterval 30
    ServerAliveCountMax 3
    ExitOnForwardFailure yes
```

- `vps` is for normal logins: `ssh vps`.
- `vps-k8s` is only for the tunnel. It forwards port 16443 on the Mac to port
  6443 on the VPS.
- If your key file has a different name, change `IdentityFile`.

## Step 4: Copy the kubeconfig from the VPS (on the Mac)

```bash
mkdir -p ~/.kube
ssh vps "sudo cat /etc/rancher/k3s/k3s.yaml" > ~/.kube/vps.yaml
chmod 600 ~/.kube/vps.yaml
```

## Step 5: Point it at the tunnel (on the Mac)

Change the port to the tunnel's and rename `default` to `vps`:

```bash
sed -i '' \
  -e 's#https://127.0.0.1:6443#https://127.0.0.1:16443#' \
  -e 's/: default$/: vps/' \
  ~/.kube/vps.yaml
```

Check it:

```bash
grep -E 'server:|name:|cluster:|user:|current-context:' ~/.kube/vps.yaml
```

You should see `server: https://127.0.0.1:16443` and `vps` everywhere that
used to say `default`. The long `certificate-authority-data` and
`client-key-data` lines are left out of that output on purpose.

## Step 6: Merge it into your main kubeconfig (on the Mac)

Run these one at a time.

1. Back up your current config:

   ```bash
   cp ~/.kube/config ~/.kube/config.backup
   ```

   `No such file or directory` means you have no config yet, so there's
   nothing to back up. Go on to the next command.

2. Merge both files into a temporary file:

   ```bash
   KUBECONFIG=~/.kube/config:~/.kube/vps.yaml kubectl config view --flatten > /tmp/kubeconfig-merged
   ```

   Write to a temporary file, never straight to `~/.kube/config`: the shell
   empties the target before `kubectl` reads it, and your existing contexts
   would be lost.

3. Check the merged file before using it:

   ```bash
   kubectl config get-contexts --kubeconfig /tmp/kubeconfig-merged
   ```

   You should see both `rancher-desktop` and `vps`. If you don't, stop here:
   your current config is still untouched.

4. Replace your config with the merged one:

   ```bash
   mv /tmp/kubeconfig-merged ~/.kube/config
   ```

5. Make it readable only by you:

   ```bash
   chmod 600 ~/.kube/config
   ```

6. Confirm the result:

   ```bash
   kubectl config get-contexts
   ```

If something goes wrong later, restore the backup:
`cp ~/.kube/config.backup ~/.kube/config`.

If you get `kubectl: command not found`, open Rancher Desktop → *Preferences →
Application → Environment* and choose to update your shell's PATH
automatically, then open a new terminal window.

## Step 7: Start the tunnel (on the Mac)

In a separate terminal window:

```bash
ssh -N vps-k8s
```

It shows no output and looks like it's hanging: that means it's working.
Leave the window open while you use the cluster, and press Ctrl+C to close
the tunnel.

`-N` tells SSH not to run any command on the server, so you get no shell; it
only keeps the connection and the port forwarding open. Without it, `ssh
vps-k8s` would also log you in and give you a prompt, where an accidental
`exit` closes the tunnel without you noticing.

Related flags:

- `-f` sends SSH to the background after connecting: `ssh -f -N vps-k8s` is a
  background tunnel.
- `-L 16443:127.0.0.1:6443` sets up the forwarding on the command line. The
  `LocalForward` line in `~/.ssh/config` does the same, so you don't type it.

## Step 8: Test it (in your normal terminal, on the Mac)

```bash
kubectl --context vps get nodes
```

The VPS node should show `Ready`.

## Step 9: Switch clusters in Rancher Desktop

Click the Rancher Desktop icon in the macOS menu bar, open *Kubernetes
Contexts*, and choose `vps`. Plain `kubectl` commands now go to the VPS:

```bash
kubectl get nodes
kubectl get pods -A
```

To work with the local cluster again, choose `rancher-desktop` in the same
menu. The repo's `make local-*` targets always name the `rancher-desktop`
context themselves, so they never reach the VPS whichever one is selected.

Always check which cluster you're on before running anything destructive:

```bash
kubectl config current-context
```

## Daily routine

1. Open a terminal and run `ssh -N vps-k8s`.
2. Pick `vps` in the Rancher Desktop menu (or pass `--context vps`).
3. Work with `kubectl`.
4. Press Ctrl+C in the tunnel window when you're done.

To avoid keeping a window open, run the tunnel in the background with
`ssh -f -N vps-k8s` and stop it with `pkill -f "ssh -f -N vps-k8s"`. For a
tunnel that reconnects by itself after the Mac sleeps, install `autossh`
(`brew install autossh`) and run `autossh -M 0 -f -N vps-k8s`.

## Troubleshooting

| Error | Cause and fix |
| --- | --- |
| `connection refused` on `127.0.0.1:16443` | The tunnel isn't running. Start `ssh -N vps-k8s`. |
| `bind: Address already in use` | Something already uses 16443, probably an old tunnel. Find it with `lsof -i :16443` and stop it, or pick another port in both `~/.ssh/config` and `~/.kube/vps.yaml`. |
| `x509: certificate is valid for ...` | The `server:` line must use `127.0.0.1`, not the VPS IP. |
| Context switched back to `rancher-desktop` on its own | Rancher Desktop sometimes resets the context when it starts. Pick `vps` again in the menu. |
| Tunnel dies after the Mac sleeps | Restart it, or use `autossh`. |

## Keep these files private

`~/.kube/vps.yaml` and `~/.kube/config` hold the cluster's admin credentials:
anyone with them and a tunnel has full control of the cluster. They live only
in your home directory. Never copy them into this repository or paste them
anywhere.
