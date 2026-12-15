export async function api(ruta, { auth, body, ...opciones } = {}) {
  const headers = {};
  if (auth) headers.Authorization = `Basic ${auth}`;
  if (body) headers['Content-Type'] = 'application/json';
  let res;
  try {
    res = await fetch(`/api${ruta}`, { ...opciones, headers, body: body && JSON.stringify(body) });
  } catch (e) {
    if (e.name === 'AbortError') throw e;
    throw new Error('No hay conexión con el servidor.');
  }
  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    const porDefecto = { 401: 'Usuario o contraseña incorrectos.', 403: 'No tienes permiso para esta acción.' };
    const error = new Error(data.mensaje || porDefecto[res.status] || 'El servidor no respondió correctamente.');
    error.status = res.status;
    throw error;
  }
  const tipo = res.headers.get('content-type') || '';
  if (tipo.includes('json')) return res.json();
  if (res.headers.get('content-disposition')) return res.blob();
  return null;
}
