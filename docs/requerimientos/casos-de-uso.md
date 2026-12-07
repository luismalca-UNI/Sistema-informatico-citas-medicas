# Fichas de especificación textual — Sesión 05

Cada ficha corresponde al diagrama de casos de uso del sistema. Los criterios son metas de aceptación, no certificaciones.

## CU-01 · Iniciar sesión

| Campo | Especificación |
|---|---|
| Identificador y nombre | CU-01 · Iniciar sesión (HU-01) |
| Actor principal | Todos los roles |
| Precondición | Credenciales disponibles. |
| Flujo básico | Ingresar usuario y clave; validar campos; UsuarioDAO consulta usuario activo y hash; Sesion registra identidad; abrir FXML según rol. |
| Flujos alternativos | Campos vacíos o credenciales inválidas: informar; error SQL: no navegar. |
| Postcondición | Sesión asociada al rol. |
| Criterio de aceptación | Válido abre vista del rol; inválido no navega. |
| Verificación | CP-01, CP-02 — Parcial por seguridad |

## CU-02 · Buscar médicos y horarios disponibles

| Campo | Especificación |
|---|---|
| Identificador y nombre | CU-02 · Buscar médicos y horarios disponibles (HU-02) |
| Actor principal | Paciente |
| Precondición | Sesión de paciente. |
| Flujo básico | Elegir especialidad y fecha; validar filtros; HorarioDAO consulta médicos activos y horarios libres; mostrar resultados. |
| Flujos alternativos | Filtro ausente o fecha pasada: informar; sin disponibilidad: tabla vacía; error SQL: informar. |
| Postcondición | Visualizar turnos disponibles. |
| Criterio de aceptación | Excluir turnos ocupados y médicos inactivos; consulta ≤3 s. |
| Verificación | CP-05 — Reportado cumple |

## CU-03 · Registrar una cita médica

| Campo | Especificación |
|---|---|
| Identificador y nombre | CU-03 · Registrar una cita médica (HU-03) |
| Actor principal | Paciente |
| Precondición | Sesión de paciente y horario seleccionado. |
| Flujo básico | Elegir turno; ingresar motivo de 1 a 200 caracteres; CitaDAO obtiene IdPaciente e inserta IdHorario y motivo; confirmar y desactivar botón. |
| Flujos alternativos | Motivo inválido, sin paciente, horario ocupado 2601/2627 o cruce 50001: informar; error SQL: no confirmar. |
| Postcondición | Cita Programada, turno no disponible. |
| Criterio de aceptación | Una reserva por turno; sin cruces de paciente. |
| Verificación | CP-04, CP-05; CP-R04 — Reportado cumple; concurrencia pendiente |

## CU-04 · Cancelar una cita

| Campo | Especificación |
|---|---|
| Identificador y nombre | CU-04 · Cancelar una cita (HU-04) |
| Actor principal | Paciente |
| Precondición | Cita propia futura Programada. |
| Flujo básico | Abrir Mis citas; seleccionar; confirmar; CitaDAO.cancelar actualiza si es propia, futura y Programada; recargar. |
| Flujos alternativos | Cancelar diálogo: no modificar; cita ajena, pasada, inexistente o no Programada: rechazar. |
| Postcondición | Cita Cancelada; turno libre. |
| Criterio de aceptación | Cita propia futura cambia a Cancelada y libera turno. |
| Verificación | CP-06, CP-07 — Reportado cumple |

## CU-05 · Visualizar agenda diaria

| Campo | Especificación |
|---|---|
| Identificador y nombre | CU-05 · Visualizar agenda diaria (HU-05) |
| Actor principal | Médico |
| Precondición | Sesión de médico. |
| Flujo básico | Elegir fecha; AgendaDAO.listarDelDia filtra médico y fecha; mostrar agenda no cancelada. |
| Flujos alternativos | Sin citas: tabla vacía; error SQL: informar. |
| Postcondición | Agenda del médico visible. |
| Criterio de aceptación | Solo citas asignadas no canceladas. |
| Verificación | CP-08 — Reportado cumple |

## CU-06 · Consultar historia clínica

| Campo | Especificación |
|---|---|
| Identificador y nombre | CU-06 · Consultar historia clínica (HU-06) |
| Actor principal | Médico |
| Precondición | Cita asignada seleccionada. |
| Flujo básico | Elegir cita; HistoriaDAO.obtenerPorCita comprueba asociación; obtiene o crea historia; muestra antecedentes y atenciones. |
| Flujos alternativos | Sin selección o cita ajena: no abrir; error SQL: informar; falta probar consultas directas. |
| Postcondición | Historia visible o registro inicial creado. |
| Criterio de aceptación | Solo historia autorizada del paciente en curso. |
| Verificación | CP-09; CP-R05 — Reportado cumple en flujo; lecturas directas pendientes |

## CU-07 · Actualizar diagnóstico y tratamiento

| Campo | Especificación |
|---|---|
| Identificador y nombre | CU-07 · Actualizar diagnóstico y tratamiento (HU-07) |
| Actor principal | Médico |
| Precondición | Cita asignada no cancelada. |
| Flujo básico | Abrir historia; registrar diagnóstico, tratamiento y observaciones; AtencionDAO verifica propietario y estado; inserta o actualiza atención y cambia cita a Atendida; commit. |
| Flujos alternativos | Datos inválidos: informar; cita ajena/cancelada o error SQL: rollback. |
| Postcondición | Atención registrada; cita Atendida. |
| Criterio de aceptación | Guardar atención y estado de forma atómica. |
| Verificación | CP-R05 — Reportado cumple por revisión; prueba pendiente |

## CU-08 · Gestionar altas/bajas de pacientes y médicos

| Campo | Especificación |
|---|---|
| Identificador y nombre | CU-08 · Gestionar altas/bajas de pacientes y médicos (HU-08) |
| Actor principal | Administrador |
| Precondición | Sesión de administrador. |
| Flujo básico | Abrir panel; elegir paciente/médico; introducir datos o seleccionar cuenta; validar duplicados; ejecutar DAO; actualizar lista. |
| Flujos alternativos | Usuario/DNI/CMP duplicado o error SQL: rechazar o revertir; autorización directa pendiente. |
| Postcondición | Cuenta actualizada; baja cancela citas futuras según reporte. |
| Criterio de aceptación | Alta/baja/reactivación consistentes, sin duplicados. |
| Verificación | CP-R06 — Reportado cumple por revisión; prueba pendiente |

## CU-09 · Configurar horarios de atención

| Campo | Especificación |
|---|---|
| Identificador y nombre | CU-09 · Configurar horarios de atención (HU-09) |
| Actor principal | Administrador |
| Precondición | Sesión admin, médico activo y fecha válida. |
| Flujo básico | Elegir médico, fecha, inicio, fin y duración; validar rango/divisibilidad; HorarioAdminDAO consulta cruce e inserta lote; commit; recargar. |
| Flujos alternativos | Datos inválidos o solapamiento: rechazo/rollback; incompatibilidad time/datetime original se evita con DB_URL según PR #3; rol/médico activo aún no verificados en DAO. |
| Postcondición | Turnos publicados consultables por paciente. |
| Criterio de aceptación | Publicar turnos sin solapamientos solo con admin y médico activos. |
| Verificación | CP-03; PR #3; CP-R01/02/03 — Funcional reportado con DB_URL; autorización pendiente |
