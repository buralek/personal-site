import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import {
  Contact,
  ContactsResponse,
} from '@station/core/data-access/contacts/model/contact.model';
import { CONTACTS_URL } from '@station/core/data-access/contacts/contacts-api.service';
import { NearbyStations } from './nearby-stations';

describe('NearbyStations', () => {
  let component: NearbyStations;
  let fixture: ComponentFixture<NearbyStations>;
  let el: HTMLElement;
  let httpMock: HttpTestingController;

  /**
   * The two channels the card serves, with values nothing else in the app
   * knows about: a payload the component can't have memorised is what proves
   * it renders what it was served rather than anything of its own.
   */
  const PAYLOAD: Contact[] = [
    {
      id: 'github',
      channel: 'GITHUB',
      label: 'github.com/someone',
      href: 'https://github.com/someone',
    },
    {
      id: 'linkedin',
      channel: 'LINKEDIN',
      label: '/in/someone',
      href: 'https://linkedin.com/in/someone',
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NearbyStations],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(NearbyStations);
    component = fixture.componentInstance;
    el = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  afterEach(() => {
    httpMock.verify();
  });

  /**
   * Answers the card's one request, then waits for the render it triggers.
   * Flushes the wire payload — the `items` envelope and all — because here the
   * spec stands in for the backend; the component still only ever sees the
   * unwrapped `Contact[]` the service hands it.
   */
  async function respondWith(contacts: Contact[]): Promise<void> {
    httpMock.expectOne(CONTACTS_URL).flush({ items: contacts } satisfies ContactsResponse);
    await fixture.whenStable();
  }

  function links(): HTMLAnchorElement[] {
    return Array.from(el.querySelectorAll('.slot-contacts a'));
  }

  it('should create', () => {
    httpMock.expectOne(CONTACTS_URL);
    expect(component).toBeTruthy();
  });

  it('renders the frame with its four corner brackets', () => {
    httpMock.expectOne(CONTACTS_URL);
    expect(el.querySelector('.slot-frame')).toBeTruthy();
    expect(el.querySelectorAll('.slot-corner').length).toBe(4);
    expect(el.querySelector('.slot-tag')?.textContent).toContain('NEARBY STATIONS');
  });

  it('shows the frame with no entries while the request is in flight', () => {
    httpMock.expectOne(CONTACTS_URL);
    expect(el.querySelector('.slot-frame')).toBeTruthy();
    expect(links().length).toBe(0);
    expect(el.querySelector('.slot-lost')).toBeNull();
  });

  it('renders one entry per contact the endpoint serves', async () => {
    await respondWith(PAYLOAD);

    expect(el.querySelectorAll('.slot-contacts li').length).toBe(PAYLOAD.length);
    expect(
      Array.from(el.querySelectorAll('.slot-contacts .ch')).map((ch) => ch.textContent),
    ).toEqual(PAYLOAD.map((contact) => contact.channel));
    expect(links().map((a) => a.getAttribute('href'))).toEqual(
      PAYLOAD.map((contact) => contact.href),
    );
    expect(links().map((a) => a.textContent?.trim())).toEqual(
      PAYLOAD.map((contact) => contact.label),
    );
  });

  it('opens every off-site profile safely in a new tab', async () => {
    await respondWith(PAYLOAD);

    for (const link of links()) {
      expect(link.getAttribute('target')).toBe('_blank');
      expect(link.getAttribute('rel')).toContain('noopener');
    }
  });

  it('reports a lost signal when the endpoint fails', async () => {
    httpMock
      .expectOne(CONTACTS_URL)
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await fixture.whenStable();

    expect(el.querySelector('.slot-lost')?.textContent).toContain('SIGNAL LOST');
    expect(el.querySelector('.slot-contacts')).toBeNull();
    // The chassis stays put — a failed fetch must not collapse the card.
    expect(el.querySelector('.slot-frame')).toBeTruthy();
    expect(el.querySelectorAll('.slot-corner').length).toBe(4);
  });
});
