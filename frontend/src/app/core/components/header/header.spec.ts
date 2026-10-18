import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { routes } from '@app/app.routes';
import { Header } from './header';

describe('Header', () => {
  let component: Header;
  let fixture: ComponentFixture<Header>;
  let links: HTMLAnchorElement[];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Header],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(Header);
    component = fixture.componentInstance;
    await fixture.whenStable();

    const el = fixture.nativeElement as HTMLElement;
    links = Array.from(el.querySelectorAll('ul a'));
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders all 4 nav links with correct routerLink targets', () => {
    expect(links.length).toBe(4);
    expect(links.map((a) => a.getAttribute('href'))).toEqual([
      '/',
      '/projects',
      '/hobbies',
      '/contacts',
    ]);
  });

  it('closes with the station livery band', () => {
    const el = fixture.nativeElement as HTMLElement;
    const livery = el.querySelector('.livery')!;

    expect(livery).toBeTruthy();
    // Under the nav, not over it — the band closes the header.
    expect(Array.from(el.children).indexOf(livery)).toBe(1);
  });

  it('labels each link with its number and name', () => {
    const text = links.map((a) => a.textContent?.replace(/\s+/g, ' ').trim());
    expect(text).toEqual(['01HOME', '02PROJECTS', '03HOBBIES', '04CONTACTS']);
  });
});

describe('Header active link', () => {
  let fixture: ComponentFixture<Header>;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Header],
      providers: [provideRouter(routes)],
    }).compileComponents();

    fixture = TestBed.createComponent(Header);
    router = TestBed.inject(Router);
    await fixture.whenStable();
  });

  it('highlights PROJECTS, not HOME, after navigating to /projects', async () => {
    await router.navigateByUrl('/projects');
    await fixture.whenStable();

    const el = fixture.nativeElement as HTMLElement;
    const links: HTMLAnchorElement[] = Array.from(el.querySelectorAll('ul a'));
    const activeLabels = links
      .filter((a) => a.classList.contains('is-active'))
      .map((a) => a.textContent?.replace(/\s+/g, ' ').trim());

    expect(activeLabels).toEqual(['02PROJECTS']);
  });
});
