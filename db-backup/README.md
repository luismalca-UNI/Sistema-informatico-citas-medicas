# Backup de la base de datos
Archivo: [ClinicaCitasDB.bak](ClinicaCitasDB.bak). Presente en la línea base desde 1380641; no sustituir por un backup ficticio.
1. Copiar a una ruta accesible por el servicio SQL Server. En SSMS: Restaurar base de datos > Dispositivo > seleccionar archivo.
2. Restaurar con un nombre de prueba y rutas de datos/log válidas. No sobrescribir bases existentes.
3. Ejecutar DBCC CHECKDB sobre la base restaurada; verificar tablas, claves, índice único y trigger TR_Cita_SinCruce.
4. Comprobar versión final, registros sintéticos y ausencia de secretos/datos reales. Revisar también historial antes de publicar.
5. Documentar versión de SQL Server, fecha, nombre de base restaurada, responsable y evidencia de éxito.
Estado: archivo presente; no se ha ejecutado RESTORE ni inspeccionado su contenido.
