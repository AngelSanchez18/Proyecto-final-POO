import ciclo.Ciclo;
import ciclo.EstadoCiclo;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import personas.Docente;
import personas.Estudiante;
import servicios.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias de los métodos de Ciclo que no cubren las demás clases de prueba. */
public class CicloMetodosTest {
    private static final LocalDate INICIO = LocalDate.of(2026, 8, 1);
    private static final LocalDate FIN = LocalDate.of(2027, 7, 31);

    private Docente docente(int id) {
        return new Docente(id, "Ana", "Lopez", LocalDate.of(1980, 1, 1),
                "1234567890", "Centro", "Matematicas", "ana@escuela.mx");
    }

    private Estudiante alumno(int id) {
        return new Estudiante(id, "Luis", "Perez", LocalDate.of(2013, 1, 1),
                "1234567890", "Centro", "1234567890", "123456789012345678");
    }

    private Grupo grupo(int id, int grado, char letra, Turno turno, int capacidad) {
        return new Grupo(id, letra, capacidad, new ProgramaEducativo(grado,
                List.of(new Materia(1, "Matematicas", 30), new Taller(2, "Tecnologia", 30))), turno);
    }

    private Ciclo ciclo() {
        Departamento d = new Departamento();
        d.agregarDocente(docente(1));
        return new Ciclo(1, 2026, INICIO, FIN, EstadoCiclo.CURSO, d,
                List.of(grupo(1, 1, 'A', Turno.MATUTINO, 5), grupo(2, 2, 'A', Turno.MATUTINO, 5)));
    }

    @Test
    @DisplayName("CP-54 | Crear ciclo válido | Ciclo(1, 2026, fechas, CURSO, depto, 2 grupos) → datos correctos y estado CURSO")
    void creaCicloValido() {
        Ciclo c = ciclo();
        assertEquals(1, c.getIdCiclo());
        assertEquals(2026, c.getAnioEscolar());
        assertEquals(INICIO, c.getFechaInicio());
        assertEquals(FIN, c.getFechaFin());
        assertEquals(EstadoCiclo.CURSO, c.getEstado());
        assertEquals(2, c.consultarGrupos().size());
    }

    @Test
    @DisplayName("CP-55 | Validar ID, año y fechas del ciclo | ID 0, año 1999, fecha nula → excepción")
    void validaDatosDelCiclo() {
        Ciclo c = ciclo();
        assertThrows(IllegalArgumentException.class, () -> c.setIdCiclo(0));
        assertThrows(IllegalArgumentException.class, () -> c.setAnioEscolar(1999));
        assertThrows(NullPointerException.class, () -> c.setFechaInicio(null));
        assertThrows(NullPointerException.class, () -> c.setFechaFin(null));
        assertThrows(IllegalArgumentException.class, () -> c.setFechaInicio(FIN.plusDays(1)));
    }

    @Test
    @DisplayName("CP-56 | Rechazar grupo con ID o combinación repetidos | mismo ID, o mismo grado+letra+turno → IllegalArgumentException")
    void rechazaGrupoRepetido() {
        Ciclo c = ciclo();
        assertThrows(IllegalArgumentException.class,
                () -> c.agregarGrupo(grupo(1, 3, 'A', Turno.MATUTINO, 5)));
        assertThrows(IllegalArgumentException.class,
                () -> c.agregarGrupo(grupo(9, 1, 'A', Turno.MATUTINO, 5)));
        assertThrows(NullPointerException.class, () -> c.agregarGrupo(null));
        assertEquals(2, c.consultarGrupos().size());
    }

    @Test
    @DisplayName("CP-57 | Mismo grado y letra en otro turno sí se permite | grupo 1A VESPERTINO junto al 1A MATUTINO → se agrega")
    void permiteMismoGradoEnOtroTurno() {
        Ciclo c = ciclo();
        c.agregarGrupo(grupo(3, 1, 'A', Turno.VESPERTINO, 5));
        assertEquals(3, c.consultarGrupos().size());
        assertEquals(Turno.VESPERTINO, c.buscarGrupo(3).getTurno());
    }

    @Test
    @DisplayName("CP-58 | Rechazar grupo con alumno ya inscrito en el ciclo | grupo nuevo que trae al alumno 10 ya inscrito → IllegalArgumentException")
    void rechazaGrupoConAlumnoYaInscrito() {
        Ciclo c = ciclo();
        c.inscribirEstudiante(1, alumno(10));
        Grupo nuevo = grupo(3, 3, 'A', Turno.MATUTINO, 5);
        nuevo.agregarEstudiante(alumno(10));
        assertThrows(IllegalArgumentException.class, () -> c.agregarGrupo(nuevo));
    }

