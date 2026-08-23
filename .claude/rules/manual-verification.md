# Verification Level

The user runs and reads verification output. How much of it Claude may run
instead is set by a **verification level**, which defaults to 1.

The reason is not caution about side effects — most of these commands are
harmless to run. It is that the user wants to see the output themselves,
because reading it firsthand is how they stay fluent in what the codebase is
actually doing. Claude running a command and reporting a summary takes that
away, however accurate the summary is. Every level above 1 trades some of that
away deliberately.

## The levels

| Level | Adds                                                        |
| ----- | ----------------------------------------------------------- |
| **1** | Nothing. Claude runs no verification at all. **Default.**    |
| **2** | IDE diagnostics on changed files                             |
| **3** | + the specs the change touched                               |
| **4** | + the whole test suite                                       |
| **5** | + the build and the format check                             |

Each level includes every level below it.

**Level 2 — IDE diagnostics.** `mcp__idea__get_file_problems` and
`mcp__idea__lint_files`, on files the change touched. This is the one level
that runs no command: it reads diagnostics the IDE has already computed, so
nothing is produced that the user was going to read anyway.

**Level 3 — the specs the change touched.** The `.spec.ts` files in the diff,
by glob: `ng test --include='<paths>'`. Spec files in the diff, not "tests that
seem related" — the selector has to be mechanical or the level becomes a
judgment call every time. Backend: `mvn test -Dtest=<TheseTests>`.

**Level 4 — the whole suite.** `npm test` in `frontend/`, `mvn test` in
`backend/`.

**Level 5 — build and format.** `ng build` and `npm run format:check` in
`frontend/`, `mvn package` in `backend/`.

## Setting the level

The level is **per task**, given in the prompt — "verify at 3", "level 5 for
this one". When the task ends it **resets to 1**, so a one-off never becomes
the standing setting. Changing the default means editing the table above.

Nothing is ever run above the active level, including when a task seems to call
for it. At level 1, a task that would normally end in "run the build to confirm"
ends instead by naming the commands for the user to run and what to check.

## At every level

- **Never run dev or preview servers, or the application itself** — `ng serve`,
  `npm start`, `ng test --watch`, `mvn spring-boot:run`. These are outside the
  ladder: they don't terminate, and their output is something the user watches
  rather than reads once.
- **Autofix flags are the user's to run** — `ng lint --fix`, `eslint --fix`,
  `npm run format` / `prettier --write`. Claude edits the files directly
  instead. A tool rewriting a hundred files produces a diff nobody read, which
  is the same problem this rule exists to prevent.
- **Write and update tests as part of the change**, whatever the level. Only
  running them is governed here.
- **If the user pastes back output** — test failures, build errors, console
  errors, lint findings, formatter diffs — that is the verification step. Fix
  accordingly.
- **Report what actually ran.** Say which level was active and what it covered,
  so "tests pass" is never ambiguous about which tests.
- **Plan and step docs write "Done when" as things the *user* checks**, not
  steps Claude executes.

## Precedence over submodule guidance

`frontend/.claude/skills/angular-skills/` is a third-party git submodule (see
[claude-conventions.md](claude-conventions.md)) and its
`angular-developer/SKILL.md` instructs running `ng build` after generating
code. This rule takes precedence: `ng build` runs only at level 5, whatever
that skill says. Follow the rest of its guidance normally — only its
run-it-yourself verification step is overridden here.