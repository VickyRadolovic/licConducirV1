const getAuthToken = () => {
  try {
    const user = JSON.parse(localStorage.getItem('user') || 'null');
    return user?.token || null;
  } catch {
    return null;
  }
};

export const guardarTitular = async (data, adminUser = null) => {
  const token = getAuthToken();
  if (!token) throw new Error('No hay sesión activa. Por favor, inicie sesión nuevamente.');

  try {
    const response = await fetch('http://localhost:8080/api/titulares', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Basic ${token}`
      },
      body: JSON.stringify(data)
    });

    const responseData = await response.json().catch(() => null);

    if (!response.ok) {
      if (response.status === 409 && responseData?.errorCode === 'DOCUMENT_DUPLICATE') {
        throw new Error('Ya existe un titular registrado con este número de documento.');
      }

      const errorMessage = responseData?.message || 'Error al procesar la solicitud en el servidor.';
      throw new Error(errorMessage);
    }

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

export const calculateAge = (dob) => {
  if (!dob) return null;
  const parts = dob.split("-");
  if (parts.length !== 3) return null;
  const year = parseInt(parts[0], 10);
  const month = parseInt(parts[1], 10) - 1;
  const day = parseInt(parts[2], 10);

  const birth = new Date(year, month, day);
  const today = new Date();

  let age = today.getFullYear() - birth.getFullYear();
  const monthDiff = today.getMonth() - birth.getMonth();
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
    age--;
  }
  return age;
};

export const validateTitularForm = (formData) => {
  const newErrors = {};

  if (!formData.tipoDocumento) {
    newErrors.tipoDocumento = "El tipo de documento es obligatorio.";
  }

  if (!formData.numeroDocumento.trim()) {
    newErrors.numeroDocumento = "El número de documento es obligatorio.";
  } else {
    const documentClean = formData.numeroDocumento.replace(/[\.\-]/g, "");
    if (!/^\d+$/.test(documentClean)) {
      newErrors.numeroDocumento = "El número de documento debe contener solo dígitos.";
    } else if (documentClean.length < 6 || documentClean.length > 10) {
      newErrors.numeroDocumento = "El número de documento debe tener entre 6 y 10 dígitos.";
    }
  }

  if (!formData.apellido.trim()) {
    newErrors.apellido = "El apellido es obligatorio.";
  } else if (formData.apellido.trim().length < 2) {
    newErrors.apellido = "El apellido debe tener al menos 2 caracteres.";
  }

  if (!formData.nombre.trim()) {
    newErrors.nombre = "El nombre es obligatorio.";
  } else if (formData.nombre.trim().length < 2) {
    newErrors.nombre = "El nombre debe tener al menos 2 caracteres.";
  }

  if (!formData.fechaNacimiento) {
    newErrors.fechaNacimiento = "La fecha de nacimiento es obligatoria.";
  } else {
    const computedAge = calculateAge(formData.fechaNacimiento);
    if (computedAge === null || isNaN(computedAge)) {
      newErrors.fechaNacimiento = "La fecha de nacimiento no es válida.";
    } else if (computedAge < 17) {
      newErrors.fechaNacimiento = "El titular debe tener al menos 17 años.";
    }
  }

  if (!formData.direccion.trim()) {
    newErrors.direccion = "El domicilio actual es obligatorio.";
  }

  if (!formData.grupoSanguineo) {
    newErrors.grupoSanguineo = "El grupo sanguíneo es obligatorio.";
  }

  if (!formData.factorRh) {
    newErrors.factorRh = "El factor RH es obligatorio.";
  }

  return newErrors;
};
