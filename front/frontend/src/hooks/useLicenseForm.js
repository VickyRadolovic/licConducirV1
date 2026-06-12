import { useState, useEffect, useCallback } from 'react';
import { buscarTitularPorDni } from '../services/EmitirLicencia';

const CLASES_PROFESIONALES = new Set(['C', 'D', 'E']);

function calcularEdad(fechaNacimiento) {
  if (!fechaNacimiento) return null;
  const hoy = new Date();
  const nac = new Date(fechaNacimiento);
  let edad = hoy.getFullYear() - nac.getFullYear();
  const m = hoy.getMonth() - nac.getMonth();
  if (m < 0 || (m === 0 && hoy.getDate() < nac.getDate())) edad--;
  return edad;
}

function validarClase(clase, titular) {
  if (!titular) return { error: null, warning: null };

  const edad = calcularEdad(titular.fechaNacimiento);
  const clases = titular.clasesSolicitadas || [];
  const tieneB = clases.includes('B');

  if (CLASES_PROFESIONALES.has(clase)) {
    if (edad < 21) {
      return {
        error: `El titular tiene ${edad} años. Se requieren al menos 21 para clase ${clase}.`,
        warning: null,
      };
    }
    if (edad > 65) {
      return {
        error: `El titular supera los 65 años. No puede obtener clase ${clase} por primera vez.`,
        warning: null,
      };
    }
    if (!tieneB) {
      return {
        error: `La clase ${clase} requiere poseer clase B previa. El titular no la tiene registrada.`,
        warning: null,
      };
    }
    return {
      error: null,
      warning: `Verifique que el titular tenga al menos 1 año de antigüedad con clase B antes de emitir clase ${clase}.`,
    };
  }

  if (edad < 17) {
    return {
      error: `El titular tiene ${edad} años. Se requieren al menos 17 para clase ${clase}.`,
      warning: null,
    };
  }

  return { error: null, warning: null };
}

export function useLicenseForm() {
  const [dniSearch, setDniSearch] = useState('');
  const [titular, setTitular] = useState(null);
  const [busquedaLoading, setBusquedaLoading] = useState(false);
  const [busquedaError, setBusquedaError] = useState(null);

  const [clasesSeleccionadas, setClasesSeleccionadas] = useState(new Set());
  const [observaciones, setObservaciones] = useState('');
  const [claseErrors, setClaseErrors] = useState({});
  const [claseWarnings, setClaseWarnings] = useState({});

  useEffect(() => {
    const newErrors = {};
    const newWarnings = {};
    clasesSeleccionadas.forEach((c) => {
      const { error, warning } = validarClase(c, titular);
      if (error) newErrors[c] = error;
      if (warning) newWarnings[c] = warning;
    });
    setClaseErrors(newErrors);
    setClaseWarnings(newWarnings);
  }, [clasesSeleccionadas, titular]);

  const buscarTitular = useCallback(async () => {
    const dni = dniSearch.trim();
    if (!dni) return;
    setBusquedaLoading(true);
    setBusquedaError(null);
    setTitular(null);
    setClasesSeleccionadas(new Set());
    try {
      const result = await buscarTitularPorDni(dni);
      setTitular(result);
    } catch (err) {
      setBusquedaError(err.message);
    } finally {
      setBusquedaLoading(false);
    }
  }, [dniSearch]);

  function toggleClase(clase) {
    setClasesSeleccionadas((prev) => {
      const next = new Set(prev);
      if (next.has(clase)) {
        next.delete(clase);
      } else {
        next.add(clase);
        if (CLASES_PROFESIONALES.has(clase)) {
          next.delete('A');
          next.delete('B');
        }
      }
      return next;
    });
  }

  function esBloqueada(clase) {
    if (clase === 'A' || clase === 'B') {
      return ['C', 'D', 'E'].some((c) => clasesSeleccionadas.has(c));
    }
    return false;
  }

  function cargarTitularManual(titularData) {
    setTitular(titularData);
    setBusquedaError(null);
    setDniSearch(titularData.numeroDocumento);
    setClasesSeleccionadas(new Set());
  }

  const tieneErrores = Object.keys(claseErrors).length > 0;
  const puedeEmitir = titular !== null && clasesSeleccionadas.size > 0 && !tieneErrores;

  function reset() {
    setDniSearch('');
    setTitular(null);
    setBusquedaError(null);
    setClasesSeleccionadas(new Set());
    setObservaciones('');
    setClaseErrors({});
    setClaseWarnings({});
  }

  return {
    dniSearch,
    setDniSearch,
    titular,
    busquedaLoading,
    busquedaError,
    buscarTitular,
    cargarTitularManual,
    clasesSeleccionadas,
    toggleClase,
    esBloqueada,
    claseErrors,
    claseWarnings,
    observaciones,
    setObservaciones,
    puedeEmitir,
    reset,
  };
}
