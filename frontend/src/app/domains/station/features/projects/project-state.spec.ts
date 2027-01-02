import { STATE_KEYS } from './project-state';

describe('STATE_KEYS', () => {
  it('lists the states in the order the legend prints them', () => {
    expect(Object.keys(STATE_KEYS)).toEqual(['LIVE', 'SHIPPING', 'ON_RECONSTRUCTION']);
  });

  it('gives every state its own class', () => {
    // Two states sharing a class would be two keys of one colour.
    const classes = Object.values(STATE_KEYS).map((key) => key.cssClass);

    expect(new Set(classes).size).toBe(classes.length);
  });

  it("keeps the wire's underscore out of every label", () => {
    for (const { label } of Object.values(STATE_KEYS)) {
      expect(label).not.toContain('_');
    }
  });
});
