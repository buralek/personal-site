import { Component, input } from '@angular/core';

/**
 * The slim dark band every page below Home opens with: a kicker, a display
 * title, and a lede, over the station's night sky.
 *
 * Its text arrives as inputs rather than projected content, which is a
 * deliberate limit. Emulated view encapsulation scopes this component's styles
 * to markup *this* component declares; anything a caller projects carries the
 * caller's scope instead, so a projected `<em>` inside the lede would not be
 * reached by the `.lede em` rule here. Owning the markup is what keeps the
 * head's typography in one file, and the alternative — `::ng-deep`, or every
 * page restating the emphasis colour — is worse than the lost flexibility.
 *
 * Artwork is the exception and is projected: where a comet sits in the band is
 * a decision belonging to the page that supplies it, not to the band.
 *
 * No stats and no sky graphic. The design mock styles a four-column `dl.stats`
 * and a `.head-sky` but draws neither; they are leftover CSS, and this grows a
 * slot for them when a page actually has stats to show.
 */
@Component({
  selector: 'app-page-head',
  templateUrl: './page-head.html',
  styleUrl: './page-head.css',
})
export class PageHead {
  readonly kicker = input.required<string>();

  /**
   * The display title. Named `heading`, not `title`: a `title` input would be
   * spelled `title="…"` at every call site, which is also a global HTML
   * attribute, and the browser would show it as a tooltip over the whole band.
   */
  readonly heading = input.required<string>();

  readonly lede = input.required<string>();

  /** Closing phrase of the lede, set in coral. Omitted, the lede is plain. */
  readonly ledeEmphasis = input<string>();
}
