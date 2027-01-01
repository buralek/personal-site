# Reaching the VPS cluster from the Mac

`kubectl` on the Mac talks to the k3s cluster on the VPS through an SSH
tunnel. Port 6443, the Kubernetes API, is never open to the internet. SSH
carries the traffic instead.

You run each command on the machine its heading names. Replace `YOUR_VPS_IP`
with the VPS's IP address. If you log in as a user other than `root`, replace
`root` with that username.

**Local port:** Rancher Desktop's local cluster already uses port 6443 on the
Mac. So the tunnel uses port **16443** on the Mac instead.

This tunnel gives you personal admin access. The deploy workflow doesn't use
it. The deploy workflow opens its own tunnel as the `deploy` user, with its
own credentials.

## Step 1: Check the cluster (on the VPS)

```bash
ssh root@YOUR_VPS_IP
sudo k3s kubectl get nodes
```

The node should show `Ready`. Type `exit` to go back to the Mac.

## Step 2: Make sure port 6443 isn't open to the internet (on the VPS)

The tunnel protects the Kubernetes API only if the firewall closes port 6443
to everyone else. Check the firewall:

```bash
sudo ufw status
```

If `ufw` says `inactive`, set it up. Run these commands in this exact order.
You allow SSH first, so you don't lock yourself out.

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

Port 6443 must not appear in the list. Also check Hostinger's firewall in
hPanel, under *VPS → Security → Firewall*. If it has rules, make sure none
allows port 6443.

## Step 3: Create SSH shortcuts (on the Mac)

Open your SSH config:

```bash
mkdir -p ~/.ssh && touch ~/.ssh/config && chmod 600 ~/.ssh/config
open -e ~/.ssh/config
```

Add the following, and save:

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

- You use `vps` for normal logins: `ssh vps`.
- You use `vps-k8s` only for the tunnel. It forwards port 16443 on the Mac to
  port 6443 on the VPS.
- If your key file has a different name, change `IdentityFile`.

### Turn off SSH password login

Port 22 is open to the internet, and bots guess passwords there. You and the
deploy workflow both log in with keys. So the VPS accepts keys only.

1. Run `ssh vps`. It must log you in with your key, without a password prompt.
   Keep this window open until 4 works.
2. On the VPS, as root, write the setting and check it:

   ```bash
   printf 'PasswordAuthentication no\nKbdInteractiveAuthentication no\nPermitRootLogin prohibit-password\n' > /etc/ssh/sshd_config.d/00-keys-only.conf
   sshd -t && sshd -T | grep -E '^(passwordauthentication|permitrootlogin)'
   ```

   It must show `passwordauthentication no`. `permitrootlogin` must show
   `prohibit-password` or `without-password`. The name starts with `00` because
   SSH uses the first value it reads.
3. Apply it:

   ```bash
   systemctl reload ssh
   ```

4. In a new terminal on the Mac, run `ssh vps`. It must still log you in. If it
   doesn't, go back to the open window. Delete the file there, and reload again.
5. On the Mac, check that the VPS offers no password login:

   ```bash
   ssh -o PreferredAuthentications=none vps
   ```

   It must answer `Permission denied (publickey)`. The word `password` must not
   appear.

## Step 4: Copy the admin kubeconfig from the VPS (on the Mac)

The admin kubeconfig is k3s's own kubeconfig. It logs in as the cluster admin.

```bash
mkdir -p ~/.kube
ssh vps "sudo cat /etc/rancher/k3s/k3s.yaml" > ~/.kube/vps.yaml
chmod 600 ~/.kube/vps.yaml
```

## Step 5: Point the admin kubeconfig at the tunnel (on the Mac)

This command changes the port to the tunnel's port. It also renames `default`
to `vps`:

```bash
sed -i '' \
  -e 's#https://127.0.0.1:6443#https://127.0.0.1:16443#' \
  -e 's/: default$/: vps/' \
  ~/.kube/vps.yaml
```

Check the result:

```bash
grep -E 'server:|name:|cluster:|user:|current-context:' ~/.kube/vps.yaml
```

You should see `server: https://127.0.0.1:16443`. Every line that said
`default` should now say `vps`. The `grep` leaves out the long
`certificate-authority-data` and `client-key-data` lines on purpose.

## Step 6: Merge the admin kubeconfig into your main kubeconfig (on the Mac)

Your main kubeconfig is `~/.kube/config`. Run these commands one at a time.

