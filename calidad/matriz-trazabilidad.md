# Matriz de Trazabilidad

| Requisito | Descripción breve | Código que lo implementa | ¿Cumple? | Observación |
|---|---|---|---|---|
| HU-01 | Iniciar sesión con usuario/contraseña, acceder según rol | `UsuarioDAO.autenticar()`, `LoginController` | Cumple parcialmente | Usa PreparedStatement (bien). Hash SHA-256 sin sal y sin límite de intentos: debilidad de seguridad, no un incumplimiento del RF/RNF tal como está escrito, pero debe anotarse como hallazgo |
| HU-02 | Buscar médicos/horarios por especialidad y fecha | `HorarioDAO.buscarDisponibles()` | Cumple | Usa PreparedStatement, excluye horarios con cita activa |
| RNF-03 | No permitir cruces de horario / reservas simultáneas | `Horario` + FK `IdHorario` en `Cita` | Cumple con diseño distinto al documentado | El Word describe índices únicos filtrados sobre (idMedico/idPaciente, fecha, hora) directamente en `Cita`; el código usa una tabla `Horario` separada referenciada por `IdHorario`. Además el estado usado en código es `'Programada'`, no `'Confirmada'` como dice el Word → el documento de sustentación debe actualizarse para reflejar el diseño real |
| HU-03 | Registrar cita en horario libre sin cruces | `CitaDAO.registrar()` | Cumple | PreparedStatement, valida rol paciente, maneja horario ocupado (índice único) y cruce de horario (trigger TR_Cita_SinCruce) |
| (ampliación RNF-03) | Mecanismo real de unicidad | `TR_Cita_SinCruce` (trigger) + índice único en `Cita` | Discrepancia con el Word | El documento no menciona el trigger `TR_Cita_SinCruce`; solo describe índices. Debe actualizarse la sección 8.3 (Diseño) del documento de sustentación |
| HU-04 | Cancelar cita | `CitaDAO.cancelar()` | Cumple | Solo permite cancelar citas futuras en estado 'Programada', PreparedStatement |
| HU-05 | Médico visualiza su agenda diaria | `AgendaDAO.listarDelDia()` | Cumple | Filtra por el médico autenticado, excluye citas canceladas |
| HU-06 | Médico consulta historia clínica del paciente en curso | `HistoriaDAO.obtenerPorCita()` | Cumple | Verifica a nivel de consulta que el médico sea dueño de la cita, no solo por pantalla |
| HU-07 | Médico actualiza diagnóstico y tratamiento | `AtencionDAO.guardar()` | Cumple | Igual verificación de dueño de la cita; usa transacción; rechaza citas canceladas |
| HU-08 | Administrador da de alta/baja pacientes y médicos | `PacienteDAO`, `MedicoDAO` | Cumple | Transacciones, valida duplicados (usuario/DNI/CMP), cancela citas futuras al dar de baja |
| HU-09 | Administrador configura horarios de atención | `HorarioAdminDAO.publicar()` | No cumple | Falla con SQLServerException al publicar (ver CP-03 en casos-de-prueba.md): incompatibilidad time/datetime en la consulta de cruce. Además, el DAO no verifica el rol Administrador ni que el médico esté activo (el control de acceso depende solo de la pantalla). Falta confirmar en el controller que se validen minutos > 0 e inicio < fin|
| RNF-01 | Usabilidad: mensajes claros ante errores | `LoginController.onIngresar()` | Cumple (login) | Valida campos vacíos, mensajes diferenciados por tipo de error. Falta verificar el controller de agendamiento para confirmar mensajes ante HORARIO_OCUPADO / PACIENTE_CON_CRUCE |
| RNF-02 | Rendimiento: respuesta ≤3s en consulta/registro | Búsqueda de horarios (prueba manual) | Cumple | Medido ~0.95s en búsqueda por especialidad/fecha |
| RNF-04 | Seguridad: credenciales fuera del código, PreparedStatement, acceso por rol | Todo el proyecto | Cumple parcialmente | PreparedStatement y credenciales por entorno: cumplen. Fallas encontradas: SHA-256 sin sal, sin límite de intentos de login, HorarioAdminDAO.publicar() no verifica el rol Administrador (el control de acceso depende solo de la pantalla)|
| RNF-05 | Mantenibilidad: arquitectura MVC en capas separadas | Estructura de paquetes (`model`, `controller`, `dao`, `util`, vistas en `resources`) | Cumple | Separación clara de capas, confirmada en el árbol del proyecto |
| RNF-06 | Portabilidad: ejecutable en equipos con JDK 21 | Configuración Maven/JavaFX, `pom.xml` | Cumple | Corrida localmente con JDK 21, igual que pide el Word |

    
