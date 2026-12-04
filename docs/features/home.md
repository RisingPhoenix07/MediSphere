# Home

`/` mounts `features/home/HomePage.tsx`. It composes the search hero, benefit strip, service links, and prescription preview. The outlet owns the search text for the SPA session. The form submits through the router to Find Medicine using the selected city. Catalog suggestions reuse the public medicine terms. The prescription dialog validates type and size locally and holds the selected filename only while open.

The hero uses a CSS gradient and centers its content on wider screens. The headline enters with a short fade and 8 px vertical movement. Shared search projection connects the home hero to the non-emergency directories. The service grid reveals once per mount when visible. Hover and pressed feedback are CSS-driven. The native dialog traps focus and restores it on close.

Modify home content in `home.data.ts` and its feature components. To remove the route, choose a new root destination and update navigation and related links. Verify mobile and desktop layout, keyboard suggestions and public query handoff, service links, and prescription dialog focus and validation.
