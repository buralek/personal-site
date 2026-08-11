# Manual Verification Only

Never run test suites, builds, dev/preview servers, linters, formatters, or
the application itself — frontend or backend — as part of implementation
work. This includes (non-exhaustive) `ng test`, `ng build`, `ng serve`,
`ng lint`, `npm test`, `npm start`, `npm run build`, `npm run lint`,
`npx eslint`, `npx prettier`, `npx tsc` in `frontend/`, and `mvn test`,
`mvn package`, `mvn install`, `mvn spring-boot:run` in `backend/`. The user
runs and verifies these manually.

The reason is not caution about side effects — most of these are harmless to
run. It is that the user wants to see the output themselves, because reading
it firsthand is how they stay fluent in what the codebase is actually doing.
Claude running a command and reporting a summary takes that away, however
accurate the summary is.

- Write and update tests as part of the change, but leave running them to
  the user.
- When a task would normally end with "run the build/tests/app to confirm
  it works," instead end by telling the user exactly which commands to run
  and what to check.
- If the user pastes back output (test failures, build errors, console
  errors, lint findings, formatter diffs), treat that as the verification
  step and fix accordingly.
- Autofix flags are still the user's to run — `ng lint --fix`,
  `eslint --fix`, `prettier --write`. Claude edits the files directly
  instead. A tool rewriting a hundred files produces a diff nobody read,
  which is the same problem this rule exists to prevent.
- This applies to plan/step docs too: write "Done when" / verification
  criteria as things the *user* checks, not steps Claude executes.

## Precedence over submodule guidance

`frontend/.claude/skills/angular-skills/` is a third-party git submodule
(see [claude-conventions.md](claude-conventions.md)) and its
`angular-developer/SKILL.md` instructs running `ng build` after generating
code. This rule takes precedence over that instruction: do not run `ng
build`, or any other verification command, even when a submodule skill says
to. Follow the rest of that skill's guidance normally — only its
run-it-yourself verification step is overridden here.