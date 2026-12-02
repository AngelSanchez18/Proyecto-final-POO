package personas;

import java.time.LocalDate;

/**
 * Clase abstracta base de todas las personas del sistema escolar.
 * Reúne los datos comunes y obliga a cada tipo de persona a describirse a su manera.
 */
// HERENCIA: Estudiante, Docente y Tutor extienden de Persona y reutilizan sus datos básicos.
// ENCAPSULACIÓN: los atributos son protected y solo se modifican mediante setters que validan.
public abstract class Persona {

    protected int id;
    protected String nombre;
    protected String apellidos;
    protected LocalDate fechaNacimiento;
    protected String telefono;
    protected String direccion;
    // BAJA LÓGICA: la persona no se elimina; pasa a inactiva para conservar el historial escolar.
    protected boolean activo = true;

    /**
     * Crea una persona validando todos sus datos.
     *
     * @throws IllegalArgumentException si algún dato es inválido
     */
    protected Persona(int id, String nombre, String apellidos, LocalDate fechaNacimiento,
            String telefono, String direccion) {
        setId(id);
        setNombre(nombre);
        setApellidos(apellidos);
        setFechaNacimiento(fechaNacimiento);
        setTelefono(telefono);
        setDireccion(direccion);
    }

    /**
     * Describe a la persona con los datos propios de su tipo.
     *
     * @return ficha de la persona en una línea
     */
    // POLIMORFISMO: método abstracto; cada subclase lo sobreescribe con su propia ficha.
    public abstract String consultarInformacion();

    /**
     * Actualiza el teléfono y la dirección. Si alguno es inválido no se modifica ninguno.
     *
     * @param nuevoTelefono  teléfono de 10 dígitos
     * @param nuevaDireccion dirección no vacía
     */
    public void actualizarContacto(String nuevoTelefono, String nuevaDireccion) {
        String telefonoAnterior = telefono;
        setTelefono(nuevoTelefono);
        try {
            setDireccion(nuevaDireccion);
        } catch (IllegalArgumentException e) {
            telefono = telefonoAnterior;
            throw e;
        }
    }

    /** Baja lógica: la persona queda inactiva, pero sus datos se conservan. */
    public void darDeBaja() {
        activo = false;
    }

    /** @return {@code true} si la persona no ha sido dada de baja */
    public boolean isActivo() {
        return activo;
    }

    /** @return "ACTIVO" o "BAJA", útil para las fichas */
    protected String estadoTexto() {
        return activo ? "ACTIVO" : "BAJA";
    }

    public int getId() {
        return id;
    }

    // Los setters que usa el constructor son final para que ninguna subclase los altere.
    public final void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor a cero.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public final void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException("Los apellidos son obligatorios.");
        }
        this.apellidos = apellidos;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public final void setFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null || fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria y no puede ser futura.");
        }
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) {
        if (telefono == null || telefono.length() != 10) {
            throw new IllegalArgumentException("Número de teléfono inválido. Debe contener 10 dígitos.");
        }
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public final void setDireccion(String direccion) {
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La dirección es obligatoria.");
        }
        this.direccion = direccion;
    }
}
