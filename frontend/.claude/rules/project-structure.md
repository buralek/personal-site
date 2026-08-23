# Project Structure

This file is self-contained and is the **only** authority on where a file goes.
It absorbs the external article the layout was originally taken from — do not
go looking for that link, and do not treat any blog post as overriding what is
written here.

## The tree

The shape, not an inventory — placeholders in `<angle brackets>` stand for
whatever a given folder actually holds. Each section below explains one branch.

```
src/app/
  core/                            # ONE instance each: injected, stateful
    data-access/<resource>/        # one folder per endpoint; name = URL segment
      <resource>-api.service.ts    #   the client + its exported URL constant
      model/                       #   response types
      mock/                        #   TEMPORARY — dies when the backend lands
    config/                        # environment + runtime config
    http/                          # cross-cutting interceptors
    auth/                          # auth service, guards, current user
    access/                        # entitlements, feature flags
    observability/                 # logging, metrics, tracing

  shared/                          # MANY instances: stateless, coupling nothing
    components/<component>/        # reusable UI + the app chassis
    directives/                    # reusable DOM behaviour
    pipes/                         # formatting

  features/<feature>/              # one folder per routed page, flat
    <feature>.ts / .html / .css    #   the page component
    <child>/                       #   components used only by this feature
    state/                         #   feature state
    facade/                        #   orchestrates data-access + state
    guards/                        #   feature-specific route guards
    <feature>.routes.ts            #   child routes, once it has any

  app.ts / app.html / app.css      # root component: renders <app-shell />
  app.config.ts                    # providers: router, HTTP, interceptors
  app.routes.ts                    # top-level routes; features lazy-loaded
```

`src/styles.css`, a sibling of `app/`, holds the design tokens and the reset —
global scope only. Component styling stays in each component's own `.css`.

Mental model: **features use the engine; the engine does not know the features
exist.**

## How to use this rule

The tree is the vocabulary, not a checklist. Most of those folders don't exist
here and may never — the point is that the *next* folder name is already
decided, so nobody invents `helpers/` at 6pm. Two rules for reading it:

1. **Only create a folder when you have a file to put in it.** An empty
   `core/auth/` is noise, and git won't track it anyway.
2. **When a listed folder is the right home, use that name exactly.** Don't
   coin `core/api/` when the tree says `core/http/`, or `shared/ui/` when it
   says `shared/components/`.

Adding a folder that's already in the tree needs no change to this file.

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

| Folder           | Holds                                                  |
| ---------------- | ------------------------------------------------------ |
| `data-access/`   | REST clients, response models, temporary mocks         |
| `config/`        | environment and runtime configuration                  |
| `http/`          | cross-cutting HTTP: error mapping, retry, auth headers |
| `auth/`          | authentication service, route guards, current user     |
| `access/`        | entitlements, feature flags, access-control service    |
| `observability/` | logging, metrics, tracing                              |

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

What the URL may look like in the first place is not this rule's call: the
route, its segments and its payload field names all follow the Zalando
RESTful API Guidelines, which bind the frontend as much as the backend — see
[api-design.md](../../../.claude/rules/api-design.md). Inventing a route in a
frontend task is making a backend decision.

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

**No real backend means a mock.** If the backend does not serve a resource's
route yet, that resource gets a `mock/`. This is not a judgment call about
whether the data is "needed enough" — the frontend has to be buildable and
reviewable ahead of the backend, which is the whole reason data-access sits
behind its own layer. An endpoint that never answers leaves every component
downstream of it impossible to build by eye and impossible to look at in a
browser.

Delete it — the whole directory plus its line in `app.config.ts` — in the same
change that first points the app at the real route. That deletion is the entire
frontend cost of the backend going live, which is why the mock sits at the
transport layer (an `HttpInterceptorFn`) and never inside the service:
everything above the interceptor is already the real code path.

A mock that outlives its endpoint becomes a second source of truth for the
response shape, and the two drift silently, because only one of them is ever
exercised in production. Keeping it in its own directory is what makes both the
temporariness and the deletion obvious; mock files sitting beside the service
read as permanent, and nobody deletes what looks load-bearing.

**Scope each interceptor to exactly one URL**, importing that resource's URL
constant from its service — one interceptor per resource, never a catch-all
under `/api/`. Two consequences, which are what make the scoping worth the
words:

- **Endpoints fail independently.** One route's mock or backend misbehaving
  cannot blank a component fed by another.
- **A disconnected state stays checkable by toggling one mock off.** Loading
  and error rendering — the "SIGNAL LOST" states — is a real requirement, and
  the way to verify it is to comment that one resource's interceptor out of
  `app.config.ts` and reload. Not by leaving the endpoint dead, which verifies
  the error state at the price of making everything else unbuildable.

**Never write specs for anything in `mock/`.** Not for the fixture, not for the
interceptor. A mock is a stand-in with a delete date; a spec asserting that a
hardcoded object still contains what it was typed with tests nothing, and it
turns a one-line deletion into a two-file one — friction on exactly the change
this whole section exists to make easy. If a mock file exists with a spec
beside it, delete the spec. This is the one exception to **one spec per source
file** in the Naming section below.

What the mock's correctness rests on instead: it is typed as the response
model, so a shape that drifts from the interface fails the build rather than a
test, and the interceptor imports the URL constant rather than retyping it.

`/api/contacts` and `/api/station` are both mocked today, and both mocks die in
the changes that land their real endpoints.

## `shared/` — the full map

| Folder        | Holds                                              |
| ------------- | -------------------------------------------------- |
| `components/` | reusable UI: button, modal, badge, app chassis     |
| `directives/` | reusable DOM behaviour: autofocus, infinite scroll |
| `pipes/`      | formatting: money, dates, localisation             |

The app chassis (`header/`, `footer/`, `shell/`) lives in
`shared/components/`, not in a top-level `layout/`. It is stateless and couples
nothing, so the instance-count test puts it here. `Header` binding `routerLink`
to this app's routes does not change that — route paths are configuration, and
two consumers of `Header` could never affect each other. The only consequence
is that it isn't portable to a *different* app, which would matter if `shared/`
meant "extractable to a library". Here it means "shared within this app".

## `features/` — the full map

| Folder                | Holds                                     |
| --------------------- | ----------------------------------------- |
| *(feature root)*      | the page component                        |
| `<child>/`            | components used only by this feature      |
| `state/`              | feature state (signals, store)            |
| `facade/`             | orchestrates data-access + state          |
| `guards/`             | feature-specific route guards             |
| `<feature>.routes.ts` | lazy-loaded child routes                  |

Two folders are **excluded** from a feature on purpose:

- **`data-access/`** — hoisted to `core/data-access/`, so one feature never
  imports another's client.
- **`pages/` + `components/`** — the smart/dumb split, see below.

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
  two files. The sole exception is `mock/`, which gets no specs at all — see
  [`mock/` is scaffolding, not a fixture](#mock-is-scaffolding-not-a-fixture).
- Feature folders are named for the page; `core/data-access/` folders are named
  for the URL.
