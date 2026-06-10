/**
 * Envía los datos del nuevo titular al backend.
 * @param {Object} data - Datos del formulario.
 * @param {string} [adminUser] - (Opcional) Usuario administrativo que realiza el trámite.
 * @returns {Promise<Object>} Un objeto que contiene el mensaje de éxito y la data (transactionDate, adminUser).
 */
export const guardarTitular = async (data, adminUser = null) => {
  try {
    // Preparamos los headers base
    const headers = {
      'Content-Type': 'application/json'
    };

    // Si le pasamos un usuario logueado, agregamos el header opcional
    if (adminUser) {
      headers['X-Admin-User'] = adminUser;
    }

    const response = await fetch('http://localhost:8080/api/titulares', {
      method: 'POST',
      headers: headers,
      body: JSON.stringify(data)
    });

    // Parseamos la respuesta (sea ApiErrorResponse o TitularResponse)
    const responseData = await response.json().catch(() => null);

    if (!response.ok) {
      // Manejo específico del 409 CONFLICT (Documento Duplicado)
      if (response.status === 409 && responseData?.errorCode === 'DOCUMENT_DUPLICATE') {
        throw new Error('Ya existe un titular registrado con este número de documento.');
      }

      // Fallback para otros errores del backend (ej. 400 Bad Request por validaciones)
      const errorMessage = responseData?.message || 'Error al procesar la solicitud en el servidor.';
      throw new Error(errorMessage);
    }

    // Si llegamos aquí, fue un Success (201)
    // El backend devuelve TitularResponse (con adminUser y transactionDate)
    return {
      message: 'Titular dado de alta exitosamente.',
      data: responseData 
    };

  } catch (error) {
    if (error.message !== 'Failed to fetch' && !error.message.includes('NetworkError')) {
      throw error;
    }
    
    throw new Error('Error de red: No se pudo conectar con el servidor.');
  }
};