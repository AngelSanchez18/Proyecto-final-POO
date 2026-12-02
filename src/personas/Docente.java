package personas;

import java.time.LocalDate;

/** Maestro que imparte materias y talleres. */
// HERENCIA: Docente extiende de Persona.
public class Docente extends Persona {

    protected String especialidad;
    protected String correo;

    /**
     * Crea un docente validando también su especialidad y su correo.
     *
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Docente(int id, String nombre, String apellidos, LocalDate fechaNacimiento,
            String telefono, String direccion, String especialidad, String correo) {
        super(id, nombre, apellidos, fechaNacimiento, telefono, direccion);
        setEspecialidad(especialidad);
        setCorreo(correo);
    }

    // POLIMORFISMO: sobreescritura con los datos propios de un docente.
    @Override
    public String consultarInformacion() {
        return "Docente " + id + ": " + nombre + " " + apellidos + " | Especialidad: " + especialidad
                + " | Correo: " + correo + " | " + estadoTexto();
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public final void setEspecialidad(String especialidad) {
        if (especialidad == null || especialidad.isBlank()) {
            throw new IllegalArgumentException("La especialidad es obligatoria.");
        }
        this.especialidad = especialidad;
    }

    public String getCorreo() {
        return correo;
    }

    public final void setCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            throw new IllegalArgumentException("Correo inválido.");
        }
        this.correo = correo;
    }
}