    @Test
    @DisplayName("CP-59 | Buscar grupo inexistente | buscarGrupo(99) → IllegalArgumentException")
    void buscarGrupoInexistente() {
        assertThrows(IllegalArgumentException.class, () -> ciclo().buscarGrupo(99));
    }

    @Test
    @DisplayName("CP-60 | Inscribir alumno: validaciones | alumno nulo, grupo inexistente → excepción; alumno inscrito en otro grupo → IllegalArgumentException")
    void validaInscripcion() {
        Ciclo c = ciclo();
        assertThrows(NullPointerException.class, () -> c.inscribirEstudiante(1, null));
        assertThrows(IllegalArgumentException.class, () -> c.inscribirEstudiante(99, alumno(10)));
        c.inscribirEstudiante(1, alumno(10));
        assertThrows(IllegalArgumentException.class, () -> c.inscribirEstudiante(2, alumno(10)));
    }

    @Test
    @DisplayName("CP-61 | Consultar y buscar estudiantes del ciclo | alumnos en 2 grupos, uno dado de baja → ambos aparecen; ID inexistente → excepción")
    void consultaEstudiantesDelCiclo() {
        Ciclo c = ciclo();
        c.inscribirEstudiante(1, alumno(10));
        c.inscribirEstudiante(2, alumno(11));
        c.darDeBajaEstudiante(11);
        assertEquals(2, c.consultarEstudiantes().size());
        assertEquals(11, c.buscarEstudiante(11).getId());
        assertThrows(IllegalArgumentException.class, () -> c.buscarEstudiante(99));
        assertThrows(UnsupportedOperationException.class, () -> c.consultarEstudiantes().clear());
    }

    @Test
    @DisplayName("CP-62 | Reasignar docente a un curso | asignarDocente al curso 1 con docente 1 y luego con docente 2 → consultarDocente devuelve el 2")
    void reasignaDocente() {
        Ciclo c = ciclo();
        c.getDepartamento().agregarDocente(docente(2));
        c.asignarDocente(1, 1, 1);
        assertEquals(1, c.consultarDocente(1, 1).getId());
        c.asignarDocente(1, 1, 2);
        assertEquals(2, c.consultarDocente(1, 1).getId());
    }

    @Test
    @DisplayName("CP-63 | Consultar docente sin asignar | curso sin docente → IllegalStateException; curso inexistente → IllegalArgumentException")
    void consultarDocenteSinAsignar() {
        Ciclo c = ciclo();
        assertThrows(IllegalStateException.class, () -> c.consultarDocente(1, 1));
        assertThrows(IllegalArgumentException.class, () -> c.consultarDocente(1, 99));
    }

    @Test
    @DisplayName("CP-64 | Calificación nueva sustituye a la anterior | notas 5 y luego 9 al mismo curso → una sola calificación registrada con 9")
    void calificacionNuevaSustituyeALaAnterior() {
        Ciclo c = ciclo();
        c.inscribirEstudiante(1, alumno(10));
        c.asignarDocente(1, 1, 1);
        c.registrarCalificacion(10, 1, 5);
        c.registrarCalificacion(10, 1, 9);
        List<Calificacion> registradas = c.consultarCalificacionesRegistradas(10);
        assertEquals(1, registradas.size());
        assertEquals(9.0, registradas.get(0).getNota());
        assertEquals(EstadoCalificacion.APROBADO, registradas.get(0).getEstado());
    }

    @Test
    @DisplayName("CP-65 | Consultar calificaciones registradas | alumno sin notas → lista vacía; alumno inexistente → excepción; lista inmodificable")
    void consultaCalificacionesRegistradas() {
        Ciclo c = ciclo();
        c.inscribirEstudiante(1, alumno(10));
        assertTrue(c.consultarCalificacionesRegistradas(10).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> c.consultarCalificacionesRegistradas(99));
        c.asignarDocente(1, 1, 1);
        c.registrarCalificacion(10, 1, 7);
        assertThrows(UnsupportedOperationException.class,
                () -> c.consultarCalificacionesRegistradas(10).clear());
    }

