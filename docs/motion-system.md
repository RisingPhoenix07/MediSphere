# Motion system

The React timing source is `frontend/src/motion/tokens.ts`. Corresponding CSS timing variables in `styles/global.css` serve lightweight CSS interactions. Update both when changing a shared duration.

| Token | Duration | Use |
| --- | --- | --- |
| Instant | 80 ms | Press feedback |
| Micro | 150 ms | Card, suggestion, marker, and cart feedback |
| Standard | 200 ms | Headline, dialog, and filter transitions |
| Layout | 300 ms | Active navigation and visible result reordering |
| Shared | 350 ms | Hero artwork and search projection |

Transitions use cubic-bezier(0.22, 1, 0.36, 1). Entrance movement is limited to small offsets and is never a dependency for displaying route content.

`MotionProvider` subscribes to the system reduced-motion preference and loads the layout features through `LazyMotion`. `Header` renders one shared indicator. `HeroMotion` keeps the last eligible artwork URL in shell memory for crossfades. Artwork projects between dimensions while the search form projects its position. The destination layout takes effect immediately. The shared IDs belong to a single visible hero. Ambulance opts out of hero projections and entrances.

Find Medicine uses the reusable hero variants in `tokens.ts` for a 40 ms sequence. New cards use a 35 ms interval, while stable IDs prevent entrance replay for cards that remain in the results. Statistics update their displayed numbers directly during a short Motion tween, avoiding frame-by-frame React renders. CSS handles image zoom, shadows, search focus, mobile filter expansion, and the dialog scale entrance.

Use stable listing IDs for `AnimatePresence` and layout projection. Directory cards only project or fade out when in view. Exiting cards are inert. CSS handles selection, marker and popup feedback, and native details expansion where the browser supports the required CSS. The expanded map and ordinary dialogs use the native modal lifecycle for immediate focus and interaction. Ambulance modal and result content render immediately.

To extend motion, prefer CSS for simple visuals, use shared IDs only for matching elements, and put new coordinated variants in the shared module when reused. Check rapid route changes, keyboard focus, and responsive sizing at rest and with reduced motion. Verify destination controls still work while the optional layout chunk is loading.
