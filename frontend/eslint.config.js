// @ts-check
const eslint = require('@eslint/js');
const { defineConfig } = require('eslint/config');
const tseslint = require('typescript-eslint');
const angular = require('angular-eslint');
const prettierConfig = require('eslint-config-prettier/flat');

module.exports = defineConfig([
  {
    // `ng lint` never walks these — its builder is scoped to src/**. This is
    // for the other entry points: a bare `npx eslint .`, and the IDE's ESLint
    // extension, which reads this file directly and knows nothing of
    // angular.json. angular-skills/ is a third-party submodule that must never
    // be modified, so ignoring it is what guarantees no `--fix` reaches it.
    ignores: ['dist/', '.angular/', 'node_modules/', '.claude/skills/angular-skills/'],
  },
  {
    files: ['**/*.ts'],
    extends: [
      eslint.configs.recommended,
      tseslint.configs.recommended,
      tseslint.configs.recommendedTypeChecked,
      tseslint.configs.stylistic,
      angular.configs.tsRecommended,
    ],
    languageOptions: {
      parserOptions: {
        // `projectService` over `parserOptions.project`: it resolves each file
        // through the solution-style root tsconfig, so the two leaf configs
        // (app and spec) never have to be restated here and then drift out of
        // sync with the real ones.
        projectService: true,
        tsconfigRootDir: __dirname,
      },
    },
    processor: angular.processInlineTemplates,
    rules: {
      '@angular-eslint/directive-selector': [
        'error',
        {
          type: 'attribute',
          prefix: 'app',
          style: 'camelCase',
        },
      ],
      '@angular-eslint/component-selector': [
        'error',
        {
          type: 'element',
          prefix: 'app',
          style: 'kebab-case',
        },
      ],
    },
  },
  {
    // The dependency direction the folder layout exists to express: the app
    // shell may not reach down into a domain, and neither tier's core/ or
    // shared/ may reach into features/. Enforced rather than documented
    // because an unenforced arrow is just a naming convention — and because
    // the first violation is the cheapest one to catch, when a shared
    // component quietly injects something that ties it to one page.
    files: ['src/app/core/**/*.ts', 'src/app/shared/**/*.ts'],
    rules: {
      'no-restricted-imports': [
        'error',
        {
          patterns: [
            {
              group: ['**/features/**'],
              message:
                'core/ and shared/ must not depend on features/. Features use the engine; the engine does not know the features exist.',
            },
            {
              group: ['**/domains/**', '@station/**'],
              message:
                'The app-wide core/ and shared/ must not depend on a domain. Only app.routes.ts and app.config.ts compose domains.',
            },
          ],
        },
      ],
    },
  },
  {
    // The same arrow one tier down, inside a domain.
    //
    // When a second domain lands, add its alias to tsconfig.json and one block
    // per domain banning the others, which is the rule that keeps domains from
    // fusing:
    //
    //   files: ['src/app/domains/station/**/*.ts'],
    //   rules: { 'no-restricted-imports': ['error', { patterns: [{
    //     group: ['@amazing-project/**'],
    //     message: 'Domains must not import each other. Shared code moves up to app/core or app/shared.',
    //   }] }] },
    //
    // Aliases are what make that expressible: a relative path to a sibling
    // domain (`../../../amazing-project/x`) contains no segment to match on.
    // The cross-feature ban inside a domain has that same problem and no
    // alias to fix it — sibling features are reached as `../projects/projects`
    // — so it stays a review item until eslint-plugin-boundaries is worth
    // adding.
    files: ['src/app/domains/*/core/**/*.ts', 'src/app/domains/*/shared/**/*.ts'],
    rules: {
      'no-restricted-imports': [
        'error',
        {
          patterns: [
            {
              group: ['**/features/**', '@station/features/**'],
              message:
                "A domain's core/ and shared/ must not depend on its features/. Features use the domain; the domain does not know the features exist.",
            },
          ],
        },
      ],
    },
  },
  {
    // Specs run against the DOM and TestBed, so some rules calibrated for
    // application code can be wrong here. Intentionally empty: rules get
    // disabled only once a real finding shows one is wrong, never pre-emptively.
    files: ['**/*.spec.ts'],
    rules: {},
  },
  {
    files: ['**/*.html'],
    extends: [angular.configs.templateRecommended, angular.configs.templateAccessibility],
    rules: {
      // Not in templateAccessibility (ships only in templateAll). A positive
      // tabindex overrides the document's natural focus order.
      '@angular-eslint/template/no-positive-tabindex': 'error',
    },
  },
  // Must stay LAST. It switches off every rule that would report formatting,
  // leaving that to Prettier alone — and later entries override earlier ones,
  // so anything appended below this line turns those rules back on.
  prettierConfig,
]);
