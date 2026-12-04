# Pharmacies

`/pharmacies` enters the pharmacy branch of `features/directory/DirectoryRoute.tsx`. URL filters supply `location`, `radius`, and `openNow`. The directory keeps the submitted local search and other filters and sort in session memory. Sample results are available for Dhaka. Card details and directions select a sample listing and update the map caption and overlay marker.

`DirectoryMap` uses an illustrative WebP, CSS zoom, and percentage anchors keyed by listing ID. It keeps the inline map and zoom state mounted during selection, filtering, and modal expansion. The expanded map shares the same selection and zoom. Card order uses viewport-gated Motion projection. Selection, marker emphasis, and caption entrance use CSS. Geographic camera movement and real routing require a provider integration.

Maintain sample data and anchors together. Replace the map internals behind the selection input if integrating a real provider and use its native camera and marker APIs. To remove the feature, remove the pharmacy route, adapter branch, links, and pharmacy-specific data and assets. Verify radius and open filters, sorting, card selection, expanded map and zoom, and keyboard focus after closing it.
