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

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the station identity', () => {
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.motto')?.textContent).toContain('HAARLEM STATION');
    expect(el.querySelector('.sub')?.textContent).toContain('Est. MMXXVI');
  });
});
