/**
 * Envía los datos del nuevo titular al backend.
 * @param {Object} data - Datos del formulario.
 * @returns {Promise<Object>} La respuesta del servidor en formato JSON.
 */
export const guardarTitular = async (data) => {
  try {
    const response = await fetch('http://localhost:8080/api/titulares', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(data)
    });

    // 1. Manejo de errores HTTP (ej: 400 Bad Request, 500 Internal Server Error)
    if (!response.ok) {
      const errorData = await response.json().catch(() => null);
      const errorMessage = errorData?.message || `Error del servidor (HTTP ${response.status})`;
      throw new Error(errorMessage);
    }

    // 2. Si todo sale bien, devolvemos la data
    return await response.json().catch(() => ({}));

  } catch (error) {
    // 3. Manejo de errores de red (ej: Servidor apagado, CORS bloqueado)
    // Si el error ya fue lanzado por nosotros (arriba), conservamos su mensaje.
    // Si es un error nativo de fetch (TypeError), damos un mensaje más amigable.
    const isNetworkError = error.name === 'TypeError';
    const finalMessage = isNetworkError 
      ? 'No se pudo establecer conexión con el servidor. Verifique que el backend esté en ejecución.' 
      : error.message;

    // Relanzamos el error para que el catch del componente JSX (AltaTitular) lo atrape y lo muestre en el Toast
    throw new Error(finalMessage);
  }
};