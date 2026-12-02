# GuÃ­a para entender lo implementado

Esta guÃ­a resume quÃ© se hizo en el proyecto para cumplir el examen: consultas CEA, BD remota, exportaciÃ³n con Strategy y notificaciÃ³n por correo, manteniendo la arquitectura hexagonal.

## 1. Contexto del proyecto

- Proyecto base: `users-management-desktop` con Java 17, Maven, arquitectura hexagonal y DDD.
- Ya existÃ­an casos de uso de `User` y `Nino` por consola.
- Se agregÃ³ la funcionalidad de examen sin convertir la app en REST: todo se ejecuta desde el menÃº de consola.

## 2. QuÃ© se agregÃ³

### Base de datos / CEA

- Se mantuvo la entidad CEA `Nino`.
- Se agregÃ³ la tabla `seguimientos` para permitir consultas con cruce entre tablas.
- Scripts:
  - `src/main/resources/schema.sql`: DDL.
  - `src/main/resources/data.sql`: DML con datos de prueba.

### Consultas CEA

Se implementaron 5 consultas accesibles desde la opciÃ³n `12. CEA reports (queries/export/email)`:

| CÃ³digo | Consulta | Filtros | Tipo | Resultado esperado con `data.sql` |
|---|---|---|---|---|
| Q1 | NiÃ±os activos | Ninguno | Filtro simple | 1001 Ana, 1003 Maria, 1005 Sofia |
| Q2 | NiÃ±os egresados por rango de fechas | `from`, `to` | Parametrizada | 2024-01-01 a 2024-12-31 => 1002 Luis |
| Q3 | Seguimientos por niÃ±o | `identityNumber` | JOIN | 1001 => 2 seguimientos |
| Q4 | NiÃ±os atendidos por profesional | `professional` | JOIN + agregaciÃ³n | Dra. Ruiz => Ana(2), Maria(1), Sofia(1) |
| Q5 | Resumen de admisiones por aÃ±o | Ninguno | AgregaciÃ³n | 2023:2(1,1), 2024:2(1,1), 2025:1(1,0) |

Las consultas usan SQL con JDBC y `PreparedStatement` para valores ingresados por usuario.

### ExportaciÃ³n

Se implementÃ³ el patrÃ³n Strategy:

- Contrato comÃºn: `ReportExporterPort`.
- Implementaciones: JSON, XLSX, PDF, CSV.
- Servicio de aplicaciÃ³n selecciona el exportador por formato.

### NotificaciÃ³n por correo

- Se reutiliza `EmailSenderPort` y `JavaMailEmailSenderAdapter`.
- Se agregÃ³ un adaptador de notificaciÃ³n de reportes que envÃ­a: nombre de consulta, fecha, formato y cantidad de registros.
- Si falla el correo, se conserva el archivo exportado y se informa el error de notificaciÃ³n por separado.

## 3. Mapa de arquitectura

### Capa de aplicaciÃ³n

**Puertos de entrada**

- `application/port/in/report/ExecuteNinoReportUseCase.java`

**Puertos de salida**

- `application/port/out/report/NinoReportQueryPort.java`
- `application/port/out/report/ReportExporterPort.java`
- `application/port/out/report/ReportNotificationPort.java`

**Servicios / DTOs**

- `application/service/report/ExecuteNinoReportService.java`
- `application/service/report/ReportExportService.java`
- `application/service/report/ReportNotificationService.java`
- `application/service/dto/report/ReportResult.java`
- `application/service/dto/report/ReportColumn.java`
- `application/service/dto/report/ReportExportRequest.java`
- `application/service/dto/report/ReportExportResponse.java`
- `application/service/dto/report/ReportNotificationRequest.java`

### Capa de infraestructura

**Persistencia JDBC**

- `infrastructure/adapter/persistence/report/NinoReportQueryPostgresAdapter.java`

**Exportadores Strategy**

- `infrastructure/adapter/export/JsonReportExporterAdapter.java`
- `infrastructure/adapter/export/XlsxReportExporterAdapter.java`
- `infrastructure/adapter/export/PdfReportExporterAdapter.java`
- `infrastructure/adapter/export/CsvReportExporterAdapter.java`

**Correo**

- `infrastructure/adapter/email/EmailReportNotificationAdapter.java`
- Reutiliza: `infrastructure/adapter/email/JavaMailEmailSenderAdapter.java`

**Consola / entrada**

