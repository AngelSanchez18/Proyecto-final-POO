# Casos de prueba documentados

Pruebas unitarias con JUnit 5 sobre las clases del sistema de gestión escolar. Los resultados provienen de una ejecución real de la suite completa (`ejecutar_pruebas.sh` / `ejecutar_pruebas.bat`).

**Resumen de la ejecución:** 106 de 106 pruebas aprobadas (72 casos documentados abajo con ID `CP-xx` y 34 pruebas de integración previas sin ID: flujos de ciclo, persistencia JSON y menú de consola).

| ID | Descripción | Entrada | Resultado esperado | Resultado obtenido | Estatus |
| --- | --- | --- | --- | --- | --- |
| CP-01 | Crear estudiante válido | id 10, Luis Perez, matrícula y CURP correctas | objeto creado con sus datos y activo | Coincide con lo esperado | Pass |
| CP-02 | Rechazar teléfono inválido | teléfono de 3 dígitos o nulo | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-03 | Rechazar ID no positivo | id 0 y id -5 | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-04 | Rechazar fecha de nacimiento futura o nula | mañana y null | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-05 | Rechazar nombre, apellidos y dirección vacíos | cadenas en blanco o nulas | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-06 | Validar matrícula (10 caracteres) | matrícula de 9 caracteres, vacía y nula | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-07 | Validar CURP (18 caracteres) | CURP de 5 caracteres y nula | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-08 | Actualizar contacto válido | teléfono 5559998888 y dirección 'Calle Nueva 5' | ambos campos cambian | Coincide con lo esperado | Pass |
| CP-09 | Actualizar contacto es atómico | teléfono válido con dirección vacía | excepción y el teléfono NO cambia | Coincide con lo esperado | Pass |
| CP-10 | Baja lógica de persona | darDeBaja() | isActivo() false y la ficha muestra BAJA, datos conservados | Coincide con lo esperado | Pass |
| CP-11 | Vincular tutor y evitar duplicados | tutor 5 dos veces y tutor null | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-12 | La lista de tutores es una copia inmodificable | add() sobre consultarTutores() | UnsupportedOperationException | Coincide con lo esperado | Pass |
| CP-13 | Validar datos propios del docente | especialidad vacía y correo sin '@' | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-14 | Validar parentesco del tutor | parentesco vacío o nulo | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-15 | Polimorfismo en consultarInformacion() | lista List<Persona> con alumno, docente y tutor | cada ficha es distinta | Coincide con lo esperado | Pass |
| CP-16 | Crear materia y taller | Materia(1,'Espanol',30) y Taller(2,'Tecnologia',25) | datos correctos y son Curso | Coincide con lo esperado | Pass |
| CP-17 | Polimorfismo en describirCurso() | List<Curso> con materia y taller | texto distinto por tipo | Coincide con lo esperado | Pass |
| CP-18 | Validar constructor de curso | nombre vacío o nulo, capacidad 0 o negativa | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-19 | Modificar curso mientras no está bloqueado | setNombre, setCapacidad y setId | valores actualizados | Coincide con lo esperado | Pass |
| CP-20 | Curso bloqueado no se puede modificar | bloquear() y luego setNombre/setCapacidad/setId | IllegalStateException | Coincide con lo esperado | Pass |
| CP-21 | Crear plan de estudios válido | grado 2 con una materia y un taller | buscarCurso encuentra ambos | Coincide con lo esperado | Pass |
| CP-22 | Rechazar grado fuera de 1 a 3 | grado 0 y grado 4 | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-23 | Rechazar plan vacío o con cursos repetidos | lista vacía y dos cursos con ID 1 | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-24 | Buscar curso inexistente | buscarCurso(99) | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-25 | La lista de cursos del plan es inmodificable | clear() sobre getCursos() | UnsupportedOperationException | Coincide con lo esperado | Pass |
| CP-26 | Crear grupo válido | Grupo(1,'A',2,plan,VESPERTINO) | getters correctos y grado tomado del plan | Coincide con lo esperado | Pass |
| CP-27 | Turno por defecto | constructor sin turno | MATUTINO | Coincide con lo esperado | Pass |
| CP-28 | Validar constructor de grupo | capacidad 0, turno nulo y plan nulo | excepción | Coincide con lo esperado | Pass |
| CP-29 | Inscribir hasta llenar el cupo | grupo de capacidad 2 con 3 alumnos | el tercero lanza IllegalStateException | Coincide con lo esperado | Pass |
| CP-30 | Rechazar alumno repetido o nulo en el grupo | mismo ID dos veces y null | excepción | Coincide con lo esperado | Pass |
| CP-31 | Retirar estudiante del grupo | retirarEstudiante(1) existente | true; inexistente → false | Coincide con lo esperado | Pass |
| CP-32 | Bloquear grupo bloquea también sus cursos | bloquear() y luego agregar/retirar/editar curso | IllegalStateException | Coincide con lo esperado | Pass |
| CP-33 | La lista de estudiantes es una copia inmodificable | clear() sobre consultarEstudiantes() | UnsupportedOperationException | Coincide con lo esperado | Pass |
| CP-34 | Registrar y buscar docente en el departamento | agregarDocente(1) y buscarDocente(1) | mismo objeto | Coincide con lo esperado | Pass |
| CP-35 | Rechazar docente duplicado o nulo | mismo ID dos veces | IllegalArgumentException; null → NullPointerException | Coincide con lo esperado | Pass |
| CP-36 | Buscar docente inexistente | buscarDocente(99) | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-37 | Consultar docentes conserva el orden y es inmodificable | docentes 3,1,2 | lista 3,1,2 y clear() falla | Coincide con lo esperado | Pass |
| CP-38 | Baja lógica de docente | darDeBajaDocente(1) | sigue en el catálogo pero inactivo; ID inexistente → excepción | Coincide con lo esperado | Pass |
| CP-39 | Actualizar contacto de docente | teléfono y dirección válidos | cambian; ID inexistente o dato inválido → excepción | Coincide con lo esperado | Pass |
| CP-40 | Crear calificaciones válidas | 8.5 APROBADO, 5.0 REPROBADO y 4.0 EXTRAORDINARIO | se crean con sus datos | Coincide con lo esperado | Pass |
| CP-41 | Rechazar notas fuera de rango | NaN, -1 y 11 | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-42 | La nota debe corresponder al estado | 5.9 APROBADO y 6.0 REPROBADO | IllegalArgumentException; 6.0 APROBADO es válido | Coincide con lo esperado | Pass |
| CP-43 | Curso no calificado no admite nota | NO_CALIFICADO con nota 7 | IllegalArgumentException; sin nota es válido | Coincide con lo esperado | Pass |
| CP-44 | Calificar exige estado y maestro | estado nulo y maestro nulo con nota | NullPointerException | Coincide con lo esperado | Pass |
| CP-45 | Calificación copia el docente y usa 'Sin asignar' si no hay | docente nulo | nombre 'Sin asignar'; curso nulo → NullPointerException | Coincide con lo esperado | Pass |
| CP-46 | Promedio ignora cursos pendientes | notas 8 y 10 más un curso pendiente | promedio 9.0 | Coincide con lo esperado | Pass |
| CP-47 | Promedio vacío sin calificaciones | boleta con todos los cursos pendientes | Optional vacío | Coincide con lo esperado | Pass |
| CP-48 | Boleta conserva sus datos y es inmodificable | getters correctos; clear() sobre calificaciones | UnsupportedOperationException | Coincide con lo esperado | Pass |
| CP-49 | Formato de impresión de la boleta | boleta con una nota y un curso pendiente | texto con '--' y promedio | Coincide con lo esperado | Pass |
| CP-50 | Boleta rechaza datos nulos | nombre, matrícula o turno nulos | NullPointerException | Coincide con lo esperado | Pass |
| CP-51 | Formato de la constancia de estudios | Constancia(2026,'Luis Perez',...) | texto oficial exacto | Coincide con lo esperado | Pass |
| CP-52 | Constancia rechaza datos nulos | nombre, matrícula o turno nulos | NullPointerException | Coincide con lo esperado | Pass |
| CP-53 | Polimorfismo con la interfaz Imprimible | List<Imprimible> con boleta y constancia | cada una imprime distinto | Coincide con lo esperado | Pass |
| CP-54 | Crear ciclo válido | Ciclo(1, 2026, fechas, CURSO, depto, 2 grupos) | datos correctos y estado CURSO | Coincide con lo esperado | Pass |
| CP-55 | Validar ID, año y fechas del ciclo | ID 0, año 1999, fecha nula | excepción | Coincide con lo esperado | Pass |
| CP-56 | Rechazar grupo con ID o combinación repetidos | mismo ID, o mismo grado+letra+turno | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-57 | Mismo grado y letra en otro turno sí se permite | grupo 1A VESPERTINO junto al 1A MATUTINO | se agrega | Coincide con lo esperado | Pass |
| CP-58 | Rechazar grupo con alumno ya inscrito en el ciclo | grupo nuevo que trae al alumno 10 ya inscrito | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-59 | Buscar grupo inexistente | buscarGrupo(99) | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-60 | Inscribir alumno: validaciones | alumno nulo, grupo inexistente | excepción; alumno inscrito en otro grupo → IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-61 | Consultar y buscar estudiantes del ciclo | alumnos en 2 grupos, uno dado de baja | ambos aparecen; ID inexistente → excepción | Coincide con lo esperado | Pass |
| CP-62 | Reasignar docente a un curso | asignarDocente al curso 1 con docente 1 y luego con docente 2 | consultarDocente devuelve el 2 | Coincide con lo esperado | Pass |
| CP-63 | Consultar docente sin asignar | curso sin docente | IllegalStateException; curso inexistente → IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-64 | Calificación nueva sustituye a la anterior | notas 5 y luego 9 al mismo curso | una sola calificación registrada con 9 | Coincide con lo esperado | Pass |
| CP-65 | Consultar calificaciones registradas | alumno sin notas | lista vacía; alumno inexistente → excepción; lista inmodificable | Coincide con lo esperado | Pass |
| CP-66 | Restaurar calificación histórica | calificación del curso 1 con docente 1 | aparece en la boleta; curso o docente inexistentes → excepción | Coincide con lo esperado | Pass |
| CP-67 | Constancia solo para alumnos inscritos y activos | alumno activo | constancia con su nombre; inexistente → excepción | Coincide con lo esperado | Pass |
| CP-68 | Boleta de alumno inexistente | generarBoleta(99) en curso | IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-69 | Terminar ciclo conserva boletas finales | antes de terminar mapa vacío; después una boleta por alumno e inmodificable |  | Coincide con lo esperado | Pass |
| CP-70 | Terminar con boletas históricas | boletas que coinciden con el ciclo | TERMINADO; faltantes o de otro ciclo → IllegalArgumentException | Coincide con lo esperado | Pass |
| CP-71 | Ciclo creado sin grupos se configura después | constructor corto y agregarGrupo | 1 grupo; inscribir en grupo inexistente falla | Coincide con lo esperado | Pass |
| CP-72 | Dar de baja o retirar a alumno inexistente | ID 99 | IllegalArgumentException | Coincide con lo esperado | Pass |

## Pruebas de integración previas (sin ID)

- `Test` — reglas del ciclo: grupos, cupo, boletas, extraordinarios, cierre y bloqueo de un ciclo terminado.
- `PersonasYCrudTest` — validaciones, polimorfismo, baja lógica, retiro, actualización de contacto, tutores y JSON con bajas.
- `CicloJsonTest` — guardar/cargar JSON, boletas históricas, rechazo de JSON inválido.
- `AppTest` — menú de consola simulando la entrada del teclado.
