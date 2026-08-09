import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Hobbies } from './hobbies';

describe('Hobbies', () => {
  let component: Hobbies;
  let fixture: ComponentFixture<Hobbies>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Hobbies],
    }).compileComponents();

    fixture = TestBed.createComponent(Hobbies);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the page title and work-in-progress log line', () => {
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.stub-title')?.textContent).toContain('HOBBIES');
    expect(el.querySelector('.stub-log')?.textContent).toContain(
      'Station log — work in progress',
    );
  });
});
