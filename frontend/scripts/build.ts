import { mkdir } from 'node:fs/promises';
import { basename, extname } from 'node:path';
import { siteFooterArtwork } from '../src/components/SiteFooter';
import { legacyMedicinePath, routeEntries } from '../src/router/routes';
import { staticHome } from './static-home';

const basePath = (Bun.env.PAGES_BASE_PATH ?? '').replace(/\/$/, '');

const result = await Bun.build({
  entrypoints: ['./index.html'],
  target: 'browser',
  outdir: './dist',
  publicPath: basePath + '/',
  minify: true,
  splitting: true,
  define: {
    'process.env.NODE_ENV': '"production"',
    MEDISPHERE_BASE_PATH: JSON.stringify(basePath),
  },
});
if (!result.success) throw new AggregateError(result.logs, 'MediSphere build failed');

const html = await Bun.file('./dist/index.html').text();
const staticPaths = [...routeEntries.map(([, { path }]) => path), legacyMedicinePath];
for (const path of staticPaths) {
  if (path === '/' || path.includes('/:')) continue;
  const directory = `./dist${path}`;
  await mkdir(directory, { recursive: true });
  await Bun.write(`${directory}/index.html`, html);
}
await Bun.write('./dist/404.html', html);
const rootMarker = '<div id="root"></div>';
const logo = html.match(/href="([^"]*medisphere-logo[^"]*\.svg)"/)?.[1];
if (!logo || !html.includes(rootMarker)) throw new Error('The static homepage is missing its mount point or logo.');

function publicArtworkUrl(source: string) {
  const extension = extname(source);
  const name = basename(source, extension);
  const asset = result.outputs.find(output => basename(output.path).startsWith(`${name}-`) && extname(output.path) === extension);
  if (!asset) throw new Error(`The static homepage artwork was not bundled: ${name}${extension}`);
  return `${basePath}/${basename(asset.path)}`;
}

const footerArtwork = {
  goalIcon: publicArtworkUrl(siteFooterArtwork.goalIcon),
  wordmark: publicArtworkUrl(siteFooterArtwork.wordmark),
  illustration: publicArtworkUrl(siteFooterArtwork.illustration),
};
await Bun.write('./dist/index.html', html.replace(rootMarker, () => `<div id="root">${staticHome(basePath, logo, footerArtwork)}</div>`)
  .replace('<noscript>Please enable JavaScript to use MediSphere.</noscript>', ''));
console.log('Built MediSphere in dist/');
