# Project Structure

This file is the **only** authority on where a file goes under `frontend/src/app`.

## The tree

The shape, not an inventory — placeholders in `<angle brackets>` stand for
whatever a given folder actually holds. Each section below explains one branch.

```
src/app/
  app.ts / app.html / app.css      # root component: renders <app-shell />
  app.config.ts                    # composition root: providers
  app.routes.ts                    # composition root: mounts each domain

  core/                            # app-wide. ONE instance each: injected, stateful
    config/                        # environment + runtime config
    http/                          # interceptors that apply to every request
    auth/                          # auth service, guards, current user
    access/                        # entitlements, feature flags
    observability/                 # logging, metrics, tracing

  shared/                          # app-wide. MANY instances: stateless
    components/<component>/        # the app chassis + reusable UI
    directives/                    # reusable DOM behaviour
    pipes/                         # formatting
    styles/                        # stylesheets listed by many components

  domains/<domain>/                # one folder per backend
    core/                          # same meaning as above, scoped to this domain
      data-access/<resource>/      #   one folder per endpoint; name = URL segment
        <resource>-api.service.ts  #     the client + its exported URL constant
        model/                     #     response types
        mock/                      #     TEMPORARY — dies when the backend lands
    shared/                        # same meaning as above, scoped to this domain
      components/<component>/
      styles/                      #   stylesheets listed by many components
    features/<feature>/            # one folder per routed page, flat
      <feature>.ts / .html / .css  #   the page component
      <child>/                     #   components used only by this feature
      state/                       #   feature state
      facade/                      #   orchestrates data-access + state
      guards/                      #   feature-specific route guards
      <feature>.routes.ts          #   child routes, once it has any
    <domain>.routes.ts             # the domain's route table
    <domain>.providers.ts          # what the domain contributes to app providers
```

`src/styles.css`, a sibling of `app/`, holds the design tokens and the reset —
global scope only. Component styling stays in each component's own `.css`.

Mental model: **features use their domain; a domain uses the app shell; neither
looks the other way.**

## How to use this rule

The tree is the vocabulary, not a checklist. Most of those folders don't exist
here and may never — the point is that the *next* folder name is already
decided. Two rules for reading it:

1. **Only create a folder when you have a file to put in it.** An empty
   `core/auth/` is noise, and git won't track it anyway.
2. **When a listed folder is the right home, use that name exactly.** Don't
   coin `core/api/` when the tree says `core/http/`, or `shared/ui/` when it
   says `shared/components/`.

Adding a folder that's already in the tree needs no change to this file.

Deciding where a new file goes:

```
Which backend is it for?
  └─ one of them        → domains/<that domain>/
  └─ none, or all of them → the app root
Then, within that tier:
Is it injected (@Service, interceptor, guard, config token)?
  └─ yes → core/…      (pick the sub-folder from the map below)
  └─ no  → Is it a component / directive / pipe?
             └─ used by, or plausibly useful to, more than one feature?
                  └─ yes → shared/…
                  └─ no  → features/<that feature>/
```

## `domains/` — one folder per backend

A domain is everything the app holds for one backend: its REST clients, its
pages, and its own `core/` and `shared/`. The station site is a domain; each
project, having its own backend, is another.

The rule is derived, not chosen: **a domain exists because a backend exists.**
Nothing about how those backends are addressed — separate hosts, path prefixes,
one origin — reaches this tier, because what it separates is ownership of code.

A domain **contains** features; it is not one. "Features stay flat" holds
inside a domain.

## Root or domain: start in the domain

> **Start in the domain. Promote to the root only when a second domain needs
> it.**

`app/core/` and `app/shared/` hold what belongs to every domain: the chassis,
the router, interceptors that apply to every request. Everything else starts in
the domain that uses it and moves up when a second one needs it — never
sideways. The rule fails safe: something wrongly left in a domain is found the
moment a second domain wants it, while something wrongly hoisted is never
found.

## `core/` vs `shared/`: decide by instance count

Both are reachable from every feature in their tier, so "is it reused?" cannot
tell them apart. The rule that can:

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

