import React from 'react';
import { Lock, CalendarClock, CalendarX2, Info } from 'lucide-react';
import { useVigencia } from '../hooks/useVigencia';
import './CalculoVigencia.css';

export const CalculoVigencia = ({ fechaNacimiento }) => {
  const { fechaInicio, fechaVencimiento, descripcion, badge } = useVigencia(fechaNacimiento);

  return (
    <div className="vigencia-wrapper">
      <div className="vigencia-fields">
        <div className="vigencia-field">
          <label className="vigencia-label">
            <CalendarClock size={13} className="vigencia-label-icon" />
            FECHA DE INICIO
          </label>
          <div className="vigencia-input-container">
            <input
              type="date"
              className="vigencia-input"
              value={fechaInicio}
              readOnly
              tabIndex={-1}
            />
            <Lock size={13} className="vigencia-lock-icon" />
          </div>
        </div>

        <div className="vigencia-field">
          <label className="vigencia-label">
            <CalendarX2 size={13} className="vigencia-label-icon" />
            FECHA DE VENCIMIENTO
          </label>
          <div className="vigencia-input-container">
            <input
              type="date"
              className={`vigencia-input ${!fechaVencimiento ? 'vigencia-input--vacia' : ''}`}
              value={fechaVencimiento ?? ''}
              readOnly
              tabIndex={-1}
              placeholder="—"
            />
            <Lock size={13} className="vigencia-lock-icon" />
          </div>
        </div>
      </div>

      <div
        className="vigencia-badge"
        style={
          badge
            ? { backgroundColor: badge.bg, color: badge.color, borderColor: badge.border }
            : undefined
        }
      >
        <Info size={13} style={{ flexShrink: 0 }} />
        <span>
          {descripcion ?? 'Seleccione un titular para calcular la vigencia automáticamente.'}
        </span>
      </div>
    </div>
  );
};
