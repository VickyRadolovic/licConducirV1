import { useMemo } from 'react';

function parseFecha(fechaStr) {
  const [y, m, d] = fechaStr.split('-').map(Number);
  return new Date(y, m - 1, d);
}

function calcularEdad(fechaNacimiento) {
  const hoy = new Date();
  const nac = parseFecha(fechaNacimiento);
  let edad = hoy.getFullYear() - nac.getFullYear();
  const m = hoy.getMonth() - nac.getMonth();
  if (m < 0 || (m === 0 && hoy.getDate() < nac.getDate())) edad--;
  return edad;
}

function reglaDeVigencia(edad) {
  if (edad < 21)  return { anios: 1, descripcion: 'Vigencia de 1 año. Motivo: menor de 21 años (primera emisión).' };
  if (edad <= 46) return { anios: 5, descripcion: 'Vigencia de 5 años. Motivo: rango de edad de 21 a 46 años.' };
  if (edad <= 60) return { anios: 4, descripcion: 'Vigencia de 4 años. Motivo: rango de edad de 47 a 60 años.' };
  if (edad <= 70) return { anios: 3, descripcion: 'Vigencia de 3 años. Motivo: rango de edad de 61 a 70 años.' };
  return          { anios: 1, descripcion: 'Vigencia de 1 año. Motivo: mayor de 70 años.' };
}

function formatDateInput(date) {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

const BADGE_STYLE = {
  1: { bg: '#FEF2F2', color: '#DC2626', border: '#FECACA' },
  3: { bg: '#FFFBEB', color: '#D97706', border: '#FDE68A' },
  4: { bg: '#EFF6FF', color: '#2563EB', border: '#BFDBFE' },
  5: { bg: '#F0FDF4', color: '#16A34A', border: '#BBF7D0' },
};

export function useVigencia(fechaNacimiento) {
  return useMemo(() => {
    const hoy = new Date();
    const fechaInicio = formatDateInput(hoy);

    if (!fechaNacimiento) {
      return { fechaInicio, fechaVencimiento: null, vigenciaAnios: null, descripcion: null, badge: null };
    }

    const edad = calcularEdad(fechaNacimiento);
    const regla = reglaDeVigencia(edad);
    const nac = parseFecha(fechaNacimiento);
    const venc = new Date(hoy.getFullYear() + regla.anios, nac.getMonth(), nac.getDate());

    return {
      fechaInicio,
      fechaVencimiento: formatDateInput(venc),
      vigenciaAnios: regla.anios,
      descripcion: regla.descripcion,
      badge: BADGE_STYLE[regla.anios] ?? BADGE_STYLE[1],
    };
  }, [fechaNacimiento]);
}
