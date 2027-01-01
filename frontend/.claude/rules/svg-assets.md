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
The build emits the file into `media/` and returns its URL — content-hashed in
`production`, which is what `outputHashing` buys; plain basenames elsewhere.

### Basenames are globally unique — folders give no isolation

The loader emits every asset into one flat `media/` directory, keyed by its
**basename only**. Two files with the same name in different folders collide,
and the build fails outright:

```
✘ Two output files share the same path but have different contents: media/warehouse.svg
```

So a name is unique across the whole app, not within its folder. Group assets in
folders as usual — but carry the distinction in the **filename** too, because
that is the only part the output keeps:

```
assets/side-view/warehouse-side-view.svg
assets/isometric/warehouse-isometric.svg
```

Only `production` sets `outputHashing`, so hashing never disambiguates during
development. A layout that builds in production and fails in `ng serve` is not a
layout that works.

**Never put artwork in `public/`.** Those files are copied verbatim and are
never content-hashed — even with `"outputHashing": "all"`, which covers
bundles and CSS-referenced media only. A replaced asset would sit stale in
visitors' caches, silently defeating the reason artwork lives in files.

## Rendering

Draw artwork with `<img>`, and compose scenes out of ordinary elements:

```html
<img [src]="art().sprite" [alt]="art().name" />
```

It takes `.svg` and `.png` identically, so changing medium is a file swap
plus an extension — no template rewrite.

A component that draws a piece of artwork is an **ordinary element component**
(`selector: 'app-building'`), positioned by CSS.

**Artwork is never composed inside an `<svg>` container.** Sprites are
arranged with `position: absolute` and percentages, not with a `viewBox`.

The scene was built on `<svg>` once and moved off it. An `<svg>` container
forces every component drawing into it onto an attribute selector, because an
element the SVG spec doesn't recognise is dropped **along with its entire
subtree** — `<app-thing />` inside an `<svg>` renders nothing at all,
silently. HTML has no such trap, and gives text that wraps, `:hover` /
`:focus-visible`, transitions, and a sprite that can become a `<button>` or
`<a>` with keyboard support for free.

Reintroducing an `<svg>` scene is a decision to take deliberately and record
here first — not a branch to reach for mid-task.

## Placement is data, not markup — owned by the scene, not by the artwork

Identity and position both belong in typed data, not hardcoded across template
strings. They are facts that outlive any art style; the rendering technique is
not. But they are facts about **different things**, so they live in different
places:

- **Shared artwork data** (`core/**/…-catalog.ts`) carries id, name, sprite
  and the artwork's own natural `width`/`height` from its `viewBox`. It is
  keyed by id, not an ordered list — it says what exists, never what a page
  draws. It must contain **no scene coordinates**: a position is only
  meaningful inside one page's coordinate space, and a second consumer
  (a card, a thumbnail) would inherit numbers that place the sprite off its
  own canvas.
- **Placement** (`features/<page>/…-buildings.ts` or similar) is owned by the
  page that draws the scene, in that scene's coordinates and draw order. The
  page also decides *which* subset it draws.

A component that draws into a scene therefore takes placement as inputs,
defaulting to the artwork's natural size, and never looks placement up:

```html
<app-building
  [buildingId]="p.id"
  [x]="p.x" [y]="p.y" [width]="p.width" [height]="p.height"
  [sceneWidth]="scene.width" [sceneHeight]="scene.height"
/>
```

A scene may deliberately draw artwork at proportions other than its own — an
`<img>` sized to its host box does that by default (`object-fit: fill`).
Explicit `width`/`height` in the placement is what records the intent, so
annotate a non-uniform one in a comment or someone will later "correct" it to
a uniform scale.

### Design units in, percentages out

Placement stays in the scene's **design units** — the numbers you can check
against the artwork — and the component converts to percentages of the scene
box. Never hand-convert placement data into fractions; it destroys
reviewability against the source art.

The scene box arrives as inputs (`sceneWidth` / `sceneHeight`) rather than
being a constant inside the shared component. Hardcoding one page's dimensions
into shared code is the same coupling this section exists to prevent — it is
what a `viewBox` used to supply implicitly.

Percentages are what keep artwork and placement locked together: both scale
with the same container, so a horizon drawn *into* a backdrop stays under the
sprites standing on it. That contract is real and easy to break — see the
`.canvas` rule in
[home.css](../../src/app/domains/station/features/home/home.css), where
`width: max(100%, 1440px)` deliberately crops rather than squeezes below the
design width, because squeezing would slide the sprites off the horizon.

### Reuse is the catalog, not the component

Outside a scene — a card, a list — consume the catalog directly:

```html
<img [src]="art.sprite" [alt]="art.name" />
```

The shared unit is the catalog, not the component.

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
which stay in CSS, and `public/favicon.svg`.

**Icons are a different problem** — a standalone icon is its own `<svg>` and
wants CSS theming, so it is inlined rather than referenced. The codebase has
none yet, and how one is shaped is undecided; settle it here when the first
icon is written rather than inventing a convention on the way past.

Exceptions need a comment explaining why, and are expected to be rare — the
usual reason is geometry that is computed rather than drawn (a generated
lattice, a data-driven chart), which belongs in TypeScript.
