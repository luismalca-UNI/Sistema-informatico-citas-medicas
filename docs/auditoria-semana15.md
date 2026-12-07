# Auditoría documental y técnica de Semana 15
Revisión estática original de la línea base `9f21d49d75d3490a6bac60ac3e8d76274c256054`, 6 dic. 2026. Los resultados históricos del [PR #2](https://github.com/luismalca-UNI/Sistema-informatico-citas-medicas/pull/2) se preservan en calidad; no se atribuyen nuevas ejecuciones.

## Historial verificable
| Fecha | Responsable en Git | Commit(s) | Evidencia |
|---|---|---|---|
| 02/11/2026 | luismalca-UNI | 5c92cc6 | Inicio del repositorio |
| 07/11/2026 | juandurbh | 1380641, 753a9fc, 7860801, 398fc9c, a076cb0, 7f7d779 | Backup, login, conexión, búsqueda y reserva (Sprint 1) |
| 12/11/2026 | juandurbh | c6d5124, 4531f21, 779847f, dbc05e4 | Cancelación, agenda, historia y atención (Sprint 2) |
| 22/11/2026 | juandurbh | fe56b57, 0934b20, d16b973 | Altas/bajas y horarios (Sprint 3) |
| 30/11–02/12/2026 | alessandrochalcof-dev | b80b43f, 1f96f88, 4d744fc, eaf2f2e, 62bff0c, 760b503, d28012c, d5335f1, edf8216, 05735b9 | Matriz, pruebas y checklist |
| 06/12/2026 | luismalca-UNI | 9f21d49 | Integración PR #2 |

Git registra autores de commits, no todo el trabajo de cada integrante ni las fechas de planificación de Linear.

## Contraste del PR #2 con el código
- HU-01/RNF-04: UsuarioDAO.autenticar() consulta usuario activo, rol y hash SHA-256; Seguridad.sha256() no usa sal ni KDF; no hay limitación de intentos en el método.
- HU-02: HorarioDAO.buscarDisponibles() filtra especialidad, fecha, usuario médico activo y excluye citas no canceladas.
- HU-03/RNF-03: CitaDAO.registrar() obtiene IdPaciente desde IdUsuario (no comprueba explícitamente Rol/Activo), inserta IdPaciente, IdHorario, Motivo. No hay setAutoCommit(false) en ese método; la inserción es una sentencia. Captura 2601/2627 y 50001. Índice/trigger reportados, DDL pendiente de inspección en backup. CP-05 prueba disponibilidad posterior, no concurrencia.
- HU-04: CitaDAO.cancelar() filtra propietario, estado Programada y horario futuro.
- HU-06/07: HistoriaDAO.obtenerPorCita() y AtencionDAO.guardar() filtran m.IdUsuario. Sin embargo HistoriaDAO.listarAtenciones(idHistoria) y AtencionDAO.buscarPorCita(idCita) no reciben identidad ni verifican propietario; la protección depende del flujo anterior. obtenerPorCita puede crear una historia si no existe. AtencionDAO.guardar usa transacción y rechaza Cancelada; revisar concurrencia con cancelación.
- HU-09: HorarioAdminDAO.publicar() usa setTime en SQL_CRUCE e INSERT; no comprueba administrador ni médico activo. El controller filtra médicos activos, fechas anteriores, fin > inicio y divisibilidad; duración proviene de ComboBox de valores positivos. Validar también en DAO; eliminar/listar no verifican rol. El bucle LocalTime puede envolver medianoche con entradas fuera de la UI; validar rango y generar por número de turnos. La consulta de cruce y la inserción no demuestran aislamiento frente a dos publicaciones concurrentes.
- RNF-01: AgendarController.onConfirmar() implementa mensajes HORARIO_OCUPADO, PACIENTE_CON_CRUCE, NO_ES_PACIENTE y motivo vacío/largo. Validación estática, no prueba nueva.
- RNF-02: 0,95 s reportado para búsqueda; falta medir registro. RNF-06: POM JDK 21, JavaFX 21.0.6, JDBC 12.8.1.jre11; no demuestra portabilidad en segundo equipo.
- Control 7: validación de fechas en HorariosAdminController y BusquedaController; no garantiza validación del DAO ni de horas pasadas del mismo día.
- Control 14: ConexionBD.obtener() recibe DB_URL externa; encrypt y trustServerCertificate dependen de la configuración local; no verificables por código. No publicar respaldo/capturas sin confirmar datos sintéticos.

## Correcciones propuestas (no aplicadas al Java)
1. CP-03: ensayar sendTimeAsDatetime=false en DB_URL o enlazar LocalTime explícitamente con Types.TIME; verificar contra SQL Server real.
2. HU-09: validar sesión de administrador activa en BD y médico activo dentro de la transacción; comprobar fecha/rango/duración y evitar vueltas de medianoche. Proteger listar/eliminar; serializar verificación e inserción o aplicar restricción adecuada; probar concurrencia.
3. Revisar acceso a lecturas clínicas directas y validación de cuenta activa en DAO; separar mínimos privilegios en SQL Server. Migración segura de hash a KDF con sal, límites de intentos y auditoría; sin alterar silenciosamente el esquema existente.

## Regresión pendiente (datos de prueba, fecha futura relativa)
| ID | Requisito | Procedimiento | Esperado |
|---|---|---|---|
| CP-R01 | HU-09 | Administrador activo, médico activo, mañana 08–12 h, 30 min | 8 turnos, sin excepción |
| CP-R02 | RNF-04 | Usuario no administrador o sin sesión intenta publicar/listar/eliminar por DAO | Rechazo sin mutación |
| CP-R03 | HU-09 | Médico inactivo, duración cero, rango inválido/solapado; dos publicaciones simultáneas | Sin turnos inválidos ni solapados |
| CP-R04 | RNF-03 | Dos conexiones intentan reservar mismo turno y citas solapadas | Una reserva válida; cruce rechazado |
| CP-R05 | HU-06/07 | Consultas directas y guardar atención de cita ajena; guardar propia | Ajena rechazada; propia guardada atómicamente |
| CP-R06 | HU-08 | Alta/baja/reactivación y duplicados de cuentas sintéticas | Consistencia, duplicados rechazados |
| CP-R07 | RNF-02 | Medir búsqueda y registro con entorno descrito | Ambas <= 3 s |
| CP-R08 | RNF-06 | Restaurar backup, empaquetar y ejecutar JAR en otro equipo | Arranque y operación correctos |

Registrar commit, ambiente, fecha, responsable, resultado observado y evidencia. No modificar los estados históricos hasta reejecutar.


## Actualización tras PR #3 (6 de diciembre, hora de Lima)
El [PR #3](https://github.com/luismalca-UNI/Sistema-informatico-citas-medicas/pull/3) incorpora exclusivamente el cambio del POM en 19063ea y se fusionó en 594c6bd. Se configura Maven Shade 3.6.0 en package, con Launcher como Main-Class. El autor reportó arranque del JAR fuera de IntelliJ y publicación correcta de ocho turnos con sendTimeAsDatetime=false en DB_URL. El resultado original CP-03 se mantiene como fallido en su contexto; registrar esta repetición reportada por separado. HU-09 pasa funcionalmente bajo esa configuración según el reporte, pero sigue pendiente la autorización en DAO, el médico activo y las regresiones. No se ha comprobado SQL Server ni ejecutado el JAR en un segundo equipo en esta revisión. RNF-06 tiene evidencia de arranque local, no de portabilidad entre equipos.
