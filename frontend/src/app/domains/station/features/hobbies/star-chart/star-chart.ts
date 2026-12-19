import { Component, input } from '@angular/core';

import { HobbiesSky } from '@station/core/components/hobbies-sky/hobbies-sky';
import { Hobby } from '@station/core/data-access/hobbies/model/hobby.model';

/**
 * One hobby's chart in the star atlas: its sky, the catalogue number printed
 * over that sky, a caption, and four corner brackets around the card.
 *
 * The number and the brackets are this component's markup rather than part of
 * the sky's artwork. The number then has one source, the hobby's `number`,
 * read by the label over the sky and by the caption alike; and the brackets
 * frame the whole card, caption included, which no sky image could reach.
 *
 * A figure to read, not a control: no hover state, no link, nothing focusable.
 */
@Component({
  selector: 'app-star-chart',
  imports: [HobbiesSky],
  templateUrl: './star-chart.html',
  styleUrl: './star-chart.css',
})
export class StarChart {
  readonly hobby = input.required<Hobby>();
}
