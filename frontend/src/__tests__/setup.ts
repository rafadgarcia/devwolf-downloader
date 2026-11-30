/// <reference types="vitest/jsdom" />

// Vitest 2 leaves Node's own localStorage in place when it exists as a global.
Object.defineProperty(globalThis, 'localStorage', {
  configurable: true,
  value: jsdom.window.localStorage,
});
