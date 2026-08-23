---
description: Conventions for maintaining Claude configuration (rules, skills, and .md files) across this project.
---

# Claude Configuration Conventions

## Rules vs Skills

**Rules** live in `.claude/rules/` and are always active — they encode hard constraints and conventions that apply unconditionally to every task. Keep them short and imperative. A rule is right for something where violating it would always be wrong regardless of context.

**Skills** live in `.claude/skills/` and are loaded on demand when a specific task triggers them. A skill should contain either a **procedure** (step-by-step instructions for a task) or a **reference** (patterns and examples to consult while doing the task). Skills may link to related rules or other skills, but should not repeat their content.

When deciding where something belongs:
- Constraints and conventions → rule
- How-to workflows and code patterns → skill

## Rules state the current state

A rule says what is true now. It is read at the moment someone needs to place a file or make a call — not to learn how the decision was reached.

- **No rejected alternatives.** Never "we chose X rather than Y because Y…". State what to do.
- **No history.** When something changes, change the rule. Delete the superseded passage — don't annotate it, don't keep it as a record of what was agreed before.
- **A *why* earns its place only when it changes what someone types.** State the consequence of a test that would otherwise look arbitrary; drop the rest.
- **Don't let a rule grow because something changed.** Additions are paid for by deletions.

The reasoning is not lost — it belongs in the step file under `.claude/plans/` (see [planning.md](planning.md)), which is where a questioned decision gets re-read.

## Links in Markdown files

Always use relative markdown links when referencing other files from within `.md` files — never bare paths in backticks or plain text. This keeps references navigable and makes broken links detectable.

```markdown
<!-- correct -->
See [rules/java-unit.md](../../rules/java-unit.md) for naming conventions.

<!-- wrong -->
See `.claude/rules/java-unit.md` for naming conventions.
```

## `frontend/.claude/skills/angular-skills/` is a git submodule

Never edit files inside `frontend/.claude/skills/angular-skills/` directly. It is managed as a git submodule pointing to an external repository. To update it, run:

```bash
git submodule update --remote frontend/.claude/skills/angular-skills
```

Skills and rules in this project may **link to** files inside the submodule, but must never modify them.