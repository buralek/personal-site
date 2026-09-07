# graphify
- **graphify** (`.claude/skills/graphify/SKILL.md`) - any input to knowledge graph. Trigger: `/graphify`
  When the user types `/graphify`, invoke the Skill tool with `skill: "graphify"` before doing anything else.

## Always run from the repo root

Prefix every `graphify` command (`update`, `query`, `path`, `explain`, etc.)
with an explicit `cd` to the repo root, in the same invocation:

```bash
cd "$(git rev-parse --show-toplevel)" && graphify update .
```

Never rely on the shell's inherited working directory. It persists between
commands, so an earlier `cd` into `frontend/` or a plan folder silently decides
where the next `graphify` lands. Graphify anchors a new graph wherever it's
invoked, marked by a `.graphify_root` file — off-root that means a second,
independent `graphify-out/` scoped to just that subtree instead of the single
project-wide graph. A stray `graphify-out/` outside the repo root gets deleted
rather than committed or merged — by absolute path, for the same reason: a
relative `rm -rf` from an inherited working directory exits 0 having deleted
nothing.

## What to commit from `graphify-out/`

Treat `graphify-out/` as a mixed directory: some files are shared team
infrastructure, others are local build cache. Only the former belong in git.

**Commit** (shared structural index — regenerate via `graphify update .`,
then commit the diff):
- `graph.json` — the graph itself.
- `GRAPH_REPORT.md` — the human-readable summary.
- `graph.html` — the interactive viewer.
- `.graphify_labels.json` — LLM-derived community labels referenced by the
  report and viewer. Keep this committed alongside the three files above,
  not ignored — if it's missing on a fresh clone, a later `graphify
  query`/`explain` can relabel communities differently than what's already
  baked into the committed report, silently drifting the two apart.

**Ignore** (local/derived, no shared value — already covered in
[.gitignore](../../.gitignore)):
- `cache/` — AST/semantic extraction cache.
- `manifest.json` — per-file `mtime` + hash used to skip unchanged files on
  the next `graphify update`. `mtime` isn't preserved by git, so this file
  is stale on every fresh checkout; committing it has no benefit, only
  diff noise.
- `cost.json` — local token-spend log from LLM-assisted extraction.
- `graphify-out/YYYY-MM-DD/` — dated backup snapshots that `graphify
  update` writes before overwriting the curated graph (one new folder per
  extraction day). Pure scratch history, not shared infra.

After running `graphify update .`, only stage `graph.json`, `GRAPH_REPORT.md`,
`graph.html`, and `.graphify_labels.json` if they changed — the rest should
never show up in `git status` once ignored correctly.
