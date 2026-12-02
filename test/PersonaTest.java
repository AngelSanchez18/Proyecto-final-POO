import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import personas.Docente;
import personas.Estudiante;
import personas.Persona;
import personas.Tutor;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias del paquete personas: Persona (abstracta), Estudiante, Docente y Tutor. */
public class PersonaTest {
    private static final LocalDate NAC = LocalDate.of(2013, 1, 1);

    private Estudiante alumno() {
        return new Estudiante(10, "Luis", "Perez", NAC, "1234567890", "Centro",
                "1234567890", "123456789012345678");
    }

    private Docente docente() {
        return new Docente(1, "Ana", "Lopez", LocalDate.of(1980, 1, 1), "1234567890", "Centro",
                "Matematicas", "ana@escuela.mx");
    }

    private Tutor tutor(int id) {
        return new Tutor(id, "Rosa", "Perez", LocalDate.of(1985, 5, 5), "9876543210", "Centro", "Madre");
    }

    @Test
    @DisplayName("CP-01 | Crear estudiante válido | id 10, Luis Perez, matrícula y CURP correctas → objeto creado con sus datos y activo")
    void creaEstudianteValido() {
        Estudiante e = alumno();
        assertEquals(10, e.getId());
        assertEquals("Luis", e.getNombre());
        assertEquals("Perez", e.getApellidos());
        assertEquals(NAC, e.getFechaNacimiento());
        assertEquals("1234567890", e.getMatricula());
        assertEquals("123456789012345678", e.getCurp());
        assertTrue(e.isActivo());
        assertTrue(e.consultarTutores().isEmpty());
    }

    @Test
    @DisplayName("CP-02 | Rechazar teléfono inválido | teléfono de 3 dígitos o nulo → IllegalArgumentException")
    void rechazaTelefonoInvalido() {
        Estudiante e = alumno();
        assertThrows(IllegalArgumentException.class, () -> e.setTelefono("123"));
        assertThrows(IllegalArgumentException.class, () -> e.setTelefono(null));
        assertEquals("1234567890", e.getTelefono());
    }

    @Test
    @DisplayName("CP-03 | Rechazar ID no positivo | id 0 y id -5 → IllegalArgumentException")
    void rechazaIdNoPositivo() {
        Estudiante e = alumno();
        assertThrows(IllegalArgumentException.class, () -> e.setId(0));
        assertThrows(IllegalArgumentException.class, () -> e.setId(-5));
        assertEquals(10, e.getId());
    }

