# Health Blog

`/blog` renders the existing status page through `router/RouteMessage.tsx`. The home service grid and primary navigation link to it through the typed router. The placeholder has no article inventory, categories, detail routes, or reading state. The heading uses the shared short entrance and the navigation uses the shared active indicator.

When adding real articles, register public detail routes and data sources before adding preview-to-detail image projection, category indicators, or reading progress. Use stable article IDs, preserve native navigation and direct links, and avoid frame-by-frame React updates for reading progress. To remove the placeholder, remove its route, message, and incoming links. Verify desktop and mobile navigation, direct access, back and forward, and reduced motion.
