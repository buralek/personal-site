# Task Planning

Every non-trivial task gets a written plan in `.claude/plans/` **before** any
code is written. "Non-trivial" means anything beyond a single obvious edit —
a new feature, a page, an endpoint, a refactor spanning more than one file, or
anything the user framed as an issue.

Follow [skills/task-planning/SKILL.md](../skills/task-planning/SKILL.md) for the
procedure and file templates. When the user types `/task-planning`, invoke the
Skill tool with `skill: "task-planning"` before doing anything else.

## Finding an existing plan

`.claude/plans/` is the **only** place plans live. Whenever the user mentions
"the plan", a plan file, an issue number, a step, or asks why something was
built the way it was — start by listing `.claude/plans/` and reading the folder
whose name matches the issue number or topic. Do this before grepping the
codebase or asking the user where the plan is.

- Plans are gitignored, so `git log`, `git grep`, and searches over tracked
  files will never surface them. An empty search result is not evidence that
  no plan exists — only `ls .claude/plans/` is.
- Read `plan-v1.md` (or the highest `plan-vN.md`) first for scope and
  decisions, then the step files for detail. Check superseded versions too when
  the question is *why* an approach changed.
- If the user names an issue with no matching folder, say so and offer to
  create the plan rather than proceeding without one.

## Layout

```
.claude/plans/issue-<number>-<kebab-description>/
  plan-v1.md                     # required — high-level plan, always v1 first
  original-design/               # optional — mocks, screenshots, provided sources
  fe-implementation-plans/       # optional — per-step files, one step per file
    step-1-<kebab-description>.md
  be-implementation-plans/       # optional — same, for backend work
```

- The folder name always starts with `issue-<number>-`. With no issue number,
  use `no-issue-<kebab-description>` (mirrors the commit-message convention).
- `plan-v1.md` is **required** and holds only the high-level plan, in the
  sections below. Implementation detail belongs in step files, not here.
- Step subfolders are **optional** — add them when the work is large enough
  that steps need their own detail, or when it spans frontend and backend.
  Small tasks can stop at `plan-v1.md`.
- Group step files by area only when the plan spans areas. A single-area plan
  can use one `implementation-plans/` folder.

## Sections of a plan file

Every plan file (`plan-vN.md`, `<n>-<topic>-plan-vN.md`) has these sections,
in this order:

1. **Goal** — what the change achieves, stated as outcomes.
2. **High level design** — how the parts fit together: layers, data flow,
   the file tree the change produces.
3. **Open questions** — what the source material does not answer. Mark each
   settled question `✅ Solved` and write its answer beside it. Never delete
   a solved question.
4. **Decisions** — numbered. Each states the choice and its reason.
5. **Steps** — ordered by the TDD principle below.
6. **Manual tests** — what the user runs and checks to confirm the change.
7. **Out of scope** — what the change deliberately leaves out.

### Step order follows TDD

1. Write the business logic first. Its helpers exist only as interfaces or
   empty methods. An interface the application injects gets an
   implementation with empty methods, so the application still starts.
2. Then implement the helpers, one step each.
3. Every step writes the tests for its own code. No step exists only to
   write tests.
4. After every step, the project compiles and the whole test suite passes.

### Step format

Each step opens with its name in bold. Its details follow as sub-bullets.
A short qualifier may follow the name, outside the bold.

```markdown
1. **Domain business logic**
   - `Project` and `ProjectState`.
2. **Persistence helper**, which implements the port:
   - `V3__create_projects.sql`: table and seed.
```

## Versioning

**Edit the latest `plan-vN.md` or step file in place.** This is the default for
every change — typos, status updates, and material changes to scope or approach
alike. Revising the current version keeps one file answering "what are we
building", instead of a reader having to diff two files to find out.

**Create a new version only when the user asks for one.** Preserving an earlier
approach as a record of what was tried and why it was replaced is sometimes
worth a file of its own — but that is the user's call, not Claude's. Never spin
up a `plan-v2.md` unprompted, and never make one a precondition for a change the
user has already asked for.

When the user does request a new version:

- Write it beside the old file — `plan-v2.md`,
  `step-5-v2-<kebab-description>.md` — never over it.
- Mark the superseded file `**Status:** Superseded by <new file>` at the top.
- Leave the superseded file's content otherwise untouched. That file exists to
  record the earlier approach; rewriting it defeats the reason it was kept.

## `.claude/plans/` is gitignored

It exists only on the machine that wrote it (see
[.gitignore](../../.gitignore)). Consequences:

- Never reference a plan file from source code — see
  [no-planning-refs-in-code.md](no-planning-refs-in-code.md).
- A plan is scratch context for the work, not project documentation. Anything
  that must outlive the task belongs in committed files (`CLAUDE.md`, a rule, a
  skill, or a code comment).