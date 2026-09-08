import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Footer } from './footer';

describe('Footer', () => {
  let component: Footer;
  let fixture: ComponentFixture<Footer>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Footer],
    }).compileComponents();

    fixture = TestBed.createComponent(Footer);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('opens with the station livery band', () => {
    const el = fixture.nativeElement as HTMLElement;
    const livery = el.querySelector('.livery')!;

    expect(livery).toBeTruthy();
    // Over the identity band, not under it — the band opens the footer.
    expect(Array.from(el.children).indexOf(livery)).toBe(0);
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the station identity', () => {
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.motto')?.textContent).toContain('HAARLEM STATION');
    expect(el.querySelector('.sub')?.textContent).toContain('Est. MMXXVI');
  });
});
