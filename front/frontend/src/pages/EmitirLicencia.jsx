import React, { useState } from 'react';
import { Input, Card, Button } from '../components/ui';
import { useLicenseForm } from '../hooks/useLicenseForm';
import { emitirLicencia } from '../services/EmitirLicencia';
import { useAuth } from '../context/AuthContext';
import { toast, ToastContainer } from 'react-toastify';
import { User, Shield, AlertCircle, Info, Check, Search, FileText, FlaskConical, CalendarDays } from 'lucide-react';
import { CalculoVigencia } from '../components/CalculoVigencia';
import 'react-toastify/dist/ReactToastify.css';
import './EmitirLicencia.css';

const EJEMPLOS_PRUEBA = [
  {
    label: 'Lucas R. — 25 años, tiene B',
    descripcion: '✅ Puede pedir C, D, E (advertencia antigüedad)',
    color: '#059669',
    data: {
      id: 1, tipoDocumento: 'DNI', numeroDocumento: '35100001',
      apellido: 'Rodriguez', nombre: 'Lucas',
      fechaNacimiento: '2001-01-15', direccion: 'Av. Corrientes 1234, CABA',
      grupoSanguineo: 'A', factorRh: 'pos', donanteOrganos: true,
      clasesSolicitadas: ['B'],
    },
  },
  {
    label: 'Ana G. — 25 años, sin clases',
    descripcion: '✅ Puede pedir A, B, F, G',
    color: '#059669',
    data: {
      id: 2, tipoDocumento: 'DNI', numeroDocumento: '35100002',
      apellido: 'Gonzalez', nombre: 'Ana',
      fechaNacimiento: '2001-03-20', direccion: 'San Martín 456, Rosario',
      grupoSanguineo: 'O', factorRh: 'neg', donanteOrganos: false,
      clasesSolicitadas: [],
    },
  },
  {
    label: 'Mateo D. — 19 años',
    descripcion: '❌ Menor de 21 → error en C, D, E',
    color: '#DC2626',
    data: {
      id: 3, tipoDocumento: 'DNI', numeroDocumento: '35100003',
      apellido: 'Diaz', nombre: 'Mateo',
      fechaNacimiento: '2007-05-10', direccion: 'Belgrano 789, Córdoba',
      grupoSanguineo: 'B', factorRh: 'pos', donanteOrganos: false,
      clasesSolicitadas: [],
    },
  },
  {
    label: 'Roberto F. — 67 años, tiene B',
    descripcion: '❌ Mayor de 65 → error en C, D, E',
    color: '#DC2626',
    data: {
      id: 4, tipoDocumento: 'DNI', numeroDocumento: '35100004',
      apellido: 'Fernandez', nombre: 'Roberto',
      fechaNacimiento: '1958-11-20', direccion: 'Las Heras 321, Mendoza',
      grupoSanguineo: 'AB', factorRh: 'pos', donanteOrganos: true,
      clasesSolicitadas: ['B'],
    },
  },
  {
    label: 'Sofía T. — 30 años, sin B',
    descripcion: '❌ No tiene clase B → error en C, D, E',
    color: '#DC2626',
    data: {
      id: 5, tipoDocumento: 'DNI', numeroDocumento: '35100005',
      apellido: 'Torres', nombre: 'Sofia',
      fechaNacimiento: '1995-08-05', direccion: 'Rivadavia 654, La Plata',
      grupoSanguineo: 'O', factorRh: 'pos', donanteOrganos: false,
      clasesSolicitadas: ['A'],
    },
  },
];

const CLASES = [
  { id: 'A', label: 'Ciclomotores' },
  { id: 'B', label: 'Automóviles' },
  { id: 'C', label: 'Camiones' },
  { id: 'D', label: 'Serv. Público' },
  { id: 'E', label: 'Maquinaria' },
  { id: 'F', label: 'Motocicletas' },
  { id: 'G', label: 'Tractores' },
];

