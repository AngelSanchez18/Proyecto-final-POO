package ciclo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import personas.Docente;
import personas.Estudiante;
import personas.Tutor;
import servicios.*;

/** Centraliza la operacion academica; el departamento puede compartirse entre ciclos. */
// ENCAPSULACIÓN: atributos protected; los cambios pasan por métodos que validan y respetan el estado del ciclo.
public class Ciclo {
    protected int idCiclo;
    protected int anioEscolar;
    protected LocalDate fechaInicio;
    protected LocalDate fechaFin;
    protected EstadoCiclo estado = EstadoCiclo.CURSO;
    // AGREGACIÓN: el departamento se comparte entre ciclos y existe sin ellos.
    protected Departamento departamento;
    // AGREGACIÓN: los grupos se crean fuera del ciclo y se reciben; el ciclo los controla y los bloquea al terminar.
    protected final Map<Integer, Grupo> grupos = new LinkedHashMap<>();
    // ASOCIACIÓN: relaciona cada curso de cada grupo con el docente que lo imparte.
    protected final Map<Integer, Map<Integer, Docente>> asignaciones = new LinkedHashMap<>();
    // COMPOSICIÓN: el ciclo crea y controla sus calificaciones y sus boletas finales; no existen fuera de él.
    protected final Map<Integer, Map<Integer, Calificacion>> calificaciones = new LinkedHashMap<>();

    protected final Map<Integer, Boleta> boletasFinales = new LinkedHashMap<>();

    /** Permite configurar los grupos posteriormente mediante agregarGrupo. */
    public Ciclo(int idCiclo, int anioEscolar, LocalDate fechaInicio, LocalDate fechaFin, EstadoCiclo estado) {
        setIdCiclo(idCiclo);
        setAnioEscolar(anioEscolar);
        setFechaInicio(fechaInicio);
        setFechaFin(fechaFin);
        this.departamento = new Departamento();
        setEstado(estado);
    }

    public Ciclo(int idCiclo, int anioEscolar, LocalDate fechaInicio, LocalDate fechaFin,
            EstadoCiclo estado, Departamento departamento, List<Grupo> grupos) {
        this(idCiclo, anioEscolar, fechaInicio, fechaFin, EstadoCiclo.CURSO);
        Objects.requireNonNull(estado, "El estado es obligatorio.");
        this.departamento = Objects.requireNonNull(departamento, "El departamento es obligatorio.");
        if (grupos.isEmpty()) {
            throw new IllegalArgumentException("El ciclo necesita al menos un grupo.");
        }
        grupos.forEach(this::agregarGrupo);
        setEstado(estado);
    }

    public void agregarGrupo(Grupo grupo) {
        validarEnCurso();
        Objects.requireNonNull(grupo, "El grupo es obligatorio.");
        if (grupos.containsKey(grupo.getIdGrupo())
                || grupos.values().stream().anyMatch(g -> g.getGrado() == grupo.getGrado()
                        && g.getLetra() == grupo.getLetra() && g.getTurno() == grupo.getTurno())) {
            throw new IllegalArgumentException("El ID y la combinacion grado, letra y turno deben ser unicos.");
        }
        for (Estudiante estudiante : grupo.consultarEstudiantes()) {
            if (estaInscrito(estudiante.getId())) {
                throw new IllegalArgumentException("El alumno ya esta inscrito en otro grupo del ciclo.");
            }
        }
        grupos.put(grupo.getIdGrupo(), grupo);
        asignaciones.put(grupo.getIdGrupo(), new LinkedHashMap<>());
    }

    public Grupo buscarGrupo(int idGrupo) {
        Grupo grupo = grupos.get(idGrupo);
        if (grupo == null) {
            throw new IllegalArgumentException("El grupo no pertenece al ciclo.");
        }
        return grupo;
    }

    public List<Grupo> consultarGrupos() {
        return List.copyOf(grupos.values());
    }

    public Departamento getDepartamento() { return departamento; }

    public void inscribirEstudiante(int idGrupo, Estudiante estudiante) {
        validarEnCurso();
        Objects.requireNonNull(estudiante, "El estudiante es obligatorio.");
        if (!estudiante.isActivo()) {
            throw new IllegalArgumentException("No se puede inscribir a un alumno dado de baja.");
        }
        Grupo grupo = buscarGrupo(idGrupo);
        if (estaInscrito(estudiante.getId())) {
            throw new IllegalArgumentException("El alumno ya esta inscrito en este ciclo.");
        }
        grupo.agregarEstudiante(estudiante);
    }

    private boolean estaInscrito(int idEstudiante) {
        return grupos.values().stream().anyMatch(g -> g.consultarEstudiantes().stream()
                .anyMatch(e -> e.getId() == idEstudiante));
    }

