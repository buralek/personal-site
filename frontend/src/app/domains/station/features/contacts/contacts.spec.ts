import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Contacts } from './contacts';

describe('Contacts', () => {
  let component: Contacts;
  let fixture: ComponentFixture<Contacts>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Contacts],
    }).compileComponents();

    fixture = TestBed.createComponent(Contacts);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the page title and work-in-progress log line', () => {
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.stub-title')?.textContent).toContain('CONTACTS');
    expect(el.querySelector('.stub-log')?.textContent).toContain('Station log — work in progress');
  });
});
