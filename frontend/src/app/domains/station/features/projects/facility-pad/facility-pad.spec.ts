import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BUILDINGS } from '@station/core/components/building/buildings-catalog';
import { Project } from '@station/core/data-access/projects/model/project.model';
import { StructurePlacement } from '../projects-buildings';
import { FacilityPad } from './facility-pad';

/** An arbitrary scene box, so the percentage maths is visible in the numbers. */
const SCENE = { width: 1440, height: 760 };

const PLACEMENT: StructurePlacement = {
  id: 'warehouse',
  x: 360,
  y: 190,
  width: 144,
  height: 76,
};

function project(overrides: Partial<Project> = {}): Project {
  return {
    url: 'grocery-warehouse-automation',
    sort_order: 4,
    number: '04',
    building_id: 'warehouse',
    facility_type: 'ROBOTIC PICK HOUSE · TYPE-W',
    short_label: 'AUTOMATION WAREHOUSE',
    name: 'Automated Grocery Warehouse',
    state: 'LIVE',
    site_url: null,
    summary: 'Picking and palletizing.',
    year_from: 2022,
    year_to: null,
    company: 'Picnic',
    company_url: 'https://jobs.picnic.app/en/about-picnic',
    position: 'Senior Full-stack Engineer',
    stack: ['GO'],
    ...overrides,
  };
}

describe('FacilityPad', () => {
  let fixture: ComponentFixture<FacilityPad>;
  let host: HTMLElement;

  async function render(
    overrides: Partial<Project> = {},
    placement: StructurePlacement = PLACEMENT,
  ): Promise<void> {
    fixture.componentRef.setInput('project', project(overrides));
    fixture.componentRef.setInput('placement', placement);
    await fixture.whenStable();
  }

  function button(): HTMLButtonElement {
    return host.querySelector('button')!;
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FacilityPad],
    }).compileComponents();

    fixture = TestBed.createComponent(FacilityPad);
    host = fixture.nativeElement as HTMLElement;
    fixture.componentRef.setInput('sceneWidth', SCENE.width);
    fixture.componentRef.setInput('sceneHeight', SCENE.height);
    await render();
  });

  it('should create', () => {
    expect(button()).toBeTruthy();
  });

  it('stands at the placement it was handed, as a percentage of the scene box', () => {
    // The numbers arrive in the scene's design units and are converted here,
    // which is what lets the scene and the structures scale as one piece.
    expect(Number.parseFloat(host.style.left)).toBeCloseTo((360 / SCENE.width) * 100, 4);
    expect(Number.parseFloat(host.style.top)).toBeCloseTo((190 / SCENE.height) * 100, 4);
    expect(Number.parseFloat(host.style.width)).toBeCloseTo((144 / SCENE.width) * 100, 4);
    expect(Number.parseFloat(host.style.height)).toBeCloseTo((76 / SCENE.height) * 100, 4);
  });

  it('rescales when the scene box changes, not just when the placement does', () => {
    fixture.componentRef.setInput('sceneWidth', 2880);
    fixture.detectChanges();

    expect(Number.parseFloat(host.style.left)).toBeCloseTo(12.5, 4);
  });

  it('draws the isometric sprite, never the side view', () => {
    // This is a structure seen from orbit. The home page's horizon is what
    // consumes the catalog's side views, and swapping the two would go
    // unnoticed by a spec that only asserted "some sprite was drawn".
    const sprite = host.querySelector('img.sprite');

    expect(sprite?.getAttribute('src')).toBe(BUILDINGS['warehouse'].isometric.sprite);
    expect(sprite?.getAttribute('src')).not.toBe(BUILDINGS['warehouse'].sideView.sprite);
    // Empty alt: the button carries the name, and the drawing adds nothing.
    expect(sprite?.getAttribute('alt')).toBe('');
  });

  it("tags the structure with its number and the map's own short label", () => {
    // Not `name` and not `facility_type`: the tag is its own piece of writing,
    // short enough to sit over a building.
    expect(host.querySelector('.tag')?.textContent?.trim()).toBe('04 · AUTOMATION WAREHOUSE');
  });

  it('names the facility in the hint below it', () => {
    expect(host.querySelector('.pad-hint')?.textContent?.trim()).toBe(
      'Automated Grocery Warehouse',
    );
  });

  it('carries the state in the accessible name, not only in the LED colour', () => {
    // The dot says the state in colour alone, which is no use to a reader who
    // cannot see it.
    expect(button().getAttribute('aria-label')).toBe(
      '04 · AUTOMATION WAREHOUSE, Automated Grocery Warehouse, LIVE',
    );
  });

  it("says a state in the legend's words, not the wire's", async () => {
    await render({ state: 'ON_RECONSTRUCTION' });

    expect(button().getAttribute('aria-label')).toContain(', ON RECONSTRUCTION');
  });

  it('marks the LED with its legend key, one class per state', async () => {
    const keys: [Project['state'], string][] = [
      ['LIVE', 'live'],
      ['SHIPPING', 'ship'],
      ['ON_RECONSTRUCTION', 'rec'],
    ];

    for (const [state, expected] of keys) {
      await render({ state });

      const tag = host.querySelector('.tag')!;
      expect(tag.classList.contains(expected)).toBe(true);
      // Exactly one key, so a state change cannot leave the old colour behind.
      expect([...tag.classList].filter((name) => name !== 'tag').length).toBe(1);
    }
  });

  it('reports which facility was picked rather than deciding anything', async () => {
    // The page holds the selection; the pad only says it was pressed.
    const picked: string[] = [];
    fixture.componentInstance.picked.subscribe((url: string) => picked.push(url));

    button().click();
    await fixture.whenStable();

    expect(picked).toEqual(['grocery-warehouse-automation']);
  });

  it('shows the selected state only when it is told it is selected', async () => {
    expect(button().classList.contains('is-active')).toBe(false);

    fixture.componentRef.setInput('selected', true);
    await fixture.whenStable();

    expect(button().classList.contains('is-active')).toBe(true);
  });

  it('drops the tag inside the footprint when the placement asks for it', async () => {
    // A mast-shaped structure says so in its placement, and the pad reflects it
    // as a class the stylesheet can hang the offset on.
    expect(host.classList.contains('tag-inside')).toBe(false);

    const spire: StructurePlacement = {
      id: 'order-entry-needle',
      x: 830.3,
      y: 343.3,
      width: 131.4,
      height: 227.4,
      tagInside: true,
    };
    await render({ building_id: 'order-entry-needle' }, spire);

    expect(host.classList.contains('tag-inside')).toBe(true);
  });

  it('reports whether its dossier card is open', async () => {
    // The card is the page's, not this button's, so the pad is told whether it
    // is the selected one and says so.
    expect(button().getAttribute('aria-expanded')).toBe('false');

    fixture.componentRef.setInput('selected', true);
    await fixture.whenStable();

    expect(button().getAttribute('aria-expanded')).toBe('true');
  });

  it('takes focus back when the page asks it to', () => {
    // What the page calls after closing a card, so a keyboard reader lands
    // back on the structure they opened it from rather than on the body.
    fixture.componentInstance.focus();

    expect(document.activeElement).toBe(button());
  });
});
