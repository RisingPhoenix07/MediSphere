# Find Medicine

`/medicines` and the legacy `/find-medicine` route enter `features/directory/DirectoryRoute.tsx`. The adapter applies `query`, `location`, and `inStock` to `DirectoryPage`, which filters, sorts, and paginates sample medicine data. Other filters, sort, price, and list view use session memory. URL serialization allows only catalog terms, while unrecognized query text follows the router’s in-memory policy. `MedicineSearchInput` derives suggestions locally from `public-medicines.ts`. Its keyboard interactions support arrow navigation, Enter, and Escape.

The medicine hero uses a CSS gradient with the search form aligned to the directory content. `ListingCard` uses stable IDs and viewport-gated layout projection. Changed results can fade briefly, and native filter disclosures animate where supported. Medicine details use the shared dialog. Cart feedback follows the successful local state update, with a live count announcement. Its checkout is a prototype.

Modify data, filtering, or ordering in the directory data and filter modules. Keep public vocabulary and URL handling aligned when changing catalog fields. To remove Find Medicine, remove its route adapter and incoming navigation targets before removing shared helpers. Verify reload and history with a public query, keyboard suggestions, filter and sort, dialog focus, and demo cart changes.
