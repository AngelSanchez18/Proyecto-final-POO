package personas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Alumno de la secundaria. Puede tener uno o más tutores. */
// HERENCIA: Estudiante extiende de Persona.
public class Estudiante extends Persona {

    protected String matricula;
    protected String curp;
    // AGREGACIÓN: los tutores existen por sí solos; el estudiante solo los referencia.
    protected final List<Tutor> tutores = new ArrayList<>();

    /**
     * Crea un estudiante validando también su matrícula y su CURP.
     *
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Estudiante(int id, String nombre, String apellidos, LocalDate fechaNacimiento,
            String telefono, String direccion, String matricula, String curp) {
        super(id, nombre, apellidos, fechaNacimiento, telefono, direccion);
        // Se usan los setters para que las validaciones también apliquen al crear el objeto.
        setMatricula(matricula);
        setCurp(curp);
    }

    /**
     * Vincula un tutor al estudiante.
     *
     * @param tutor tutor a vincular
     * @throws IllegalArgumentException si es nulo o ya está vinculado
     */
    public void agregarTutor(Tutor tutor) {
        if (tutor == null) {
            throw new IllegalArgumentException("El tutor es obligatorio.");
        }
        if (tutores.stream().anyMatch(t -> t.getId() == tutor.getId())) {
            throw new IllegalArgumentException("El tutor ya esta vinculado al estudiante.");
        }
        tutores.add(tutor);
    }

    /** @return copia inmodificable de los tutores vinculados */
    public List<Tutor> consultarTutores() {
        return List.copyOf(tutores);
    }

    // POLIMORFISMO: sobreescritura con los datos propios de un estudiante.
    @Override
    public String consultarInformacion() {
        return "Estudiante " + id + ": " + nombre + " " + apellidos + " | Matricula: " + matricula
                + " | CURP: " + curp + " | Tutores: " + tutores.size() + " | " + estadoTexto();
    }

    public String getMatricula() {
        return matricula;
    }

    public final void setMatricula(String matricula) {
        if (matricula == null || matricula.isEmpty() || matricula.length() != 10) {
            throw new IllegalArgumentException("Matrícula inválida. No puede estar vacía o debe contar con 10 digitos.");
        }
        this.matricula = matricula;
    }

    public String getCurp() {
        return curp;
    }

    public final void setCurp(String curp) {
        if (curp == null || curp.length() != 18) {
            throw new IllegalArgumentException("CURP inválido. Debe tener 18 caracteres.");
        }
        this.curp = curp;
    }
}
