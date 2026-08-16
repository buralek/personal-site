# Project Structure

This file is self-contained and is the **only** authority on where a file goes.
It absorbs the external article the layout was originally taken from — do not
go looking for that link, and do not treat any blog post as overriding what is
written here.

## The three folders

```
src/app/
  core/       # app-wide singletons: one instance each, injected, stateful
  shared/     # reusable declarables: many instances, stateless
  features/   # business capabilities, one folder per routed page
```

Mental model: **features use the engine; the engine does not know the features
exist.**

## How to use this rule

Most of what follows is a reference map of folders this project does not have
yet. That is deliberate — the point is that the *next* folder name is already
decided, so nobody invents `helpers/` at 6pm. Two rules for reading it:

1. **Only create a folder when you have a file to put in it.** An empty
   `core/auth/` is noise, and git won't track it anyway. The map says where
   auth *will* go, not that it exists.
2. **When a listed folder is the right home, use that name exactly.** Don't
   coin `core/api/` when the map says `core/http/`, or `shared/ui/` when it
   says `shared/components/`.

Deciding where a new file goes:

```
Is it injected (@Service, interceptor, guard, config token)?
  └─ yes → core/…      (pick the sub-folder from the map below)
  └─ no  → Is it a component / directive / pipe?
             └─ used by, or plausibly useful to, more than one feature?
                  └─ yes → shared/…
                  └─ no  → features/<that feature>/
```

If that leaves you undecided, the tie-breaker is the instance-count test below,
not taste.

## `core/` vs `shared/`: decide by instance count

Both are reachable from every feature, so "is it reused?" cannot tell them
apart. The rule that can:

> **`core/` holds one instance. `shared/` holds many.**

`core/` is what you `inject()` — alive from bootstrap to teardown, holding
state. `shared/` is what you put in a component's `imports` — constructed per
use, stateless, holding no identity.

The difference has an observable consequence, which is why it earns a boundary.
Two features consuming the same `shared/` component do not interact; each gets
its own instance. Two features injecting the same `core/` service **are coupled
through it** — same resource, same cache, same error state, shared between
pages that never reference each other. `core/` is a coupling surface, `shared/`
is not.

**Do not use "no business logic in `shared/`" as the test**, which is how the
original article phrased it. It sounds decisive and isn't: both folders serve
every feature, and "business logic" has no agreed edge, so the question just
moves. Instance count is observable; "business logic" is arguable.

**Worked example.** `buildings-catalog.ts` looks like a `core/` candidate — it
is domain knowledge — but it is a frozen constant: no instance, no state,
nothing to couple through. It lives in `shared/components/building/`. If
buildings ever came from the backend, the catalog would become
`core/data-access/buildings/` while the `Building` component stayed in
`shared/components/`. The split falls out of the rule instead of needing a new
argument.

## `core/` — the full map

| Folder           | Holds                                                  | Status     |
| ---------------- | ------------------------------------------------------ | ---------- |
| `data-access/`   | REST clients, response models, temporary mocks         | **in use** |
| `config/`        | environment and runtime configuration                  | not yet    |
| `http/`          | cross-cutting HTTP: error mapping, retry, auth headers | not yet    |
| `auth/`          | authentication service, route guards, current user     | not yet    |
| `access/`        | entitlements, feature flags, access-control service    | not yet    |
| `observability/` | logging, metrics, tracing                              | not yet    |

Nothing else belongs directly in `core/`. A singleton that fits none of these
is a sign the map needs a new entry — add it here in the same change, don't
drop the file at `core/` root.

Note the split between `data-access/` and `http/`: a client for one endpoint is
`data-access/<resource>/`; an interceptor that applies to *every* request
(auth headers, error mapping, retry policy) is `http/`. A mock interceptor is
neither — it belongs to the one resource it fakes, so it stays in that
resource's `mock/`.

### `core/data-access/` mirrors the backend's URLs

REST clients and their models live in `core/data-access/<resource>/`, where
**the folder name is the URL segment**. `/api/contacts` →
`core/data-access/contacts/`. Nothing to decide about singular vs plural — the
backend already decided.

```
core/data-access/<resource>/
  <resource>-api.service.ts   # the client + its exported URL constant
  model/                      # response types
  mock/                       # TEMPORARY — see below
```

**This is a deliberate deviation.** The original article puts `data-access/`
inside each feature. We hoist it because an API client is often needed by more
than one feature, and a feature importing another feature's service is exactly
the dependency this structure exists to prevent. Mirroring the URL means the
folder name is derived, not chosen.

Export the URL as a constant from the service (`CONTACTS_URL`) so a mock
responder — and the spec — import the same string the client uses, and the
three cannot drift.

### `mock/` is scaffolding, not a fixture

Add `mock/` **only** when the backend cannot serve the route yet *and* the
missing data blocks work you need to see. Delete it — the whole directory plus
its line in `app.config.ts` — in the same change that first points the app at
the real route.

