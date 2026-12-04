# Ambulance

`/ambulance` uses the eager ambulance branch of `features/directory/DirectoryRoute.tsx`. The route adapter applies location and availability filters. Pickup text stays in the mounted route. The directory renders sample providers, estimates, availability, and fares immediately. Request and booking actions immediately open a native dialog that identifies the sample data and unavailable dispatch. The demo has no callable provider contacts, dispatch API, or live tracking.

`ListingCard` and `DirectoryMap` share provider selection through the active directory. The map marker is an illustrative anchor. CSS adds a brief pressed state, selection styling, and optional map marker and caption feedback. Emergency controls, result content, and dialogs bypass entrance and layout effects.

Keep this route and its critical controls eager if refactoring shared modules. Real dispatch requires verified provider information and server-confirmed status. To remove the demo, remove its route branch, incoming links, and sample assets without removing the shared map and dialogs used elsewhere. Verify direct entry, mobile search, selection, immediate request dialog and focus, reduced motion, and accurate sample labeling.
