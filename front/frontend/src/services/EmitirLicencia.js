const BASE_URL = 'http://localhost:8080/api';

const getAuthToken = () => {
  try {
    const user = JSON.parse(localStorage.getItem('user') || 'null');
    return user?.token || null;
  } catch {
    return null;
  }
};

export const buscarTitularPorDni = async (dni, tipoDocumento = 'DNI') => {
  const token = getAuthToken();
  if (!token) throw new Error('No hay sesión activa. Por favor, inicie sesión nuevamente.');

  let response;
  try {
    response = await fetch(
      `${BASE_URL}/titulares?numeroDocumento=${encodeURIComponent(dni)}&tipoDocumento=${encodeURIComponent(tipoDocumento)}`,
      {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Basic ${token}`
        }
      }
    );
  } catch {
    throw new Error('Error de red: no se pudo conectar con el servidor.');
  }

  if (response.status === 404) {
    throw new Error('No se encontró ningún titular con ese número de documento.');
  }

  const data = await response.json().catch(() => null);

  // El backend devuelve 302 (FOUND) en caso de éxito en lugar de 200
  if (!response.ok && response.status !== 302) {
    throw new Error(data?.message || 'Error al buscar el titular.');
  }

  return data;
};

export const obtenerCategoriasHabilitadas = async (numeroDocumento, tipoDocumento) => {
  const token = getAuthToken();
  if (!token) throw new Error('No hay sesión activa. Por favor, inicie sesión nuevamente.');

  let response;
  try {
    response = await fetch(
      `${BASE_URL}/licencias/categoriasHabilitadas?numeroDocumento=${encodeURIComponent(numeroDocumento)}&tipoDocumento=${encodeURIComponent(tipoDocumento)}`,
      {
        headers: { 'Authorization': `Basic ${token}` }
      }
    );
  } catch {
    throw new Error('Error de red: no se pudo conectar con el servidor.');
  }

  if (!response.ok) {
    throw new Error('Error al obtener las categorías habilitadas.');
  }

  return await response.json();
};

export const emitirLicencia = async (payload) => {
  const token = getAuthToken();
  if (!token) throw new Error('No hay sesión activa. Por favor, inicie sesión nuevamente.');

  const headers = {
    'Content-Type': 'application/json',
    'Authorization': `Basic ${token}`
  };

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

  const licenseId = data.id;
  if (!licenseId) {
    throw new Error('No se recibió el ID de la licencia generada.');
  }

  let printBlob = null;
  let receiptBlob = null;

  try {
    const printResponse = await fetch(`${BASE_URL}/licencias/${licenseId}/imprimir`, { headers });
    if (printResponse.ok) {
      printBlob = await printResponse.blob();
    }
  } catch (err) {
    console.error('Error al pre-cargar la impresión de la licencia:', err);
  }

  try {
    const receiptResponse = await fetch(`${BASE_URL}/licencias/${licenseId}/comprobante`, { headers });
    if (receiptResponse.ok) {
      receiptBlob = await receiptResponse.blob();
    }
  } catch (err) {
    console.error('Error al pre-cargar el comprobante de pago:', err);
  }

  return {
    licencia: data,
    licenciaUrl: printBlob ? window.URL.createObjectURL(printBlob) : null,
    comprobanteUrl: receiptBlob ? window.URL.createObjectURL(receiptBlob) : null,
  };
};
