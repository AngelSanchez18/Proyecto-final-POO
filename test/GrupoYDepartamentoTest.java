import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import personas.Docente;
import personas.Estudiante;
import servicios.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias de Grupo y Departamento. */
public class GrupoYDepartamentoTest {

    private Estudiante alumno(int id) {
        return new Estudiante(id, "Luis", "Perez", LocalDate.of(2013, 1, 1),
                "1234567890", "Centro", "1234567890", "123456789012345678");
    }

    private Docente docente(int id) {
        return new Docente(id, "Ana", "Lopez", LocalDate.of(1980, 1, 1),
                "1234567890", "Centro", "Matematicas", "ana@escuela.mx");
    }

    private ProgramaEducativo plan() {
        return new ProgramaEducativo(1, List.of(new Materia(1, "Espanol", 30), new Taller(2, "Tecnologia", 30)));
    }

    private Grupo grupo(int capacidad) {
        return new Grupo(1, 'A', capacidad, plan(), Turno.VESPERTINO);
    }

    @Test
    @DisplayName("CP-26 | Crear grupo válido | Grupo(1,'A',2,plan,VESPERTINO) → getters correctos y grado tomado del plan")
    void creaGrupoValido() {
        Grupo g = grupo(2);
        assertEquals(1, g.getIdGrupo());
        assertEquals('A', g.getLetra());
        assertEquals(2, g.getCapacidad());
        assertEquals(Turno.VESPERTINO, g.getTurno());
        assertEquals(1, g.getGrado());
        assertTrue(g.consultarEstudiantes().isEmpty());
    }

    @Test
    @DisplayName("CP-27 | Turno por defecto | constructor sin turno → MATUTINO")
    void turnoPorDefectoEsMatutino() {
        assertEquals(Turno.MATUTINO, new Grupo(1, 'A', 5, plan()).getTurno());
    }

    @Test
    @DisplayName("CP-28 | Validar constructor de grupo | capacidad 0, turno nulo y plan nulo → excepción")
    void validaConstructorDeGrupo() {
        assertThrows(IllegalArgumentException.class, () -> new Grupo(1, 'A', 0, plan()));
        assertThrows(NullPointerException.class, () -> new Grupo(1, 'A', 5, plan(), null));
        assertThrows(NullPointerException.class, () -> new Grupo(1, 'A', 5, null));
    }

    @Test
    @DisplayName("CP-29 | Inscribir hasta llenar el cupo | grupo de capacidad 2 con 3 alumnos → el tercero lanza IllegalStateException")
    void respetaElCupo() {
        Grupo g = grupo(2);
        g.agregarEstudiante(alumno(1));
        g.agregarEstudiante(alumno(2));
        assertThrows(IllegalStateException.class, () -> g.agregarEstudiante(alumno(3)));
        assertEquals(2, g.consultarEstudiantes().size());
    }

    @Test
    @DisplayName("CP-30 | Rechazar alumno repetido o nulo en el grupo | mismo ID dos veces y null → excepción")
    void rechazaAlumnoRepetidoONulo() {
        Grupo g = grupo(5);
        g.agregarEstudiante(alumno(1));
        assertThrows(IllegalArgumentException.class, () -> g.agregarEstudiante(alumno(1)));
        assertThrows(NullPointerException.class, () -> g.agregarEstudiante(null));
        assertEquals(1, g.consultarEstudiantes().size());
    }

    @Test
    @DisplayName("CP-31 | Retirar estudiante del grupo | retirarEstudiante(1) existente → true; inexistente → false")
    void retirarEstudiante() {
        Grupo g = grupo(5);
        g.agregarEstudiante(alumno(1));
        assertTrue(g.retirarEstudiante(1));
        assertFalse(g.retirarEstudiante(1));
        assertTrue(g.consultarEstudiantes().isEmpty());
    }

