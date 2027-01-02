import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { BACKDROPS } from '@station/core/components/building/backdrops-catalog';
import { BUILDINGS } from '@station/core/components/building/buildings-catalog';
import { Project } from '@station/core/data-access/projects/model/project.model';
import { dossierNameId, FacilityDossier } from './facility-dossier';

function project(overrides: Partial<Project> = {}): Project {
  return {
    url: 'mobile-ss7-protocol',
    sort_order: 1,
    number: '01',
    building_id: 'signal-relay-tower',
    facility_type: 'SIGNAL RELAY TOWER · TYPE-T',
    short_label: 'SS7 RELAY TOWER',
    name: 'Mobile SS7 Protocol',
    state: 'ON_RECONSTRUCTION',
    site_url: null,
    summary: 'Signaling backbone for mobile operators.',
    year_from: 2017,
    year_to: 2022,
    company: 'Mera NN (Orion Innovation)',
    company_url: 'https://www.orioninnovation.com/',
    position: 'Java Engineer',
    stack: ['C', 'SS7', 'SIGTRAN'],
    ...overrides,
  };
}

describe('FacilityDossier', () => {
  let fixture: ComponentFixture<FacilityDossier>;
  let host: HTMLElement;

  async function render(overrides: Partial<Project> = {}): Promise<void> {
    fixture.componentRef.setInput('project', project(overrides));
    await fixture.whenStable();
  }

  function text(selector: string): string {
    return (host.querySelector(selector)?.textContent ?? '').replace(/\s+/g, ' ').trim();
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FacilityDossier],
      // The card's way-in is a routerLink, which needs a router to resolve.
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(FacilityDossier);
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
    expect(text('.ftype')).not.toContain('RECONSTRUCTION');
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
    expect(text('.status')).toBe('ON RECONSTRUCTION');
    expect(host.querySelector('.status')?.classList.contains('rec')).toBe(true);
  });

  it('keys the status off state alone, one class per state', async () => {
    const keys: [Project['state'], string][] = [
      ['LIVE', 'live'],
      ['SHIPPING', 'ship'],
      ['ON_RECONSTRUCTION', 'rec'],
    ];

    for (const [state, expected] of keys) {
      await render({ state });

      const status = host.querySelector('.status')!;
      expect(status.classList.contains(expected)).toBe(true);
      // Exactly one key, so a state change leaves no old colour behind.
      expect([...status.classList].filter((name) => name !== 'status').length).toBe(1);
    }
  });

  it("closes a finished facility's years", () => {
    // The one thing on the card that could mislead: a finished facility that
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

  it('links the company to its own website, in a new tab', () => {
    const link = host.querySelector<HTMLAnchorElement>('.meta a');

    expect(link?.textContent?.trim()).toBe('Mera NN (Orion Innovation)');
    expect(link?.getAttribute('href')).toBe('https://www.orioninnovation.com/');
    expect(link?.getAttribute('target')).toBe('_blank');
    expect(link?.getAttribute('rel')).toBe('noopener');
  });

  it('prints a company without a website as plain text', async () => {
    await render({ company: 'Personal', company_url: null });

    expect(host.querySelector('.meta a')).toBeNull();
    expect(text('.meta-row')).toContain('Personal');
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
    await render({ url: 'order-entry', building_id: 'order-entry-needle' });

    expect(host.querySelector('.enter')?.getAttribute('href')).toBe('/projects/order-entry');
    expect(host.querySelector('.enter')?.hasAttribute('disabled')).toBe(false);
  });

  it('leads a facility outside this site to its own address, in a new tab', async () => {
    await render({ site_url: 'https://github.com/buralek/personal-site' });
    const links = host.querySelectorAll<HTMLAnchorElement>('.enter');

    expect(links.length).toBe(1);
    expect(links[0].getAttribute('href')).toBe('https://github.com/buralek/personal-site');
    expect(links[0].getAttribute('target')).toBe('_blank');
    expect(links[0].getAttribute('rel')).toBe('noopener');
    expect(links[0].textContent).toContain('CHECK THE BUILDING');
  });

  it('names itself by an id unique to its facility', async () => {
    // A phone lists every dossier on one page, so a shared id would repeat.
    await render({ url: 'personal-site', name: 'Haarlem Station' });
    const id = dossierNameId(project({ url: 'personal-site' }));

    expect(id).toBe('facility-personal-site-name');
    expect(host.querySelector(`#${id}`)?.textContent?.trim()).toBe('Haarlem Station');
    expect(dossierNameId(project({ url: 'mobile-ss7-protocol' }))).not.toBe(id);
  });

  it('draws no close control of its own', () => {
    // Closing is the floating card's business; a listed card has nothing to close.
    expect(host.querySelector('button')).toBeNull();
  });
});
