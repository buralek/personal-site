import {
  afterNextRender,
  Component,
  computed,
  DestroyRef,
  ElementRef,
  inject,
  input,
  output,
  signal,
  viewChild,
} from '@angular/core';

import { Project } from '@station/core/data-access/projects/model/project.model';
import { dossierNameId, FacilityDossier } from '../facility-dossier/facility-dossier';
import { Box, placeCard } from './card-placement';

/**
 * A facility's dossier, floated on the map beside the structure it describes.
 *
 * The card's content is `FacilityDossier`'s. What is here is only what the map
 * adds: where the card sits, the nub aimed at the structure, and the two ways
 * to close it — the × projected into the card's head, and Escape.
 *
 * Holds no selection of its own. The page decides which facility is selected
 * and renders this card for it, so a second structure swaps the content rather
 * than stacking a second card — and a closed card is **absent**, not hidden,
 * which is what keeps focusable children out of the accessibility tree.
 *
 * Non-modal on purpose: no focus trap and no inert background, so a reader
 * comparing two facilities can click the next structure without dismissing
 * this one first.
 */
@Component({
  selector: 'app-facility-inspector',
  imports: [FacilityDossier],
  templateUrl: './facility-inspector.html',
  styleUrl: './facility-inspector.css',
  host: {
    role: 'complementary',
    '[attr.aria-labelledby]': 'nameId()',
    '[class.side-left]': "placement()?.side === 'left'",
    '[class.side-right]': "placement()?.side === 'right'",
    '[style.left.px]': 'placement()?.left',
    '[style.top.px]': 'placement()?.top',
    /* Rendered but not yet shown: the card has to be in the DOM to be measured,
       and a reader must never see it at the position it had before that. */
    '[style.visibility]': "placement() ? 'visible' : 'hidden'",
    /* Escape closes from anywhere on the page, not only from inside the card —
       the reader's hands may be nowhere near it. The listener lives here
       because the card lives exactly as long as the thing it closes. */
    '(document:keydown.escape)': 'closed.emit()',
  },
})
export class FacilityInspector {
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly dossier = viewChild.required(FacilityDossier);

  readonly project = input.required<Project>();

  /** The selected structure's box, in the map band's pixels. */
  readonly structure = input.required<Box>();

  /** The map band the card has to stay inside, in pixels. */
  readonly band = input.required<{ width: number; height: number }>();

  /**
   * Asked to close, by Escape or by the × button.
   *
   * Named `closed` rather than `close`, which is a native event on `<dialog>`
   * and `window`: an output sharing a native event's name also catches that
   * event bubbling from anything inside the card.
   */
  readonly closed = output<void>();

  /** The dossier's name element, which names this region. */
  protected readonly nameId = computed(() => dossierNameId(this.project()));

  /**
   * The card's own measured size, and the height of its head.
   *
   * Measured rather than derived: the card's height follows its summary and
   * its chip row, so only the rendered thing knows it. `null` until the first
   * measurement, which is what keeps the card hidden for that frame.
   */
  private readonly measured = signal<{ card: Box; headHeight: number } | null>(null);

  /**
   * Where the card sits, or `null` before it has been measured.
   *
   * The geometry itself is a plain function, tested on its own — this only
   * feeds it the four things it needs.
   */
  protected readonly placement = computed(() => {
    const measured = this.measured();

    return measured
      ? placeCard(this.structure(), this.band(), measured.card, measured.headHeight)
      : null;
  });

  constructor() {
    /**
     * Scoped to this card rather than to `window`: the only size that changes
     * here is the card's own, and it changes when a different facility is
     * selected as well as when the window moves. A `ResizeObserver` reports
     * both, and reports the first one immediately, which is what places the
     * card on the frame after it renders.
     */
    const observer = new ResizeObserver(() => {
      const card = this.host.nativeElement.getBoundingClientRect();

      this.measured.set({
        card: { x: 0, y: 0, width: card.width, height: card.height },
        headHeight: this.dossier().head().nativeElement.getBoundingClientRect().height,
      });
    });

    // After the first render: the callback reads the dossier's head, which is
    // a view child and does not exist until then.
    afterNextRender(() => observer.observe(this.host.nativeElement));
    inject(DestroyRef).onDestroy(() => observer.disconnect());
  }
}
