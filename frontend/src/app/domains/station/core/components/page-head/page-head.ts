import { Component, input } from '@angular/core';

/**
 * One label/value pair in the head's stats row: a caption over a figure, in
 * the order a reader reads them.
 */
export interface HeadStat {
  label: string;
  value: string;
}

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
 * Stats are optional and rendered as a `<dl>` beside the text. A page with
 * nothing to count passes none and gets no list at all, rather than an empty
 * one with a border hanging off the side of the heading.
 *
 * No sky graphic. The design mock styles a `.head-sky` of its own — a
 * three-stop gradient over five stars — and draws it nowhere. This band keeps
 * the station's 70-star sky instead, because being the same sky on every page
 * below Home is the whole point of the component.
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

  /**
   * The figures beside the heading. Empty by default, which is what keeps a
   * page that has none from having to say so.
   */
  readonly stats = input<readonly HeadStat[]>([]);
}
