# Requerimientos y trazabilidad

Los nueve HU del grupo se vinculan a CU-01 a CU-09 (mismo número), código y pruebas. Fuente original: [matriz de Alessandro](../../calidad/matriz-trazabilidad.md); resultados del [PR #2](https://github.com/luismalca-UNI/Sistema-informatico-citas-medicas/pull/2) y actualización [PR #3](https://github.com/luismalca-UNI/Sistema-informatico-citas-medicas/pull/3). Los CP-R son propuestas no ejecutadas de la auditoría. No reemplazar los resultados históricos.

| HU / CU | Actor | Historia | Prioridad | Sprint | Implementación | Pruebas | Criterio de aceptación | Estado |
|---|---|---|---|---|---|---|---|---|
| HU-01 / CU-01 | Todos los roles | Iniciar sesión | Alta | 1 | UsuarioDAO.autenticar / LoginController | CP-01, CP-02 | Válido abre vista del rol; inválido no navega. | Parcial por seguridad |
| HU-02 / CU-02 | Paciente | Buscar médicos y horarios disponibles | Alta | 1 | HorarioDAO.buscarDisponibles / BusquedaController | CP-05 | Excluir turnos ocupados y médicos inactivos; consulta ≤3 s. | Reportado cumple |
| HU-03 / CU-03 | Paciente | Registrar una cita médica | Alta | 1 | CitaDAO.registrar / AgendarController | CP-04, CP-05; CP-R04 | Una reserva por turno; sin cruces de paciente. | Reportado cumple; concurrencia pendiente |
| HU-04 / CU-04 | Paciente | Cancelar una cita | Media | 2 | CitaDAO.cancelar / MisCitasController | CP-06, CP-07 | Cita propia futura cambia a Cancelada y libera turno. | Reportado cumple |
| HU-05 / CU-05 | Médico | Visualizar agenda diaria | Media | 2 | AgendaDAO.listarDelDia / AgendaController | CP-08 | Solo citas asignadas no canceladas. | Reportado cumple |
| HU-06 / CU-06 | Médico | Consultar historia clínica | Alta | 2 | HistoriaDAO.obtenerPorCita / HistoriaController | CP-09; CP-R05 | Solo historia autorizada del paciente en curso. | Reportado cumple en flujo; lecturas directas pendientes |
| HU-07 / CU-07 | Médico | Actualizar diagnóstico y tratamiento | Alta | 2 | AtencionDAO.guardar / HistoriaController | CP-R05 | Guardar atención y estado de forma atómica. | Reportado cumple por revisión; prueba pendiente |
| HU-08 / CU-08 | Administrador | Gestionar altas/bajas de pacientes y médicos | Media | 3 | PacienteDAO / MedicoDAO | CP-R06 | Alta/baja/reactivación consistentes, sin duplicados. | Reportado cumple por revisión; prueba pendiente |
| HU-09 / CU-09 | Administrador | Configurar horarios de atención | Media | 3 | HorarioAdminDAO.publicar / HorariosAdminController | CP-03; PR #3; CP-R01/02/03 | Publicar turnos sin solapamientos solo con admin y médico activos. | Funcional reportado con DB_URL; autorización pendiente |

## Requisitos no funcionales
| ID | Requisito | Evidencia / pendiente |
|---|---|---|
| RNF-01 | Usabilidad: mensajes claros | LoginController, AgendarController; CP-02; mensajes de conflicto confirmados en código. |
| RNF-02 | Búsqueda y registro ≤3 s | Búsqueda ~0,95 s reportada; registro pendiente (CP-R07). |
| RNF-03 | Integridad, no cruces ni reservas simultáneas | CitaDAO captura 2601/2627 y 50001; índice y trigger reportados; inspección DDL y concurrencia CP-R04 pendientes. |
| RNF-04 | Seguridad, credenciales externas, SQL parametrizado y acceso por rol | Parcial: hashing sin sal, autorización incompleta y límite de intentos ausente. |
| RNF-05 | Mantenibilidad MVC | Paquetes controller, model, dao, util y FXML; ver src. |
| RNF-06 | Portabilidad en JDK 21 | POM y PR #3; arranque fuera del IDE reportado; segundo equipo pendiente (CP-R08). |

[Fichas textuales de casos de uso](casos-de-uso.md). 
