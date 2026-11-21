import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { BACKDROPS } from '@station/core/components/building/backdrops-catalog';
import { BUILDINGS } from '@station/core/components/building/buildings-catalog';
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

  it('heads the card with the facility it describes', () => {
    expect(text('.num')).toBe('01');
    expect(text('.ftype')).toBe('SIGNAL RELAY TOWER · TYPE-T');
    expect(text('.fname')).toBe('Mobile SS7 Protocol');
  });

  it('states the facility type without its state', () => {
    // The design's type string carried the state as a third segment, which is
    // how a card ends up able to contradict itself. It appears once, below.
    expect(text('.ftype')).not.toContain('ARCHIVED');
  });

  it("draws the side view on a plate of the backdrop's own proportions", async () => {
    await render({ building_id: 'main-glass-dome' });
    const art = host.querySelector<HTMLElement>('.art')!;
    const scene = BACKDROPS['ground'];

    expect(art.querySelector('.scene')?.getAttribute('src')).toBe(scene.sprite);
    expect(art.querySelector('.building')?.getAttribute('src')).toBe(
      BUILDINGS['main-glass-dome'].sideView.sprite,
    );
    // The backdrop's ratio, not the building's: a stretched scene would carry
    // its contact line away from where the building is planted on it.
    expect(art.style.aspectRatio).toBe(`${scene.width} / ${scene.height}`);
  });

  it('draws both the scene and the building as decoration', () => {
    // The facility is named in text directly above them.
    expect(host.querySelector('.art .scene')?.getAttribute('alt')).toBe('');
    expect(host.querySelector('.art .building')?.getAttribute('alt')).toBe('');
  });

  it('plants a building with its feet on the ground line', async () => {
    // The glass dome carries a 6% skirt below its own contact line, so its
    // drawing has to sit that much lower than the line it stands on.
    await render({ building_id: 'main-glass-dome' });
    const { baseline, width, height } = BUILDINGS['main-glass-dome'].sideView;
    const scene = BACKDROPS['ground'];
    const band = scene.height - scene.contactY;

    const drawn = Math.min((scene.contactY - 12) / baseline, ((scene.width - 20) * height) / width);
    const building = host.querySelector<HTMLElement>('.building')!;

    expect(Number.parseFloat(building.style.height)).toBeCloseTo((drawn / scene.height) * 100, 3);
    expect(Number.parseFloat(building.style.bottom)).toBeCloseTo(
      ((band - (1 - baseline) * drawn) / scene.height) * 100,
      3,
    );
  });

  it('floats a vessel on the water rather than standing it on the ground', async () => {
    // The one building that earns a second backdrop: 44.7% of the survey
    // vessel's drawing is hull, below its own waterline, and the water band is
    // exactly what that hull sits in.
    await render({ building_id: 'geodesic-survey-vessel' });
    const scene = BACKDROPS['water'];

    expect(host.querySelector('.scene')?.getAttribute('src')).toBe(scene.sprite);
    expect(host.querySelector('.scene')?.getAttribute('src')).not.toBe(BACKDROPS['ground'].sprite);
    // Its hull reaches the bottom of the plate, which is the depth of the band.
    const building = host.querySelector<HTMLElement>('.building')!;
    expect(Number.parseFloat(building.style.bottom)).toBeCloseTo(0, 3);
  });

  it('never draws a building wider than its plate', async () => {
    // The energy plaza is the wide one, and the only building the side inset
    // limits rather than the sky above the line.
    await render({ building_id: 'energy-management-system' });
    const width = Number.parseFloat(host.querySelector<HTMLElement>('.building')!.style.width);

    expect(width).toBeGreaterThan(0);
    expect(width).toBeLessThanOrEqual(100);
  });

  it('prints the state once, with its legend key as a class', () => {
    expect(text('.status')).toBe('ARCHIVED');
    expect(host.querySelector('.status')?.classList.contains('arc')).toBe(true);
  });

  it('keys the status off state alone, one class per state', async () => {
    const keys: [Project['state'], string][] = [
      ['LIVE', 'live'],
      ['SHIPPING', 'ship'],
      ['EXPERIMENT', 'exp'],
      ['ARCHIVED', 'arc'],
    ];

    for (const [state, expected] of keys) {
      await render({ state });

      const status = host.querySelector('.status')!;
      expect(status.classList.contains(expected)).toBe(true);
      // Exactly one key, so a state change leaves no old colour behind.
      expect([...status.classList].filter((name) => name !== 'status').length).toBe(1);
    }
  });

  it("closes an archived facility's years", () => {
    // The one thing on the card that could mislead: an archived facility that
    // claims to be running now.
    expect(text('.meta-row')).toContain('2017 → 2022');
  });

  it('leaves a running facility open-ended', async () => {
    await render({ year_from: 2019, year_to: null });

    expect(text('.meta-row')).toContain('2019 → NOW');
  });

  it('renders NOW from a null, never from a stored string', async () => {
    // `year_to` is an integer or null on the wire; the arrow and the word are
    // both renderings.
    await render({ year_from: 2019, year_to: null });

    expect(text('.meta-row')).not.toContain('null');
    expect(text('.meta-row')).toContain('COMPANY');
    expect(text('.meta-row')).toContain('POSITION');
    expect(text('.meta-row')).toContain('Java Engineer');
  });

  it('lists the stack as chips', () => {
    const chips = [...host.querySelectorAll('.chip')].map((chip) => chip.textContent?.trim());

    expect(chips).toEqual(['C', 'SS7', 'SIGTRAN']);
  });

  it('offers a real link into the facility', () => {
    const enter = host.querySelector<HTMLAnchorElement>('.enter');

    expect(enter?.tagName.toLowerCase()).toBe('a');
    expect(enter?.getAttribute('href')).toBe('/projects/mobile-ss7-protocol');
    expect(enter?.textContent).toContain('CHECK THE BUILDING');
  });

  it('links every card, with nothing sealed or disabled', async () => {
    // `url` is required on the model, so there is no card without a way in.
    await render({ url: 'personal-site', building_id: 'main-glass-dome' });

    expect(host.querySelector('.enter')?.getAttribute('href')).toBe('/projects/personal-site');
    expect(host.querySelector('.enter')?.hasAttribute('disabled')).toBe(false);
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
