import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideTestAppConfig, testApiUrl } from '@app/core/config/testing/provide-test-app-config';
import { CONTACTS_PATH } from '@station/core/data-access/contacts/contacts-api.service';
import { Contact, ContactsResponse } from '@station/core/data-access/contacts/model/contact.model';
import { ChannelPatch } from './channel-patch';

describe('ChannelPatch', () => {
  let fixture: ComponentFixture<ChannelPatch>;
  let el: HTMLElement;
  let httpMock: HttpTestingController;

  /**
   * Four channels with values nothing else in the app knows about: three
   * answering — one of them a `mailto:`, which must not open in a new tab —
   * and one shut, which must not be a link at all.
   */
  const PAYLOAD: Contact[] = [
    {
      id: 'email',
      sort_order: 1,
      channel: 'E-MAIL',
      label: 'someone@example.test',
      href: 'mailto:someone@example.test',
      hint: 'usually within 3 days',
      state: 'LIVE',
      high_priority: false,
    },
    {
      id: 'github',
      sort_order: 2,
      channel: 'GITHUB',
      label: 'github.com/someone',
      href: 'https://github.com/someone',
      hint: 'for code',
      state: 'LIVE',
      high_priority: true,
    },
    {
      id: 'linkedin',
      sort_order: 3,
      channel: 'LINKEDIN',
      label: '/in/someone',
      href: 'https://linkedin.com/in/someone',
      hint: 'recruiters welcome',
      state: 'LIVE',
      high_priority: true,
    },
    {
      id: 'post',
      sort_order: 4,
      channel: 'POST',
      label: 'somewhere · sub-bsmt 03',
      href: '',
      hint: 'the slow lane',
      state: 'OFF',
      high_priority: false,
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ChannelPatch],
      providers: [provideTestAppConfig(), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ChannelPatch);
    el = fixture.nativeElement as HTMLElement;
    // `whenStable()` would wait on the open request, which no test has
    // answered yet. `tick()` renders and starts the fetch without waiting.
    TestBed.tick();
  });

  afterEach(() => {
    httpMock.verify();
  });

  async function respondWith(contacts: Contact[]): Promise<void> {
    httpMock.expectOne(testApiUrl(CONTACTS_PATH)).flush({ contacts } satisfies ContactsResponse);
    await fixture.whenStable();
  }

  function rows(): HTMLElement[] {
    return Array.from(el.querySelectorAll('.tc-chan'));
  }

  it('should create', () => {
    httpMock.expectOne(testApiUrl(CONTACTS_PATH));
    expect(el.querySelector('.tc-patch')).toBeTruthy();
  });

  it('draws the card and its header before any channel lands', () => {
    httpMock.expectOne(testApiUrl(CONTACTS_PATH));

    // Fixed furniture: the frame must not pop in when the payload arrives.
    expect(el.querySelector('.frame')).toBeTruthy();
    expect(el.querySelectorAll('.screws span').length).toBe(4);
    expect(rows().length).toBe(0);
    expect(el.querySelector('.phd b')?.textContent).toContain('0 OPEN');
  });

  it('renders one row per channel served, shut ones included', async () => {
    await respondWith(PAYLOAD);

    expect(rows().length).toBe(4);
    expect(Array.from(el.querySelectorAll('.tc-chan .lab')).map((l) => l.textContent)).toEqual([
      'E-MAIL',
      'GITHUB',
      'LINKEDIN',
      'POST',
    ]);
  });

  it('counts every channel served, not only the answering ones', async () => {
    // Three of the four are LIVE. A live-only count would read 3 OPEN here,
    // which is the mistake this assertion exists to catch.
    await respondWith(PAYLOAD);

    expect(el.querySelector('.phd b')?.textContent).toContain('4 OPEN');
  });

  it('gives each row its address, hint and state', async () => {
    await respondWith(PAYLOAD);

    const post = rows()[3];
    expect(post.querySelector('.val')?.textContent).toContain('sub-bsmt 03');
    expect(post.querySelector('.hint')?.textContent).toContain('the slow lane');
    expect(post.querySelector('.state')?.textContent).toContain('OFF');
    expect(rows()[1].querySelector('.state')?.textContent).toContain('LIVE');
  });

  it('makes a live channel a link to its address', async () => {
    await respondWith(PAYLOAD);

    const github = rows()[1] as HTMLAnchorElement;
    expect(github.tagName).toBe('A');
    expect(github.getAttribute('href')).toBe('https://github.com/someone');
  });

  it('opens an off-site channel in a new tab and a mail address in place', async () => {
    await respondWith(PAYLOAD);

    const email = rows()[0];
    const github = rows()[1];

    expect(github.getAttribute('target')).toBe('_blank');
    expect(github.getAttribute('rel')).toContain('noopener');
    // A mail client replaces nothing, so a new tab would be left blank behind it.
    expect(email.getAttribute('target')).toBeNull();
    expect(email.getAttribute('rel')).toBeNull();
  });

  it('renders a shut channel as no link at all', async () => {
    await respondWith(PAYLOAD);

    const post = rows()[3];
    // Not an anchor with its interactivity styled away: that would keep the
    // link role and the tab stop while only removing the look.
    expect(post.tagName).not.toBe('A');
    expect(post.hasAttribute('href')).toBe(false);
    expect(el.querySelectorAll('a.tc-chan').length).toBe(3);
  });

  it('renders a live channel served without an address lit but as no link', async () => {
    await respondWith([
      {
        id: 'email',
        sort_order: 1,
        channel: 'E-MAIL',
        label: 'through the form',
        href: '',
        hint: 'usually within 3 days',
        state: 'LIVE',
        high_priority: false,
      },
    ]);

    const email = rows()[0];
    // No address is served, so there is nowhere for a link to go.
    expect(email.tagName).not.toBe('A');
    expect(email.hasAttribute('href')).toBe(false);
    // Answering, so it must not wear the shut channel's coral lamp.
    expect(email.classList.contains('off')).toBe(false);
    expect(email.querySelector('.state')?.textContent).toContain('LIVE');
  });

  it('reports a lost signal, keeping the card, when the endpoint fails', async () => {
    httpMock
      .expectOne(testApiUrl(CONTACTS_PATH))
      .flush('down', { status: 500, statusText: 'Internal Server Error' });
    await fixture.whenStable();

    expect(el.querySelector('.signal-lost')?.textContent).toContain('SIGNAL LOST');
    expect(rows().length).toBe(0);
    // The chassis stays put — a failed fetch must not collapse the console.
    expect(el.querySelector('.frame')).toBeTruthy();
    expect(el.querySelectorAll('.screws span').length).toBe(4);
  });
});
