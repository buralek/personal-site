import { Contact } from './contact.model';

/**
 * Stand-in payload for `/api/contacts` until a backend serves the route.
 *
 * Placeholders, not the owner's real details: this repo is public, and the
 * point of moving contacts behind an endpoint is that exactly one system knows
 * the real addresses. Keep it that way — `mock-contacts.spec.ts` guards it.
 */
export const MOCK_CONTACTS: Contact[] = [
  {
    id: 'github',
    channel: 'GITHUB',
    label: 'github.com/test-user',
    href: 'https://github.com/test-user',
  },
  {
    id: 'linkedin',
    channel: 'LINKEDIN',
    label: '/in/test-user',
    href: 'https://linkedin.com/in/test-user',
  },
];
