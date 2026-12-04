# MediSphere — Agent Instructions

## Project Overview

MediSphere is a healthcare discovery platform for finding medicines, comparing prices, discovering nearby pharmacies, accessing ambulance services, uploading prescriptions, and reading healthcare articles.

Prioritize performance, reliability, accessibility, maintainability, and a consistent user experience.

## 1. Core Development Principles

- Write clean, modular, efficient, and maintainable code.
- Prefer simple solutions over unnecessary abstractions.
- Preserve existing functionality and visual design unless changes are explicitly requested.
- Follow established project conventions.
- Reuse existing components, utilities, and dependencies.
- Avoid unrelated modifications and unnecessary refactoring.
- Never fabricate implementation results, provider availability, or successful operations.

## 2. SPA Architecture

- Maintain MediSphere as a Single Page Application with client-side routing.
- Avoid full-page reloads during internal navigation.
- Maintain a persistent shared application shell where appropriate.
- Support direct routes, refreshes, browser history, and deep linking.
- Preserve relevant search, filter, and navigation state.
- Use route-level code splitting where beneficial.
- Do not delay emergency-critical functionality for lazy loading or animations.

## 3. Modular Architecture

- Organize features into independent, loosely coupled modules.
- Ensure features can be added, modified, or removed without breaking unrelated functionality.
- Separate presentation, business logic, data access, and state management where appropriate.
- Keep shared components and utilities reusable.
- Avoid circular dependencies, duplicated logic, unnecessary global state, and excessive abstraction.
- Use stable, explicit interfaces between feature modules.
- Adapt the existing architecture before introducing new architectural patterns.

## 4. Motion and Animation

Use Motion (formerly Framer Motion) for coordinated and complex UI animations.

Official documentation: https://motion.dev/docs

- Maintain a centralized motion configuration with reusable tokens, variants, and animation primitives.
- Use shared layout animations for persistent navigation indicators and shared hero elements where appropriate.
- Use layout animations for sorting, filtering, and rearranging result cards.
- Use native CSS transitions for simple visual interactions when practical.
- Prefer opacity and transform animations.
- Keep animations subtle, consistent, purposeful, and non-blocking.
- Respect prefers-reduced-motion and provide fully functional reduced-motion behavior.
- Avoid unnecessary entrance animations, excessive bouncing, parallax, flashing, and continuous decorative motion.

Default motion durations:

- Instant feedback: 80ms
- Microinteractions: 150ms
- Standard transitions: 200ms
- Layout transitions: 300ms
- Shared page transitions: 350ms

Default easing: cubic-bezier(0.22, 1, 0.36, 1).

Consult docs/motion-system.md for implementation details.

## 5. Performance

Treat runtime performance, memory efficiency, bundle size, and responsiveness as first-class requirements.

- Avoid unnecessary dependencies and heavyweight libraries.
- Prefer native browser capabilities where appropriate.
- Avoid unnecessary React re-renders and expensive computations.
- Preserve component identity and use stable keys.
- Avoid frame-by-frame React state updates.
- Avoid layout thrashing, excessive DOM manipulation, and unnecessary GPU layers.
- Lazy-load noncritical functionality where beneficial.
- Optimize images and static assets.
- Keep map instances mounted when practical.
- Use native map-provider APIs for geographic animations.
- Avoid premature optimization and indiscriminate memoization.
- Consider low-end mobile devices and slow network connections.
- Measure performance when making significant optimization decisions.

## 6. Healthcare and Emergency-Critical Functionality

- Prioritize clarity, reliability, and immediate access over decorative effects.
- Never delay ambulance requests, emergency navigation, or contact actions for animation.
- Display critical status updates immediately.
- Do not fabricate medicine availability, pharmacy opening hours, ambulance arrival estimates, pricing, or dispatch confirmation.
- Clearly distinguish demonstration data from verified production data.
- Never expose sensitive prescription, authentication, or personal healthcare data through logs or client-side storage without an appropriate security design.

## 7. Technical Documentation

Maintain technical documentation in the docs/ directory.

Required documentation areas:

- docs/README.md — documentation index and navigation
- docs/architecture.md — application architecture and module relationships
- docs/technologies.md — technology stack and integration decisions
- docs/motion-system.md — motion conventions and implementation
- docs/features/ — individual feature documentation

Document every implemented feature, significant technology integration, and architectural decision.

Feature documentation should include:

- Purpose and responsibilities
- Entry points and relevant file paths
- Component and module relationships
- Dependencies and integrations
- Data flow and state management
- API contracts, when applicable
- Animation behavior
- Performance and accessibility considerations
- Integration, modification, and removal instructions
- Known limitations and relevant testing procedures

Update documentation whenever the corresponding implementation changes.

Keep documentation concise, accurate, navigable, and synchronized with the source code.

Do not duplicate complete source-code implementations inside documentation.

## 8. Agentic Development and Context Efficiency

- Read the documentation index and relevant feature documentation before investigating implementation details.
- Inspect only the source files necessary for the current task.
- Use targeted searches to locate relevant symbols and files.
- Avoid repeatedly scanning the entire repository.
- Do not load unrelated documentation into context.
- Treat source code as the implementation authority when documentation is outdated.
- Correct outdated documentation when discovered during relevant work.
- Reuse existing architectural knowledge instead of rediscovering it unnecessarily.
- Keep modifications focused and minimize unrelated changes.
- Minimize unnecessary context and token consumption without sacrificing correctness.

## 9. Accessibility and Responsive Design

- Maintain semantic HTML and accessible controls.
- Support keyboard navigation and visible focus states.
- Preserve logical focus management during navigation and dialog interactions.
- Respect reduced-motion preferences.
- Maintain readable typography and sufficient color contrast.
- Support mobile, tablet, and desktop layouts.
- Ensure animation does not prevent or delay interaction.

## 10. Verification

After modifying a feature:

- Verify affected functionality and related integration points.
- Run relevant linting, type-checking, tests, and builds when available.
- Check for regressions, accessibility issues, and performance problems.
- Update affected technical documentation.
- Report verification failures and known limitations accurately.

Never claim successful execution of checks that were not performed.

## 11. Definition of Done

A task is complete when:

- The requested functionality is correctly implemented.
- Existing unrelated functionality remains intact.
- The implementation follows the modular SPA architecture.
- Performance and accessibility requirements are respected.
- Relevant documentation is updated.
- Available verification checks have been performed, with failures or limitations clearly reported.

## 12. SPA and Motion Implementation Conventions

- Start at [the documentation index](docs/README.md). Use the typed router and persistent layout for new route links.
- Use the existing Motion provider, shared timing tokens, and CSS timing variables. Keep the destination layout and focus active while optional animation code loads.
- Use stable public identifiers for shared layouts and result cards. Keep exiting interactive elements inert and skip layout projection for off-screen cards.
- Keep ambulance route content eager. Confirm its search and request controls work before any optional map or motion finishes loading.
- Keep sample markers and estimates clearly identified, and persist only the state appropriate to the feature.
