package personas;

import java.time.LocalDate;

/** Persona responsable de un estudiante (madre, padre u otro familiar). */
// HERENCIA: Tutor extiende de Persona.
public class Tutor extends Persona {

    protected String parentesco;

    /**
     * Crea un tutor validando también su parentesco.
     *
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Tutor(int id, String nombre, String apellidos, LocalDate fechaNacimiento,
            String telefono, String direccion, String parentesco) {
        super(id, nombre, apellidos, fechaNacimiento, telefono, direccion);
        setParentesco(parentesco);
    }

    // POLIMORFISMO: sobreescritura con los datos propios de un tutor.
    @Override
    public String consultarInformacion() {
        return "Tutor " + id + ": " + nombre + " " + apellidos + " | Parentesco: " + parentesco
                + " | Tel: " + telefono + " | " + estadoTexto();
    }

    public String getParentesco() {
        return parentesco;
    }

    public final void setParentesco(String parentesco) {
        if (parentesco == null || parentesco.isBlank()) {
            throw new IllegalArgumentException("El parentesco es obligatorio.");
        }
        this.parentesco = parentesco;
    }
}
