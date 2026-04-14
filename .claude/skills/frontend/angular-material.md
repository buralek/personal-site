---
name: angular-material
description: 'Best practices for Angular Material (MDC-based, v3+). Covers setup, theming, and free component usage patterns.'
---

# Angular Material Best Practices
All Angular Material components are free and open-source (MIT). Do not use paid third-party component libraries when Angular Material covers the use case.

## Setup
```bash
ng add @angular/material
```
- Choose a prebuilt theme or opt for a custom M3 theme.
- Enables animations (`provideAnimationsAsync()`) and imports `BrowserAnimationsModule` automatically.

## Theming (Material Design 3)
- Define your palette with `mat.define-theme()` and apply via `mat.all-component-themes()` in your global stylesheet.
- Use CSS custom properties (`--mat-*`) for runtime overrides — never patch component internals.
- Support dark mode with `prefers-color-scheme` media query or a `.dark-theme` class toggle.

```scss
@use '@angular/material' as mat;

$theme: mat.define-theme((
  color: (primary: mat.$azure-palette, tertiary: mat.$rose-palette),
  typography: (plain-family: 'Roboto, sans-serif'),
));

html {
  @include mat.all-component-themes($theme);
}
```

## Module Imports
- Import each component module individually — **never** import `MatLegacyModule` or barrel modules.
- In standalone components, add Material modules to the `imports` array directly.

```typescript
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';

@Component({
  standalone: true,
  imports: [MatButtonModule, MatInputModule, MatFormFieldModule],
})
```

## Free Components — Usage Patterns

### Buttons
```html
<button mat-button>Basic</button>
<button mat-raised-button color="primary">Raised</button>
<button mat-stroked-button>Stroked</button>
<button mat-flat-button color="accent">Flat</button>
<button mat-icon-button aria-label="Delete"><mat-icon>delete</mat-icon></button>
<button mat-fab aria-label="Add"><mat-icon>add</mat-icon></button>
```
- Always set `aria-label` on icon-only buttons.
- Use `color="primary" | "accent" | "warn"` for semantic intent.

### Form Fields & Inputs
Signal Forms (v21+) work with `matInput` — bind `[formField]` directly on the native input inside `<mat-form-field>`. Show errors manually with `@if` since `<mat-error>` does not auto-detect signal form state:

```html
<mat-form-field appearance="outline">
  <mat-label>Email</mat-label>
  <input matInput type="email" [formField]="userForm.email" />
  @if (userForm.email().touched() && userForm.email().errors().length) {
    <mat-error>{{ userForm.email().errors()[0].message }}</mat-error>
  }
</mat-form-field>
```

For older apps (pre-v21) using Reactive Forms:
```html
<mat-form-field appearance="outline">
  <mat-label>Email</mat-label>
  <input matInput type="email" [formControl]="emailCtrl" />
  @if (emailCtrl.hasError('required') && emailCtrl.touched) {
    <mat-error>Required</mat-error>
  }
</mat-form-field>
```
- Prefer `appearance="outline"` (M3 default).
- Always pair `<input matInput>` with `<mat-label>` — never use placeholder as a label.

### Select
```html
<!-- Signal Forms (v21+) -->
<mat-form-field appearance="outline">
  <mat-label>Role</mat-label>
  <mat-select [formField]="userForm.role">
    <mat-option value="admin">Admin</mat-option>
    <mat-option value="viewer">Viewer</mat-option>
  </mat-select>
</mat-form-field>
```

### Checkbox & Radio
```html
<!-- Signal Forms (v21+) -->
<mat-checkbox [formField]="userForm.agreed">I agree</mat-checkbox>

<mat-radio-group [formField]="userForm.tier" aria-label="Select tier">
  <mat-radio-button value="free">Free</mat-radio-button>
  <mat-radio-button value="pro">Pro</mat-radio-button>
</mat-radio-group>
```

### Autocomplete
```html
<mat-form-field appearance="outline">
  <input matInput [formField]="userForm.search" [matAutocomplete]="auto" />
  <mat-autocomplete #auto="matAutocomplete">
    @for (opt of filteredOptions(); track opt) {
      <mat-option [value]="opt">{{ opt }}</mat-option>
    }
  </mat-autocomplete>
</mat-form-field>
```

