import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { Project } from '@station/core/data-access/projects/model/project.model';
import { Box } from './card-placement';
import { FacilityInspector } from './facility-inspector';

function project(overrides: Partial<Project> = {}): Project {
  return {
    url: 'mobile-ss7-protocol',
    number: '01',
    building_id: 'signal-relay-tower',
    facility_type: 'SIGNAL RELAY TOWER · TYPE-T',
    short_label: 'SS7 RELAY TOWER',
    name: 'Mobile SS7 Protocol',
    state: 'ARCHIVED',
    summary: 'Signaling backbone for mobile operators.',
    year_from: 2017,
    year_to: 2022,
    company: 'Mera NN (Orion Innovation)',
    position: 'Java Engineer',
    stack: ['C', 'SS7', 'SIGTRAN'],
    ...overrides,
  };
}

describe('FacilityInspector', () => {
  let fixture: ComponentFixture<FacilityInspector>;
  let host: HTMLElement;

  /** A structure somewhere on the map, and the band it stands in. */
  const STRUCTURE: Box = { x: 300, y: 200, width: 130, height: 150 };
  const BAND = { width: 1440, height: 760 };

  async function render(overrides: Partial<Project> = {}): Promise<void> {
    fixture.componentRef.setInput('project', project(overrides));
    fixture.componentRef.setInput('structure', STRUCTURE);
    fixture.componentRef.setInput('band', BAND);
    await fixture.whenStable();
  }

  function text(selector: string): string {
    return (host.querySelector(selector)?.textContent ?? '').replace(/\s+/g, ' ').trim();
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FacilityInspector],
      // The card's way-in is a routerLink, which needs a router to resolve.
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(FacilityInspector);
    host = fixture.nativeElement as HTMLElement;
    await render();
  });

  it('draws the dossier of the facility it was given', () => {
    // What the card shows is FacilityDossier's own spec to assert.
    const dossier = host.querySelector('app-facility-dossier');

    expect(dossier).toBeTruthy();
    expect(dossier?.querySelector('.fname')?.textContent?.trim()).toBe('Mobile SS7 Protocol');
  });

  it('puts its × in the dossier head', () => {
    expect(host.querySelector('app-facility-dossier .head .close')).toBeTruthy();
  });

  it('is announced as a region named by the facility', () => {
    const labelledBy = host.getAttribute('aria-labelledby');

    expect(host.getAttribute('role')).toBe('complementary');
    expect(labelledBy).toBeTruthy();
    expect(host.querySelector(`#${labelledBy}`)?.textContent?.trim()).toBe('Mobile SS7 Protocol');
  });

  it('asks to be closed by its × button', () => {
    let closes = 0;
    fixture.componentInstance.closed.subscribe(() => closes++);

    host.querySelector<HTMLButtonElement>('.close')!.click();

    expect(closes).toBe(1);
  });

  it('places itself beside the structure it describes', async () => {
    // The arithmetic is proved in card-placement.spec.ts; what matters here is
    // that the card is fed its own measurements and applies the result.
    await render();
    const style = host.style;

    expect(style.left).toBeTruthy();
    expect(style.top).toBeTruthy();
    expect(host.classList.contains('side-right') || host.classList.contains('side-left')).toBe(
      true,
    );
  });

  it('aims a nub at the structure once it knows where it is', async () => {
    await render();
    const nub = host.querySelector<HTMLElement>('.nub');

    expect(nub).toBeTruthy();
    expect(nub?.style.top).toBeTruthy();
    // Decorative: the card is named already, and the structure is marked.
    expect(nub?.getAttribute('aria-hidden')).toBe('true');
  });

  it('asks to be closed on Escape from anywhere on the page', () => {
    // Not only from inside the card: the reader's hands may be nowhere near
    // it, and the listener is on the document for that reason.
    let closes = 0;
    fixture.componentInstance.closed.subscribe(() => closes++);

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));

    expect(closes).toBe(1);
  });
});