    @Test
    @DisplayName("CP-04 | Rechazar fecha de nacimiento futura o nula | mañana y null → IllegalArgumentException")
    void rechazaFechaNacimientoInvalida() {
        Estudiante e = alumno();
        assertThrows(IllegalArgumentException.class, () -> e.setFechaNacimiento(LocalDate.now().plusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> e.setFechaNacimiento(null));
        assertDoesNotThrow(() -> e.setFechaNacimiento(LocalDate.now()));
    }

    @Test
    @DisplayName("CP-05 | Rechazar nombre, apellidos y dirección vacíos | cadenas en blanco o nulas → IllegalArgumentException")
    void rechazaTextosVacios() {
        Estudiante e = alumno();
        assertThrows(IllegalArgumentException.class, () -> e.setNombre("  "));
        assertThrows(IllegalArgumentException.class, () -> e.setNombre(null));
        assertThrows(IllegalArgumentException.class, () -> e.setApellidos(""));
        assertThrows(IllegalArgumentException.class, () -> e.setDireccion(" "));
        assertEquals("Luis", e.getNombre());
    }

    @Test
    @DisplayName("CP-06 | Validar matrícula (10 caracteres) | matrícula de 9 caracteres, vacía y nula → IllegalArgumentException")
    void validaMatricula() {
        Estudiante e = alumno();
        assertThrows(IllegalArgumentException.class, () -> e.setMatricula("123456789"));
        assertThrows(IllegalArgumentException.class, () -> e.setMatricula(""));
        assertThrows(IllegalArgumentException.class, () -> e.setMatricula(null));
        e.setMatricula("0987654321");
        assertEquals("0987654321", e.getMatricula());
    }

    @Test
    @DisplayName("CP-07 | Validar CURP (18 caracteres) | CURP de 5 caracteres y nula → IllegalArgumentException")
    void validaCurp() {
        Estudiante e = alumno();
        assertThrows(IllegalArgumentException.class, () -> e.setCurp("ABCDE"));
        assertThrows(IllegalArgumentException.class, () -> e.setCurp(null));
        e.setCurp("ABCDEFGHIJKLMNOPQR");
        assertEquals("ABCDEFGHIJKLMNOPQR", e.getCurp());
    }

    @Test
    @DisplayName("CP-08 | Actualizar contacto válido | teléfono 5559998888 y dirección 'Calle Nueva 5' → ambos campos cambian")
    void actualizaContactoValido() {
        Estudiante e = alumno();
        e.actualizarContacto("5559998888", "Calle Nueva 5");
        assertEquals("5559998888", e.getTelefono());
        assertEquals("Calle Nueva 5", e.getDireccion());
    }

    @Test
    @DisplayName("CP-09 | Actualizar contacto es atómico | teléfono válido con dirección vacía → excepción y el teléfono NO cambia")
    void actualizarContactoEsAtomico() {
        Docente d = docente();
        assertThrows(IllegalArgumentException.class, () -> d.actualizarContacto("5551112222", " "));
        assertEquals("1234567890", d.getTelefono());
        assertEquals("Centro", d.getDireccion());
    }

    @Test
    @DisplayName("CP-10 | Baja lógica de persona | darDeBaja() → isActivo() false y la ficha muestra BAJA, datos conservados")
    void bajaLogicaConservaDatos() {
        Estudiante e = alumno();
        e.darDeBaja();
        assertFalse(e.isActivo());
        assertTrue(e.consultarInformacion().endsWith("BAJA"));
        assertEquals("Luis", e.getNombre());
    }

    @Test
    @DisplayName("CP-11 | Vincular tutor y evitar duplicados | tutor 5 dos veces y tutor null → IllegalArgumentException")
    void vinculaTutorSinDuplicados() {
        Estudiante e = alumno();
        e.agregarTutor(tutor(5));
        e.agregarTutor(tutor(6));
        assertEquals(2, e.consultarTutores().size());
        assertThrows(IllegalArgumentException.class, () -> e.agregarTutor(tutor(5)));
        assertThrows(IllegalArgumentException.class, () -> e.agregarTutor(null));
        assertEquals(2, e.consultarTutores().size());
    }

    @Test
    @DisplayName("CP-12 | La lista de tutores es una copia inmodificable | add() sobre consultarTutores() → UnsupportedOperationException")
    void listaDeTutoresEsInmodificable() {
        Estudiante e = alumno();
        e.agregarTutor(tutor(5));
        List<Tutor> copia = e.consultarTutores();
        assertThrows(UnsupportedOperationException.class, () -> copia.add(tutor(7)));
    }

    @Test
    @DisplayName("CP-13 | Validar datos propios del docente | especialidad vacía y correo sin '@' → IllegalArgumentException")
    void validaDatosDeDocente() {
        Docente d = docente();
        assertThrows(IllegalArgumentException.class, () -> d.setEspecialidad(" "));
        assertThrows(IllegalArgumentException.class, () -> d.setCorreo("sin-arroba"));
        assertThrows(IllegalArgumentException.class, () -> d.setCorreo(null));
        d.setCorreo("nuevo@escuela.mx");
        assertEquals("nuevo@escuela.mx", d.getCorreo());
        assertEquals("Matematicas", d.getEspecialidad());
    }

    @Test
    @DisplayName("CP-14 | Validar parentesco del tutor | parentesco vacío o nulo → IllegalArgumentException")
    void validaParentescoDeTutor() {
        Tutor t = tutor(5);
        assertThrows(IllegalArgumentException.class, () -> t.setParentesco(""));
        assertThrows(IllegalArgumentException.class, () -> t.setParentesco(null));
        t.setParentesco("Abuela");
        assertEquals("Abuela", t.getParentesco());
    }

    @Test
    @DisplayName("CP-15 | Polimorfismo en consultarInformacion() | lista List<Persona> con alumno, docente y tutor → cada ficha es distinta")
    void fichasPolimorficasConFormatoExacto() {
        Estudiante e = alumno();
        e.agregarTutor(tutor(5));
        List<Persona> personas = List.of(e, docente(), tutor(5));
        assertEquals("Estudiante 10: Luis Perez | Matricula: 1234567890 | CURP: 123456789012345678"
                + " | Tutores: 1 | ACTIVO", personas.get(0).consultarInformacion());
        assertEquals("Docente 1: Ana Lopez | Especialidad: Matematicas | Correo: ana@escuela.mx | ACTIVO",
                personas.get(1).consultarInformacion());
        assertEquals("Tutor 5: Rosa Perez | Parentesco: Madre | Tel: 9876543210 | ACTIVO",
                personas.get(2).consultarInformacion());
    }
}
