import { Component } from '@angular/core';

import { AvailabilityGauge } from './availability-gauge/availability-gauge';
import { CommitActivityHeatmap } from './commit-activity-heatmap/commit-activity-heatmap';
import { StackLevelsEq } from './stack-levels-eq/stack-levels-eq';
import { StationStateCrt } from './station-state-crt/station-state-crt';

/**
 * The station's control panel: a console plate below the status strip holding
 * four instruments.
 *
 * Chassis only. It binds nothing to its instruments and reads no data of its
 * own — each instrument takes its slice off the shared service and decides for
 * itself what to draw when there is none, because a dial, a readout and a heat
 * grid each sit empty differently. All four read one `httpResource` on one
 * root singleton, so they remain four views of a single moment rather than
 * four requests that could disagree.
 *
 * Everything here is furniture: the plate, its head and the four framed boxes
 * draw before any reading lands, so the page does not reflow under the reader
 * when one arrives.
 */
@Component({
  selector: 'app-station-control-panel',
  imports: [AvailabilityGauge, CommitActivityHeatmap, StackLevelsEq, StationStateCrt],
  templateUrl: './station-control-panel.html',
  styleUrls: ['../../../shared/styles/panel.css', './station-control-panel.css'],
})
export class StationControlPanel {}