A mock that outlives its endpoint becomes a second source of truth for the
response shape, and the two drift silently, because only one of them is ever
exercised in production. Keeping it in its own directory is what makes both the
temporariness and the deletion obvious; mock files sitting beside the service
read as permanent, and nobody deletes what looks load-bearing.

Mock at the transport layer (an `HttpInterceptorFn`), never inside the service,
so everything above the interceptor is already the real code path.

**"No backend yet" does not automatically mean "add a mock."** `/api/station`
has no backend and deliberately has no mock: the control panel's disconnected
rendering is itself a requirement, and mocking the route would make that state
unreachable in development. Scope any mock interceptor to a single URL so it
cannot take that choice away from a neighbouring endpoint.

## `shared/` — the full map

| Folder        | Holds                                              | Status     |
| ------------- | -------------------------------------------------- | ---------- |
| `components/` | reusable UI: button, modal, badge, app chassis     | **in use** |
| `directives/` | reusable DOM behaviour: autofocus, infinite scroll | not yet    |
| `pipes/`      | formatting: money, dates, localisation             | not yet    |

The app chassis (`header/`, `footer/`, `shell/`) lives in
`shared/components/`, not in a top-level `layout/`. It is stateless and couples
nothing, so the instance-count test puts it here. `Header` binding `routerLink`
to this app's routes does not change that — route paths are configuration, and
two consumers of `Header` could never affect each other. The only consequence
is that it isn't portable to a *different* app, which would matter if `shared/`
meant "extractable to a library". Here it means "shared within this app".

## `features/` — the full map

The reference structure for a feature, and what we actually use:

| Folder                | Holds                                     | Status                         |
| --------------------- | ----------------------------------------- | ------------------------------ |
| *(feature root)*      | the page component                        | **in use** — flat, see below   |
| `<child>/`            | components used only by this feature      | **in use**                     |
| `pages/`              | smart container components                | not used                       |
| `components/`         | dumb UI-only components                   | not used                       |
| `data-access/`        | feature-specific API services             | **never** — hoisted to `core/` |
| `state/`              | feature state (signals, store)            | not yet                        |
| `facade/`             | orchestrates API + state + access control | not yet                        |
| `guards/`             | feature-specific route guards             | not yet                        |
| `<feature>.routes.ts` | lazy-loaded child routes                  | not yet                        |

### Features stay flat

One folder per feature, page component at its root, child components as sibling
folders:

```
features/home/
  home.ts / .html / .css / .spec.ts
  home-buildings.ts
  nearby-stations/
  station-control-panel/
```

**No `pages/` + `components/` split.** Every feature here has exactly one page
component, so `pages/` would be a directory holding one file. This is a
deviation from the article, and it is scoped: introduce the split *inside a
single feature* if that one grows enough to need it. It is not a whole-app
decision, and adopting it in one feature does not oblige the others.

### Routing and lazy loading

Top-level routes lazy-load their feature via `loadComponent`, so each feature
is its own bundle — `Home` is the exception, eagerly loaded because it is the
landing page. A feature that grows child routes gets a `<feature>.routes.ts`
and switches to `loadChildren`; until then `app.routes.ts` owns them.

## Dependency direction

```
features → core        features → shared        shared → core
core ↛ features        shared ↛ features        feature ↛ feature
```

The first three arrows are the point of the layout; the bans are what keep it
from decaying into folders-with-nice-names. `core/` must never depend on
`features/`: that inverts the model, creates cycles, and defeats lazy loading
by pulling feature code into the initial bundle.

`core/` and `shared/` importing `features/` is enforced by
`no-restricted-imports` in [eslint.config.js](../../eslint.config.js). The
cross-feature ban is **not** enforced — relative-path globs are depth-dependent
and would report legal imports as violations. It needs `eslint-plugin-boundaries`,
worth adding when a fifth feature appears or the first cross-feature import is
attempted. Until then it is a review item.

When two features need the same thing, it moves *up* to `core/` or `shared/`.
It never moves sideways.

## Naming

- **Name folders by responsibility, not by type.** `core/notifications/email.ts`,
  not `services/email.service.ts`. Never invent `helpers/`, `managers/`,
  `controllers/`, or a `utils/` junk drawer. This applies to folders *you*
  coin — the canonical layer names in the maps above (`components/`, `model/`,
  `pipes/`) are fixed vocabulary and are not "type folders" in that sense.
- **Components, directives, pipes: no type suffix.** `home.ts`, `building.ts`,
  not `home.component.ts` — matching the file to its primary export, per
  current Angular guidance.
- **Services keep `.service.ts`**, prefixed by their resource:
  `contacts-api.service.ts` exporting `ContactsApiService`. This is
  deliberately inconsistent with the component rule, and it is settled — do not
  "fix" it in passing. The suffix earns its place on the one file type whose
  role isn't obvious from its name.
- **One spec per source file**, named for it: `building.spec.ts` covers
  `building.ts`. A spec with two `describe` blocks for two modules should be
  two files.
- Feature folders are named for the page; `core/data-access/` folders are named
  for the URL.
