# CSS Conventions

## Units

- Use `rem` for `font-size` and for spacing/layout dimensions (`padding`,
  `margin`, `gap`, `width`, `height`, `border-radius`, positioning offsets)
  that should scale together. This is what makes a future mobile breakpoint
  a small, centralized change instead of touching every component.
- Use `px` only for things that must stay crisp/fixed regardless of scale:
  hairline borders (`border: 1px solid ...`), `box-shadow` blur/spread
  values, and similar sub-pixel detail.
- `letter-spacing` is the one common exception: keep it in `em`. It should
  scale with that element's *own* font-size (tracking), not the root, so
  `rem` (or `px`) would be wrong there.
- Avoid `em` everywhere else — it's relative to the *parent's* font-size and
  compounds unpredictably across nested components; `rem` always resolves
  against the root instead.
- Don't hardcode `html { font-size: ... }` — leave the root at the browser
  default (16px) so `rem` values keep respecting user/OS accessibility
  font-size settings. Conversion: `px ÷ 16 = rem`.
- Round `rem` values to at most 2 decimal places. `px ÷ 16` sometimes
  produces long fractions (`5px` → `0.3125rem`) that are needless precision
  for a visual value — round to `0.31rem` instead.

## Layout: prefer Flexbox

Prefer `display: flex` for layout wherever possible — reach for it by
default over floats, absolute positioning, or CSS Grid. See
[the CSS-Tricks Guide to Flexbox](https://css-tricks.com/snippets/css/a-guide-to-flexbox/)
for the full property reference.