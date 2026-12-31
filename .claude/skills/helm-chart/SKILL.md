---
name: helm-chart
description: >
  Change the Helm chart in infra/helm/personal-site/. Use this skill whenever a
  task adds or edits a template, a Secret, a ConfigMap, a Deployment or a values
  file, or when a Helm lint, render or deploy fails. Trigger even when the user
  only says "add a secret", "add an env variable" or "the build fails on YAML"
  without mentioning Helm.
---

# Changing the Helm Chart

This skill is the *procedure*. Two rules hold the constraints:

- [rules/helm-templates.md](../../rules/helm-templates.md): whitespace and lint.
- [rules/env-variables.md](../../rules/env-variables.md): where a backend
  variable's value lives, and which files change with it.

## Procedure

1. **Read the whole template first.** Copy the shape of a neighbouring object
   only after checking its trim markers.
2. **Make the change.** For a backend variable, follow the checklist in
   [rules/env-variables.md](../../rules/env-variables.md).
3. **Check each `---` you touched.** Find the last tag between it and
   `apiVersion`. That tag must end with `}}`, not `-}}`:

   ```bash
   grep -n -A8 '^---' infra/helm/personal-site/templates/<file>.yaml
   ```

4. **Name the commands for the user to run**, per
   [rules/manual-verification.md](../../rules/manual-verification.md):

   ```bash
   make local-lint       # must report "0 chart(s) failed"
   make local-template   # prints the manifests, secrets included
   ```

   Both use the local values. For a change in `values-prod.yaml`, name the
   `render-prod` commands from
   [build.yml](../../../.github/workflows/build.yml) too.

## Reading a failure

| Message | Cause |
| --- | --- |
| `invalid Yaml document separator: apiVersion: v1` | A tag after `---` ends with `-}}`. |
| `<key> is required` | An env file or a secrets file lacks that key. |
| `destination for … is a table. Ignoring non-table value` | A warning from a dependency chart. It doesn't fail the build. |
