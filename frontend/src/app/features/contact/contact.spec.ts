import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Contact } from './contact';

describe('Contact', () => {
  let component: Contact;
  let fixture: ComponentFixture<Contact>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Contact],
    }).compileComponents();

    fixture = TestBed.createComponent(Contact);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the page title and work-in-progress log line', () => {
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.stub-title')?.textContent).toContain('CONTACT');
    expect(el.querySelector('.stub-log')?.textContent).toContain(
      'Station log — work in progress',
    );
  });
});
