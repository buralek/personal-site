# No Planning-Doc References in Source Code

Never reference `.claude/plans/`, a plan filename (`plan.md`, step files),
an issue/ticket number, or any other planning artifact from a source code
comment.

**Why**: `.claude/plans/` is gitignored (see [.gitignore](../../.gitignore)) —
it exists only on the machine that wrote it. A comment pointing at
`plan.md`'s "Source-of-truth gap" or similar is a dead reference for
anyone else who clones the repo, and it rots the moment the plan is deleted
or archived, which is expected to happen once the work ships.

**How to apply**: if a comment needs to explain *why* code looks the way it
does (a gap in design source, a deliberate simplification, a workaround),
state the reason itself directly in the comment — don't point elsewhere for
it.

```css
/* wrong — dead link once .claude/plans/ is gone */
/* No design source exists for this page (see plan.md's "Source-of-truth gap") */

/* right — the reason stands on its own */
/* No design mock exists for this page yet; reuses the shared chassis styling. */
```

This applies to all source files (`.ts`, `.html`, `.css`, `.java`, etc.).
It does not apply to `.md` files under `.claude/` itself (plans, rules,
skills), which are allowed to cross-reference each other per
[claude-conventions.md](claude-conventions.md).