export const EmitirLicencia = () => {
  const { user } = useAuth();
  const [isSubmitting, setIsSubmitting] = useState(false);

  const {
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
  } = useLicenseForm();

  const handleBuscarKeyDown = (e) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      buscarTitular();
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!puedeEmitir) return;

    setIsSubmitting(true);
    try {
      await emitirLicencia(
        {
          titularId: titular.id,
          clases: Array.from(clasesSeleccionadas),
          observaciones,
        },
        user?.username
      );

      toast.success('Licencia emitida exitosamente.', {
        position: 'bottom-right',
        autoClose: 3000,
      });
      reset();
    } catch (err) {
      toast.error(err.message, {
        position: 'bottom-right',
        autoClose: 5000,
      });
    } finally {
      setIsSubmitting(false);
    }
  };

  const allErrors = Object.entries(claseErrors);
  const allWarnings = Object.entries(claseWarnings);
  const hayProfesional = ['C', 'D', 'E'].some((c) => clasesSeleccionadas.has(c));

  return (
    <div className="emitir-licencia-page">
      <ToastContainer />

      <div className="dev-panel">
        <div className="dev-panel-header">
          <FlaskConical size={16} />
          <span>Ejemplos de prueba (sin backend)</span>
        </div>
        <div className="dev-panel-buttons">
          {EJEMPLOS_PRUEBA.map((ej) => (
            <button
              key={ej.data.id}
              type="button"
              className="dev-btn"
              onClick={() => cargarTitularManual(ej.data)}
              title={ej.descripcion}
            >
              <span className="dev-btn-label">{ej.label}</span>
              <span className="dev-btn-desc" style={{ color: ej.color }}>{ej.descripcion}</span>
            </button>
          ))}
        </div>
      </div>

      <div className="emitir-header">
        <div>
          <h1 className="emitir-title">Emisión de Licencia</h1>
          <p className="emitir-subtitle">
            Busque al titular y seleccione las clases de licencia a emitir.
          </p>
        </div>
        <div className="emitir-step-badge">PASO 2 DE 2</div>
      </div>

      <form className="emitir-grid" onSubmit={handleSubmit}>
        {/* Columna izquierda */}
        <div>
          {/* Búsqueda */}
          <Card
            title={
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <Search size={18} />
                <span>Búsqueda de Titular</span>
              </div>
            }
          >
            <div className="busqueda-row">
              <Input
                label="NÚMERO DE DOCUMENTO *"
                id="dniSearch"
                placeholder="Ej: 35.123.456"
                value={dniSearch}
                onChange={(e) => setDniSearch(e.target.value)}
                onKeyDown={handleBuscarKeyDown}
                error={busquedaError}
                className="busqueda-input"
              />
              <Button
                type="button"
                onClick={buscarTitular}
                disabled={busquedaLoading || !dniSearch.trim()}
                className="busqueda-btn"
                style={{ backgroundColor: '#0F172A', color: 'white', border: 'none' }}
              >
                {busquedaLoading ? 'Buscando...' : 'Buscar'}
              </Button>
            </div>

            {titular && (
              <div className="titular-encontrado">
                <div className="titular-avatar">
                  {titular.nombre?.[0]}
                  {titular.apellido?.[0]}
                </div>
                <div className="titular-info">
                  <p className="titular-nombre">
                    {titular.nombre} {titular.apellido}
                  </p>
                  <p className="titular-detalle">
                    DNI: {titular.numeroDocumento} &middot; {titular.direccion}
                  </p>
                  {titular.clasesSolicitadas?.length > 0 && (
                    <p className="titular-clases">
                      Clases actuales: {titular.clasesSolicitadas.join(', ')}
                    </p>
                  )}
                </div>
              </div>
            )}
          </Card>

          {/* Clases de Licencia */}
          <Card
            title={
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <Shield size={18} />
                <span>Clases de Licencia</span>
              </div>
            }
          >
            <span className="clase-licencia-label">SELECCIONE LAS CLASES A EMITIR *</span>
            <div className="clase-licencia-grid">
              {CLASES.map(({ id, label }) => {
                const bloqueada = esBloqueada(id);
                const seleccionada = clasesSeleccionadas.has(id);
                const tieneError = !!claseErrors[id];
                return (
                  <div
                    key={id}
                    role="checkbox"
                    aria-checked={seleccionada}
                    aria-disabled={bloqueada}
                    tabIndex={bloqueada ? -1 : 0}
                    className={[
                      'clase-card',
                      seleccionada ? 'selected' : '',
                      bloqueada ? 'bloqueada' : '',
                      tieneError ? 'con-error' : '',
                    ]
                      .filter(Boolean)
                      .join(' ')}
                    onClick={() => !bloqueada && toggleClase(id)}
                    onKeyDown={(e) => {
                      if (!bloqueada && (e.key === 'Enter' || e.key === ' ')) {
                        e.preventDefault();
                        toggleClase(id);
                      }
                    }}
                    title={
                      bloqueada
                        ? 'No compatible con clases profesionales (C, D, E)'
                        : label
                    }
                  >
                    <div className="clase-card-id">{id}</div>
                    <div className="clase-card-label">{label}</div>
                    {bloqueada && <div className="clase-card-bloq">✕</div>}
                  </div>
                );
              })}
            </div>

            {allErrors.length > 0 && (
              <div className="clase-alertas">
                {allErrors.map(([clase, msg]) => (
                  <div key={clase} className="clase-alerta-item error">
                    <AlertCircle size={14} style={{ flexShrink: 0 }} />
                    <span>{msg}</span>
                  </div>
                ))}
              </div>
            )}

            {allWarnings.length > 0 && (
              <div className="clase-alertas">
                {allWarnings.map(([clase, msg]) => (
                  <div key={clase} className="clase-alerta-item warning">
                    <Info size={14} style={{ flexShrink: 0 }} />
                    <span>{msg}</span>
                  </div>
                ))}
              </div>
            )}

            {hayProfesional && (
              <p className="clase-exclusion-nota">
                Las clases A y B se excluyen automáticamente al seleccionar clases
                profesionales (C, D o E).
              </p>
            )}
          </Card>

          {/* Cálculo de Vigencia */}
          <Card
            title={
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <CalendarDays size={18} />
                <span>Vigencia de la Licencia</span>
              </div>
            }
          >
            <CalculoVigencia fechaNacimiento={titular?.fechaNacimiento ?? null} />
          </Card>

          {/* Observaciones Médicas */}
          <Card
            title={
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <FileText size={18} />
                <span>Limitaciones y Observaciones Médicas</span>
              </div>
            }
          >
            <div className="observaciones-wrapper">
              <label htmlFor="observaciones" className="observaciones-label">
                LIMITACIONES FÍSICAS U OBSERVACIONES MÉDICAS
              </label>
              <textarea
                id="observaciones"
                className="observaciones-textarea"
                placeholder="Indique cualquier limitación física o condición médica relevante para la emisión de la licencia..."
                value={observaciones}
                onChange={(e) => setObservaciones(e.target.value)}
                rows={4}
                maxLength={500}
              />
              <span className="observaciones-hint">{observaciones.length}/500 caracteres</span>
            </div>
          </Card>

          <div className="emitir-footer">
            <span className="emitir-required-note">* Campos obligatorios.</span>
            <div className="emitir-actions">
              <Button
                type="button"
                onClick={reset}
                disabled={isSubmitting}
                style={{
                  backgroundColor: 'white',
                  border: '1px solid #0F172A',
                  color: '#0F172A',
                }}
              >
                CANCELAR
              </Button>
              <Button
                type="submit"
                disabled={!puedeEmitir || isSubmitting}
                style={{
                  backgroundColor: puedeEmitir && !isSubmitting ? '#F97316' : '#CBD5E1',
                  color: 'white',
                  border: 'none',
                }}
              >
                {isSubmitting ? 'EMITIENDO...' : 'EMITIR LICENCIA'}
              </Button>
            </div>
          </div>
        </div>

        {/* Columna derecha */}
        <div>
          <div className="emitir-info-panel">
            <h3 className="emitir-info-title">
              <Info size={18} />
              <span>Requisitos de Emisión</span>
            </h3>
            <p className="emitir-info-text">
              Verifique que el titular cumpla con los requisitos antes de emitir la licencia.
            </p>
            <ul className="emitir-info-list">
              <li>
                <Check size={14} style={{ color: '#F97316', flexShrink: 0 }} />
                <span>Edad mínima 17 años para clases A, B, F y G.</span>
              </li>
              <li>
                <Check size={14} style={{ color: '#F97316', flexShrink: 0 }} />
                <span>Edad mínima 21 años para clases C, D y E.</span>
              </li>
              <li>
                <Check size={14} style={{ color: '#F97316', flexShrink: 0 }} />
                <span>Máximo 65 años para primera emisión de C, D o E.</span>
              </li>
              <li>
                <Check size={14} style={{ color: '#F97316', flexShrink: 0 }} />
                <span>Clases C, D y E requieren al menos 1 año con clase B.</span>
              </li>
              <li>
                <Check size={14} style={{ color: '#F97316', flexShrink: 0 }} />
                <span>Las clases profesionales (C, D, E) excluyen A y B.</span>
              </li>
            </ul>
          </div>

          {titular && (
            <div className="titular-resumen-panel">
              <h3 className="resumen-title">
                <User size={16} />
                <span>Resumen del Titular</span>
              </h3>
              <div className="resumen-grid">
                <div>
                  <span className="resumen-key">Nombre completo</span>
                  <span className="resumen-val">
                    {titular.nombre} {titular.apellido}
                  </span>
                </div>
                <div>
                  <span className="resumen-key">Documento</span>
                  <span className="resumen-val">{titular.numeroDocumento}</span>
                </div>
                <div>
                  <span className="resumen-key">Grupo / Factor</span>
                  <span className="resumen-val">
                    {titular.grupoSanguineo}{' '}
                    {titular.factorRh === 'pos' ? '+' : '-'}
                  </span>
                </div>
                <div>
                  <span className="resumen-key">Donante de órganos</span>
                  <span className="resumen-val">
                    {titular.donanteOrganos ? 'Sí' : 'No'}
                  </span>
                </div>
                {titular.clasesSolicitadas?.length > 0 && (
                  <div>
                    <span className="resumen-key">Clases actuales</span>
                    <span className="resumen-val">
                      {titular.clasesSolicitadas.join(', ')}
                    </span>
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      </form>
    </div>
  );
};