    @Test
    @DisplayName("CP-66 | Restaurar calificación histórica | calificación del curso 1 con docente 1 → aparece en la boleta; curso o docente inexistentes → excepción")
    void restauraCalificacion() {
        Ciclo c = ciclo();
        c.inscribirEstudiante(1, alumno(10));
        c.restaurarCalificacion(10, new Calificacion(1, "Matematicas", 1, "Ana Lopez", 8.0,
                EstadoCalificacion.APROBADO));
        assertEquals(8.0, c.generarBoleta(10).getPromedio().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> c.restaurarCalificacion(10,
                new Calificacion(99, "X", 1, "Ana", 8.0, EstadoCalificacion.APROBADO)));
        assertThrows(IllegalArgumentException.class, () -> c.restaurarCalificacion(10,
                new Calificacion(1, "Matematicas", 77, "X", 8.0, EstadoCalificacion.APROBADO)));
    }

    @Test
    @DisplayName("CP-67 | Constancia solo para alumnos inscritos y activos | alumno activo → constancia con su nombre; inexistente → excepción")
    void generaConstancia() {
        Ciclo c = ciclo();
        c.inscribirEstudiante(2, alumno(10));
        String texto = c.generarConstancia(10).formatearImpresion();
        assertTrue(texto.contains("Luis Perez"));
        assertTrue(texto.contains("2o grado"));
        assertTrue(texto.contains("2026-2027"));
        assertThrows(IllegalArgumentException.class, () -> c.generarConstancia(99));
    }

    @Test
    @DisplayName("CP-68 | Boleta de alumno inexistente | generarBoleta(99) en curso → IllegalArgumentException")
    void boletaDeAlumnoInexistente() {
        assertThrows(IllegalArgumentException.class, () -> ciclo().generarBoleta(99));
    }

    @Test
    @DisplayName("CP-69 | Terminar ciclo conserva boletas finales | antes de terminar mapa vacío; después una boleta por alumno e inmodificable")
    void terminarConservaBoletasFinales() {
        Ciclo c = ciclo();
        c.inscribirEstudiante(1, alumno(10));
        c.inscribirEstudiante(2, alumno(11));
        assertTrue(c.consultarBoletasFinales().isEmpty());
        c.terminar();
        Map<Integer, Boleta> finales = c.consultarBoletasFinales();
        assertEquals(2, finales.size());
        assertTrue(finales.containsKey(10) && finales.containsKey(11));
        assertThrows(UnsupportedOperationException.class, finales::clear);
    }

    @Test
    @DisplayName("CP-70 | Terminar con boletas históricas | boletas que coinciden con el ciclo → TERMINADO; faltantes o de otro ciclo → IllegalArgumentException")
    void terminarConBoletas() {
        Ciclo c = ciclo();
        c.inscribirEstudiante(1, alumno(10));
        Boleta propia = c.generarBoleta(10);
        assertThrows(IllegalArgumentException.class, () -> c.terminarConBoletas(Map.of()));
        Boleta ajena = new Boleta(99, 2026, "Luis Perez", "1234567890", 1, 'A', Turno.MATUTINO, List.of());
        assertThrows(IllegalArgumentException.class, () -> c.terminarConBoletas(Map.of(10, ajena)));
        assertEquals(EstadoCiclo.CURSO, c.getEstado());
        c.terminarConBoletas(Map.of(10, propia));
        assertEquals(EstadoCiclo.TERMINADO, c.getEstado());
        assertSame(propia, c.generarBoleta(10));
    }

    @Test
    @DisplayName("CP-71 | Ciclo creado sin grupos se configura después | constructor corto y agregarGrupo → 1 grupo; inscribir en grupo inexistente falla")
    void cicloSinGruposSeConfiguraDespues() {
        Ciclo c = new Ciclo(1, 2026, INICIO, FIN, EstadoCiclo.CURSO);
        assertTrue(c.consultarGrupos().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> c.inscribirEstudiante(1, alumno(10)));
        c.agregarGrupo(grupo(1, 1, 'A', Turno.MATUTINO, 5));
        assertEquals(1, c.consultarGrupos().size());
        assertNotNull(c.getDepartamento());
    }

    @Test
    @DisplayName("CP-72 | Dar de baja o retirar a alumno inexistente | ID 99 → IllegalArgumentException")
    void bajaYRetiroDeAlumnoInexistente() {
        Ciclo c = ciclo();
        assertThrows(IllegalArgumentException.class, () -> c.darDeBajaEstudiante(99));
        assertThrows(IllegalArgumentException.class, () -> c.retirarEstudiante(99));
        assertThrows(IllegalArgumentException.class, () -> c.actualizarContactoEstudiante(99, "5551112222", "X"));
    }
}
