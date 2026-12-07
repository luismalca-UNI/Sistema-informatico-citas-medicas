# Sistema informático para la gestión de citas médicas e historias clínicas

**Universidad Nacional de Ingeniería · FIEE · CIB02 Ingeniería de Software · Semana 15**

Aplicación académica de escritorio para pacientes, médicos y administradores. Gestiona disponibilidad, citas, historias clínicas, atención, usuarios y horarios. No utilizar para datos clínicos reales.

## Entregables de Semana 15
| Entregable | Ubicación y estado |
|---|---|
| 1. Backup SQL Server | [ClinicaCitasDB.bak](db-backup/ClinicaCitasDB.bak). Presente; restauración y privacidad pendientes de verificar. |
| 2. Código e historial | [src](src), [historial de commits](https://github.com/luismalca-UNI/Sistema-informatico-citas-medicas/commits/main), PR [#2](https://github.com/luismalca-UNI/Sistema-informatico-citas-medicas/pull/2) y [#3](https://github.com/luismalca-UNI/Sistema-informatico-citas-medicas/pull/3). |
| 3. Sustentación | [Índice documental](docs/README.md), requisitos, fichas, planificación, calidad y despliegue. Copias DOCX/PDF y originales del equipo pendientes de carga binaria en sus carpetas indicadas. |
| 4. UML | [Diagramas](docs/diagramas/README.md): modelos SVG de referencia y especificaciones de CU; proyecto nativo .vpp y exportaciones definitivas de Visual Paradigm pendientes. |

## Requisitos
- Java/JDK 21; JavaFX 21.0.6; Maven Wrapper; Microsoft SQL Server con mssql-jdbc 12.8.1.jre11.
- IntelliJ IDEA (confirmar versión exacta utilizada por el grupo en Help > About).
- Arquitectura MVC, DAO, JDBC y FXML. Maven Shade 3.6.0 desde PR #3.
- Acceso a una instancia SQL Server y una cuenta de prueba con privilegios mínimos.

## Backup de la base de datos
Ruta exacta: [db-backup/ClinicaCitasDB.bak](db-backup/ClinicaCitasDB.bak) (827 392 bytes en el código base).
Ver [guía de restauración](db-backup/README.md). Restaurar en una instancia aislada, validar la integridad y confirmar que no contiene datos personales reales o secretos. No sobrescribir una base en uso.

## Instalación y ejecución
Clonar el repositorio con una cuenta autorizada y abrir la raíz del proyecto. En Windows PowerShell:
```powershell
java -version
.\mvnw.cmd -version
$env:DB_URL = 'jdbc:sqlserver://localhost:1433;databaseName=ClinicaCitasDB;encrypt=true;trustServerCertificate=false;sendTimeAsDatetime=false'
$env:DB_USER = '<usuario SQL de prueba>'
$env:DB_PASSWORD = '<clave local>'
.\mvnw.cmd clean package
java -jar target\ClinicaCitas-1.0-SNAPSHOT.jar
```
Ajustar servidor, puerto, base y certificado confiable a la instalación. No guardar credenciales en Git. El parámetro sendTimeAsDatetime=false resolvió CP-03 según el PR #3; debe mantenerse en cada entorno. En IntelliJ definir las mismas variables de entorno. Alternativa de desarrollo: `.\mvnw.cmd javafx:run`.
El PR #3 reporta apertura del login fuera de IntelliJ y ocho turnos publicados. Falta prueba en un segundo equipo: [protocolo](docs/despliegue/README.md).

## Organización
```text
src/                      Java y FXML
db-backup/                respaldo y restauración
calidad/                  evidencias originales de Alessandro (PR #2)
docs/
  README.md               índice y control de entrega
  auditoria-semana15.md   contraste estático y actualización PR #3
  requerimientos/         HU, RNF, trazabilidad y fichas CU
  diagramas/              modelos SVG, leyendas y guía Visual Paradigm
  planificacion/          sprints y evidencias Git
  despliegue/             empaquetado y validación
  mantenimiento/         incidencias y plan de cierre
  sustentacion/           ubicación prevista del DOCX y PDF
  aportes/                ubicación prevista de Word originales
pom.xml                   Maven / Shade / JavaFX
README.md                 guía principal
```
Línea base del software: 594c6bd (PR #3 fusionado). Los resultados originales de CP-01 a CP-09 se conservan. La rama principal estaba privada al revisar; hacerla pública solo después de comprobar respaldo, capturas, archivos e historial. El archivo .vpp debe ser nativo y verificarse con Visual Paradigm.

## Flujo de trabajo: GitHub Flow

El equipo utilizará GitHub Flow para organizar el desarrollo mediante ramas de trabajo y solicitudes de fusión.

### Ramas

- `main`: rama principal del proyecto.
- `feature/nombre`: desarrollo de nuevas funcionalidades o tareas.
- `bugfix/nombre`: corrección de errores.

### Reglas de trabajo

1. Antes de comenzar, actualizar la rama `main`.
2. Crear una rama independiente para cada tarea.
3. Realizar commits pequeños y con mensajes descriptivos.
4. Publicar los cambios en GitHub mediante `push`.
5. Crear una solicitud de fusión (Pull Request) hacia `main`.
6. Otro integrante debe revisar y aprobar los cambios antes de integrarlos.

## Integrantes

| Integrante | Rol |
|---|---|
| Luis Mario | Product Owner |
| Gerson | Scrum Master |
| Jhon | Equipo de Desarrollo |
| Juan Diego | Equipo de Desarrollo |
| Alessandro | Equipo de Desarrollo |
