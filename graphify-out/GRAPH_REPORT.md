# Graph Report - .  (2026-06-06)

## Corpus Check
- Corpus is ~31,755 words - fits in a single context window. You may not need a graph.

## Summary
- 303 nodes · 312 edges · 35 communities (26 shown, 9 thin omitted)
- Extraction: 87% EXTRACTED · 13% INFERRED · 0% AMBIGUOUS · INFERRED: 40 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- [[_COMMUNITY_Angular App Core & Guards|Angular App Core & Guards]]
- [[_COMMUNITY_Angular Build Configuration|Angular Build Configuration]]
- [[_COMMUNITY_Angular Routing & Resolvers|Angular Routing & Resolvers]]
- [[_COMMUNITY_Frontend Package Dependencies|Frontend Package Dependencies]]
- [[_COMMUNITY_Angular App Bootstrap|Angular App Bootstrap]]
- [[_COMMUNITY_Angular Components & Services|Angular Components & Services]]
- [[_COMMUNITY_Graphify Pipeline Concepts|Graphify Pipeline Concepts]]
- [[_COMMUNITY_Angular CLI Commands|Angular CLI Commands]]
- [[_COMMUNITY_Angular Project Config|Angular Project Config]]
- [[_COMMUNITY_Angular CDK Accessibility|Angular CDK Accessibility]]
- [[_COMMUNITY_Angular Material & Skills|Angular Material & Skills]]
- [[_COMMUNITY_Angular Workspace Config|Angular Workspace Config]]
- [[_COMMUNITY_Claude Settings & Plugins|Claude Settings & Plugins]]
- [[_COMMUNITY_Spring Boot Backend|Spring Boot Backend]]
- [[_COMMUNITY_Angular Runtime Dependencies|Angular Runtime Dependencies]]
- [[_COMMUNITY_Component Styling & Host|Component Styling & Host]]
- [[_COMMUNITY_Angular Testing Fundamentals|Angular Testing Fundamentals]]
- [[_COMMUNITY_Angular Effects & Signals|Angular Effects & Signals]]
- [[_COMMUNITY_Graphify Extraction Spec|Graphify Extraction Spec]]
- [[_COMMUNITY_Claude Code Conventions|Claude Code Conventions]]
- [[_COMMUNITY_Graphify Export Formats|Graphify Export Formats]]
- [[_COMMUNITY_Angular Rendering Strategies|Angular Rendering Strategies]]
- [[_COMMUNITY_New App & Tailwind Setup|New App & Tailwind Setup]]
- [[_COMMUNITY_Graphify GitHub & Merge|Graphify GitHub & Merge]]
- [[_COMMUNITY_Angular Component Outputs|Angular Component Outputs]]
- [[_COMMUNITY_VSCode Launch Config|VSCode Launch Config]]
- [[_COMMUNITY_VSCode Tasks|VSCode Tasks]]
- [[_COMMUNITY_Route Animations|Route Animations]]
- [[_COMMUNITY_VSCode Extensions|VSCode Extensions]]
- [[_COMMUNITY_VSCode Angular Integration|VSCode Angular Integration]]
- [[_COMMUNITY_Root Claude Config|Root Claude Config]]
- [[_COMMUNITY_Frontend Claude Config|Frontend Claude Config]]
- [[_COMMUNITY_Project README|Project README]]
- [[_COMMUNITY_Angular Template Extension|Angular Template Extension]]

## God Nodes (most connected - your core abstractions)
1. `Angular Aria Reference` - 11 edges
2. `frontend` - 7 edges
3. `App` - 7 edges
4. `Angular CLI Guide` - 7 edges
5. `enabledPlugins` - 6 edges
6. `development` - 6 edges
7. `scripts` - 6 edges
8. `graphify reference: query, path, explain` - 6 edges
9. `Component Harnesses Reference` - 6 edges
10. `build` - 5 edges

## Surprising Connections (you probably didn't know these)
- `BackendApplication` --semantically_similar_to--> `App`  [INFERRED] [semantically similar]
  backend/src/main/java/buralek/site/backend/BackendApplication.java → frontend/src/app/app.ts
