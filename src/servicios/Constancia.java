package servicios;

import java.util.Objects;

/** Constancia de estudios: acredita que un alumno pertenece a un grupo en un ciclo escolar. */
// INTERFAZ: implementa Imprimible con un formato distinto al de la boleta (POLIMORFISMO).
public final class Constancia implements Imprimible {
    private final int anioEscolar;
    private final String nombreEstudiante;
    private final String matricula;
    private final int grado;
    private final char grupo;
    private final Turno turno;

    /**
     * Crea una constancia a partir de los datos ya validados de un alumno.
     *
     * @throws NullPointerException si falta el nombre, la matrícula o el turno
     */
    public Constancia(int anioEscolar, String nombreEstudiante, String matricula,
            int grado, char grupo, Turno turno) {
        this.anioEscolar = anioEscolar;
        this.nombreEstudiante = Objects.requireNonNull(nombreEstudiante);
        this.matricula = Objects.requireNonNull(matricula);
        this.grado = grado;
        this.grupo = grupo;
        this.turno = Objects.requireNonNull(turno);
    }

    @Override
    public String formatearImpresion() {
        return "CONSTANCIA DE ESTUDIOS\n"
                + "Se hace constar que " + nombreEstudiante + ", con matricula " + matricula
                + ",\nes alumno(a) de " + grado + "o grado, grupo " + grupo + ", turno " + turno
                + ", en el ciclo escolar " + anioEscolar + "-" + (anioEscolar + 1) + ".";
    }

    @Override
    public String toString() {
        return formatearImpresion();
    }
}
