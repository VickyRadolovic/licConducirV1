import React, { useState } from "react";
import { Input, Select, Card, Button } from "../components/ui";
import { guardarTitular } from "../services/AltaTitular.js";
import { useAuth } from "../context/AuthContext";
import { toast, ToastContainer } from "react-toastify"; 
import { User, Briefcase, Info, Check } from "lucide-react";
import "react-toastify/dist/ReactToastify.css";
import "./AltaTitular.css";

export const AltaTitular = () => {
  const [isLoading, setIsLoading] = useState(false);

  
  const { user } = useAuth();
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);

    const formData = new FormData(e.target);
    const data = Object.fromEntries(formData.entries());
    
    data.donanteOrganos = data.donanteOrganos === 'true';

    try {

      const result = await guardarTitular(data, user?.username);

      toast.success(result.message, {
        position: "bottom-right",
        autoClose: 3000,
      });
      
      e.target.reset();
    } catch (error) {
      toast.error(error.message, {
        position: "bottom-right",
        autoClose: 5000,
      });
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="alta-titular-page">
      {/* Header Page */}
      <ToastContainer />
      <div className="alta-header">
        <div>
          <h1 className="alta-title">Alta de Titular</h1>
          <p className="alta-subtitle">
            Complete el formulario para registrar un nuevo solicitante en el
            sistema.
          </p>
        </div>
        <div className="alta-step-badge">PASO 1 DE 2</div>
      </div>

      {/* Main Grid form wrapper */}
      <form className="alta-grid" onSubmit={handleSubmit}>
        {/* Left Column (Forms) */}
        <div>
          <Card 
            title={
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <User size={18} />
                <span>Datos Personales</span>
              </div>
            }
          >
            <div className="form-grid-2">
              <Select
                label="TIPO DE DOCUMENTO *"
                id="tipoDocumento"
                name="tipoDocumento"
                options={[
                  {
                    value: "DNI",
                    label: "DNI - Documento Nacional de Identidad",
                  },
                ]}
              />
              <Input
                label="NÚMERO DE DOCUMENTO *"
                id="numeroDocumento"
                name="numeroDocumento"
                placeholder="Ej: 35.123.456"
              />
              <Input
                label="APELLIDO(S) *"
                id="apellido"
                name="apellido"
                placeholder="Ingrese apellido completo"
              />
              <Input
                label="NOMBRE(S) *"
                id="nombre"
                name="nombre"
                placeholder="Ingrese nombres"
              />
              <Input
                label="FECHA DE NACIMIENTO *"
                id="fechaNacimiento"
                name="fechaNacimiento"
                type="date"
              />
              <Input
                label="DOMICILIO ACTUAL *"
                id="direccion"
                name="direccion"
                placeholder="Calle, Número, Localidad"
              />
            </div>
          </Card>

          <Card 
            title={
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <Briefcase size={18} />
                <span>Información Médica y Trámite</span>
              </div>
            }
          >
            <div className="form-grid-3">
              <Select
                label="GRUPO SANGUÍNEO *"
                id="grupo"
                name="grupoSanguineo"
                options={[
                  { value: "A", label: "A" },
                  { value: "B", label: "B" },
                  { value: "AB", label: "AB" },
                  { value: "O", label: "O" },
                ]}
              />
              <Select
                label="FACTOR RH *"
                id="rh"
                name="factorRh"
                options={[
                  { value: "pos", label: "Positivo +" },
                  { value: "neg", label: "Negativo -" },
                ]}
              />

              <div className="donante-group">
                <label className="donante-label">DONANTE DE ÓRGANOS *</label>
                <div className="donante-options">
                  <label>
                    <input type="radio" name="donanteOrganos" value="true" /> Sí
                  </label>
                  <label>
                    <input
                      type="radio"
                      name="donanteOrganos"
                      value="false"
                      defaultChecked
                    />{" "}
                    No
                  </label>
                </div>
              </div>
            </div>
          </Card>

          <div className="form-footer">
            <span className="form-required-note">
              * Campos obligatorios para el registro inicial.
            </span>
            <div className="form-actions">
              <Button
                type="button"
                disabled={isLoading}
                style={{
                  backgroundColor: "white",
                  border: "1px solid #0F172A",
                  color: "#0F172A",
                }}
              >
                CANCELAR
              </Button>
              <Button
                type="submit"
                disabled={isLoading}
                style={{
                  backgroundColor: "#F97316",
                  color: "white",
                  border: "none",
                  opacity: isLoading ? 0.7 : 1,
                }}
              >
                {isLoading ? "GUARDANDO..." : "GUARDAR TITULAR"}
              </Button>
            </div>
          </div>
        </div>

        {/* Right Column (Info panels) */}
        <div>
          <div className="info-panel">
            <h3 className="info-panel-title">
              <Info size={18} />
              <span>Validación de Identidad</span>
            </h3>
            <p className="info-panel-text">
              Asegúrese de que los datos coincidan exactamente con el documento
              físico presentado por el ciudadano.
            </p>
            <ul className="info-panel-list">
              <li>
                <Check size={14} style={{ color: '#F97316' }} />
                <span>Verificar vigencia del DNI.</span>
              </li>
              <li>
                <Check size={14} style={{ color: '#F97316' }} />
                <span>Validar domicilio en el sistema.</span>
              </li>
              <li>
                <Check size={14} style={{ color: '#F97316' }} />
                <span>Confirmar grupo sanguíneo.</span>
              </li>
            </ul>
          </div>
        </div>
      </form>
    </div>
  );
};