- `Graphify Skill (SKILL.md)` --conceptually_related_to--> `Graphify PreToolUse Hook`  [INFERRED]
  .claude/skills/graphify/SKILL.md → .claude/settings.json
- `Personal Site CLAUDE.md - graphify usage rules` --references--> `graphify reference: query, path, explain`  [EXTRACTED]
  CLAUDE.md → .claude/skills/graphify/references/query.md
- `graphify native CLAUDE.md integration` --conceptually_related_to--> `Personal Site CLAUDE.md - graphify usage rules`  [INFERRED]
  .claude/skills/graphify/references/hooks.md → CLAUDE.md
- `graphify --watch: folder watcher for auto-rebuild` --conceptually_related_to--> `graphify incremental update (--update)`  [INFERRED]
  .claude/skills/graphify/references/add-watch.md → .claude/skills/graphify/references/update.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Angular Frontend Bootstrap Pipeline** — src_main_bootstrapapplication, app_appconfig_appconfig, app_app_app, app_approutes_routes [EXTRACTED 1.00]
- **TypeScript Config Hierarchy (root → app/spec)** — frontend_tsconfigjson_tsconfig, frontend_tsconfigappjson_tsconfigapp, frontend_tsconfigspecjson_tsconfigspec [EXTRACTED 1.00]
- **Claude Project Configuration & Conventions System** — claude_settings_claudesettings, rules_claudeconventions_claudeconventions, graphify_skill_graphifyskill [INFERRED 0.85]
- **graphify query interface: query, path, explain, save-result** — concept_graphify_query, concept_graphify_path, concept_graphify_explain, concept_graphify_save_result [EXTRACTED 0.95]
- **JUnit 5 test patterns by layer: WebMvcTest, Mockito, DataJpaTest** — concept_junit5_webmvctest, concept_junit5_mockito_service, concept_junit5_datajpatest [EXTRACTED 0.95]
- **graphify export formats: wiki, neo4j, svg, graphml, mcp** — concept_graphify_wiki_export, concept_graphify_neo4j_export, concept_graphify_mcp_server [EXTRACTED 0.95]
- **Angular DI Core Pattern: Providers, Injectors, and inject()** — references_defining_providers_provider_types, references_hierarchical_injectors_element_injector, references_hierarchical_injectors_environment_injector, references_di_fundamentals_inject_fn, references_injection_context [INFERRED 0.85]
- **Angular Signal State Management: linkedSignal, computed, effect** — references_linked_signal_linked_signal_fn, references_effects_effect_fn, references_inputs_signal_input, references_effects_no_state_propagation, references_linked_signal_vs_computed [INFERRED 0.85]
- **Angular Router Data Flow: Routes, Resolvers, Loading Strategies** — references_define_routes_routes_array, references_data_resolvers_resolvefn, references_loading_strategies_lazy, references_define_routes_provide_router [INFERRED 0.85]
- **Angular Router Feature Cluster** — references_navigate_to_routes, references_route_guards, references_router_lifecycle, references_show_routes_with_outlets, references_route_animations, references_router_testing [INFERRED 0.90]
- **Angular Forms Pattern Cluster** — references_signal_forms, references_reactive_forms, references_template_driven_forms [INFERRED 0.85]
- **Angular Signals and Async Reactivity Cluster** — references_signals_overview, references_writable_signal, references_computed_signal, references_resource_api, references_signal_forms_api [INFERRED 0.85]

## Communities (35 total, 9 thin omitted)

### Community 0 - "Angular App Core & Guards"
Cohesion: 0.08
Nodes (30): Angular Feature Development Skill, App Root Template (app.html), Frontend Entry HTML (index.html), CanActivateFn Functional Guard, Computed Signal (computed()), FormBuilder / NonNullableFormBuilder, FormControl Class, FormField Directive ([formField]) (+22 more)

### Community 1 - "Angular Build Configuration"
Cohesion: 0.09
Nodes (25): build, serve, test, builder, configurations, defaultConfiguration, options, development (+17 more)

