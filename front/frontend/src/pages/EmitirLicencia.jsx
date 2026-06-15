import React, { useState } from 'react';
import { Input, Card, Button } from '../components/ui';
import { useLicenseForm } from '../hooks/useLicenseForm';
import { emitirLicencia } from '../services/EmitirLicencia';
import { useAuth } from '../context/AuthContext';
import { toast, ToastContainer } from 'react-toastify';
import { User, Shield, Info, Check, Search, FileText, CalendarDays, Printer } from 'lucide-react';
import { CalculoVigencia } from '../components/CalculoVigencia';
import 'react-toastify/dist/ReactToastify.css';
import './EmitirLicencia.css';

const CLASES = [
  { id: 'A', label: 'Ciclomotores, motocicletas y triciclos motorizados' },
  { id: 'B', label: 'Automóviles y camionetas con acoplado' },
  { id: 'C', label: 'Camiones sin acoplado y los comprendidos en la clase B.' },
  { id: 'D', label: 'Servicio de transporte de pasajeros, emergencia, seguridad y los comprendidos en la clase B o C.' },
  { id: 'E', label: 'Camiones articulados o con acoplado, maquinaria especial no agrícola y los comprendidos en la clase B y C' },
  { id: 'F', label: 'Automotores especialmente adaptados para discapacitados' },
  { id: 'G', label: 'Tractores agrícolas y maquinaria especial agrícola.' },
];

export const EmitirLicencia = () => {
  const { user } = useAuth();
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [showSuccessModal, setShowSuccessModal] = useState(false);
  const [emittedData, setEmittedData] = useState(null);

  const {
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
      const result = await emitirLicencia({
        nombre: titular.nombre,
        apellido: titular.apellido,
        numeroDocumento: titular.numeroDocumento,
        tipoDocumento: titular.tipoDocumento,
        categoria: Array.from(clasesSeleccionadas),
        observaciones: observaciones.trim() ? [observaciones.trim()] : [],
      });

      setEmittedData(result);
      setShowSuccessModal(true);
    } catch (err) {
      toast.error(err.message, {
        position: 'bottom-right',
        autoClose: 5000,
      });
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="emitir-licencia-page">
      <ToastContainer />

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
                    title={bloqueada ? 'Clase no habilitada para este titular' : label}
                  >
                    <div className="clase-card-id">{id}</div>
                    {bloqueada && <div className="clase-card-bloq">✕</div>}
                  </div>
                );
              })}
            </div>

            {Array.from(clasesSeleccionadas).length > 0 && (
              <ul className="clases-seleccionadas-lista">
                {CLASES.filter(({ id }) => clasesSeleccionadas.has(id)).map(({ id, label }) => (
                  <li key={id}>
                    <span className="clase-lista-letra">{id}</span>
                    <span className="clase-lista-desc">{label}</span>
                  </li>
                ))}
              </ul>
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

      {showSuccessModal && emittedData && (
        <div style={{
          position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.5)',
          display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000
        }}>
          <div style={{
            backgroundColor: 'white', borderRadius: '12px', padding: '2rem',
            maxWidth: '480px', width: '90%', textAlign: 'center', boxShadow: '0 20px 60px rgba(0,0,0,0.3)'
          }}>
            <div style={{
              width: '64px', height: '64px', borderRadius: '50%',
              backgroundColor: '#DCFCE7', display: 'flex', alignItems: 'center',
              justifyContent: 'center', margin: '0 auto 1rem'
            }}>
              <Check size={32} style={{ color: '#16A34A' }} />
            </div>

            <h2 style={{ fontSize: '1.25rem', fontWeight: 700, color: '#0F172A', marginBottom: '0.5rem' }}>
              ¡Licencia Emitida Exitosamente!
            </h2>
            <p style={{ color: '#64748B', fontSize: '0.9rem', marginBottom: '1.5rem' }}>
              Se ha registrado la licencia en el sistema.
            </p>

            <div style={{
              backgroundColor: '#F8FAFC', borderRadius: '8px', padding: '1rem',
              marginBottom: '1.5rem', textAlign: 'left'
            }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                <span style={{ color: '#64748B', fontSize: '0.85rem' }}>Titular:</span>
                <span style={{ fontWeight: 600, fontSize: '0.85rem' }}>
                  {emittedData.licencia.titular?.nombre} {emittedData.licencia.titular?.apellido}
                </span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                <span style={{ color: '#64748B', fontSize: '0.85rem' }}>Documento:</span>
                <span style={{ fontWeight: 600, fontSize: '0.85rem' }}>
                  {emittedData.licencia.titular?.numeroDocumento}
                </span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                <span style={{ color: '#64748B', fontSize: '0.85rem' }}>Clase(s):</span>
                <span style={{ fontWeight: 600, fontSize: '0.85rem' }}>
                  {emittedData.licencia.categoria?.join(', ') || 'N/A'}
                </span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: '#64748B', fontSize: '0.85rem' }}>Vigente hasta:</span>
                <span style={{ fontWeight: 600, fontSize: '0.85rem' }}>
                  {emittedData.licencia.fechaVencimiento}
                </span>
              </div>
            </div>

            <div style={{ display: 'flex', gap: '0.75rem', marginBottom: '1rem' }}>
              <button
                type="button"
                disabled={!emittedData.licenciaUrl}
                onClick={() => window.open(emittedData.licenciaUrl, '_blank')}
                style={{
                  flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center',
                  gap: '0.5rem', padding: '0.75rem', borderRadius: '8px', border: 'none',
                  backgroundColor: emittedData.licenciaUrl ? '#F97316' : '#E2E8F0',
                  color: emittedData.licenciaUrl ? 'white' : '#94A3B8',
                  cursor: emittedData.licenciaUrl ? 'pointer' : 'not-allowed',
                  fontWeight: 600, fontSize: '0.85rem'
                }}
              >
                <Printer size={16} />
                Imprimir Licencia
              </button>

              <button
                type="button"
                disabled={!emittedData.comprobanteUrl}
                onClick={() => window.open(emittedData.comprobanteUrl, '_blank')}
                style={{
                  flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center',
                  gap: '0.5rem', padding: '0.75rem', borderRadius: '8px', border: '1px solid #E2E8F0',
                  backgroundColor: emittedData.comprobanteUrl ? 'white' : '#F8FAFC',
                  color: emittedData.comprobanteUrl ? '#0F172A' : '#94A3B8',
                  cursor: emittedData.comprobanteUrl ? 'pointer' : 'not-allowed',
                  fontWeight: 600, fontSize: '0.85rem'
                }}
              >
                <FileText size={16} />
                Ver Ticket
              </button>
            </div>

            <button
              type="button"
              onClick={() => {
                setShowSuccessModal(false);
                setEmittedData(null);
                reset();
              }}
              style={{
                width: '100%', padding: '0.75rem', borderRadius: '8px',
                border: '1px solid #E2E8F0', backgroundColor: 'white',
                color: '#64748B', cursor: 'pointer', fontSize: '0.9rem'
              }}
            >
              Emitir Nueva Licencia
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
