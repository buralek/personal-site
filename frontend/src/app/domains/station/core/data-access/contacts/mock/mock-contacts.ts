import { ContactsResponse } from '../model/contact.model';

/**
 * Stand-in payload for `/contacts` until a backend serves the route.
 *
 * Placeholders, not the owner's real details: this repo is public, and the
 * point of moving contacts behind an endpoint is that exactly one system knows
 * the real addresses.
 *
 * Four channels, in the order the console draws them, so the page can be
 * checked against the design: three answering and one shut, and only the two
 * profiles marked `high_priority` — which is why the home page's card shows
 * two rows while the console shows four.
 */
export const MOCK_CONTACTS: ContactsResponse = {
  contacts: [
    {
      id: 'email',
      channel: 'E-MAIL',
      label: 'test@gmail.com',
      href: 'mailto:test@gmail.com',
      hint: 'usually within 3 days',
      state: 'LIVE',
      high_priority: false,
    },
    {
      id: 'github',
      channel: 'GITHUB',
      label: 'github.com/test-user',
      href: 'https://github.com/test-user',
      hint: 'for code & issues',
      state: 'LIVE',
      high_priority: true,
    },
    {
      id: 'linkedin',
      channel: 'LINKEDIN',
      label: '/in/test-user',
      href: 'https://linkedin.com/in/test-user',
      hint: 'recruiters welcome',
      state: 'LIVE',
      high_priority: true,
    },
    {
      id: 'post',
      channel: 'POST',
      label: 'Haarlem Station · sub-bsmt 03',
      href: '',
      hint: 'the slow lane',
      state: 'OFF',
      high_priority: false,
    },
  ],
};
