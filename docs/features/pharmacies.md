# Pharmacies

`/pharmacies` enters the pharmacy branch of `features/directory/DirectoryRoute.tsx`. URL filters supply `location`, `radius`, and `openNow`. The directory keeps the submitted local search and other filters and sort in session memory. Sample results are available for Dhaka. Card details and directions select a sample listing and update the map caption and overlay marker.

`DirectoryMap` uses an illustrative WebP, CSS zoom, and percentage anchors keyed by listing ID. It keeps the inline map and zoom state mounted during selection, filtering, and modal expansion. The expanded map shares the same selection and zoom. Selection, marker emphasis, and caption entrance use CSS. Geographic camera movement and real routing require a provider integration.

The route enters over 200 ms with a short rise. Hero text and search and the three summary panels reveal in sequence. The summary counts tween in place when results change. Cards enter 35 ms apart, use stable IDs and viewport-gated position projection for filtering, sorting and pagination, and leave the results through Motion presence. Search focus, card lift and image zoom use CSS. Search and card actions have short press feedback. Details use the native dialog with a fade and scale entrance. Reduced motion disables the movement and number tweens. The responsive card grid has no manual view switch.

Maintain sample data and anchors together. Replace the map internals behind the selection input if integrating a real provider and use its native camera and marker APIs. To remove the feature, remove the pharmacy route, adapter branch, links, and pharmacy-specific data and assets. Verify radius and open filters, sorting, card selection, expanded map and zoom, and keyboard focus after closing it.
