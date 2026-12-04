import page from '../index.html';
import { legacyMedicinePath, matchRoute, routeEntries } from '../src/router/routes';
import { isPageRequest } from './page-requests';

const paths = [...routeEntries.map(([, route]) => route.path), legacyMedicinePath];
const routes = Object.fromEntries(paths.flatMap(path => path === '/' ? [[path, page]] : [[path, page], [`${path}/`, page]]));
const server = Bun.serve({
  routes,
  development: true,
  async fetch(request, server) {
    const { pathname } = new URL(request.url);
    if (!isPageRequest(request, pathname)) return new Response('Not found', { status: 404 });

    // Reuse the root HTML bundle and its live development assets. Forward no user URL or headers.
    const root = new URL('/', server.url);
    if (root.hostname === '0.0.0.0') root.hostname = '127.0.0.1';
    if (root.hostname === '[::]') root.hostname = '[::1]';
    const bundled = await fetch(root, { method: request.method });
    return new Response(bundled.body, {
      status: matchRoute(pathname) ? 200 : 404,
      headers: { 'Content-Type': bundled.headers.get('Content-Type') ?? 'text/html; charset=utf-8' },
    });
  },
});
console.log(`MediSphere is running at ${server.url}`);