**Worked example.** `buildings-catalog.ts` looks like a `core/` candidate — it
is domain knowledge — but it is a frozen constant: no instance, no state,
nothing to couple through, so it sits beside its component in
`domains/station/shared/components/building/`. If buildings ever came from the
backend, the catalog would move to `core/data-access/buildings/` and the
component would not.

## `core/` — the full map

| Folder           | Tier        | Holds                                                  |
| ---------------- | ----------- | ------------------------------------------------------ |
| `data-access/`   | domain      | REST clients, response models, temporary mocks         |
| `config/`        | app         | environment and runtime configuration                  |
| `http/`          | app         | interceptors that apply to *every* request             |
| `auth/`          | app         | authentication service, route guards, current user     |
| `access/`        | app         | entitlements, feature flags, access-control service    |
| `observability/` | app         | logging, metrics, tracing                              |

Nothing else belongs directly in a `core/`. A singleton that fits none of these
is a sign the map needs a new entry — add it here in the same change, don't
drop the file at `core/` root.

Note the split between `data-access/` and `http/`: a client for one endpoint
belongs to one backend, so it is `domains/<domain>/core/data-access/<resource>/`;
an interceptor that applies to *every* request is `app/core/http/`. A mock
interceptor is neither — it fakes one resource, so it stays in that resource's
`mock/`.

### `core/data-access/` mirrors the backend's URLs

REST clients and their models live in `core/data-access/<resource>/`, where
**the folder name is the URL segment**. Nothing to decide about singular vs
plural — the backend already decided. Because the folder sits inside a domain,
two backends may both serve `/contacts` without colliding.

What the URL may look like in the first place is not this rule's call: the
route, its segments and its payload field names all follow the Zalando
RESTful API Guidelines, which bind the frontend as much as the backend — see
[api-design.md](../../../.claude/rules/api-design.md). Inventing a route in a
frontend task is making a backend decision.

```
domains/<domain>/core/data-access/<resource>/
  <resource>-api.service.ts   # the client + its exported URL constant
  model/                      # response types
  mock/                       # TEMPORARY — see below
```

Export the URL as a constant from the service (`CONTACTS_URL`) so a mock
responder — and the spec — import the same string the client uses, and the
three cannot drift.

### `mock/` is scaffolding, not a fixture

**No real backend means a mock.** If the backend does not serve a resource's
route yet, that resource gets a `mock/`. Not a judgment call about whether the
data is "needed enough": an endpoint that never answers leaves every component
downstream of it impossible to build by eye, and the frontend has to be
reviewable ahead of the backend.

**Register it unconditionally**, never behind `isDevMode()`. What decides
whether a mock answers is whether the backend serves that route yet, which is
not the same question as which build is running: the site is deployed ahead of
its API, so a dev-gated mock leaves the live page rendering its error state.

Delete it — the whole directory, plus its entry in the domain's
`<domain>.providers.ts` — in the same change that first points the app at the
real route. That deletion is the entire frontend cost of the backend going
live, which is why the mock sits at the transport layer and never inside the
service: everything above the interceptor is already the real code path.

A mock that outlives its endpoint becomes a second source of truth for the
response shape, and the two drift silently, because only one is ever exercised
in production. Its own directory is what makes the deletion obvious — mock
files sitting beside the service read as permanent, and nobody deletes what
looks load-bearing.

**Scope each interceptor to exactly one URL**, importing that resource's URL
constant from its service — one interceptor per resource, never a catch-all.
Two consequences make that worth the words:

- **Endpoints fail independently.** One route's mock or backend misbehaving
  cannot blank a component fed by another.
- **A disconnected state stays checkable by toggling one mock off.** Loading
  and error rendering — the "SIGNAL LOST" states — is a real requirement, and
  the way to verify it is to comment that one resource's interceptor out of the
  domain's providers and reload. Not by leaving the endpoint dead, which
  verifies the error state at the price of making everything else unbuildable.

**Never write specs for anything in `mock/`.** A spec asserting that a
hardcoded object still contains what it was typed with tests nothing, and it
turns a one-line deletion into a two-file one. If a mock file has a spec beside
it, delete the spec. This is the one exception to **one spec per source file**
in the Naming section below.

Its correctness rests on types instead: the fixture is typed as the response
model, so a drifting shape fails the build, and the interceptor imports the URL
constant rather than retyping it.

