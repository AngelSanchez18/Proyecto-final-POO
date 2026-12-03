package servicios;

/** Curso que se imparte en un grupo; puede ser una materia curricular o un taller. */
// CLASE ABSTRACTA: Define estructura común y obliga a las subclases a detallar su tipo de curso.
// ENCAPSULACIÓN: atributos protected, accesibles solo mediante getters y setters.
public abstract class Curso {
    protected int id;
    protected String nombre;
    protected int capacidad;
    protected boolean bloqueado;

    protected Curso(int id, String nombre, int capacidad) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del curso es obligatorio.");
        }
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad del curso debe ser mayor a cero.");
        }
        this.id = id;
        this.nombre = nombre;
        this.capacidad = capacidad;
    }

    /**
     * Describe el curso según su tipo.
     *
     * @return descripción del curso
     */
    // POLIMORFISMO: Materia y Taller sobreescriben este método con comportamiento propio.
    public abstract String describirCurso();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        validarEditable();
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        validarEditable();
        this.nombre = nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        validarEditable();
        this.capacidad = capacidad;
    }

    /** Impide modificar el curso cuando su ciclo termina. */
    public void bloquear() {
        bloqueado = true;
    }

    private void validarEditable() {
        if (bloqueado) {
            throw new IllegalStateException("El curso pertenece a un ciclo terminado.");
        }
    }
}