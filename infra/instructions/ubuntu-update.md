# Updating Ubuntu on the VPS

When you log in, Ubuntu reports pending updates, for example:

```
8 updates can be applied immediately.
5 of these updates are standard security updates.
```

This is how to install them. Run everything on the VPS, after `ssh vps`
(see [ssh-connection.md](ssh-connection.md)).

## Step 1: Install the updates

```bash
sudo apt update             # refresh the package lists
apt list --upgradable       # see what's going to change
sudo apt upgrade            # install the updates (answer Y)
```

**If a blue screen asks about a modified config file** (most often
`sshd_config`), choose **"keep the local version currently installed"**.
Taking the package maintainer's version can undo your SSH settings and lock
you out.

## Step 2: Check whether a reboot is needed

```bash
[ -f /var/run/reboot-required ] && cat /var/run/reboot-required.pkgs
```

- **Prints nothing:** you're done. No restart needed.
- **Lists packages** (usually a new kernel): reboot when a minute of downtime
  is fine:

  ```bash
  sudo reboot
  ```

  The SSH session drops. k3s starts on its own when the VPS comes back, and
  the pods restart with it, so the site returns by itself within a minute or
  two. Check from the Mac:

  ```bash
  ssh vps "sudo k3s kubectl get nodes"     # the node shows Ready
  ```

  If your `ssh -N vps-k8s` tunnel was open, start it again.

## Things to know

- **`apt` doesn't update k3s.** k3s was installed by its own script, not from
  Ubuntu's packages, so `apt upgrade` leaves Kubernetes alone. Upgrading k3s
  is a separate, deliberate step.
- **Security updates may already install automatically.** Ubuntu server
  images usually ship with `unattended-upgrades`, which installs security
  fixes daily. To check:

  ```bash
  systemctl is-enabled unattended-upgrades
  ```

  `enabled` means security patches already arrive on their own. Kernel
  updates installed that way still wait for a reboot, so check
  `/var/run/reboot-required` (step 2) now and then.
- **The "ESM Apps" message is an advert for Ubuntu Pro.** It extends security
  updates to more packages and is free for personal use on a few machines.
  The base system's security updates come without it, so this VPS doesn't
  need it. To enable it anyway: `sudo pro attach` with a free token from
  ubuntu.com/pro.
