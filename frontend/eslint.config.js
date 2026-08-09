// @ts-check
const eslint = require('@eslint/js');
const { defineConfig } = require('eslint/config');
const tseslint = require('typescript-eslint');
const angular = require('angular-eslint');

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
      tseslint.configs.stylistic,
      angular.configs.tsRecommended,
    ],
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
]);
