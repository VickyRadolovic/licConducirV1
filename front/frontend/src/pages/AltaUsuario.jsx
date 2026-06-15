import React, { useState } from "react";
import { Input, Select, Card, Button } from "../components/ui";
import { guardarUsuario, calculateAge, validateUsuarioForm } from "../services/AltaUsuario.js";
import { useAuth } from "../context/AuthContext";
import { toast, ToastContainer } from "react-toastify";
import { User, Shield, Info, Check, UserPlus } from "lucide-react";
import "react-toastify/dist/ReactToastify.css";
import styles from "./AltaUsuario.module.css";

export const AltaUsuario = () => {
  const [isLoading, setIsLoading] = useState(false);
  const { user } = useAuth();

  const [formData, setFormData] = useState({
    tipoDocumento: "DNI",
    numeroDocumento: "",
    apellido: "",
    nombre: "",
    fechaNacimiento: "",
    rol: "",
    password: "",
  });

  const [errors, setErrors] = useState({});
  const [age, setAge] = useState(null);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));

    if (name === "fechaNacimiento") {
      const computedAge = calculateAge(value);
      setAge(computedAge);
      if (computedAge !== null && computedAge < 18) {
        setErrors((prev) => ({
          ...prev,
          fechaNacimiento: "El usuario debe tener al menos 18 años.",
        }));
      } else {
        setErrors((prev) => ({
          ...prev,
          fechaNacimiento: "",
        }));
      }
    } else {
      if (errors[name]) {
        setErrors((prev) => ({
          ...prev,
          [name]: "",
        }));
      }
    }
  };

  const handleCancel = () => {
    setFormData({
      tipoDocumento: "DNI",
      numeroDocumento: "",
      apellido: "",
      nombre: "",
      fechaNacimiento: "",
      rol: "",
      password: "",
    });
    setAge(null);
    setErrors({});
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const validationErrors = validateUsuarioForm(formData);
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      toast.error("Por favor, complete todos los campos obligatorios correctamente.", {
        position: "bottom-right",
        autoClose: 5000,
      });
      return;
    }

    setIsLoading(true);

    try {
      const result = await guardarUsuario(formData);

      toast.success(result.message, {
        position: "bottom-right",
        autoClose: 3000,
      });

      handleCancel();
    } catch (error) {
      let displayMessage = error.message;
      if (error.message.includes("Ya existe un usuario con ese tipo y número de documento") || error.message.includes("duplicado")) {
        displayMessage = "El usuario con ese tipo y número de documento ya está registrado.";
        setErrors((prev) => ({
          ...prev,
          numeroDocumento: "Documento ya registrado",
        }));
      }
      toast.error(displayMessage, {
        position: "bottom-right",
        autoClose: 5000,
      });
    } finally {
      setIsLoading(false);
    }
  };

  const isSubmitDisabled = isLoading || (age !== null && age < 18);

  return (
    <div className={styles['alta-usuario-page']}>
      <ToastContainer />
      <div className={styles['alta-header']}>
        <div>
          <h1 className={styles['alta-title']}>Alta de Usuario</h1>
          <p className={styles['alta-subtitle']}>
            Complete el formulario para registrar un nuevo usuario con permisos de acceso en la plataforma.
          </p>
        </div>
      </div>

      <form className={styles['alta-grid']} onSubmit={handleSubmit}>
        <div>
          <div className={styles['info-panel']}>
            <h3 className={styles['info-panel-title']}>
              <Shield size={18} />
              <span>Roles y Seguridad</span>
            </h3>
            <p className={styles['info-panel-text']}>
              La asignación del rol define los permisos y accesos del usuario en el sistema:
            </p>
            <ul className={styles['info-panel-list']}>
              <li>
                <Check size={14} style={{ color: '#F97316' }} />
                <span><strong>Administrador:</strong> Acceso total al panel de control, alta de titulares y usuarios.</span>
              </li>
              <li>
                <Check size={14} style={{ color: '#F97316' }} />
                <span><strong>Inspector:</strong> Visualización de licencias emitidas y auditorías de impresión.</span>
              </li>
              <li>
                <Check size={14} style={{ color: '#F97316' }} />
                <span><strong>Ciudadano:</strong> Acceso a consultas personales y comprobantes.</span>
              </li>
            </ul>
          </div>
        </div>

        <div>
          <Card
            title={
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <User size={18} />
                <span>Datos del Usuario</span>
              </div>
            }
          >
            <div className={styles['form-grid-2']}>
              <Select
                label="TIPO DE DOCUMENTO *"
                id="tipoDocumento"
                name="tipoDocumento"
                value={formData.tipoDocumento}
                onChange={handleChange}
                error={errors.tipoDocumento}
                options={[
                  { value: "DNI", label: "DNI - Documento Nacional de Identidad" },
                  { value: "PASAPORTE", label: "Pasaporte" },
                ]}
              />
              <Input
                label="NÚMERO DE DOCUMENTO *"
                id="numeroDocumento"
                name="numeroDocumento"
                placeholder="Ej: 35123456 o número pasaporte"
                value={formData.numeroDocumento}
                onChange={handleChange}
                error={errors.numeroDocumento}
              />
              <Input
                label="APELLIDO(S) *"
                id="apellido"
                name="apellido"
                placeholder="Ingrese apellido"
                value={formData.apellido}
                onChange={handleChange}
                error={errors.apellido}
              />
              <Input
                label="NOMBRE(S) *"
                id="nombre"
                name="nombre"
                placeholder="Ingrese nombres"
                value={formData.nombre}
                onChange={handleChange}
                error={errors.nombre}
              />
              <div className={styles['fecha-nacimiento-container']}>
                <Input
                  label="FECHA DE NACIMIENTO *"
                  id="fechaNacimiento"
                  name="fechaNacimiento"
                  type="date"
                  value={formData.fechaNacimiento}
                  onChange={handleChange}
                  error={errors.fechaNacimiento}
                />
                {age !== null && !isNaN(age) && (
                  <span className={`${styles['age-badge']} ${age < 18 ? styles.underage : styles.adult}`}>
                    Edad: {age} años
                  </span>
                )}
              </div>
              <Select
                label="ROL ASIGNADO *"
                id="rol"
                name="rol"
                value={formData.rol}
                onChange={handleChange}
                error={errors.rol}
                options={[
                  { value: "ADMIN", label: "Administrador" },
                  { value: "INSPECTOR", label: "Inspector" },
                  { value: "CIUDADANO", label: "Ciudadano" },
                ]}
              />
              <Input
                label="CONTRASEÑA *"
                id="password"
                name="password"
                type="password"
                placeholder="Mínimo 6 caracteres"
                value={formData.password}
                onChange={handleChange}
                error={errors.password}
              />
            </div>
          </Card>

          <div className={styles['form-footer']}>
            <span className={styles['form-required-note']}>
              * Campos obligatorios para el registro en el sistema.
            </span>
            <div className={styles['form-actions']}>
              <Button
                type="button"
                disabled={isLoading}
                onClick={handleCancel}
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
                disabled={isSubmitDisabled}
                style={{
                  backgroundColor: "#F97316",
                  color: "white",
                  border: "none",
                  opacity: isSubmitDisabled ? 0.7 : 1,
                  cursor: isSubmitDisabled ? "not-allowed" : "pointer"
                }}
              >
                {isLoading ? "REGISTRANDO..." : "REGISTRAR USUARIO"}
              </Button>
            </div>
          </div>
        </div>
      </form>
    </div>
  );
};
