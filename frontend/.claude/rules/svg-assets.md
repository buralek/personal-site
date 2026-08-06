# Artwork Assets (SVG / images)

Artwork is a **file the app references**, never markup pasted into a
template. The point is drop-in replacement: someone swaps the file and
nothing else is touched — including when the medium changes from vector to
raster.

## Assets are imported, never put in `public/`

```ts
import warehouseSprite from './assets/warehouse.svg';
```

Requires `"loader": { ".svg": "file", ".png": "file" }` in `angular.json`.
The build emits the file with a content hash and returns its URL.

**Never put artwork in `public/`.** Those files are copied verbatim and are
never content-hashed — even with `"outputHashing": "all"`, which covers
bundles and CSS-referenced media only. A replaced asset would sit stale in
visitors' caches, silently defeating the reason artwork lives in files.

## Rendering

- Inside an `<svg>` scene, draw with `<image>`:

  ```html
  <image [attr.href]="sprite()" x="69.3" y="419.9" width="149.4" height="140.7" />
  ```

  It takes `.svg` and `.png` identically, so changing medium is a file swap
  plus an extension — no template rewrite.

- **The `svg:` prefix belongs on a template's root element, and nowhere
  else.** Angular resolves an element's namespace lexically, from its parent
  *within the same template*. Nested under `<svg>` the namespace is inferred,
  so a prefix there is redundant — and it costs something: the IDE can't bind
  `svg:` in a file that never declares it, so the element resolves to nothing
  and every SVG attribute on it is reported as not allowed.

  A template's root element has no parent to infer from. There the prefix is
  required — unprefixed it is created in the HTML namespace and draws nothing,
  silently — so declare the namespace on the element to keep it resolvable
  standalone:

  ```html
  <svg:image xmlns:svg="http://www.w3.org/2000/svg" [attr.href]="sprite().sprite" ... />
  ```

  Angular emits `xmlns:svg` as a real attribute, which is inert on rendered
  SVG. Prefer this over an IDE suppression comment: it binds the prefix rather
  than hiding the fact that nothing had.

- A component that draws _into_ a parent `<svg>` uses an attribute selector
  on `<g>` (`selector: 'g[appBuilding]'`), **never an element selector**. An
  element the SVG spec doesn't recognise is skipped **along with its entire
  subtree**, so `<app-building />` inside an `<svg>` renders nothing at all,
  silently.

## Placement is data, not markup

Identity and position belong in a typed manifest — id, name, sprite,
`x`/`y`/`width`/`height` — not hardcoded across template strings. Positions
are facts about the scene that outlive any art style; the rendering technique
is not. When the medium changes, the manifest survives untouched.

## Ids inside a referenced asset need no convention

A referenced asset renders in an **isolated document context**, so its
internal ids never reach the host document. No prefixing, no uniqueness
scheme, no tooling.

This holds **only for referenced assets**. Inlined SVG shares the host
document's id space, where duplicates resolve to whichever appears first and
break silently — which is one of the reasons artwork is referenced rather
than inlined.

## Consequences to design around

- **Assets load asynchronously**, and their URLs are created at runtime, so
  the browser can't discover them until the bundle has rendered. Static
  `<link rel="preload">` is unavailable because hashed URLs aren't known to
  `index.html` — this is an accepted trade for correct caching. Don't try to
  reintroduce it without a build step.
- Keep a background colour on any container that sits behind artwork, so the
  load gap shows the intended colour rather than white.
- **Page CSS cannot reach inside a referenced asset.** Artwork carries its
  own colours; it can't be themed with `var(--…)` or `currentColor`.

## Scope

Applies to artwork. Not covered: CSS shapes (`clip-path`, `border-radius`),
which stay in CSS, and `public/favicon.ico`.

**Icons are a different problem.** A standalone icon is its own `<svg>` and
wants CSS theming, so it uses an `svg[appFooIcon]` attribute-selector
component with `currentColor` — inlined, not referenced.

Exceptions need a comment explaining why, and are expected to be rare — the
usual reason is geometry that is computed rather than drawn (a generated
lattice, a data-driven chart), which belongs in TypeScript.
