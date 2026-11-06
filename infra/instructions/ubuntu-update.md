# Updating Ubuntu on the VPS

When you log in, Ubuntu reports pending updates. For example:

```
8 updates can be applied immediately.
5 of these updates are standard security updates.
```

This runbook shows how you install them. You run every command on the VPS,
after `ssh vps`. See [ssh-connection.md](ssh-connection.md).

## Step 1: Install the updates

```bash
sudo apt update             # refresh the package lists
apt list --upgradable       # see what's going to change
sudo apt upgrade            # install the updates (answer Y)
```

**A blue screen may ask about a modified config file.** Most often, the file is
`sshd_config`. Choose **"keep the local version currently installed"**. The
package maintainer's version can undo your SSH settings. You could then lock
yourself out.

## Step 2: Check whether the VPS needs a reboot

```bash
[ -f /var/run/reboot-required ] && cat /var/run/reboot-required.pkgs
```

- **The command prints nothing:** you're done. The VPS needs no reboot.
- **The command lists packages,** usually a new kernel: reboot the VPS. Pick a
  time when a minute of downtime is fine.

  ```bash
  sudo reboot
  ```

  The reboot drops your SSH session. k3s starts on its own when the VPS comes
  back. The pods restart with k3s. So the site returns by itself within a
  minute or two. Check from the Mac:

  ```bash
  ssh vps "sudo k3s kubectl get nodes"     # the node shows Ready
  ```

  If your `ssh -N vps-k8s` tunnel was open, start it again.

## Things to know

- **`apt` doesn't update k3s.** k3s's own script installed k3s, not Ubuntu's
  packages. So `apt upgrade` leaves Kubernetes alone. You upgrade k3s in a
  separate, deliberate step.
- **Ubuntu may already install security updates automatically.** Ubuntu server
  images usually ship with `unattended-upgrades`. It installs security fixes
  daily. To check:

  ```bash
  systemctl is-enabled unattended-upgrades
  ```

  `enabled` means security patches already arrive on their own. Kernel updates
  that `unattended-upgrades` installs still wait for a reboot. So check
  `/var/run/reboot-required` now and then, as in step 2.
- **The "ESM Apps" message advertises Ubuntu Pro.** Ubuntu Pro extends security
  updates to more packages. Canonical offers it free for personal use on a few
  machines. The base system gets its security updates without Ubuntu Pro. So
  this VPS doesn't need it. To enable it anyway, get a free token from
  ubuntu.com/pro. Then run `sudo pro attach` with that token.
