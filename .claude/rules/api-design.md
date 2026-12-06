# REST API Design

Every HTTP API in this repo — the endpoints the backend serves and the URLs the
frontend calls — follows the
[Zalando RESTful API Guidelines](https://opensource.zalando.com/restful-api-guidelines/)
([source repo](https://github.com/zalando/restful-api-guidelines)).

That document is the authority. This file exists to say that it binds, that it
binds **both** sides of the wire, and that nothing in this repo overrides it —
not existing code, not an example in another rule.

## It binds the frontend too, not just the backend

API guidelines are usually read as a backend concern. Here they reach the
frontend as well, because the frontend spells the same URLs and derives its own
structure from them:

- **Backend** — controller mappings and path segments, query parameters,
  request/response DTO property names, status codes, error payloads.
- **Frontend** — the path constant exported from each
  `core/data-access/<resource>/<resource>-api.service.ts` (joined to the host
  from `APP_CONFIG`), the response model
  interfaces that mirror the payload field-for-field, and the data-access
  folder names, which *are* the URL segment per
  [project-structure.md](../../frontend/.claude/rules/project-structure.md).

A URL is agreed once and spelled twice. Neither side picks it alone, and a
frontend task that invents a route is making a backend decision.

## Naming: the case depends on the position

Four cases, and they differ by where the word sits. Check the position before
spelling the word.

| Position             | Case                                     | Rule                                                                      |
| -------------------- | ---------------------------------------- | ------------------------------------------------------------------------- |
| Path segments        | `kebab-case` — `^[a-z][a-z\-0-9]*$`      | [129](https://opensource.zalando.com/restful-api-guidelines/#129) **MUST** |
| Query parameters     | `snake_case`                             | [130](https://opensource.zalando.com/restful-api-guidelines/#130) **MUST** |
| JSON property names  | `snake_case` — `^[a-z_][a-z_0-9]*$`      | [118](https://opensource.zalando.com/restful-api-guidelines/#118) **MUST** |
| Enum values          | `UPPER_SNAKE_CASE`                       | [240](https://opensource.zalando.com/restful-api-guidelines/#240) SHOULD   |

All four in one line:

```
GET /control-panels?sort_by=updated_at   →   { "commits_this_week": 7, "level": "BUSY" }
```

Kebab-case binds *concrete* path segments; path parameter names are not
covered by 129. Write them kebab-case anyway — `{project-id}`, not
`{project_id}` — so one path reads one way throughout.

## Naming: what decides the URL itself

- **No version in the path** —
  [115](https://opensource.zalando.com/restful-api-guidelines/#115) **MUST**.
  There is no `/v1`; versioning is by media type.
- **No `/api` base path** —
  [135](https://opensource.zalando.com/restful-api-guidelines/#135) SHOULD.
  Resources sit at the root of their host, and the base path belongs to the
  OpenAPI `servers` object rather than to any resource path.
- **Collection names are plural** —
  [134](https://opensource.zalando.com/restful-api-guidelines/#134) **MUST**.
  Plural even when the resource holds exactly one thing.
- **Every payload is an object, never an array** —
  [110](https://opensource.zalando.com/restful-api-guidelines/#110) **MUST**.
  A collection is `{ "<resource>": [ … ] }`, which is what lets one grow a
  cursor or a total later without breaking its clients. The array is named for
  what it holds rather than the guidelines' generic `items` — see the deviation
  below. A single-instance resource is its own representation at the top level
  — its fields, no wrapper — not a one-element array; see the deviation below
  for that too.

## The shape this repo serves

Two origins. The API gets its own host because the FE owns client-side routes
named after the same things the API serves — `/projects`, `/hobbies` — and one
origin cannot answer a single path with both `index.html` and JSON.

| Origin                     | Serves                    |
| -------------------------- | ------------------------- |
| `https://buralek.com`      | the Angular FE            |
| `https://api.buralek.com`  | every resource, at root   |

```
GET    /control-panels            { "availability": { … }, … }   singleton
GET    /contacts                  { "contacts": [ … ] }
GET    /contacts/{contact-id}     one contact
PUT    /contacts/{contact-id}     create or replace one contact   owner token
DELETE /contacts/{contact-id}     delete one contact              owner token
GET    /hobbies                   { "hobbies":  [ … ] }
GET    /projects                  { "projects": [ … ] }   station-owned summaries
GET    /projects/{project-id}     one project
GET    /projects/{project-id}/…   that project's own resources
```

Reads are public. Every write needs the owner's bearer token, so the FE never
writes: a token in browser code would be public, and CORS refuses the
`Authorization` header anyway. A contact's id is chosen by the owner, so `PUT`
creates as well as replaces, per
[148](https://opensource.zalando.com/restful-api-guidelines/#148): `201` with
`Location` for a new id, `200` for a replacement.

`/projects` and `/projects/{project-id}` are the station's: the index lists
every project, so no single project's backend could serve it. Everything
deeper belongs to that project's own backend. One deployment answers all of it
today, so nothing routes between them yet — the split is what a gateway will
need when the first project backend ships on its own.

Because the API host is absolute, the frontend cannot reach it through a dev
proxy: proxying `/hobbies` from `ng serve` would recreate the collision the
separate host exists to prevent. Dev calls the same absolute URLs, with the
host read from `frontend/public/config.json`, and the backend allows the
`ng serve` origin via CORS.

## No project-level adaptations have been adopted

The guide is taken as-is. There is no local subset and no "the parts we
follow". If a guideline turns out to be wrong for this project, the deviation
gets written **here**, with its reason, in the same change that takes it —
never left implicit in code.

Six deviations stand.

**No one-element collections.**
[134](https://opensource.zalando.com/restful-api-guidelines/#134)'s second
sentence requires a *resource singleton* to be "modeled as a collection with
cardinality 1 including definition of `maxItems` = `minItems` = 1 for the
returned `array` structure". A singleton is served here as its own
representation at the top level instead:

```
GET /control-panels   →   { "availability": { … }, "station_state": { … }, … }
```

The array-of-one buys one thing: room to reach N without a breaking change.
Nothing served as a singleton here is headed for N — one station has one
control panel — so the array would be a permanently empty degree of freedom,
paid for on every read by an `items[0]` that is typed `undefined` where the
contract says it cannot be. Nor is a named wrapper property any better: it
costs the same unwrap to buy the same unwanted room. 110 still holds — the top
level is an object, so a field can still be added — and so does 134's first
sentence: the path stays `/control-panels`, plural.

**A collection array is named for its resource, not `items`.** The pagination
section of the guidelines names a collection's array `items`
([248](https://opensource.zalando.com/restful-api-guidelines/#248)), which is
generic on purpose — it lets one client walk any paginated collection without
knowing what it holds. Nothing here walks collections generically: every
consumer is written against one endpoint and already knows what came back. So
the name is spent on saying what the array holds instead, and
`response.contacts` reads at the call site where `response.items` needs the URL
above it to be understood.

The cost is real and accepted: a generic pagination client, or a shared
envelope type over `items`, would have to be written per resource. Neither
exists, and 110's actual requirement — a top-level object, so a cursor or a
total can be added later — is untouched, because that is about the wrapper
being an object rather than about what the array inside it is called.

Applies to every collection this API serves, not only `/contacts`. One
endpoint spelling it one way and the next another would cost the consistency
that is the only thing a generic name was buying.

**One host for every service.**
[224](https://opensource.zalando.com/restful-api-guidelines/#224) names each
API's host for its function (`shipment-orders.zalandoapis.com`).
`api.buralek.com` fronts every service here, so no functional name would be
true of it — there is one deployment, and splitting the hostname would mean
splitting that first.

**Code first, not API first.**
[100](https://opensource.zalando.com/restful-api-guidelines/#100) requires an
API to be defined in OpenAPI before its implementation is written. Here the
backend's springdoc annotations (`@Tag`, `@Operation`, `@Schema`) generate the
spec, so the code is the contract's source of truth. The contracts this API
serves were first written as the FE's `model/*.ts` types, before any spec
existed, so no spec-first step ever took place.

The cost: no review of a contract happens before code exists. The guard
against that is this rule: a URL is agreed once and spelled twice, and the FE
model mirrors the payload field for field.

**No committed spec file.**
[101](https://opensource.zalando.com/restful-api-guidelines/#101) asks for one
self-contained OpenAPI YAML file under version control. A spec generated from
the code meets neither condition, and none is exported. A committed YAML would
be a second copy of the contract, written by a build step and drifting the
moment someone forgets to run it.

The cost: the contract has no reviewable diff of its own. A change to it shows
up as a change to a controller or a DTO.

**The spec is not published.**
[192](https://opensource.zalando.com/restful-api-guidelines/#192) requires the
spec of any API used outside its own component to be published. Here the spec
and Swagger UI are served on the management port only, at
`/actuator/openapi` and `/actuator/swagger-ui`, and that port is never routed
publicly. The API host serves resources and nothing else. The API has no
consumers beyond this repo's own FE and its owner, and both read the spec
from the code or through a port-forward.