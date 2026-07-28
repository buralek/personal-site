import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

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

    links = Array.from(fixture.nativeElement.querySelectorAll('ul a'));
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
      '/contact',
    ]);
  });

  it('labels each link with its number and name', () => {
    const text = links.map((a) => a.textContent?.replace(/\s+/g, ' ').trim());
    expect(text).toEqual(['01HOME', '02PROJECTS', '03HOBBIES', '04CONTACT']);
  });
});