    @Test
    @DisplayName("CP-32 | Bloquear grupo bloquea también sus cursos | bloquear() y luego agregar/retirar/editar curso → IllegalStateException")
    void bloquearGrupoBloqueaCursos() {
        Grupo g = grupo(5);
        g.agregarEstudiante(alumno(1));
        g.bloquear();
        assertThrows(IllegalStateException.class, () -> g.agregarEstudiante(alumno(2)));
        assertThrows(IllegalStateException.class, () -> g.retirarEstudiante(1));
        assertThrows(IllegalStateException.class, () -> g.getProgramaEducativo().buscarCurso(1).setNombre("X"));
        assertEquals(1, g.consultarEstudiantes().size());
    }

    @Test
    @DisplayName("CP-33 | La lista de estudiantes es una copia inmodificable | clear() sobre consultarEstudiantes() → UnsupportedOperationException")
    void listaDeEstudiantesEsInmodificable() {
        Grupo g = grupo(5);
        g.agregarEstudiante(alumno(1));
        assertThrows(UnsupportedOperationException.class, () -> g.consultarEstudiantes().clear());
    }

    @Test
    @DisplayName("CP-34 | Registrar y buscar docente en el departamento | agregarDocente(1) y buscarDocente(1) → mismo objeto")
    void agregaYBuscaDocente() {
        Departamento d = new Departamento();
        Docente ana = docente(1);
        d.agregarDocente(ana);
        assertSame(ana, d.buscarDocente(1));
    }

    @Test
    @DisplayName("CP-35 | Rechazar docente duplicado o nulo | mismo ID dos veces → IllegalArgumentException; null → NullPointerException")
    void rechazaDocenteDuplicadoONulo() {
        Departamento d = new Departamento();
        d.agregarDocente(docente(1));
        assertThrows(IllegalArgumentException.class, () -> d.agregarDocente(docente(1)));
        assertThrows(NullPointerException.class, () -> d.agregarDocente(null));
        assertEquals(1, d.consultarDocentes().size());
    }

    @Test
    @DisplayName("CP-36 | Buscar docente inexistente | buscarDocente(99) → IllegalArgumentException")
    void buscarDocenteInexistente() {
        assertThrows(IllegalArgumentException.class, () -> new Departamento().buscarDocente(99));
    }

    @Test
    @DisplayName("CP-37 | Consultar docentes conserva el orden y es inmodificable | docentes 3,1,2 → lista 3,1,2 y clear() falla")
    void consultarDocentesEnOrden() {
        Departamento d = new Departamento();
        d.agregarDocente(docente(3));
        d.agregarDocente(docente(1));
        d.agregarDocente(docente(2));
        List<Docente> lista = d.consultarDocentes();
        assertEquals(List.of(3, 1, 2), lista.stream().map(Docente::getId).toList());
        assertThrows(UnsupportedOperationException.class, lista::clear);
    }

    @Test
    @DisplayName("CP-38 | Baja lógica de docente | darDeBajaDocente(1) → sigue en el catálogo pero inactivo; ID inexistente → excepción")
    void bajaLogicaDeDocente() {
        Departamento d = new Departamento();
        d.agregarDocente(docente(1));
        d.darDeBajaDocente(1);
        assertFalse(d.buscarDocente(1).isActivo());
        assertEquals(1, d.consultarDocentes().size());
        assertThrows(IllegalArgumentException.class, () -> d.darDeBajaDocente(99));
    }

    @Test
    @DisplayName("CP-39 | Actualizar contacto de docente | teléfono y dirección válidos → cambian; ID inexistente o dato inválido → excepción")
    void actualizaContactoDeDocente() {
        Departamento d = new Departamento();
        d.agregarDocente(docente(1));
        d.actualizarContactoDocente(1, "5550001111", "Av. Principal");
        assertEquals("5550001111", d.buscarDocente(1).getTelefono());
        assertEquals("Av. Principal", d.buscarDocente(1).getDireccion());
        assertThrows(IllegalArgumentException.class, () -> d.actualizarContactoDocente(99, "5550001111", "X"));
        assertThrows(IllegalArgumentException.class, () -> d.actualizarContactoDocente(1, "12", "X"));
    }
}
