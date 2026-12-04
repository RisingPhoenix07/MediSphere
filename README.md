# MediSphere

Responsive patient-facing directories built with React, TypeScript, native CSS and Bun. The router uses browser history and a small React external store, with no routing or state-management dependencies.

## Run locally

Install Bun 1.3 or later on each development device. After cloning the repository, install the frontend dependencies from `frontend/`:

```sh
cd frontend
bun install --frozen-lockfile
bun run dev
```

Run `bun install --frozen-lockfile` on every new device or fresh clone, and again after dependency changes or deleting `node_modules/`. It installs the versions recorded in `bun.lock` without changing the lockfile. For subsequent starts, run `bun run dev` from `frontend/`.

Run the available checks and production build from `frontend/`:

```sh
bun run typecheck
bun test
bun run build
bun run preview
```

Run the dev server or production preview separately. Each normally listens on port 3000. The dev server uses [Bun's HTML bundler and hot reload](https://bun.com/docs/bundler/fullstack).

## Deploy to GitHub Pages

In the repository, open **Settings → Pages** and select **GitHub Actions** as the build and deployment source. A repository admin or maintainer must do this once. See [GitHub's Pages setup instructions](https://docs.github.com/en/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site#publishing-with-a-custom-github-actions-workflow).

Push to `main` or run **Deploy GitHub Pages** from the Actions tab. The workflow installs the locked dependencies, checks the frontend, and publishes `frontend/dist/`. It uses the base path supplied by GitHub Pages, which is `/MediSphere` at the repository's default Pages URL. GitHub Pages serves the static frontend. The future Go API will need its own host.

To preview the project site locally, run these commands from `frontend/` and open the URL printed by the preview server.

```sh
PAGES_BASE_PATH=/MediSphere bun run build
PAGES_BASE_PATH=/MediSphere bun run preview
```

The build writes direct-entry HTML for every static route, the legacy `/find-medicine` URL, and `404.html`. The Bun preview serves the app with an HTTP 404 for unknown document routes and ordinary 404s for missing assets and APIs. On other static hosts, enable directory indexes and configure `404.html` for unknown document requests. Future dynamic routes need prerendered HTML or host-level document rewrites for successful direct loads.

## Pages and payloads

| URL | Shareable parameters |
| --- | --- |
| `/` | — |
| `/medicines` | `query`, `location`, `inStock` |
| `/pharmacies` | `location`, `radius` (1, 3, or 5 km), `openNow` |
| `/ambulance` | `location`, `availableNow` |
| `/blog` | — |
| `/login` | — |

Unknown URLs render the page-not-found screen. Old `/find-medicine?q=Napa` bookmarks still open the corresponding medicine search.

Omitted parameters use the directory's defaults. For medicine availability, `inStock=true` shows entries with stock, and `inStock=false` shows out-of-stock entries. Pharmacies and ambulance services default to showing listings without an availability restriction. Locations accept recognized cities and sample areas, and only public catalog terms enter medicine URLs. Other medicine search text stays in memory and is cleared when traversing browser history or refreshing. Keep private information out of navigation targets.

```tsx
import Link from './router/Link';
import { useRouter } from './router/RouterProvider';

function Example() {
  const { route, navigate, replace, back } = useRouter();

  function findMedicine() {
    navigate({ page: 'medicines', payload: { query: 'Napa', location: 'Dhaka', inStock: true } });
  }

  function changeRadius() {
    if (route.page === 'pharmacies') {
      replace({ page: 'pharmacies', payload: { ...route.payload, radius: 3 } });
    }
  }

  return <>
    <button onClick={findMedicine}>Find Napa</button>
    <Link to={{ page: 'pharmacies', payload: { location: 'Dhanmondi', radius: 3, openNow: true } }}>
      Find open pharmacies
    </Link>
    <button onClick={changeRadius}>Use a 3 km radius</button>
    <button onClick={back}>Back</button>
  </>;
}
```

Narrow `route.page` to read its typed `route.payload`. `useRouter()` also exposes `forward()`. `Link` renders a native anchor, and `markActive` or `activeClassName` enables its route-level `aria-current="page"`. The shared layout remains mounted while the route outlet changes. The three directories use a shared lazy-loaded chunk.

## Add a route

1. Register the page, path, and title in `frontend/src/router/routes.ts`.
2. Declare its payload in `frontend/src/router/router.types.ts`. Use `never` for a page without query parameters.
3. Parse and validate its URL fields and serialize them in `frontend/src/router/url.ts`. Include only public, shareable data.
4. Render the new page in `frontend/src/App.tsx`. Use `React.lazy` for modules large enough to benefit from deferred loading.
5. Add route, URL and type-contract tests. The Bun scripts derive static entry paths from the route registry.

Patterns such as `/medicines/:id` are supported by the matcher and formatter. A registered dynamic pattern requires typed `params` when navigating. Register a detail page and validate that its public identifier resolves to a listing before exposing the route.

## Project structure

```text
frontend/
  scripts/                  Build, dev and preview scripts
  src/                      React application source
  tests/                    Frontend tests
  index.html
  package.json
  tsconfig.json
docs/
  screenshots/              Project screenshots
backend/                    Future API and server application
```

The directories use sample Dhaka listings. Checkout, live availability, maps and dispatch require provider integrations. Blog and login are placeholders, and the prescription picker keeps selected files on the device.