### Datepicker
```html
<mat-form-field appearance="outline">
  <mat-label>Date</mat-label>
  <input matInput [matDatepicker]="picker" [formField]="userForm.date" />
  <mat-datepicker-toggle matIconSuffix [for]="picker" />
  <mat-datepicker #picker />
</mat-form-field>
```
- Add `provideNativeDateAdapter()` (or `provideMomentDateAdapter`) to the component/app providers.

### Table
```html
<table mat-table [dataSource]="dataSource" matSort>
  <ng-container matColumnDef="name">
    <th mat-header-cell *matHeaderCellDef mat-sort-header>Name</th>
    <td mat-cell *matCellDef="let row">{{ row.name }}</td>
  </ng-container>
  <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
  <tr mat-row *matRowDef="let row; columns: displayedColumns"></tr>
</table>
<mat-paginator [pageSizeOptions]="[10, 25, 50]" showFirstLastButtons />
```
- Use `MatTableDataSource` for client-side sort/filter/pagination.
- For server-side data, implement a custom `DataSource` extending `DataSource<T>`.

### Dialog
```typescript
// Open
const ref = this.dialog.open(ConfirmDialog, {
  width: '400px',
  data: { message: 'Are you sure?' },
});
ref.afterClosed().subscribe(result => { /* handle */ });

// Inside dialog class — use inject() not constructor injection
export class ConfirmDialog {
  dialogRef = inject(MatDialogRef<ConfirmDialog>);
  data = inject<{ message: string }>(MAT_DIALOG_DATA);
}
```
- Always close with `dialogRef.close(result)` — never navigate away from inside a dialog.
- Use `inject()` for `MatDialogRef` and `MAT_DIALOG_DATA`, not constructor parameters.

### Snackbar
```typescript
this.snackBar.open('Saved successfully', 'Dismiss', { duration: 3000 });
```
- Use `duration` for non-critical messages; omit it (with action) for errors requiring acknowledgement.

### Navigation: Toolbar, Sidenav, Tabs
```html
<mat-toolbar color="primary">
  <button mat-icon-button (click)="sidenav.toggle()"><mat-icon>menu</mat-icon></button>
  <span>My App</span>
</mat-toolbar>

<mat-sidenav-container>
  <mat-sidenav #sidenav mode="side"><!-- nav links --></mat-sidenav>
  <mat-sidenav-content><!-- main content --></mat-sidenav-content>
</mat-sidenav-container>
```
- Use `mode="over"` on mobile, `mode="side"` on desktop — toggle with a `BreakpointObserver`.

### Card, List, Chips
```html
<mat-card>
  <mat-card-header><mat-card-title>Title</mat-card-title></mat-card-header>
  <mat-card-content>Content</mat-card-content>
  <mat-card-actions><button mat-button>Action</button></mat-card-actions>
</mat-card>

<mat-chip-set>
  <mat-chip *ngFor="let tag of tags" (removed)="remove(tag)">
    {{ tag }}<button matChipRemove><mat-icon>cancel</mat-icon></button>
  </mat-chip>
</mat-chip-set>
```

### Progress Indicators
```html
<!-- Determinate -->
<mat-progress-bar mode="determinate" [value]="progress" />
<!-- Indeterminate spinner -->
<mat-spinner diameter="40" />
```

## Accessibility
- Every interactive component must have an accessible label (native `aria-label`, `aria-labelledby`, or `<mat-label>`).
- Do not disable focus outlines — Material applies `:focus-visible` rings by default; do not override them.
- Use `MatTooltip` for icon-only controls to explain their purpose.
- Test with keyboard navigation and a screen reader.

## Do's and Don'ts
| Do | Don't |
|----|-------|
| Use Signal Forms (`[formField]`) for v21+ | Use `[formControl]`/`FormGroup` in new apps on v21+ |
| Use `inject()` for `MatDialogRef` and `MAT_DIALOG_DATA` | Use constructor injection for dialog tokens |
| Use `@for`/`@if` control flow blocks in templates | Use `*ngFor`/`*ngIf` structural directives |
| Import only the component modules you use | Import `MatLegacyModule` or deprecated MDC wrappers |
| Use `mat-icon` with the Material Symbols font | Inline SVG when a Material icon exists |
| Use `MatDialog` for confirmations | Use native `alert()` / `confirm()` |
| Use `color="warn"` for destructive actions | Style danger states manually |