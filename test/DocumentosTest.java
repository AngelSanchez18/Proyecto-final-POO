import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import servicios.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias de Calificacion, Boleta, Constancia e Imprimible. */
public class DocumentosTest {

    private Calificacion nota(int id, String curso, Double valor, EstadoCalificacion estado) {
        return new Calificacion(id, curso, 1, "Ana Lopez", valor, estado);
    }

    private Calificacion pendiente(int id, String curso) {
        return new Calificacion(id, curso, null, "Sin asignar", null, EstadoCalificacion.NO_CALIFICADO);
    }

    private Boleta boleta(List<Calificacion> calificaciones) {
        return new Boleta(1, 2026, "Luis Perez", "1234567890", 2, 'A', Turno.MATUTINO, calificaciones);
    }

    @Test
    @DisplayName("CP-40 | Crear calificaciones válidas | 8.5 APROBADO, 5.0 REPROBADO y 4.0 EXTRAORDINARIO → se crean con sus datos")
    void creaCalificacionesValidas() {
        Calificacion aprobada = nota(1, "Espanol", 8.5, EstadoCalificacion.APROBADO);
        assertEquals(8.5, aprobada.getNota());
        assertEquals("Espanol", aprobada.getNombreCurso());
        assertEquals("Ana Lopez", aprobada.getNombreDocente());
        assertEquals(1, aprobada.getIdDocente());
        assertDoesNotThrow(() -> nota(2, "Mat", 5.0, EstadoCalificacion.REPROBADO));
        assertDoesNotThrow(() -> nota(3, "Cien", 4.0, EstadoCalificacion.EXTRAORDINARIO));
    }