1. Back up your main kubeconfig:

   ```bash
   cp ~/.kube/config ~/.kube/config.backup
   ```

   `No such file or directory` means you have no main kubeconfig yet. Then you
   have nothing to back up. Go on to the next command.

2. Merge both files into a temporary file:

   ```bash
   KUBECONFIG=~/.kube/config:~/.kube/vps.yaml kubectl config view --flatten > /tmp/kubeconfig-merged
   ```

   Always write to a temporary file, never straight to `~/.kube/config`. The
   shell empties the target file before `kubectl` reads it. You would lose
   your existing contexts.

3. Check the merged file before you use it:

   ```bash
   kubectl config get-contexts --kubeconfig /tmp/kubeconfig-merged
   ```

   You should see both `rancher-desktop` and `vps`. If you don't, stop here.
   Your main kubeconfig is still untouched.

4. Replace your main kubeconfig with the merged file:

   ```bash
   mv /tmp/kubeconfig-merged ~/.kube/config
   ```

5. Make your main kubeconfig readable only by you:

   ```bash
   chmod 600 ~/.kube/config
   ```

6. Confirm the result:

   ```bash
   kubectl config get-contexts
   ```

If something goes wrong later, restore the backup:
`cp ~/.kube/config.backup ~/.kube/config`.

If you get `kubectl: command not found`, open Rancher Desktop → *Preferences
→ Application → Environment*. Choose to update your shell's PATH
automatically. Then open a new terminal window.

## Step 7: Start the tunnel (on the Mac)

In a separate terminal window, run:

```bash
ssh -N vps-k8s
```

The command shows no output and seems to hang. That means the tunnel works.
Leave the window open while you use the cluster. Press Ctrl+C to close the
tunnel.

`-N` tells SSH to run no command on the VPS. So you get no shell. SSH only
keeps the connection and the port forwarding open. Without `-N`, `ssh vps-k8s`
would also log you in and give you a prompt. An accidental `exit` there would
close the tunnel without you noticing.

Related flags:

- `-f` sends SSH to the background after it connects. `ssh -f -N vps-k8s`
  runs the tunnel in the background.
- `-L 16443:127.0.0.1:6443` sets up the forwarding on the command line. The
  `LocalForward` line in `~/.ssh/config` does the same. So you don't have to
  type it.

## Step 8: Test the tunnel (in your normal terminal, on the Mac)

```bash
kubectl --context vps get nodes
```

The VPS node should show `Ready`.

## Step 9: Switch clusters in Rancher Desktop

Click the Rancher Desktop icon in the macOS menu bar. Open *Kubernetes
Contexts*, and choose `vps`. Plain `kubectl` commands now go to the VPS:

```bash
kubectl get nodes
kubectl get pods -A
```

To work with the local cluster again, choose `rancher-desktop` in the same
menu. The repository's `make local-*` targets always name the
`rancher-desktop` context themselves. So they never reach the VPS, whichever
context you select.

Before you run anything destructive, check which cluster you're on:

```bash
kubectl config current-context
```

## Daily routine

1. Open a terminal and run `ssh -N vps-k8s`.
2. Pick `vps` in the Rancher Desktop menu, or pass `--context vps`.
3. Work with `kubectl`.
4. When you're done, press Ctrl+C in the tunnel window.

You can run the tunnel in the background instead of keeping a window open.
Start it with `ssh -f -N vps-k8s`. Stop it with
`pkill -f "ssh -f -N vps-k8s"`.

For a tunnel that reconnects after the Mac sleeps, use `autossh`. Install it
with `brew install autossh`. Then run `autossh -M 0 -f -N vps-k8s`.

## Troubleshooting

| Error | Cause and fix |
| --- | --- |
| `connection refused` on `127.0.0.1:16443` | The tunnel isn't running. Start `ssh -N vps-k8s`. |
| `bind: Address already in use` | Something already uses port 16443, probably an old tunnel. Find it with `lsof -i :16443` and stop it. Or pick another port in both `~/.ssh/config` and `~/.kube/vps.yaml`. |
| `x509: certificate is valid for ...` | The `server:` line must use `127.0.0.1`, not the VPS's IP. |
| The context switched back to `rancher-desktop` on its own | Rancher Desktop sometimes resets the context when it starts. Pick `vps` again in the menu. |
| The tunnel dies after the Mac sleeps | Restart the tunnel, or use `autossh`. |

## Keep these files private

`~/.kube/vps.yaml` and `~/.kube/config` hold the cluster's admin credentials.
Anyone with these files and a tunnel controls the cluster fully. Keep them only
in your home directory. Never copy them into this repository. Never paste them
anywhere.