### Community 2 - "Angular Routing & Resolvers"
Cohesion: 0.10
Nodes (22): Data Resolvers Reference, ActivatedRoute (Resolver Data Access), withComponentInputBinding (Resolver), ResolveFn Type, Define Routes Reference, Nested Child Routes, provideRouter Function, Routes Array Configuration (+14 more)

### Community 3 - "Frontend Package Dependencies"
Cohesion: 0.11
Nodes (18): devDependencies, @angular/build, @angular/cli, @angular/compiler-cli, jsdom, prettier, typescript, vitest (+10 more)

### Community 4 - "Angular App Bootstrap"
Cohesion: 0.14
Nodes (9): App, appConfig, routes, App Component Tests, BackendApplication, BackendApplicationTests, Angular Standalone Component with Signals, String (+1 more)

### Community 5 - "Angular Components & Services"
Cohesion: 0.12
Nodes (18): ng generate Command, Angular Components Reference, @Component Decorator, Angular Template Control Flow (@if @for @switch), Standalone Components, Creating Services Reference, inject() Function (Services), @Service Decorator (+10 more)

### Community 6 - "Graphify Pipeline Concepts"
Cohesion: 0.14
Nodes (17): graphify build_merge: merge new extraction into existing graph, graphify native CLAUDE.md integration, graphify cluster-only re-clustering, graphify explain: single-node explanation, graphify incremental update (--update), graphify ingest: URL ingestion pipeline, graphify path: shortest path between concepts, graphify post-commit hook (+9 more)

### Community 7 - "Angular CLI Commands"
Cohesion: 0.15
Nodes (15): Angular CLI Guide, ng add Command, ng build Command, ng deploy Command, ng serve Development Server, ng test Command, Component Harnesses Reference, HarnessLoader (+7 more)

### Community 8 - "Angular Project Config"
Cohesion: 0.15
Nodes (12): cli, packageManager, prefix, projectType, root, schematics, sourceRoot, newProjectRoot (+4 more)

### Community 9 - "Angular CDK Accessibility"
Cohesion: 0.24
Nodes (12): Angular Aria Reference, Angular Aria Accordion Directive, Angular Aria Combobox/Select/Multiselect Directive, Angular Aria Grid Directive, Headless Accessible Directives Pattern, Angular Aria Listbox Directive, Angular Aria Menu and Menubar Directive, @angular/aria Package (+4 more)

### Community 10 - "Angular Material & Skills"
Cohesion: 0.25
Nodes (9): Angular Developer Guidelines Skill, Angular Material Patterns Skill, Angular Skills README, Angular legacy animations DSL (@angular/animations, deprecated), Angular Material Design 3 theming, Angular native CSS animations (animate.enter/leave, v20.2+), Angular Signal Forms (v21+), Angular Animations Reference (+1 more)

### Community 11 - "Angular Workspace Config"
Cohesion: 0.22
Nodes (7): appConfig, routes (Angular Router), Angular Workspace Config, Frontend Package (Angular 22), tsconfig.json (root TypeScript config), bootstrapApplication (main entry), Angular CLI MCP Server

### Community 12 - "Claude Settings & Plugins"
Cohesion: 0.22
Nodes (8): enabledPlugins, frontend-design@claude-plugins-official, jdtls-lsp@claude-plugins-official, security-guidance@claude-plugins-official, skill-creator@claude-plugins-official, typescript-lsp@claude-plugins-official, hooks, PreToolUse

### Community 13 - "Spring Boot Backend"
Cohesion: 0.31
Nodes (9): Hexagonal Architecture (Ports & Adapters), JUnit 5 @DataJpaTest repository adapter test pattern, JUnit 5 @ExtendWith(MockitoExtension) service test pattern, JUnit 5 @WebMvcTest controller test pattern, Spring Boot DTO patterns (request/response), Spring Boot error handling with RFC 7807 ProblemDetail, java-unit Skill: Writing JUnit 5 Tests Procedure, Spring Boot Best Practices Rule (+1 more)

### Community 14 - "Angular Runtime Dependencies"
Cohesion: 0.22
Nodes (9): dependencies, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/platform-browser, @angular/router, rxjs (+1 more)

