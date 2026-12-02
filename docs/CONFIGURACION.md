# Configuración de ejecución (sin secretos)

## Base de datos remota (PostgreSQL / Supabase)
Configurar en `src/main/resources/application.properties`:
- `db.host`, `db.port`, `db.name`, `db.username`, `db.password`
- `db.password=${DB_PASS}` resuelve automáticamente la variable de entorno `DB_PASS`.

## SMTP (Gmail, Brevo u otro)
- `smtp.host`, `smtp.port`, `smtp.username`, `smtp.password`, `smtp.from.address`, `smtp.from.name`
- `smtp.password=${SMTP_PASS}` resuelve automáticamente la variable de entorno `SMTP_PASS`.

## Pasos
1. Ejecutar `src/main/resources/schema.sql` y `src/main/resources/data.sql` en el SQL Editor de Supabase.
2. Definir `DB_PASS` y `SMTP_PASS` en el entorno (o colocar las claves localmente sin subirlas al repo).
3. Compilar: `mvn -q -DskipTests package`
4. Ejecutar: `mvn -q exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main`

## Seguridad y fallos
- No subir contraseñas reales ni incluirlas en reportes/correos.
- Si falla la BD remota al iniciar o durante una operación, la app informa el fallo, permanece en el menú y reintenta en la siguiente consulta.
- Si falla el correo, se conserva el archivo exportado y se informa por separado.
