const BASE_URL = 'http://localhost:8080/api';

export const buscarTitularPorDni = async (dni) => {
  let response;
  try {
    response = await fetch(`${BASE_URL}/titulares/${encodeURIComponent(dni)}`);
  } catch {
    throw new Error('Error de red: no se pudo conectar con el servidor.');
  }

  if (response.status === 404) {
    throw new Error('No se encontró ningún titular con ese número de documento.');
  }

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    throw new Error(data?.message || 'Error al buscar el titular.');
  }

  return data;
};

export const emitirLicencia = async (payload, adminUser = null) => {
  const headers = { 'Content-Type': 'application/json' };
  if (adminUser) headers['X-Admin-User'] = adminUser;

  let response;
  try {
    response = await fetch(`${BASE_URL}/licencias`, {
      method: 'POST',
      headers,
      body: JSON.stringify(payload),
    });
  } catch {
    throw new Error('Error de red: no se pudo conectar con el servidor.');
  }

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    throw new Error(data?.message || 'Error al emitir la licencia.');
  }

  return data;
};
