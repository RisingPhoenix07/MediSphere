# Technologies

- **React and TypeScript** provide components, typed routing, state, and native dialog integration.
- **Bun** installs dependencies, serves development and production previews, runs tests, and builds hashed, split browser assets and static route entries.
- **Motion for React** supplies shared layout projection, result reordering, and viewport-aware card choreography. The shell uses lightweight Motion components and loads the layout feature bundle asynchronously. Simple interactions use native CSS. [Motion documentation](https://motion.dev/docs)
- **GSAP and ScrollTrigger** drive the homepage hero as one labeled, reversible timeline and pin its stage when it fits below the header. [ScrollTrigger documentation](https://gsap.com/docs/v3/Plugins/ScrollTrigger/)
- **Native browser APIs** handle history, focus, reduced motion, dialogs, and CSS transitions without additional runtime libraries.
- **Local prototype assets and datasets** supply directory listings and static map illustrations. There is no live map, pharmacy stock, checkout, ambulance dispatch, or article service integration. Prescription selection only previews file metadata in memory.

Check the emitted production chunks after changing dependencies. Test browser navigation under reduced motion and confirm emergency controls remain usable when optional animation resources are unavailable.
