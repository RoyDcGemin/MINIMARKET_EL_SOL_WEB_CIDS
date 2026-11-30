# Plan de Mantenimiento

**Proyecto:** Sistema de Ventas del Minimarket El Sol
**Curso:** Curso Integrador I: Sistemas – Software
**Versión del documento:** 1.0

---

## 1. Objetivo

Definir los mecanismos, rutinas y procedimientos que aseguran la continuidad operativa del
sistema de ventas del Minimarket El Sol, la recuperación ante fallos y la conservación de la
integridad de la información comercial (ventas, productos, usuarios).

## 2. Alcance

Aplica sobre los tres componentes desplegados:

| Componente | Elemento | Ubicación |
|---|---|---|
| Aplicación | `PROYECTO_EL_SOL_WEB.war` | Tomcat 10.1 `webapps\` |
| Base de datos | `elsol_db` (5 tablas) | MySQL 8.0 |
| Registros | Logback + logs de Tomcat | `logs\` y `tomcat10\logs\` |

## 3. Tipos de mantenimiento aplicados

| Tipo | Definición | Aplicación en el sistema |
|---|---|---|
| **Preventivo** | Acciones programadas para evitar fallos | Respaldo diario, purga de logs, verificación de servicios |
| **Correctivo** | Corrección de defectos detectados | Levantamiento de observaciones, corrección de indicadores |
| **Adaptativo** | Ajuste a cambios del entorno | Migración de SQLite a MySQL, actualización de Tomcat y JRE |
| **Perfectivo** | Mejora de funcionalidad existente | Rediseño de interfaz, exportación de reportes en PDF |

## 4. Rutinas programadas

| Tarea | Frecuencia | Horario | Script | Automatización |
|---|---|---|---|---|
| Respaldo de base de datos | Diaria | 23:00 | `backup_bd.bat` | Programador de tareas de Windows |
| Purga de registros | Semanal (domingo) | 23:30 | `purgar_logs.bat` | Programador de tareas de Windows |
| Verificación de salud | Bajo demanda | — | `verificar_servicios.bat` | Manual o monitorización |

La automatización se registra con `programar_tareas.bat`, que crea las tareas
`ElSol_Backup_Diario` y `ElSol_Purga_Logs` en el Programador de tareas del sistema operativo.
Para un despliegue sobre servidor Linux se incluye el archivo `crontab.txt` con las líneas
equivalentes de `cron`.

## 5. Respaldo y restauración

### 5.1 Política de respaldo

- **Herramienta:** `mysqldump` (utilidad oficial de MySQL).
- **Alcance:** base completa `elsol_db`, incluyendo rutinas y triggers.
- **Consistencia:** se ejecuta con `--single-transaction`, de modo que el respaldo se obtiene
  sin bloquear las ventas en curso.
- **Nomenclatura:** `elsol_db_AAAAMMDD_HHMMSS.sql`, ordenada cronológicamente.
- **Ubicación:** carpeta `backups\` del proyecto.
- **Retención:** 30 días. Los respaldos más antiguos se eliminan automáticamente con `forfiles`.

### 5.2 Objetivos de recuperación

| Indicador | Valor | Justificación |
|---|---|---|
| **RPO** (pérdida máxima de datos) | 24 horas | Un respaldo diario al cierre del turno |
| **RTO** (tiempo máximo de recuperación) | 15 minutos | Restauración de un archivo de ~200 KB |

### 5.3 Procedimiento de respaldo manual

1. Abrir una consola de comandos.
2. Ejecutar `mantenimiento\backup_bd.bat`.
3. Verificar el mensaje `[OK] Backup generado: ...`.
4. Confirmar que el archivo existe en `backups\` y que su tamaño es mayor que cero.

### 5.4 Procedimiento de restauración

1. Detener Tomcat (`tomcat10\bin\shutdown.bat`) para evitar escrituras concurrentes.
2. Ejecutar `mantenimiento\restore_bd.bat "backups\elsol_db_AAAAMMDD_HHMMSS.sql"`.
3. Confirmar escribiendo `SI`.
4. Iniciar Tomcat (`tomcat10\bin\startup.bat`).
5. Verificar el acceso al sistema y la presencia de las ventas del periodo restaurado.

## 6. Purga de registros

Los archivos de registro crecen de forma indefinida y consumen disco. La política aplicada:

| Origen | Rotación | Retención |
|---|---|---|
| Aplicación (Logback) | Diaria, por `TimeBasedRollingPolicy` | 30 días |
| Tomcat (`catalina`, `localhost`, `localhost_access_log`) | Diaria | 30 días |

La rotación de la aplicación está configurada en `src/main/resources/logback.xml`
(`<maxHistory>30</maxHistory>`). La eliminación física de los archivos vencidos la realiza
`purgar_logs.bat` mediante `forfiles /d -30`.

## 7. Verificación de salud

`verificar_servicios.bat` comprueba tres condiciones y deja el resultado en `salud.log`:

1. El servicio `MySQL80` se encuentra en estado `RUNNING`.
2. El puerto `8080` está en estado `LISTENING` (Tomcat activo).
3. La aplicación responde por HTTP en `/PROYECTO_EL_SOL_WEB/login`.

Si alguna falla, el script devuelve código de salida distinto de cero, lo que permite
encadenarlo a un sistema de monitorización.

## 8. Registro de evidencias

Cada ejecución deja traza en `mantenimiento\backup.log` con fecha, hora y resultado:

```
30/11/2026 23:00:02,14 OK C:\...\backups\elsol_db_20261130_230002.sql
30/11/2026 23:00:02,31 Retencion aplicada: eliminados respaldos de mas de 30 dias
```

## 9. Responsabilidades

| Rol | Responsabilidad |
|---|---|
| Administrador del sistema | Ejecutar y verificar los respaldos; restaurar ante incidentes |
| Responsable del proyecto | Mantener actualizado este plan y validar los procedimientos |

## 10. Archivos que componen este plan

| Archivo | Función |
|---|---|
| `backup_bd.bat` | Respaldo diario de `elsol_db` con retención de 30 días |
| `restore_bd.bat` | Restauración desde un archivo de respaldo |
| `purgar_logs.bat` | Eliminación de registros con más de 30 días |
| `verificar_servicios.bat` | Chequeo de salud de MySQL, Tomcat y la aplicación |
| `programar_tareas.bat` | Registro de las tareas automáticas en Windows |
| `crontab.txt` | Equivalente de las tareas para un despliegue Linux |