    @Test
    @DisplayName("CP-41 | Rechazar notas fuera de rango | NaN, -1 y 11 → IllegalArgumentException")
    void rechazaNotasFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> nota(1, "X", Double.NaN, EstadoCalificacion.APROBADO));
        assertThrows(IllegalArgumentException.class, () -> nota(1, "X", -1.0, EstadoCalificacion.REPROBADO));
        assertThrows(IllegalArgumentException.class, () -> nota(1, "X", 11.0, EstadoCalificacion.APROBADO));
        assertThrows(IllegalArgumentException.class, () -> nota(1, "X", null, EstadoCalificacion.APROBADO));
    }

    @Test
    @DisplayName("CP-42 | La nota debe corresponder al estado | 5.9 APROBADO y 6.0 REPROBADO → IllegalArgumentException; 6.0 APROBADO es válido")
    void notaDebeCorresponderAlEstado() {
        assertThrows(IllegalArgumentException.class, () -> nota(1, "X", 5.9, EstadoCalificacion.APROBADO));
        assertThrows(IllegalArgumentException.class, () -> nota(1, "X", 6.0, EstadoCalificacion.REPROBADO));
        assertDoesNotThrow(() -> nota(1, "X", 6.0, EstadoCalificacion.APROBADO));
    }

    @Test
    @DisplayName("CP-43 | Curso no calificado no admite nota | NO_CALIFICADO con nota 7 → IllegalArgumentException; sin nota es válido")
    void noCalificadoNoAdmiteNota() {
        assertThrows(IllegalArgumentException.class,
                () -> nota(1, "X", 7.0, EstadoCalificacion.NO_CALIFICADO));
        Calificacion c = pendiente(1, "X");
        assertNull(c.getNota());
        assertNull(c.getIdDocente());
    }

    @Test
    @DisplayName("CP-44 | Calificar exige estado y maestro | estado nulo y maestro nulo con nota → NullPointerException")
    void calificarExigeEstadoYMaestro() {
        assertThrows(NullPointerException.class, () -> nota(1, "X", 8.0, null));
        assertThrows(NullPointerException.class,
                () -> new Calificacion(1, "X", null, "Sin asignar", 8.0, EstadoCalificacion.APROBADO));
    }

    @Test
    @DisplayName("CP-45 | Calificación copia el docente y usa 'Sin asignar' si no hay | docente nulo → nombre 'Sin asignar'; curso nulo → NullPointerException")
    void calificacionDesdeCursoYDocente() {
        Curso curso = new Materia(7, "Ciencias", 30);
        Calificacion c = new Calificacion(curso, null, null, EstadoCalificacion.NO_CALIFICADO);
        assertEquals("Sin asignar", c.getNombreDocente());
        assertEquals(7, c.getIdCurso());
        assertEquals("Ciencias", c.getNombreCurso());
        assertThrows(NullPointerException.class,
                () -> new Calificacion(null, null, null, EstadoCalificacion.NO_CALIFICADO));
    }

    @Test
    @DisplayName("CP-46 | Promedio ignora cursos pendientes | notas 8 y 10 más un curso pendiente → promedio 9.0")
    void promedioIgnoraPendientes() {
        Boleta b = boleta(List.of(nota(1, "A", 8.0, EstadoCalificacion.APROBADO),
                nota(2, "B", 10.0, EstadoCalificacion.APROBADO), pendiente(3, "C")));
        assertEquals(9.0, b.getPromedio().orElseThrow());
    }

    @Test
    @DisplayName("CP-47 | Promedio vacío sin calificaciones | boleta con todos los cursos pendientes → Optional vacío")
    void promedioVacioSinNotas() {
        Boleta b = boleta(List.of(pendiente(1, "A"), pendiente(2, "B")));
        assertTrue(b.getPromedio().isEmpty());
    }

    @Test
    @DisplayName("CP-48 | Boleta conserva sus datos y es inmodificable | getters correctos; clear() sobre calificaciones → UnsupportedOperationException")
    void boletaEsInmutable() {
        Boleta b = boleta(List.of(pendiente(1, "A")));
        assertEquals("Luis Perez", b.getNombreEstudiante());
        assertEquals("1234567890", b.getMatricula());
        assertEquals(2, b.getGrado());
        assertEquals('A', b.getGrupo());
        assertEquals(Turno.MATUTINO, b.getTurno());
        assertEquals(2026, b.getAnioEscolar());
        assertThrows(UnsupportedOperationException.class, () -> b.getCalificaciones().clear());
    }

    @Test
    @DisplayName("CP-49 | Formato de impresión de la boleta | boleta con una nota y un curso pendiente → texto con '--' y promedio")
    void formatoDeBoleta() {
        Boleta b = boleta(List.of(nota(1, "Espanol", 8.0, EstadoCalificacion.APROBADO), pendiente(2, "Mate")));
        String esperado = "BOLETA - Ciclo 2026-2027\n"
                + "Alumno: Luis Perez | Matricula: 1234567890\n"
                + "Grado: 2 | Grupo: A | Turno: MATUTINO\n"
                + "Espanol | Maestro: Ana Lopez | Nota: 8.0 | APROBADO\n"
                + "Mate | Maestro: Sin asignar | Nota: -- | NO_CALIFICADO\n"
                + "Promedio de cursos calificados: 8.0";
        assertEquals(esperado, b.formatearImpresion());
        assertEquals(esperado, b.toString());
    }

    @Test
    @DisplayName("CP-50 | Boleta rechaza datos nulos | nombre, matrícula o turno nulos → NullPointerException")
    void boletaRechazaNulos() {
        assertThrows(NullPointerException.class,
                () -> new Boleta(1, 2026, null, "1", 1, 'A', Turno.MATUTINO, List.of()));
        assertThrows(NullPointerException.class,
                () -> new Boleta(1, 2026, "Luis", null, 1, 'A', Turno.MATUTINO, List.of()));
        assertThrows(NullPointerException.class,
                () -> new Boleta(1, 2026, "Luis", "1", 1, 'A', null, List.of()));
    }

    @Test
    @DisplayName("CP-51 | Formato de la constancia de estudios | Constancia(2026,'Luis Perez',...) → texto oficial exacto")
    void formatoDeConstancia() {
        Constancia c = new Constancia(2026, "Luis Perez", "1234567890", 2, 'A', Turno.VESPERTINO);
        String esperado = "CONSTANCIA DE ESTUDIOS\n"
                + "Se hace constar que Luis Perez, con matricula 1234567890,\n"
                + "es alumno(a) de 2o grado, grupo A, turno VESPERTINO, en el ciclo escolar 2026-2027.";
        assertEquals(esperado, c.formatearImpresion());
        assertEquals(esperado, c.toString());
    }

    @Test
    @DisplayName("CP-52 | Constancia rechaza datos nulos | nombre, matrícula o turno nulos → NullPointerException")
    void constanciaRechazaNulos() {
        assertThrows(NullPointerException.class, () -> new Constancia(2026, null, "1", 1, 'A', Turno.MATUTINO));
        assertThrows(NullPointerException.class, () -> new Constancia(2026, "Luis", null, 1, 'A', Turno.MATUTINO));
        assertThrows(NullPointerException.class, () -> new Constancia(2026, "Luis", "1", 1, 'A', null));
    }

    @Test
    @DisplayName("CP-53 | Polimorfismo con la interfaz Imprimible | List<Imprimible> con boleta y constancia → cada una imprime distinto")
    void imprimiblePolimorfico() {
        List<Imprimible> documentos = List.of(boleta(List.of(pendiente(1, "A"))),
                new Constancia(2026, "Luis Perez", "1234567890", 2, 'A', Turno.MATUTINO));
        assertTrue(documentos.get(0).formatearImpresion().startsWith("BOLETA"));
        assertTrue(documentos.get(1).formatearImpresion().startsWith("CONSTANCIA"));
        assertNotEquals(documentos.get(0).formatearImpresion(), documentos.get(1).formatearImpresion());
    }
}