- `infrastructure/entrypoint/desktop/cli/menu/MenuOption.java`
- `infrastructure/entrypoint/desktop/cli/handler/report/ReportsMenuHandler.java`
- `infrastructure/entrypoint/desktop/cli/io/ReportResponsePrinter.java`
- `infrastructure/entrypoint/desktop/controller/ReportController.java`
- `infrastructure/entrypoint/desktop/cli/UserManagementCli.java`
- `infrastructure/config/DependencyContainer.java`
- `Main.java`

## 4. Flujo de ejecuciÃ³n

### Flujo de consulta

1. El usuario elige `12` en el menÃº principal.
2. `UserManagementCli` delega a `ReportsMenuHandler`.
3. El handler pide filtros si la consulta los necesita.
4. El handler llama a `ReportController`.
5. `ReportController` llama a `ExecuteNinoReportUseCase`.
6. `ExecuteNinoReportService` valida filtros bÃ¡sicos y delega a `NinoReportQueryPort`.
7. `NinoReportQueryPostgresAdapter` ejecuta SQL con JDBC + `PreparedStatement`.
8. El resultado vuelve como `ReportResult` y se imprime en consola.

### Flujo de exportaciÃ³n

1. DespuÃ©s de mostrar la consulta, el handler pregunta si se desea exportar.
2. El usuario elige formato: `json`, `xlsx`, `pdf` o `csv`.
3. `ReportController` llama a `ReportExportService`.
4. `ReportExportService` selecciona el `ReportExporterPort` correcto (Strategy).
5. El adaptador genera el archivo en la ruta indicada.

### Flujo de notificaciÃ³n

1. Si la exportaciÃ³n fue exitosa, el handler pregunta si desea enviar correo.
2. `ReportController` crea `ReportNotificationRequest`.
3. `ReportNotificationService` valida destinatario y llama a `ReportNotificationPort`.
4. `EmailReportNotificationAdapter` construye el mensaje y usa `EmailSenderPort`.
5. `JavaMailEmailSenderAdapter` envÃ­a por SMTP.
6. Si falla el correo, se captura la excepciÃ³n, se conserva el archivo exportado y se muestra el error.

## 5. Por quÃ© cumple el examen

- **5 consultas CEA**: Q1-Q5 implementadas y documentadas.
- **Filtros parametrizados**: Q2, Q3, Q4.
- **Cruce entre tablas**: Q3 y Q4 usan `JOIN` entre `ninos` y `seguimientos`.
- **AgregaciÃ³n**: Q4 (`COUNT`, `MAX`) y Q5 (`GROUP BY EXTRACT(YEAR ...)`, `SUM/COUNT`).
- **SQL + JDBC sin ORM**: `PreparedStatement` en adaptador JDBC (PostgreSQL/Supabase).
- **BD externa**: configurable por `application.properties` y variables de entorno `${DB_PASS}` / `${SMTP_PASS}`; scripts DDL/DML incluidos.
- **Modelos**: DER en `docs/der-cea.puml` y modelo relacional en `docs/modelo-relacional-cea.puml`.
- **Strategy**: `ReportExporterPort` + exportadores por formato.
- **Correo externo SMTP**: reutiliza `EmailSenderPort`/JavaMail, configurable para Gmail, Brevo u otro proveedor.
- **Manejo de fallos**: errores de BD al iniciar o en consulta, exportaciÃ³n o notificaciÃ³n se capturan y la app permanece en el menÃº.

## 6. CÃ³mo probar rÃ¡pidamente

1. Configura `application.properties` con BD y SMTP de prueba.
2. Ejecuta `schema.sql` y `data.sql`.
3. Compila:
   ```powershell
   & 'C:\Users\Songu\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd' -q -DskipTests package
   ```
4. Ejecuta `com.jcaa.usersmanagement.Main`.
5. Entra a opciÃ³n `12`.
6. Ejecuta Q1-Q5.
7. Exporta una consulta a JSON, XLSX y PDF.
8. EnvÃ­a notificaciÃ³n.
9. Prueba un fallo (BD apagada o SMTP invÃ¡lido) y verifica que la app lo reporta sin cerrarse abruptamente.

## 7. Puntos a revisar antes de entregar

- Confirmar que los enunciados/nÃºmeros Q1-Q5 coincidan con el listado oficial de tu CEA.
- Agregar DER y modelo relacional en `docs/` o referenciar su ubicaciÃ³n real.
- Configurar BD remota real y ejecutar scripts allÃ­.
- No subir credenciales reales.
- Grabar video mostrando consultas, exportaciÃ³n, correo y manejo de fallos.

