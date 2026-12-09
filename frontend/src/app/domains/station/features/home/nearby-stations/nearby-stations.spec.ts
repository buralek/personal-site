import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { Contact, ContactsResponse } from '@station/core/data-access/contacts/model/contact.model';
import { CONTACTS_PATH } from '@station/core/data-access/contacts/contacts-api.service';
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
      sort_order: 1,
      channel: 'GITHUB',
      label: 'github.com/someone',
      href: 'https://github.com/someone',
      hint: 'for code',
      state: 'LIVE',
      high_priority: true,
    },
    {
      id: 'linkedin',
      sort_order: 2,
      channel: 'LINKEDIN',
      label: '/in/someone',
      href: 'https://linkedin.com/in/someone',
      hint: 'recruiters welcome',
      state: 'LIVE',
      high_priority: true,
    },
  ];

  /** Served by the same endpoint, and none of the card's business. */
  const NOT_FOR_THE_CARD: Contact[] = [
    {
      id: 'mastodon',
      sort_order: 3,
      channel: 'MASTODON',
      label: '@someone@example.test',
      href: 'https://example.test/@someone',
      hint: 'now and then',
      state: 'LIVE',
      high_priority: false,
    },
    {
      id: 'post',
      sort_order: 4,
      channel: 'POST',
      label: 'somewhere',
      href: '',
      hint: 'the slow lane',
      state: 'OFF',
      high_priority: true,
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NearbyStations],
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(NearbyStations);
    component = fixture.componentInstance;
    el = fixture.nativeElement as HTMLElement;
    // `whenStable()` would wait on the open request, which no test has
    // answered yet. `tick()` renders and starts the fetch without waiting.
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  /**
   * Answers the card's one request, then waits for the render it triggers.
   * Flushes the wire payload — the envelope and all — because here the
   * spec stands in for the backend; the component still only ever sees the
   * unwrapped `Contact[]` the service hands it.
   */
  async function respondWith(contacts: Contact[]): Promise<void> {
    httpMock.expectOne(testApiUrl(CONTACTS_PATH)).flush({ contacts } satisfies ContactsResponse);
    await fixture.whenStable();
  }

  function links(): HTMLAnchorElement[] {
    return Array.from(el.querySelectorAll('.slot-contacts a'));
  }

  it('should create', () => {
    httpMock.expectOne(testApiUrl(CONTACTS_PATH));
    expect(component).toBeTruthy();
  });

  it('renders the frame with its four corner brackets', () => {
    httpMock.expectOne(testApiUrl(CONTACTS_PATH));
    expect(el.querySelector('.slot-frame')).toBeTruthy();
    expect(el.querySelectorAll('.slot-corner').length).toBe(4);
    expect(el.querySelector('.slot-tag')?.textContent).toContain('NEARBY STATIONS');
  });

  it('shows the frame with no entries while the request is in flight', () => {
    httpMock.expectOne(testApiUrl(CONTACTS_PATH));
    expect(el.querySelector('.slot-frame')).toBeTruthy();
    expect(links().length).toBe(0);
    expect(el.querySelector('.slot-lost')).toBeNull();
  });

  it('renders one entry per high-priority live contact', async () => {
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

  it('leaves out channels the station does not put on its landing page', async () => {
    // Both are served by the endpoint the console draws in full. A live
    // channel that is not high-priority, and a high-priority one that is off,
    // each fail the filter for their own reason.
    await respondWith([...PAYLOAD, ...NOT_FOR_THE_CARD]);

    expect(
      Array.from(el.querySelectorAll('.slot-contacts .ch')).map((ch) => ch.textContent),
    ).toEqual(['GITHUB', 'LINKEDIN']);
  });

  it('shows nothing rather than everything when no channel qualifies', async () => {
    // The guard against a filter that silently falls back to the full list.
    await respondWith(NOT_FOR_THE_CARD);

    expect(el.querySelectorAll('.slot-contacts li').length).toBe(0);
    expect(el.querySelector('.slot-lost')).toBeNull();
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
      .expectOne(testApiUrl(CONTACTS_PATH))
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await fixture.whenStable();

    expect(el.querySelector('.slot-lost')?.textContent).toContain('SIGNAL LOST');
    expect(el.querySelector('.slot-contacts')).toBeNull();
    // The chassis stays put — a failed fetch must not collapse the card.
    expect(el.querySelector('.slot-frame')).toBeTruthy();
    expect(el.querySelectorAll('.slot-corner').length).toBe(4);
  });
});
