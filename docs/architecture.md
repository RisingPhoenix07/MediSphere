# Application architecture

`frontend/src/main.tsx` creates the browser router and mounts `App.tsx`. `RouterProvider` exposes the store to `MainLayout`, route links, and the outlet. The layout keeps the header, main landmark, and footer mounted. The outlet renders Home, the directory route adapter, or a lazy status page. The destination page appears immediately. The outgoing Home or Find Medicine route leaves the layout and is hidden and inert during the shared search transition. The directory adapter is eager because it also handles Ambulance.

`frontend/src/components/SiteFooter.tsx` renders the site-wide footer after `main` in `MainLayout`, outside the route outlet and its transitions. It appears on every patient route, including the legacy medicine entry, all Blood Donation views, and the page-not-found screen. The [SDG impact footer](features/sdg-impact-footer.md) explains Target 3.8 and connects it to prototype workflows. The static homepage renders the same component using the production build's asset URLs.

At narrow widths the header uses two predictable rows for the brand, menu, and actions. This keeps its height stable across route changes.

`Header` renders `components/LocationSelector.tsx` with the existing city and selection callback from `MainLayout`. The native popover sits in the browser's top layer. It follows the trigger without adding height to the header or changing the hero's scroll range. Location search filters the eight supported cities locally. The search field takes focus on open, Arrow keys and Home or End navigate the city list, and Escape restores focus to the trigger. Outside clicks dismiss the picker.

The current-location action requests geolocation only on activation. `features/directory/city-proximity.ts` matches usable coordinates against approximate city centers. Coordinates are used only for that local calculation. Only the chosen city enters the existing route and filter state. Denied, unavailable, or unmatched positions leave manual selection available.

The header home link and browser tab icon use the original SVG file in `frontend/src/assets/medisphere-logo.svg`. The header also displays MediSphere as text so the name stays legible at small sizes.

`router/routes.ts` defines paths and titles. `router/url.ts` parses and canonicalizes approved public payloads. `router/history.ts` manages the History API and restores scroll position. `CommitNavigation` updates route focus and scroll when destination content commits. The Bun build emits static entry HTML for each route and a 404 fallback. The homepage entry also contains static hero markup so it can be read before or without the SPA. Navigation links retain real URLs for modified clicks and opening new tabs.

`DirectoryRoute` translates the typed route payload into UI filters and navigation callbacks. `DirectoryPage` composes filters, cards, map, and dialogs with shared sample data. `DirectoryPreferences` retains local sort, filters, price range, and view mode by directory for the SPA session, plus the submitted pharmacy search. Public filters travel in the URL. Free-text medicine searches follow the router’s existing memory-only rules and clear on history traversal. Ambulance pickup text remains local to the mounted route. Selection, dialogs, and cart contents live in the active directory.

To add or remove a page, update the route registry, payload types and parsing, outlet, navigation links, and any feature links. Verify direct entry and browser history, then rebuild the static route entry files.
