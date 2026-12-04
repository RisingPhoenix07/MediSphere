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

Home uses one GSAP timeline linked to ScrollTrigger for `quick-actions`, `benefits`, and `feature-transition`. The eyebrow, headline, description, and search stay outside the scroll animation. A resize observer checks the header and hero content against the viewport. When there is room on desktop, ScrollTrigger pins the stage below the sticky header for a short scroll range. On narrower or shorter layouts it scrubs the reveal in normal flow. The GSAP context removes its styles and spacer on route exit, mode changes, or reduced motion. Service controls reveal on focus. The DNA twist uses native SVG path interpolation between fixed phases, with CSS transforms and opacity for floating. GSAP only fades the containing layer at the handoff. The independent ambient motion can be paused manually and suspends offscreen, in hidden tabs, or with reduced motion.

Each homepage showcase chapter subscribes to Motion's shared scroll scheduler. The hook maps one normalized progress value to paused Web Animations timelines for named beat intervals and skips writes when a beat's time is unchanged. CSS keeps the desktop and tablet stages sticky below the measured Home header and uses viewport units to reserve their scroll ranges. Mobile scrubs the visuals over the unpinned figure and keeps text stable. Reduced motion and missing Web Animations support show the fully composed static scenes. All service CTAs remain available before and during each sequence. The hook cancels animations and listeners when a chapter unmounts or its motion preferences change.

`MotionProvider` subscribes to the system reduced-motion preference and loads the layout features through `LazyMotion`. `Header` renders one shared indicator. `HeroMotion` projects artwork dimensions and eligible search form positions. Each destination displays its own artwork. The destination layout takes effect immediately. Each shared ID links equivalent elements across routes. Ambulance uses a short entrance on its standalone hero artwork and keeps the hero copy and search at rest.

`App.tsx` displays the destination immediately with the shell mounted. `AnimatePresence` briefly retains an invisible, inert Home, Find Medicine, or Pharmacies route so Motion can measure the shared search form. The outgoing layer is clipped to the destination height, and the root reserves scrollbar space when routes have different heights. Home and Find Medicine share a search form position animation during navigation.

Find Medicine and Pharmacies use the reusable hero variants in `tokens.ts` for a 40 ms sequence. Pharmacies enters over 200 ms and staggers the search form opacity alongside the hero text. Search form position still comes from the shared projection. New cards use a 35 ms interval, while stable IDs prevent entrance replay for cards that remain in the results. Statistics update their displayed numbers directly during a short Motion tween, avoiding frame-by-frame React renders. CSS handles image zoom, shadows, search focus, mobile filter expansion, and the dialog scale entrance.

Use stable listing IDs for `AnimatePresence` and layout projection. Directory cards only project or fade out when in view. Exiting cards are inert. CSS handles selection, marker and popup feedback, and native details expansion where the browser supports the required CSS. The expanded map and ordinary dialogs use the native modal lifecycle for immediate focus and interaction. Ambulance request dialogs, provider text, and status values render immediately. Decorative listing images and icons can animate independently.

To extend motion, prefer CSS for simple visuals, use shared IDs only for matching elements, and put new coordinated variants in the shared module when reused. Check rapid route changes, keyboard focus, and responsive sizing at rest and with reduced motion. Verify destination controls still work while the optional layout chunk is loading.
