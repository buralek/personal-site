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
- **Frontend** — the URL constant exported from each
  `core/data-access/<resource>/<resource>-api.service.ts`, the response model
  interfaces that mirror the payload field-for-field, and the data-access
  folder names, which *are* the URL segment per
  [project-structure.md](../../frontend/.claude/rules/project-structure.md).

A URL is agreed once and spelled twice. Neither side picks it alone, and a
frontend task that invents a route is making a backend decision.

## No project-level adaptations have been adopted

The guide is taken as-is. There is no local subset, no "the parts we follow",
no recorded deviations. If a guideline turns out to be wrong for this project,
the deviation gets written **here**, with its reason, in the same change that
takes it — never left implicit in code.