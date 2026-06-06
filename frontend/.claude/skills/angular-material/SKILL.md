---
name: angular-material
description: >
  Component patterns and setup for Angular Material (MDC-based, v3+). Use when
  implementing or debugging a specific Material component — buttons, forms,
  tables, dialogs, navigation, etc. — or setting up Material theming. Always
  apply [rules/angular-material.md](../../rules/angular-material.md) alongside this skill.
---

# Angular Material — Patterns

## Setup
```bash
ng add @angular/material
```
Choose a prebuilt theme or opt for a custom M3 theme. This enables `provideAnimationsAsync()` and imports `BrowserAnimationsModule` automatically.

## Theming (Material Design 3)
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
- Use CSS custom properties (`--mat-*`) for runtime overrides. Never patch component internals.
- Support dark mode with `prefers-color-scheme` or a `.dark-theme` class toggle.
- Add `provideNativeDateAdapter()` (or `provideMomentDateAdapter`) to providers when using the datepicker.

## Buttons
```html
<button mat-button>Basic</button>
<button mat-raised-button color="primary">Raised</button>
<button mat-stroked-button>Stroked</button>
<button mat-flat-button color="accent">Flat</button>
<button mat-icon-button aria-label="Delete"><mat-icon>delete</mat-icon></button>
<button mat-fab aria-label="Add"><mat-icon>add</mat-icon></button>
```

## Form fields
```html
<!-- Signal Forms (v21+) -->
<mat-form-field appearance="outline">
  <mat-label>Email</mat-label>
  <input matInput type="email" [formField]="form.email" />
  @if (form.email().touched() && form.email().errors().length) {
    <mat-error>{{ form.email().errors()[0].message }}</mat-error>
  }
</mat-form-field>

<!-- Select -->
<mat-form-field appearance="outline">
  <mat-label>Role</mat-label>
  <mat-select [formField]="form.role">
    <mat-option value="admin">Admin</mat-option>
  </mat-select>
</mat-form-field>

<!-- Checkbox & Radio -->
<mat-checkbox [formField]="form.agreed">I agree</mat-checkbox>

<mat-radio-group [formField]="form.tier" aria-label="Select tier">
  <mat-radio-button value="free">Free</mat-radio-button>
</mat-radio-group>

<!-- Autocomplete -->
<mat-form-field appearance="outline">
  <input matInput [formField]="form.search" [matAutocomplete]="auto" />
  <mat-autocomplete #auto="matAutocomplete">
    @for (opt of filteredOptions(); track opt) {
      <mat-option [value]="opt">{{ opt }}</mat-option>
    }
  </mat-autocomplete>
</mat-form-field>

<!-- Datepicker -->
<mat-form-field appearance="outline">
  <mat-label>Date</mat-label>
  <input matInput [matDatepicker]="picker" [formField]="form.date" />
  <mat-datepicker-toggle matIconSuffix [for]="picker" />
  <mat-datepicker #picker />
</mat-form-field>
```

## Table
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
- For server-side data, implement a custom `DataSource<T>`.

## Dialog
```typescript
// Open
const ref = this.dialog.open(ConfirmDialog, {
  width: '400px',
  data: { message: 'Are you sure?' },
});
ref.afterClosed().subscribe(result => { /* handle */ });

// Dialog class
export class ConfirmDialog {
  dialogRef = inject(MatDialogRef<ConfirmDialog>);
  data = inject<{ message: string }>(MAT_DIALOG_DATA);
}
```

## Snackbar
```typescript
this.snackBar.open('Saved successfully', 'Dismiss', { duration: 3000 });
```
Omit `duration` (with an action label) for errors that require explicit acknowledgement.

## Navigation
```html
<mat-toolbar color="primary">
  <button mat-icon-button (click)="sidenav.toggle()" aria-label="Toggle menu">
    <mat-icon>menu</mat-icon>
  </button>
  <span>My App</span>
</mat-toolbar>

<mat-sidenav-container>
  <mat-sidenav #sidenav mode="side"><!-- nav links --></mat-sidenav>
  <mat-sidenav-content><!-- main content --></mat-sidenav-content>
</mat-sidenav-container>
```
Use `mode="over"` on mobile, `mode="side"` on desktop — switch with `BreakpointObserver`.

## Cards & Chips
```html
<mat-card>
  <mat-card-header><mat-card-title>Title</mat-card-title></mat-card-header>
  <mat-card-content>Content</mat-card-content>
  <mat-card-actions><button mat-button>Action</button></mat-card-actions>
</mat-card>

<mat-chip-set>
  @for (tag of tags; track tag) {
    <mat-chip (removed)="remove(tag)">
      {{ tag }}<button matChipRemove><mat-icon>cancel</mat-icon></button>
    </mat-chip>
  }
</mat-chip-set>
```

## Progress indicators
```html
<mat-progress-bar mode="determinate" [value]="progress" />
<mat-spinner diameter="40" />
```