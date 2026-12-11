const GAME_ID_PATTERN = '[a-z0-9]+(?:-[a-z0-9]+)*';
const API_PATH_PATTERN = new RegExp(
  `^/api/(?:health|games|games/${GAME_ID_PATTERN}(?:/details|/reviews)?)$`,
);

export default async function proxyToBackend(request, response) {
  const backendUrl = process.env.BACKEND_URL;
  if (!backendUrl) {
    response.status(503).json({
      error: 'Review service is not configured. Set BACKEND_URL to the deployed Spring Boot backend.',
    });
    return;
  }

  let backend;
  try {
    backend = new URL(backendUrl);
  } catch {
    response.status(500).json({ error: 'BACKEND_URL must be a valid absolute URL.' });
    return;
  }

  if (!['http:', 'https:'].includes(backend.protocol)) {
    response.status(500).json({ error: 'BACKEND_URL must use HTTP or HTTPS.' });
    return;
  }

  const incomingUrl = new URL(request.url, `https://${request.headers.host}`);
  if (!API_PATH_PATTERN.test(incomingUrl.pathname)) {
    response.status(404).json({ error: 'API route not found.' });
    return;
  }

  if (!['GET', 'POST'].includes(request.method)) {
    response.setHeader('Allow', 'GET, POST');
    response.status(405).json({ error: 'Method not allowed.' });
    return;
  }

  const targetUrl = new URL(`${incomingUrl.pathname}${incomingUrl.search}`, backend);
  const headers = {};
  if (request.headers['content-type']) {
    headers['content-type'] = request.headers['content-type'];
  }

  let body;
  if (request.method === 'POST' && request.body !== undefined) {
    body = typeof request.body === 'string' || Buffer.isBuffer(request.body)
      ? request.body
      : JSON.stringify(request.body);
  }

  try {
    const upstream = await fetch(targetUrl, {
      method: request.method,
      headers,
      body,
      signal: AbortSignal.timeout(15000),
    });
    const contentType = upstream.headers.get('content-type');
    if (contentType) response.setHeader('content-type', contentType);
    response.setHeader('cache-control', 'no-store');
    response.status(upstream.status).send(Buffer.from(await upstream.arrayBuffer()));
  } catch {
    response.status(502).json({ error: 'Could not reach the configured Spring Boot backend.' });
  }
}