    private Grupo grupoDelEstudiante(int idEstudiante) {
        return grupos.values().stream().filter(g -> g.consultarEstudiantes().stream()
                .anyMatch(e -> e.getId() == idEstudiante)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El estudiante no esta inscrito en el ciclo."));
    }

    /**
     * Busca un estudiante inscrito en cualquier grupo del ciclo.
     *
     * @throws IllegalArgumentException si no está inscrito
     */
    public Estudiante buscarEstudiante(int idEstudiante) {
        return grupoDelEstudiante(idEstudiante).consultarEstudiantes().stream()
                .filter(e -> e.getId() == idEstudiante).findFirst().orElseThrow();
    }

    /** @return todos los estudiantes del ciclo, incluidos los dados de baja */
    public List<Estudiante> consultarEstudiantes() {
        List<Estudiante> todos = new ArrayList<>();
        grupos.values().forEach(g -> todos.addAll(g.consultarEstudiantes()));
        return List.copyOf(todos);
    }

    /**
     * Actualiza el teléfono y la dirección de un estudiante mientras el ciclo está en curso.
     *
     * @throws IllegalArgumentException si el estudiante no existe o los datos son inválidos
     */
    public void actualizarContactoEstudiante(int idEstudiante, String telefono, String direccion) {
        validarEnCurso();
        buscarEstudiante(idEstudiante).actualizarContacto(telefono, direccion);
    }

    /**
     * Retira al estudiante de su grupo y borra sus calificaciones del ciclo (por ejemplo, una
     * inscripción equivocada). Libera el cupo.
     *
     * @throws IllegalArgumentException si el estudiante no está inscrito
     */
    public void retirarEstudiante(int idEstudiante) {
        validarEnCurso();
        grupoDelEstudiante(idEstudiante).retirarEstudiante(idEstudiante);
        calificaciones.remove(idEstudiante);
    }

    /**
     * Baja lógica: el estudiante conserva su lugar, sus calificaciones y su boleta, pero ya no
     * admite calificaciones ni constancias.
     *
     * @throws IllegalArgumentException si el estudiante no está inscrito
     */
    public void darDeBajaEstudiante(int idEstudiante) {
        validarEnCurso();
        buscarEstudiante(idEstudiante).darDeBaja();
    }

    /**
     * Vincula un tutor a un estudiante mientras el ciclo está en curso.
     *
     * @throws IllegalArgumentException si el estudiante no existe o el tutor ya está vinculado
     */
    public void vincularTutor(int idEstudiante, Tutor tutor) {
        validarEnCurso();
        buscarEstudiante(idEstudiante).agregarTutor(tutor);
    }

    public void asignarDocente(int idGrupo, int idCurso, int idDocente) {
        validarEnCurso();
        Grupo grupo = buscarGrupo(idGrupo);
        grupo.getProgramaEducativo().buscarCurso(idCurso);
        Docente docente = departamento.buscarDocente(idDocente);
        if (!docente.isActivo()) {
            throw new IllegalStateException("El docente esta dado de baja y no puede recibir cursos.");
        }
        asignaciones.get(idGrupo).put(idCurso, docente);
    }

    public Docente consultarDocente(int idGrupo, int idCurso) {
        buscarGrupo(idGrupo).getProgramaEducativo().buscarCurso(idCurso);
        Docente docente = asignaciones.get(idGrupo).get(idCurso);
        if (docente == null) {
            throw new IllegalStateException("El curso todavia no tiene un docente asignado.");
        }
        return docente;
    }

    public void registrarCalificacion(int idEstudiante, int idCurso, double nota) {
        registrarCalificacion(idEstudiante, idCurso, nota,
                nota >= 6 ? EstadoCalificacion.APROBADO : EstadoCalificacion.REPROBADO);
    }

    /** EXTRAORDINARIO indica la modalidad del resultado; la nota conserva su valor numerico. */
    public void registrarCalificacion(int idEstudiante, int idCurso, Double nota, EstadoCalificacion estado) {
        validarEnCurso();
        Grupo grupo = grupoDelEstudiante(idEstudiante);
        if (!buscarEstudiante(idEstudiante).isActivo()) {
            throw new IllegalStateException("El alumno esta dado de baja y no admite calificaciones.");
        }
        Curso curso = grupo.getProgramaEducativo().buscarCurso(idCurso);
        Docente docente = consultarDocente(grupo.getIdGrupo(), idCurso);
        Calificacion calificacion = new Calificacion(curso, docente, nota, estado);
        calificaciones.computeIfAbsent(idEstudiante, id -> new LinkedHashMap<>()).put(idCurso, calificacion);
    }

    public List<Calificacion> consultarCalificacionesRegistradas(int idEstudiante) {
        grupoDelEstudiante(idEstudiante);
        return List.copyOf(calificaciones.getOrDefault(idEstudiante, Map.of()).values());
    }

    /** Restaura un resultado inmutable sin cambiar la asignacion actual del curso. */
    public void restaurarCalificacion(int idEstudiante, Calificacion calificacion) {
        validarEnCurso();
        Grupo grupo = grupoDelEstudiante(idEstudiante);
        grupo.getProgramaEducativo().buscarCurso(calificacion.getIdCurso());
        if (calificacion.getIdDocente() != null) {
            departamento.buscarDocente(calificacion.getIdDocente());
        }
        calificaciones.computeIfAbsent(idEstudiante, id -> new LinkedHashMap<>())
                .put(calificacion.getIdCurso(), calificacion);
    }

    // DEPENDENCIA: el ciclo crea Boleta para devolverla; las boletas finales sí las conserva (composición).
    public Boleta generarBoleta(int idEstudiante) {
        if (estado == EstadoCiclo.TERMINADO) {
            Boleta boleta = boletasFinales.get(idEstudiante);
            if (boleta == null) {
                throw new IllegalArgumentException("El estudiante no esta inscrito en el ciclo.");
            }
            return boleta;
        }
        Grupo grupo = grupoDelEstudiante(idEstudiante);
        Estudiante estudiante = grupo.consultarEstudiantes().stream()
                .filter(e -> e.getId() == idEstudiante).findFirst().orElseThrow();
        List<Calificacion> resultados = new ArrayList<>();
        Map<Integer, Calificacion> registradas = calificaciones.getOrDefault(idEstudiante, Map.of());
        for (Curso curso : grupo.getProgramaEducativo().getCursos()) {
            Calificacion calificacion = registradas.get(curso.getId());
            if (calificacion == null) {
                calificacion = new Calificacion(curso, asignaciones.get(grupo.getIdGrupo()).get(curso.getId()),
                        null, EstadoCalificacion.NO_CALIFICADO);
            }
            resultados.add(calificacion);
        }
        return new Boleta(idCiclo, anioEscolar, estudiante, grupo, resultados);
    }

    /**
     * Emite la constancia de estudios de un alumno activo.
     *
     * @throws IllegalArgumentException si el alumno no está inscrito
     * @throws IllegalStateException    si el alumno está dado de baja
     */
    // DEPENDENCIA: el ciclo usa Constancia solo para devolverla; no la conserva.
    public Constancia generarConstancia(int idEstudiante) {
        if (!buscarEstudiante(idEstudiante).isActivo()) {
            throw new IllegalStateException("El alumno esta dado de baja y no puede recibir constancia.");
        }
        Boleta boleta = generarBoleta(idEstudiante);
        return new Constancia(anioEscolar, boleta.getNombreEstudiante(), boleta.getMatricula(),
                boleta.getGrado(), boleta.getGrupo(), boleta.getTurno());
    }

    public int getIdCiclo() { return idCiclo; }
    public void setIdCiclo(int idCiclo) {
        validarEnCurso();
        if (idCiclo <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor a cero.");
        }
        this.idCiclo = idCiclo;
    }

    public int getAnioEscolar() { return anioEscolar; }
    public void setAnioEscolar(int anioEscolar) {
        validarEnCurso();
        if (anioEscolar < 2000) {
            throw new IllegalArgumentException("El anio escolar debe ser mayor o igual a 2000.");
        }
        this.anioEscolar = anioEscolar;
    }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) {
        validarEnCurso();
        Objects.requireNonNull(fechaInicio, "La fecha de inicio es obligatoria.");
        if (fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("El inicio no puede ser posterior al fin.");
        }
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) {
        validarEnCurso();
        Objects.requireNonNull(fechaFin, "La fecha de fin es obligatoria.");
        if (fechaInicio != null && fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("El fin no puede ser anterior al inicio.");
        }
        this.fechaFin = fechaFin;
    }