## `shared/` — the full map

| Folder        | Holds                                              |
| ------------- | -------------------------------------------------- |
| `components/` | reusable UI: button, modal, badge, app chassis     |
| `directives/` | reusable DOM behaviour: autofocus, infinite scroll |
| `pipes/`      | formatting: money, dates, localisation             |
| `styles/`     | stylesheets more than one component lists          |

The app chassis (`header/`, `footer/`, `shell/`) lives in
`app/shared/components/` — it is the frame every domain renders inside.
Artwork and UI belonging to one domain live in that domain's `shared/`.

### `styles/` — a stylesheet two components list

A `.css` file with no component of its own, named in the `styleUrls` of every
component built from it. It belongs here once a **second feature** lists it;
until then it sits beside the one component that uses it.

```ts
styleUrls: ['../../../shared/styles/panel.css', './station-control-panel.css'],
```

`styleUrls` are resolved relative to the component file — the `@station/*`
path aliases do **not** apply — so each depth spells its own `../`.

This is shared *source*, not a global rule: view encapsulation scopes a
separate copy to each component that lists it, so a sheet here can never leak
into a component that didn't ask for it. Global scope is `src/styles.css`, and
the two are not interchangeable.

Reach for a shared component instead whenever the thing being shared has
markup of its own. `styles/` is for the case where the markup differs per
consumer and only the styling is common — a plate that holds instruments on one
page and contact cards on another.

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

- **`data-access/`** — it lives at the domain's `core/`, so one feature never
  imports another's client.
- **`pages/` + `components/`** — no smart/dumb split. Every feature here has
  exactly one page component, so `pages/` would hold one file. Introduce the
  split *inside a single feature* if that one grows enough to need it.

## Composition root

`app.routes.ts` and `app.config.ts` are the only files that may name a domain.
`app/core/` and `app/shared/` must never reach into one.

Each domain declares what it contributes and the root spreads it:

- `<domain>.routes.ts` exports a `Routes` array. `app.routes.ts` spreads it.
- `<domain>.providers.ts` exports what the domain adds to app-wide providers.
  `app.config.ts` spreads it.

**Import a domain's route table statically, not behind `loadChildren`**, when
any of its routes must stay eager — `Home` is the landing page and belongs in
the initial bundle; lazy loading is then decided per route with `loadComponent`.
A project domain has no eager route, so it mounts with a real `loadChildren` at
`projects/<slug>` and lands in its own chunk. The `/projects` index belongs to
the station: it lists every project, so no single project's backend could serve
it.

## Path aliases

`tsconfig.json` maps one alias per tier: `@app/*` for the shell, `@station/*`
for the station domain. Every new domain adds its own entry.

Use the alias for any import that crosses a tier — a feature reaching its
domain's `core/` or `shared/`, anything reaching `@app/`. Keep relative paths
within a folder and its subfolders, where they survive the folder moving as a
unit. Aliases are also what make the boundary lintable: a relative path to a
sibling domain carries no segment a glob can match.

## Dependency direction

```
features → domain core        features → domain shared
domain   → app core           domain   → app shared
app core ↛ domain             app shared ↛ domain
domain   ↛ domain             feature   ↛ feature
core     ↛ features           shared    ↛ features
```

`core ↛ features` and `app ↛ domain` are enforced by `no-restricted-imports` in
[eslint.config.js](../../eslint.config.js), at both tiers. `domain ↛ domain`
becomes enforceable the moment a second domain has an alias — add its block
then. `feature ↛ feature` is **not** enforced: sibling features are reached by
relative path, which no glob can match, so it stays a review item.

When two features need the same thing it moves *up* to the domain; when two
domains do, up to the app. Never sideways.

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
  `contacts-api.service.ts` exporting `ContactsApiService`.
- **One spec per source file**, named for it: `building.spec.ts` covers
  `building.ts`. A spec with two `describe` blocks for two modules should be
  two files. The sole exception is `mock/`, which gets no specs at all — see
  [`mock/` is scaffolding, not a fixture](#mock-is-scaffolding-not-a-fixture).
- Domain folders are named for their backend; feature folders for the page;
  `core/data-access/` folders for the URL segment.
