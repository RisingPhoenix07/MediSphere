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

`MotionProvider` subscribes to the system reduced-motion preference and loads the layout features through `LazyMotion`. `Header` renders one shared indicator. `HeroMotion` projects artwork dimensions and eligible search form positions. Each destination displays its own artwork. The destination layout takes effect immediately. Each shared ID links equivalent elements across routes. Ambulance uses a short entrance on its standalone hero artwork and keeps the hero copy and search at rest.

`App.tsx` displays the destination immediately with the shell mounted. `AnimatePresence` briefly retains an invisible, inert Home, Find Medicine, or Pharmacies route so Motion can measure the shared search form. The outgoing layer is clipped to the destination height, and the root reserves scrollbar space when routes have different heights. Home and Find Medicine share a search form position animation. The form uses projection as its only movement while the medicine hero text reveals independently.

Find Medicine and Pharmacies use the reusable hero variants in `tokens.ts` for a 40 ms sequence. Pharmacies enters over 200 ms and staggers the search form opacity alongside the hero text. Search form position still comes from the shared projection. New cards use a 35 ms interval, while stable IDs prevent entrance replay for cards that remain in the results. Statistics update their displayed numbers directly during a short Motion tween, avoiding frame-by-frame React renders. CSS handles image zoom, shadows, search focus, mobile filter expansion, and the dialog scale entrance.

Use stable listing IDs for `AnimatePresence` and layout projection. Directory cards only project or fade out when in view. Exiting cards are inert. CSS handles selection, marker and popup feedback, and native details expansion where the browser supports the required CSS. The expanded map and ordinary dialogs use the native modal lifecycle for immediate focus and interaction. Ambulance request dialogs, provider text, and status values render immediately. Decorative listing images and icons can animate independently.

To extend motion, prefer CSS for simple visuals, use shared IDs only for matching elements, and put new coordinated variants in the shared module when reused. Check rapid route changes, keyboard focus, and responsive sizing at rest and with reduced motion. Verify destination controls still work while the optional layout chunk is loading.
