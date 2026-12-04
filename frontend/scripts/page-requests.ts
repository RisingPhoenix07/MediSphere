// An unmatched request gets the SPA's 404 only when it is a document navigation.
export function isPageRequest(request: Request, pathname: string) {
  if (request.method !== 'GET' && request.method !== 'HEAD') return false;
  let path: string;
  try {
    path = decodeURIComponent(pathname);
  } catch {
    return false;
  }
  if (/^\/(?:api|assets|static|src|_bun|\.well-known)(?:\/|$)/i.test(path) || /(?:^|\/)[^/]*\.[^/]*(?:\/|$)/.test(path)) return false;
  const destination = request.headers.get('sec-fetch-dest');
  return destination === 'document' || destination === 'iframe' ||
    (!destination && (request.headers.get('accept') ?? '').includes('text/html'));
}
