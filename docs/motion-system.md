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

Home uses one GSAP timeline linked to ScrollTrigger for `eyebrow`, `headline`, `description`, `search`, `quick-actions`, `benefits`, and `feature-transition`. A resize observer checks the header and hero content against the viewport. When the stage fits on desktop, ScrollTrigger pins it below the independent sticky header and provides the only scroll spacer. Direct scrubbing finishes the reveal at the pin boundary even after a fast scroll. Narrow and short layouts use the full static hero in normal flow. The GSAP context removes pinned styles and the spacer on route exit, when the stage stops fitting, or when reduced motion is enabled. Search and service controls reveal on focus. The outer search layer handles the scroll animation, leaving the form's own transform to shared route projection.

Each homepage showcase chapter subscribes to Motion's shared scroll scheduler. The hook maps one normalized progress value to paused Web Animations timelines for named beat intervals and skips writes when a beat's time is unchanged. CSS keeps the desktop and tablet stages sticky below the measured Home header and uses viewport units to reserve their scroll ranges. Mobile scrubs the visuals over the unpinned figure and keeps text stable. Reduced motion and missing Web Animations support show the fully composed static scenes. All service CTAs remain available before and during each sequence. The hook cancels animations and listeners when a chapter unmounts or its motion preferences change.

`MotionProvider` subscribes to the system reduced-motion preference and loads the layout features through `LazyMotion`. `Header` renders one shared indicator. `HeroMotion` projects artwork dimensions and eligible search form positions. Each destination displays its own artwork. The destination layout takes effect immediately. Each shared ID links equivalent elements across routes. Ambulance uses a short entrance on its standalone hero artwork and keeps the hero copy and search at rest.

`App.tsx` displays the destination immediately with the shell mounted. `AnimatePresence` briefly retains an invisible, inert Home, Find Medicine, or Pharmacies route so Motion can measure the shared search form. The outgoing layer is clipped to the destination height, and the root reserves scrollbar space when routes have different heights. Home and Find Medicine share a search form position animation. The form element uses projection while its surrounding Home stage and the medicine hero text can animate independently.

Find Medicine and Pharmacies use the reusable hero variants in `tokens.ts` for a 40 ms sequence. Pharmacies enters over 200 ms and staggers the search form opacity alongside the hero text. Search form position still comes from the shared projection. New cards use a 35 ms interval, while stable IDs prevent entrance replay for cards that remain in the results. Statistics update their displayed numbers directly during a short Motion tween, avoiding frame-by-frame React renders. CSS handles image zoom, shadows, search focus, mobile filter expansion, and the dialog scale entrance.

Use stable listing IDs for `AnimatePresence` and layout projection. Directory cards only project or fade out when in view. Exiting cards are inert. CSS handles selection, marker and popup feedback, and native details expansion where the browser supports the required CSS. The expanded map and ordinary dialogs use the native modal lifecycle for immediate focus and interaction. Ambulance request dialogs, provider text, and status values render immediately. Decorative listing images and icons can animate independently.

To extend motion, prefer CSS for simple visuals, use shared IDs only for matching elements, and put new coordinated variants in the shared module when reused. Check rapid route changes, keyboard focus, and responsive sizing at rest and with reduced motion. Verify destination controls still work while the optional layout chunk is loading.
