# Examen final - Consultas, reportes y notificaciones (CEA Niños)

## Resumen
Aplicación Java 17 de consola (hexagonal + DDD) que mantiene CRUD de `User` y `Nino`, agrega 5 consultas SQL/JDBC del CEA, exportación Strategy (JSON/XLSX/PDF/CSV) y notificación por correo SMTP.

## CEA implementado
**Entidad CEA:** `Nino` (niños) con tabla relacionada `seguimientos` (cruce para consultas).

## Consultas CEA (menú opción 12)
| Código | Enunciado / propósito | Filtros | Resultado esperado (datos de prueba `data.sql`) | SQL/Tipo |
|---|---|---|---|---|
| Q1 | Listar niños activos | Ninguno | 1001 Ana, 1003 Maria, 1005 Sofia (3 registros) | Filtro simple |
| Q2 | Niños egresados por rango de fechas | `from`, `to` (YYYY-MM-DD) | 2024-01-01 a 2024-12-31 => 1002 Luis (1) | Filtro parametrizado |
| Q3 | Seguimientos por niño | `identityNumber` | 1001 => 2 seguimientos con profesional/estado/notas | JOIN `ninos` + `seguimientos` |
| Q4 | Niños atendidos por profesional | `professional` | Dra. Ruiz => Ana(2), Maria(1), Sofia(1) | JOIN + agregación `COUNT/MAX` |
| Q5 | Resumen de admisiones por año | Ninguno | 2023:2(1 activo,1 egresado), 2024:2(1,1), 2025:1(1,0) | Agregación `GROUP BY EXTRACT(YEAR ...)` |

## Arquitectura / dónde mirar
- Menú consola: `infrastructure/entrypoint/desktop/cli/UserManagementCli.java`, `menu/MenuOption.java`
- Handler reportes: `infrastructure/entrypoint/desktop/cli/handler/report/ReportsMenuHandler.java`
- Controller reportes: `infrastructure/entrypoint/desktop/controller/ReportController.java`
- Puertos salida: `application/port/out/report/*` (`NinoReportQueryPort`, `ReportExporterPort`, `ReportNotificationPort`)
- Caso de uso consultas: `application/service/report/ExecuteNinoReportService.java`
- JDBC consultas (PreparedStatement): `infrastructure/adapter/persistence/report/NinoReportQueryPostgresAdapter.java`
- Strategy export: `ReportExporterPort` + `Csv/Json/Xlsx/PdfReportExporterAdapter`
- SMTP: reutiliza `EmailSenderPort`/`JavaMailEmailSenderAdapter` + `EmailReportNotificationAdapter`

## BD remota (Supabase / PostgreSQL) y modelos
- DDL: `src/main/resources/schema.sql`
- DML: `src/main/resources/data.sql`
- Configuración: `docs/CONFIGURACION.md` (sin secretos; soporta variables de entorno `${DB_PASS}` y `${SMTP_PASS}`)
- DER: `docs/der-cea.puml`
- Modelo relacional: `docs/modelo-relacional-cea.puml`

## Exportación y notificación
- Desde una consulta en menú 12, se puede exportar a `json`, `xlsx`, `pdf`, `csv`.
- Luego opción de notificación por correo: consulta, fecha, formato, cantidad de registros.
- Si falla correo: se conserva archivo exportado y se muestra error de notificación separado.
- Si falla BD (al iniciar o durante una consulta): se informa el error y la aplicación permite permanecer en el menú y reintentar.

## Ejecución
```bash
mvn -q -DskipTests package
mvn -q exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main
```
Configurar DB/SMTP en `src/main/resources/application.properties` o mediante las variables de entorno `DB_PASS` y `SMTP_PASS` (no subir credenciales reales).


