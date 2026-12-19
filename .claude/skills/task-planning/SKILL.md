---
name: task-planning
description: >
  Write an implementation plan into .claude/plans/ before starting work. Use this
  skill whenever the user asks to plan a task, describes an issue to implement, or
  starts any non-trivial feature, page, endpoint, or multi-file refactor. Trigger
  even when the user says things like "let's build X", "implement issue 5", "how
  should we approach this", or "break this down into steps" without saying "plan".
  Also use when adding or revising steps inside an existing plan folder.
---

# Writing a Task Plan

This skill is the *procedure*. [rules/planning.md](../../rules/planning.md) is the
source of truth for *where* plan files live, how they're named, and how they're
versioned — follow it exactly; this file does not repeat those rules.

## Procedure

1. **Identify the issue and slug.** Take the issue number from the user. If they
   didn't give one, ask — unless the task clearly has no issue, in which case use
   the `no-issue-` prefix. The slug is a short kebab-case description of the
   outcome (`create-main-page`, not `frontend-work`).

2. **Check for an existing plan folder** for that issue with `ls .claude/plans/`.
   If one exists, work inside it — revise the latest `plan-vN.md` in place, or
   add a step file — rather than starting a second folder for the same issue or
   a new plan version.

3. **Gather context before writing.**
   - Run `graphify query "<the task>"` from the repo root for how the affected
     code fits together (see [rules/graphify.md](../../rules/graphify.md)).
   - Read the relevant rules and skills for the areas the task touches
     (`frontend/.claude/`, `backend/.claude/`) so the plan's decisions agree with
     them, and cite them by relative link where a decision follows from one.
   - If the user supplied mocks, screenshots, or reference HTML, save them under
     `original-design/` in the plan folder and reference them from the plan.

4. **Find the gaps and write them down first.** Before proposing an approach,
   list what the source material does *not* answer — a missing stylesheet, an
   undefined API shape, no mobile mockup, an ambiguous requirement. Put these in
   the plan's **Open questions** section. Ask the user about anything that
   would change the approach materially; state an assumption explicitly for the
   rest. When the user settles a question, mark it `✅ Solved` and record the
   answer. A gap discovered mid-implementation is far more expensive than one
   written down here.

5. **Write `plan-v1.md`.** High-level only — use the template below, whose
   sections [planning.md](../../rules/planning.md) fixes. Every decision
   carries its rationale, including the alternatives rejected and why. A
   decision without a "why" gets re-litigated later.

6. **Stop and get the plan approved** before writing step files or code. The plan
   is the thing being reviewed at this stage.

7. **Write step files** (only if the task warrants them, per the layout rule).
   One file per step, numbered in the TDD order that
   [planning.md](../../rules/planning.md) sets, each independently
   verifiable by the user. Prefer a step small enough to finish and check in one
   sitting over a step that bundles three concerns.

8. **Keep status current as work lands.** Each step file carries a `**Status:**`
   line at the top — `Not started` → `In progress` → `Done and verified` (set
   only after the *user* confirms, never after Claude's own inspection).

## `plan-v1.md` template

```markdown
# Issue <N> — <Title>

**Status:** Not started

## Goal
What the change achieves, as outcomes.

## High level design
How the parts fit together: layers, data flow, and the annotated file tree
the change produces.

## Open questions
### 1. <Question> — ✅ Solved
What the source material doesn't answer, and the answer or assumption taken.
Unsettled questions carry no mark.

## Decisions
Numbered. Each states the choice, the reason, and what was rejected.

## Steps
In TDD order: business logic first, with helpers as interfaces or empty
methods; then each helper. Each step names the tests it writes. Each step
opens with its name in bold, per the step format in
[planning.md](../../rules/planning.md), and links to its step file if one
exists.

## Manual tests
_(Checked by the user, not run by Claude — see
[manual-verification.md](../../rules/manual-verification.md).)_

- Commands to run and what each must show.

## Out of scope
What the change deliberately leaves out, and where it goes instead.
```

## Step file template

```markdown
# Step <N> — <Title>

**Status:** Not started

## Goal
One paragraph: what this step establishes and why it comes at this point.

## Source
Where the information for this step comes from (design file + line, a rule, an
existing component to mirror).

## Substeps
Numbered, concrete, in order. Name real files and symbols.

## Done when
_(Checked by the user, not run by Claude — see
[manual-verification.md](../../../rules/manual-verification.md).)_

- Observable outcomes, not "the code was written".
```

Adjust the relative depth of the `manual-verification.md` link to match where
the step file actually sits.

## Constraints

- **Never create a new plan version on your own initiative.** When the plan
  changes — including a change of scope or approach, and including after the
  plan was approved — revise the latest `plan-vN.md` in place. A new
  `plan-vN.md` is written only when the user explicitly asks for one, per
  [planning.md](../../rules/planning.md).
- **List each test class beside the class it covers**, in the substep that
  writes that class. Every substep ends with its code already tested, per the
  step order in [planning.md](../../rules/planning.md).
- **Never run builds, tests, or servers** to validate a plan or a step — see
  [manual-verification.md](../../rules/manual-verification.md). Every "Done when"
  is written as something the user checks.
- **Never reference a plan file from source code** — see
  [no-planning-refs-in-code.md](../../rules/no-planning-refs-in-code.md). If a
  code comment needs a reason the plan explains, restate the reason in the
  comment.
- **Use relative markdown links** between plan files, rules, and skills, per
  [claude-conventions.md](../../rules/claude-conventions.md).