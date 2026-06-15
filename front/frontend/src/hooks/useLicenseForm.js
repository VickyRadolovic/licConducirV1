import { useState, useCallback } from 'react';
import { buscarTitularPorDni, obtenerCategoriasHabilitadas } from '../services/EmitirLicencia';

const CLASES_PROFESIONALES = new Set(['C', 'D', 'E']);

export function useLicenseForm() {
  const [dniSearch, setDniSearch] = useState('');
  const [titular, setTitular] = useState(null);
  const [busquedaLoading, setBusquedaLoading] = useState(false);
  const [busquedaError, setBusquedaError] = useState(null);
  const [categoriasHabilitadas, setCategoriasHabilitadas] = useState(new Set());

  const [clasesSeleccionadas, setClasesSeleccionadas] = useState(new Set());
  const [observaciones, setObservaciones] = useState('');

  const buscarTitular = useCallback(async () => {
    const dni = dniSearch.trim();
    if (!dni) return;
    setBusquedaLoading(true);
    setBusquedaError(null);
    setTitular(null);
    setClasesSeleccionadas(new Set());
    setCategoriasHabilitadas(new Set());
    try {
      const result = await buscarTitularPorDni(dni);
      setTitular(result);
      const categorias = await obtenerCategoriasHabilitadas(result.numeroDocumento, result.tipoDocumento);
      const categoriasSet = new Set(categorias);
      if (categoriasSet.has('A') || categoriasSet.has('B')) {
        categoriasSet.add('F');
        categoriasSet.add('G');
      }
      setCategoriasHabilitadas(categoriasSet);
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
    if (!categoriasHabilitadas.has(clase)) return true;
    if ((clase === 'A' || clase === 'B') && ['C', 'D', 'E'].some((c) => clasesSeleccionadas.has(c))) return true;
    return false;
  }

  const hayProfesional = ['C', 'D', 'E'].some((c) => clasesSeleccionadas.has(c));
  const puedeEmitir = titular !== null && clasesSeleccionadas.size > 0;

  function reset() {
    setDniSearch('');
    setTitular(null);
    setBusquedaError(null);
    setClasesSeleccionadas(new Set());
    setCategoriasHabilitadas(new Set());
    setObservaciones('');
  }

  return {
    dniSearch,
    setDniSearch,
    titular,
    busquedaLoading,
    busquedaError,
    buscarTitular,
    categoriasHabilitadas,
    clasesSeleccionadas,
    toggleClase,
    esBloqueada,
    hayProfesional,
    observaciones,
    setObservaciones,
    puedeEmitir,
    reset,
  };
}
