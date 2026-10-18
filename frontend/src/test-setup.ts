/**
 * Global setup for the unit-test run.
 *
 * Tests execute in jsdom, which implements no layout: it has no
 * `ResizeObserver`, and every `getBoundingClientRect` answers with zeros.
 * The one component that measures itself — the dossier card, which has to know
 * its own height before it can be placed beside a structure — would otherwise
 * throw on construction and take every spec that renders the projects page
 * down with it.
 *
 * Stubbed here rather than guarded in the component: a missing browser API is
 * a fact about this environment, and production code should not carry a branch
 * for it.
 */
class ResizeObserverStub implements ResizeObserver {
  /**
   * What is being watched. Nothing here ever reports a second time, so this
   * exists to keep `unobserve` and `disconnect` honest rather than empty.
   */
  private readonly observed = new Set<Element>();

  constructor(private readonly callback: ResizeObserverCallback) {}

  /**
   * Reports once, immediately, the way a real observer delivers an initial
   * entry for a newly observed element. The rect is all zeros, which is what
   * jsdom would measure anyway — enough for a component to leave its
   * "not measured yet" state, which is the behaviour specs depend on.
   */
  observe(target: Element): void {
    this.observed.add(target);

    const entry = { target, contentRect: target.getBoundingClientRect() };
    this.callback([entry as ResizeObserverEntry], this);
  }

  unobserve(target: Element): void {
    this.observed.delete(target);
  }

  disconnect(): void {
    this.observed.clear();
  }
}

globalThis.ResizeObserver ??= ResizeObserverStub;
