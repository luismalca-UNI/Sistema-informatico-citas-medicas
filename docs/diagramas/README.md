# Diagramas UML del sistema
Modelos SVG auxiliares, generados a partir del código y HU de la línea base 594c6bd. No son exportaciones de Visual Paradigm ni un proyecto .vpp. Las versiones PNG/SVG exactas del informe se preparan para carga en exportaciones/. La guía del docente exige el .vpp nativo y exportaciones de ese proyecto; completar y comprobar en la herramienta.

## Paquetes
Flechas discontinuas: dependencia; rectángulos: agrupación de código y recursos.

![Paquetes](01-paquetes.svg)


## Caso de uso de negocio
Actores externos y elipses representan objetivos del proceso de atención.

![Caso de uso de negocio](02-casos-negocio.svg)


## Caso de uso del sistema
Actores y elipses CU-01 a CU-09; las líneas son asociaciones, no secuencias.

![Caso de uso del sistema](03-casos-sistema.svg)


## Secuencia
Líneas de vida y mensajes de registro; flechas discontinuas son retornos.

![Secuencia](04-secuencia-cita.svg)


## Actividades
Nodos de inicio/fin, acciones y decisiones del flujo de reserva; los caminos de error no guardan.

![Actividades](05-actividades-cita.svg)


## Estados
Estados Programada, Cancelada y Atendida; las transiciones expresan operaciones.

![Estados](06-estados-cita.svg)


## Componentes
Componentes lógicos y dependencias JDBC; no implica múltiples servicios.

![Componentes](07-componentes.svg)

## Fichas de casos de uso
[CU-01 a CU-09 (Sesión 05)](../requerimientos/casos-de-uso.md). Los diagramas de clases, E/R y despliegue se mantienen como complementos en el informe; validar cardinalidades y esquema real tras restauración.
## Visual Paradigm
Crear proyecto nativo ClinicaCitas.vpp, construir los siete diagramas con elementos UML editables, verificar coherencia con HU y código, guardar y reabrir el proyecto, exportar cada diagrama como imagen o PDF. Colocar .vpp dentro de docs/diagramas/ y exportaciones en docs/diagramas/exportaciones/. No renombrar SVG como .vpp.
