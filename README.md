# Sistema informático para la gestión de citas médicas e historias clínicas

Proyecto académico de Ingeniería de Software (CIB02), UNI-FIEE. Aplicación de escritorio con perfiles Paciente, Médico y Administrador. Permite consultar disponibilidad, reservar/cancelar citas, consultar agenda e historia clínica, registrar atención y gestionar usuarios y horarios.

## Tecnologías y requisitos
- JDK 21 y JavaFX 21.0.6.
- Maven Wrapper (`mvnw.cmd` en Windows, `./mvnw` en Linux/macOS).
- Microsoft SQL Server y JDBC `mssql-jdbc:12.8.1.jre11`; SSMS para la restauración.
- IntelliJ IDEA: confirmar la versión exacta usada por el equipo antes de entregar.
- MVC: `controller`, `model`, `dao`, `util`; vistas FXML en `src/main/resources`.

## Backup de la base de datos
Archivo: [db-backup/ClinicaCitasDB.bak](db-backup/ClinicaCitasDB.bak) (827 392 bytes en la revisión 9f21d49).
1. Descargar y copiar el archivo a una ruta accesible para el servicio SQL Server.
2. En SSMS, Bases de datos > Restaurar base de datos > Dispositivo > seleccionar el .bak. Restaurar en una instancia de prueba y, si es necesario, ajustar las rutas de archivos de datos y log. No sobrescribir una base en uso.
3. Comprobar que la restauración termina sin errores y ejecutar `DBCC CHECKDB` sobre la base restaurada. Verificar tablas, claves, índice y trigger TR_Cita_SinCruce con datos sintéticos.
4. Confirmar que la copia corresponde a la versión final y no contiene datos personales, clínicos reales ni credenciales reutilizables antes de hacer público el repositorio. La presencia del .bak no demuestra restaurabilidad.

## Configuración y ejecución (Windows, PowerShell)
Clonar el repositorio con una cuenta autorizada, abrir la carpeta que contiene `pom.xml` y configurar JDK 21. Ejemplo de configuración local (sustituir los marcadores; no guardar secretos en Git):
```powershell
java -version
.\mvnw.cmd -version
$env:DB_URL = 'jdbc:sqlserver://localhost:1433;databaseName=ClinicaCitasDB;encrypt=true;trustServerCertificate=false;sendTimeAsDatetime=false'
$env:DB_USER = '<usuario SQL de prueba>'
$env:DB_PASSWORD = '<clave local>'
.\mvnw.cmd clean package
.\mvnw.cmd javafx:run
```
Ajustar servidor, puerto y nombre a la instancia restaurada; usar un certificado confiable por el cliente y una cuenta con permisos mínimos. `sendTimeAsDatetime=false` es una corrección de configuración propuesta para CP-03, aún pendiente de reejecución. En IntelliJ, definir las mismas variables de entorno en la configuración de ejecución. El código lee dichas variables mediante ConexionBD.obtener().

## Empaquetado y ejecución del JAR
El POM declara edu.uni:ClinicaCitas:1.0-SNAPSHOT. Tras `clean package`, se espera `target/ClinicaCitas-1.0-SNAPSHOT.jar`; comprobar el archivo generado. El POM no configura un JAR autónomo con dependencias. Como procedimiento candidato en Windows, copiar dependencias de ejecución y lanzar la clase Launcher, que delega a HelloApplication:
```powershell
.\mvnw.cmd dependency:copy-dependencies "-DincludeScope=runtime"
java -cp "target\ClinicaCitas-1.0-SNAPSHOT.jar;target\dependency\*" edu.uni.clinicacitas.Launcher
```
Validar ambos comandos y el flujo de usuario en un segundo equipo Windows con JDK 21 y acceso a SQL Server. No se ha demostrado todavía ese despliegue. Para otros sistemas, recompilar/obtener dependencias JavaFX de la plataforma y ajustar el separador de classpath.

## Organización
- `src/`: Java, DAO, controladores, modelos y FXML.
- `db-backup/`: respaldo nativo SQL Server.
- `calidad/`: [matriz](calidad/matriz-trazabilidad.md), [casos de prueba](calidad/casos-de-prueba.md) y [checklist](calidad/checklist-seguridad.md) del PR #2.
- `docs/`: [control de entrega](docs/README.md), [auditoría y regresión](docs/auditoria-semana15.md); incorporar Word/PDF finales, exportaciones UML y proyecto .vpp nativo.
- `pom.xml`: configuración Maven.

## Estado y limitaciones
Línea base auditada: `9f21d49d75d3490a6bac60ac3e8d76274c256054` (PR #2 fusionado). Las pruebas manuales reportaron 8/9 aprobadas; CP-03 falló. No se han reejecutado en esta revisión. El código todavía carece de validación de rol y médico activo en HorarioAdminDAO.publicar(). No utilizar con datos clínicos reales. Antes de cambiar la visibilidad, revisar el backup, capturas, archivos e historial de Git.
