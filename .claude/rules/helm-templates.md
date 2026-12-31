# Helm Templates

These rules bind every file in
[infra/helm/personal-site/templates/](../../infra/helm/personal-site/templates/).

## Keep the line break after `---`

`-}}` removes the line break after a tag, and `{{-` removes the one before it.
When both sides trim, `---` and `apiVersion` land on one line. The render then
fails with `invalid Yaml document separator`.

A comment between `---` and `apiVersion` starts with `{{- /*` and ends with
`*/}}`, without the dash:

```yaml
# right
---
{{- /*
Why this Secret exists.
*/}}
apiVersion: v1

# wrong: renders "---apiVersion: v1"
---
{{- /*
Why this Secret exists.
*/ -}}
apiVersion: v1
```

If more tags follow the comment, the last tag before `apiVersion` ends with
`}}`. At the top of a file, before any `---`, `-}}` is safe.

## Every chart change ends with a lint

Name `make local-lint` for the user to run before the commit. The build checks
the chart only after a push to `main`.

For the full procedure, see
[skills/helm-chart/SKILL.md](../skills/helm-chart/SKILL.md).
