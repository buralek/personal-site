---
name: angular
description: >
  Procedure for building or modifying Angular features in this project. Use
  whenever the task involves creating components, services, routing, state,
  forms, or any Angular-specific work. Triggers on requests like "add a page",
  "create a service", "set up routing", "build a form", or any Angular feature
  work.
---

# Angular — How to approach a task

## 1. Consult the Angular developer skill
Read [angular-developer/SKILL.md](../angular-skills/angular-developer/SKILL.md) for framework-level guidance. It covers components, services, DI, routing, signals, state, testing, and more. Then load only the relevant `references/` file for the topic at hand — don't load all of them.

## 2. For UI components, use the Angular Material skill
Read `.claude/skills/angular-material/SKILL.md` for component patterns (forms, tables, dialogs, navigation, etc.) and theming setup. Do **not** use `angular-developer/references/angular-aria.md` — accessibility for UI components is already covered by Angular Material's built-in a11y support and the Material skill.

## 3. Build
With the relevant references loaded, implement the feature. Stick to what the references prescribe — don't introduce patterns or APIs that aren't covered unless the task explicitly requires it.