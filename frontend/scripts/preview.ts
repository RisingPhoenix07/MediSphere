import { matchRoute } from '../src/router/routes';
import { isPageRequest } from './page-requests';

const entry = Bun.file('./dist/index.html');
if (!await entry.exists()) throw new Error('Run bun run build before previewing the production site.');

const assets = new Map<string, string>();
for (const file of new Bun.Glob('**/*').scanSync({ cwd: './dist', onlyFiles: true })) {
  if (!file.endsWith('.html')) assets.set(`/${file}`, file);
}

const server = Bun.serve({
  fetch(request) {
    const { pathname } = new URL(request.url);
    if (request.method !== 'GET' && request.method !== 'HEAD') return new Response('Not found', { status: 404 });
    const head = request.method === 'HEAD';
    const asset = assets.get(pathname);
    if (asset) {
      const file = Bun.file(`./dist/${asset}`);
      return new Response(head ? null : file, { headers: { 'Content-Type': file.type } });
    }
    const valid = matchRoute(pathname) !== null;
    if (!valid && !isPageRequest(request, pathname)) return new Response('Not found', { status: 404 });
    return new Response(head ? null : entry, { status: valid ? 200 : 404, headers: { 'Content-Type': 'text/html; charset=utf-8' } });
  },
});
console.log(`MediSphere production preview is running at ${server.url}`);