    public EstadoCiclo getEstado() { return estado; }

    public void setEstado(EstadoCiclo estado) {
        Objects.requireNonNull(estado, "El estado es obligatorio.");
        validarEnCurso();
        if (estado == EstadoCiclo.TERMINADO) {
            terminar();
        }
    }

    /** El cierre es definitivo; las consultas y boletas siguen disponibles. */
    public void terminar() {
        validarEnCurso();
        Map<Integer, Boleta> finales = new LinkedHashMap<>();
        for (Grupo grupo : grupos.values()) {
            for (Estudiante estudiante : grupo.consultarEstudiantes()) {
                finales.put(estudiante.getId(), generarBoleta(estudiante.getId()));
            }
        }
        boletasFinales.putAll(finales);
        grupos.values().forEach(Grupo::bloquear);
        estado = EstadoCiclo.TERMINADO;
    }

    public Map<Integer, Boleta> consultarBoletasFinales() {
        return Map.copyOf(boletasFinales);
    }

    /** Cierra una carga conservando las copias historicas originales. */
    public void terminarConBoletas(Map<Integer, Boleta> finales) {
        validarEnCurso();
        Map<Integer, Boleta> copia = Map.copyOf(finales);
        int alumnos = grupos.values().stream().mapToInt(g -> g.consultarEstudiantes().size()).sum();
        if (copia.size() != alumnos || copia.values().stream().anyMatch(b ->
                b.getIdCiclo() != idCiclo || b.getAnioEscolar() != anioEscolar)) {
            throw new IllegalArgumentException("Las boletas finales no corresponden al ciclo.");
        }
        terminar();
        boletasFinales.clear();
        boletasFinales.putAll(copia);
    }

    private void validarEnCurso() {
        if (estado == EstadoCiclo.TERMINADO) {
            throw new IllegalStateException("El ciclo esta terminado y no admite modificaciones.");
        }
    }
}
