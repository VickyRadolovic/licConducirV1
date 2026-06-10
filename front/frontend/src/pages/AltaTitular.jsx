import React, { useState } from "react";
import { Input, Select, Card, Button } from "../components/ui";
import { guardarTitular } from "../services/AltaTitular.js";
import { toast, ToastContainer } from "react-toastify"; 
import "react-toastify/dist/ReactToastify.css";
import "./AltaTitular.css";

export const AltaTitular = () => {
  const [claseSelect, setClaseSelect] = useState("A");
  const [isLoading, setIsLoading] = useState(false);

  const clases = [
    { id: "A", label: "MOTOS" },
    { id: "B", label: "AUTOS" },
    { id: "C", label: "CAMIONES" },
    { id: "D", label: "SERVICIO" },
    { id: "E", label: "MAQUIN." },
    { id: "F", label: "ADAPT." },
    { id: "G", label: "TRACT." },
  ];

  
  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);

    const formData = new FormData(e.target);
    const data = Object.fromEntries(formData.entries());
    
    data.donanteOrganos = data.donanteOrganos === 'true';

    try {

      const result = await guardarTitular(data);

      toast.success(result.message, {
        position: "bottom-right",
        autoClose: 3000,
      });
      
      e.target.reset();
      setClaseSelect('A');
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
          <Card title="Datos Personales" >
            <div className="form-grid-2">
              <Select
                label="TIPO DE DOCUMENTO *"
                id="tipoDoc"
                name="tipoDoc"
                options={[
                  {
                    value: "DNI",
                    label: "DNI - Documento Nacional de Identidad",
                  },
                ]}
              />
              <Input
                label="NÚMERO DE DOCUMENTO *"
                id="numDoc"
                name="documento"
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
                id="fechaNac"
                name="fechaNacimiento"
                type="date"
              />
              <Input
                label="DOMICILIO ACTUAL *"
                id="domicilio"
                name="domicilio"
                placeholder="Calle, Número, Localidad"
              />
            </div>
          </Card>

          <Card title="💼 Información Médica y Trámite">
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

            <label className="clase-licencia-label">
              CLASE DE LICENCIA SOLICITADA *
            </label>
            <input type="hidden" name="claseLicencia" value={claseSelect} />
            <div className="clase-licencia-grid">
              {clases.map((clase) => (
                <div
                  key={clase.id}
                  onClick={() => setClaseSelect(clase.id)}
                  className={`clase-card ${claseSelect === clase.id ? "selected" : ""}`}
                >
                  <div className="clase-card-id">{clase.id}</div>
                  <div className="clase-card-label">{clase.label}</div>
                </div>
              ))}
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
              <span>ℹ️</span> Validación de Identidad
            </h3>
            <p className="info-panel-text">
              Asegúrese de que los datos coincidan exactamente con el documento
              físico presentado por el ciudadano.
            </p>
            <ul className="info-panel-list">
              <li>✅ Verificar vigencia del DNI.</li>
              <li>✅ Validar domicilio en el sistema.</li>
              <li>✅ Confirmar grupo sanguíneo.</li>
            </ul>
          </div>
        </div>
      </form>
    </div>
  );
};
