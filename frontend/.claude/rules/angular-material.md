---
description: Hard constraints for Angular Material usage in this project. Always apply when writing Angular UI code.
---

# Angular Material — Conventions

## Imports
- Import each component module individually. Never import `MatLegacyModule` or barrel modules.
- In standalone components, add Material modules to the `imports` array directly.

## Forms
- Use Signal Forms (`[formField]`) for v21+. Do not use `[formControl]` / `FormGroup` in new code.
- Show `<mat-error>` conditionally with `@if` — `<mat-error>` does not auto-detect signal form state.
- Always pair `<input matInput>` with `<mat-label>`. Never use placeholder as a label.
- Prefer `appearance="outline"` (M3 default).

## Templates
- Use `@for` / `@if` control flow blocks. Do not use `*ngFor` / `*ngIf` structural directives.

## Dialogs
- Use `inject()` for `MatDialogRef` and `MAT_DIALOG_DATA`. Do not use constructor injection for these tokens.
- Always close dialogs with `dialogRef.close(result)`. Never navigate away from inside a dialog.
- Use `MatDialog` for confirmations. Do not use native `alert()` / `confirm()`.

## Icons & actions
- Use `mat-icon` with the Material Symbols font. Do not inline SVG when a Material icon exists.
- Use `color="warn"` for destructive actions. Do not style danger states manually.

## Accessibility
- Every interactive component must have an accessible label (`aria-label`, `aria-labelledby`, or `<mat-label>`).
- Do not disable focus outlines — Material applies `:focus-visible` rings by default.
- Use `MatTooltip` for icon-only controls.
- Do not reference `angular-developer/references/angular-aria.md` — a11y for components is covered by Angular Material.

## Third-party libraries
- Do not use paid third-party component libraries when Angular Material covers the use case.