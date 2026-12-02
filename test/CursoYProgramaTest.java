import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import servicios.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias de Curso (abstracta), Materia, Taller y ProgramaEducativo. */
public class CursoYProgramaTest {

    @Test
    @DisplayName("CP-16 | Crear materia y taller | Materia(1,'Espanol',30) y Taller(2,'Tecnologia',25) → datos correctos y son Curso")
    void creaMateriaYTaller() {
        Curso materia = new Materia(1, "Espanol", 30);
        Curso taller = new Taller(2, "Tecnologia", 25);
        assertEquals(1, materia.getId());
        assertEquals("Espanol", materia.getNombre());
        assertEquals(30, materia.getCapacidad());
        assertEquals(25, taller.getCapacidad());
        assertInstanceOf(Curso.class, taller);
    }

    @Test
    @DisplayName("CP-17 | Polimorfismo en describirCurso() | List<Curso> con materia y taller → texto distinto por tipo")
    void describirCursoEsPolimorfico() {
        List<Curso> cursos = List.of(new Materia(1, "Espanol", 30), new Taller(2, "Tecnologia", 25));
        assertEquals("Materia curricular: Espanol (Cupo: 30)", cursos.get(0).describirCurso());
        assertEquals("Taller práctico/extra: Tecnologia (Cupo: 25)", cursos.get(1).describirCurso());
    }

    @Test
    @DisplayName("CP-18 | Validar constructor de curso | nombre vacío o nulo, capacidad 0 o negativa → IllegalArgumentException")
    void validaConstructorDeCurso() {
        assertThrows(IllegalArgumentException.class, () -> new Materia(1, " ", 30));
        assertThrows(IllegalArgumentException.class, () -> new Materia(1, null, 30));
        assertThrows(IllegalArgumentException.class, () -> new Taller(1, "Tec", 0));
        assertThrows(IllegalArgumentException.class, () -> new Taller(1, "Tec", -3));
    }

    @Test
    @DisplayName("CP-19 | Modificar curso mientras no está bloqueado | setNombre, setCapacidad y setId → valores actualizados")
    void modificaCursoNoBloqueado() {
        Curso c = new Materia(1, "Espanol", 30);
        c.setNombre("Lengua");
        c.setCapacidad(35);
        c.setId(9);
        assertEquals("Lengua", c.getNombre());
        assertEquals(35, c.getCapacidad());
        assertEquals(9, c.getId());
    }

    @Test
    @DisplayName("CP-20 | Curso bloqueado no se puede modificar | bloquear() y luego setNombre/setCapacidad/setId → IllegalStateException")
    void cursoBloqueadoNoSeModifica() {
        Curso c = new Taller(2, "Tecnologia", 25);
        c.bloquear();
        assertThrows(IllegalStateException.class, () -> c.setNombre("Otro"));
        assertThrows(IllegalStateException.class, () -> c.setCapacidad(40));
        assertThrows(IllegalStateException.class, () -> c.setId(3));
        assertEquals("Tecnologia", c.getNombre());
    }

    @Test
    @DisplayName("CP-21 | Crear plan de estudios válido | grado 2 con una materia y un taller → buscarCurso encuentra ambos")
    void creaProgramaValido() {
        ProgramaEducativo p = new ProgramaEducativo(2,
                List.of(new Materia(1, "Espanol", 30), new Taller(4, "Tecnologia", 30)));
        assertEquals(2, p.getGrado());
        assertEquals(2, p.getCursos().size());
        assertEquals("Espanol", p.buscarCurso(1).getNombre());
        assertInstanceOf(Taller.class, p.buscarCurso(4));
    }

    @Test
    @DisplayName("CP-22 | Rechazar grado fuera de 1 a 3 | grado 0 y grado 4 → IllegalArgumentException")
    void rechazaGradoInvalido() {
        List<Curso> cursos = List.of(new Materia(1, "Espanol", 30));
        assertThrows(IllegalArgumentException.class, () -> new ProgramaEducativo(0, cursos));
        assertThrows(IllegalArgumentException.class, () -> new ProgramaEducativo(4, cursos));
        assertDoesNotThrow(() -> new ProgramaEducativo(3, cursos));
    }

    @Test
    @DisplayName("CP-23 | Rechazar plan vacío o con cursos repetidos | lista vacía y dos cursos con ID 1 → IllegalArgumentException")
    void rechazaPlanVacioORepetido() {
        assertThrows(IllegalArgumentException.class, () -> new ProgramaEducativo(1, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new ProgramaEducativo(1,
                List.of(new Materia(1, "Uno", 30), new Taller(1, "Dos", 30))));
    }

    @Test
    @DisplayName("CP-24 | Buscar curso inexistente | buscarCurso(99) → IllegalArgumentException")
    void buscarCursoInexistente() {
        ProgramaEducativo p = new ProgramaEducativo(1, List.of(new Materia(1, "Espanol", 30)));
        assertThrows(IllegalArgumentException.class, () -> p.buscarCurso(99));
    }

    @Test
    @DisplayName("CP-25 | La lista de cursos del plan es inmodificable | clear() sobre getCursos() → UnsupportedOperationException")
    void cursosDelPlanSonInmodificables() {
        ProgramaEducativo p = new ProgramaEducativo(1, List.of(new Materia(1, "Espanol", 30)));
        assertThrows(UnsupportedOperationException.class, () -> p.getCursos().clear());
    }
}
