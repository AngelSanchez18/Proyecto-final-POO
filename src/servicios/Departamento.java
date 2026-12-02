package servicios;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import personas.Docente;

// Catalogo de docentes compartido por varios ciclos escolares.
// AGREGACIÓN: los docentes existen por sí solos y el departamento solo los reúne.
public class Departamento {
    protected final Map<Integer, Docente> docentes = new LinkedHashMap<>();
    /**
     * Registra un docente en el catálogo.
     *
     * @throws IllegalArgumentException si ya existe un docente con ese ID
     */
    public void agregarDocente(Docente docente) {
        Objects.requireNonNull(docente, "El docente es obligatorio.");
        if (docentes.putIfAbsent(docente.getId(), docente) != null) {
            throw new IllegalArgumentException("Ya existe un docente con ese ID.");
        }
    }
    /**
     * Busca un docente por su ID.
     *
     * @throws IllegalArgumentException si no pertenece al departamento
     */
    public Docente buscarDocente(int idDocente) {
        Docente docente = docentes.get(idDocente);
        if (docente == null) {
            throw new IllegalArgumentException("El docente no pertenece al departamento.");
        }
        return docente;
    }

     /** @return copia inmodificable de todos los docentes, activos o dados de baja */
    public List<Docente> consultarDocentes() {
        return List.copyOf(docentes.values());
    }

    /**
     * Actualiza el teléfono y la dirección de un docente.
     *
     * @throws IllegalArgumentException si el docente no existe o los datos son inválidos
     */
    public void actualizarContactoDocente(int idDocente, String telefono, String direccion) {
        buscarDocente(idDocente).actualizarContacto(telefono, direccion);
    }

    /**
     * Baja lógica de un docente: sigue en el catálogo, pero ya no se le pueden asignar cursos.
     *
     * @throws IllegalArgumentException si el docente no existe
     */
    public void darDeBajaDocente(int idDocente) {
        buscarDocente(idDocente).darDeBaja();
    }
}