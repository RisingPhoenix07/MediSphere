import { mkdir } from 'node:fs/promises';
import { legacyMedicinePath, routeEntries } from '../src/router/routes';

const result = await Bun.build({
  entrypoints: ['./index.html'],
  target: 'browser',
  outdir: './dist',
  publicPath: '/',
  minify: true,
  splitting: true,
  define: { 'process.env.NODE_ENV': '"production"' },
});
if (!result.success) throw new AggregateError(result.logs, 'MediSphere build failed');

const html = Bun.file('./dist/index.html');
const staticPaths = [...routeEntries.map(([, { path }]) => path), legacyMedicinePath];
for (const path of staticPaths) {
  if (path === '/' || path.includes('/:')) continue;
  const directory = `./dist${path}`;
  await mkdir(directory, { recursive: true });
  await Bun.write(`${directory}/index.html`, html);
}
await Bun.write('./dist/404.html', html);
console.log('Built MediSphere in dist/');
