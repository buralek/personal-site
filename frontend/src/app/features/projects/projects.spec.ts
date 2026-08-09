import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Projects } from './projects';

describe('Projects', () => {
  let component: Projects;
  let fixture: ComponentFixture<Projects>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Projects],
    }).compileComponents();

    fixture = TestBed.createComponent(Projects);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the page title and work-in-progress log line', () => {
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.stub-title')?.textContent).toContain('PROJECTS');
    expect(el.querySelector('.stub-log')?.textContent).toContain(
      'Station log — work in progress',
    );
  });
});
