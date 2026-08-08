import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Contact } from '../../../shared/contacts/contact.model';
import { CONTACTS_URL } from '../../../shared/contacts/contacts.service';
import { NearbyStations } from './nearby-stations';

describe('NearbyStations', () => {
  let component: NearbyStations;
  let fixture: ComponentFixture<NearbyStations>;
  let el: HTMLElement;
  let httpMock: HttpTestingController;

  /**
   * Deliberately not `MOCK_CONTACTS`: a payload nothing else in the app knows
   * about is what proves the card renders what it was served rather than
   * anything of its own.
   */
  const PAYLOAD: Contact[] = [
    {
      id: 'mail',
      channel: 'MAIL',
      label: 'someone@example.test',
      href: 'mailto:someone@example.test',
    },
    {
      id: 'github',
      channel: 'GITHUB',
      label: 'github.com/someone',
      href: 'https://github.com/someone',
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
    el = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => {
    httpMock.verify();
  });

  /** Answers the card's one request, then waits for the render it triggers. */
  async function respondWith(contacts: Contact[]): Promise<void> {
    httpMock.expectOne(CONTACTS_URL).flush(contacts);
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

  it('opens off-site profiles in a new tab and mail in place', async () => {
    await respondWith(PAYLOAD);

    const [mail, github] = links();
    expect(mail.getAttribute('target')).toBeNull();
    expect(mail.getAttribute('rel')).toBeNull();
    expect(github.getAttribute('target')).toBe('_blank');
    expect(github.getAttribute('rel')).toContain('noopener');
  });

  it('reports a lost signal when the endpoint fails', async () => {
    httpMock
      .expectOne(CONTACTS_URL)
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await fixture.whenStable();

    expect(el.querySelector('.slot-lost')?.textContent).toContain('SIGNAL LOST');
    expect(el.querySelector('.slot-contacts')).toBeNull();
    // The chassis stays put — a failed fetch must not collapse the hero.
    expect(el.querySelector('.slot-frame')).toBeTruthy();
    expect(el.querySelectorAll('.slot-corner').length).toBe(4);
  });
});