### Community 15 - "Component Styling & Host"
Cohesion: 0.25
Nodes (8): Component Styling Reference, :host CSS Selector, ::ng-deep CSS Selector, View Encapsulation, Host Elements Reference, HostAttributeToken, host Property in @Component, @HostBinding / @HostListener (Legacy)

### Community 16 - "Angular Testing Fundamentals"
Cohesion: 0.33
Nodes (7): Frontend README, ComponentFixture Testing Handle, Router Testing with RouterTestingHarness Reference, RouterTestingHarness, TestBed Angular Testing Utility, Testing Fundamentals Reference, Zoneless Async-First Testing Philosophy

### Community 17 - "Angular Effects & Signals"
Cohesion: 0.38
Nodes (7): Effects Reference (effect & afterRenderEffect), afterRenderEffect() Function, effect() Function, No State Propagation via Effects (Anti-pattern), linkedSignal Reference, linkedSignal() Function, linkedSignal vs computed vs effect Decision

### Community 18 - "Graphify Extraction Spec"
Cohesion: 0.33
Nodes (6): graphify confidence score rubric, graphify extraction subagent, graphify node ID format convention, Whisper audio transcription for graphify, graphify reference: extraction subagent prompt, graphify reference: transcribe video and audio

### Community 19 - "Claude Code Conventions"
Cohesion: 0.40
Nodes (5): Claude Settings, Graphify PreToolUse Hook, Rules vs Skills Convention, Graphify Skill (SKILL.md), Claude Configuration Conventions (rules)

### Community 20 - "Graphify Export Formats"
Cohesion: 0.40
Nodes (5): graphify MCP server (stdio, exposes graph query tools), graphify Neo4j export, graphify token reduction benchmark, graphify wiki export, graphify reference: extra exports and benchmark

### Community 21 - "Angular Rendering Strategies"
Cohesion: 0.50
Nodes (5): Client-Side Rendering (CSR), Hydration (Full and Incremental), Rendering Strategies Reference, Static Site Generation (SSG / Prerendering), Server-Side Rendering (SSR)

### Community 22 - "New App & Tailwind Setup"
Cohesion: 0.67
Nodes (3): Angular New App Skill, Tailwind CSS with Angular Reference, Tailwind CSS v4 Setup Pattern

### Community 23 - "Graphify GitHub & Merge"
Cohesion: 0.67
Nodes (3): graphify clone: GitHub repo cloning, graphify merge-graphs: cross-repo graph merge, graphify reference: GitHub clone and cross-repo merge

### Community 24 - "Angular Component Outputs"
Cohesion: 1.00
Nodes (3): @Output Decorator Legacy API, output() Function-based Output API, Outputs (Custom Events) Reference

## Knowledge Gaps
- **133 isolated node(s):** `skill-creator@claude-plugins-official`, `jdtls-lsp@claude-plugins-official`, `security-guidance@claude-plugins-official`, `frontend-design@claude-plugins-official`, `typescript-lsp@claude-plugins-official` (+128 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **9 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ng generate Command` connect `Angular Components & Services` to `Angular CLI Commands`?**
  _High betweenness centrality (0.039) - this node is a cross-community bridge._
- **Why does `Angular CLI Guide` connect `Angular CLI Commands` to `Angular Components & Services`?**
  _High betweenness centrality (0.028) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `App` (e.g. with `Angular Standalone Component with Signals` and `BackendApplication`) actually correct?**
  _`App` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `skill-creator@claude-plugins-official`, `jdtls-lsp@claude-plugins-official`, `security-guidance@claude-plugins-official` to the rest of the system?**
  _138 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Angular App Core & Guards` be split into smaller, more focused modules?**
  _Cohesion score 0.08045977011494253 - nodes in this community are weakly interconnected._
- **Should `Angular Build Configuration` be split into smaller, more focused modules?**
  _Cohesion score 0.08666666666666667 - nodes in this community are weakly interconnected._
- **Should `Angular Routing & Resolvers` be split into smaller, more focused modules?**
  _Cohesion score 0.09956709956709957 - nodes in this community are weakly interconnected._