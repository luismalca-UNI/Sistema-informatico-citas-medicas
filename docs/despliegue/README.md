# Despliegue — fase 8.6
PR #3 fusionado en 594c6bd: Maven Shade 3.6.0 se ejecuta en package y configura edu.uni.clinicacitas.Launcher como Main-Class. JDK 21 requerido, JavaFX 21.0.6 y JDBC 12.8.1.jre11.
1. Instalar JDK 21 y comprobar java -version y Maven Wrapper.
2. Clonar el repositorio; restaurar el respaldo según [guía](../../db-backup/README.md).
3. Configurar DB_URL (incluye sendTimeAsDatetime=false), DB_USER y DB_PASSWORD sin publicar credenciales.
4. Desde raíz, ejecutar `.\mvnw.cmd clean package`.
5. Verificar BUILD SUCCESS y existencia de target/ClinicaCitas-1.0-SNAPSHOT.jar; ejecutar `java -jar target\ClinicaCitas-1.0-SNAPSHOT.jar`.
6. Repetir en equipo Windows distinto con JDK 21 y acceso SQL Server; probar login, búsqueda, reserva, cancelación y publicación; capturar evidencia con datos ficticios.

Resultado reportado por Alessandro: el JAR abrió login fuera del IDE y HU-09 publicó ocho turnos con el parámetro JDBC. No se ha confirmado un segundo equipo.
| Registro de validación | Valor |
|---|---|
| Commit / fecha | Pendiente |
| Equipo / SO / JDK / SQL Server | Pendiente |
| BUILD SUCCESS y archivo JAR | Pendiente de evidencia |
| Restauración e integridad | Pendiente |
| Resultados de pruebas y responsable | Pendiente |
