# Centro Médico Salud Vital

Aplicación de escritorio para apoyar la gestión de pacientes, citas médicas, costos y reportes del Centro Médico Salud Vital. Desarrollada en Java Swing con conexión JDBC directa a MySQL.

![Logo del Centro Médico Salud Vital](assets/logo_salud_vital.jpeg)

## Información académica

| Campo | Información |
|---|---|
| Institución | Universidad del Valle — Sede Tuluá |
| Estudiante | Kevin Smith Bermeo Rico |
| Código estudiantil | 202477363 |
| Asignatura | Base de Datos |
| Periodo académico | Agosto–Diciembre de 2026 |

## Tecnologías

- Java 21 y Java Swing
- MySQL 8.4
- JDBC con MySQL Connector/J
- Docker Desktop para ejecutar MySQL localmente

## Requisitos previos

1. Instalar JDK 21 y Docker Desktop.
2. Confirmar que el controlador `mysql-connector-j-8.4.0.jar` esté en `lib/`.
3. Iniciar Docker Desktop.
4. Si el contenedor ya existe pero está detenido, abrir PowerShell y ejecutar:

   ```powershell
   docker start salud-vital-mysql
   ```

   MySQL debe estar disponible en `localhost:3306`.

### Crear el contenedor por primera vez

Solo si todavía no existe `salud-vital-mysql`, ejecutar:

```powershell
docker run -d --name salud-vital-mysql -e MYSQL_ALLOW_EMPTY_PASSWORD=yes -p 3306:3306 mysql:8.4
```

La contraseña vacía de `root` es únicamente para este entorno local de demostración; no debe usarse en un servidor real.

## Compilar y ejecutar

### Opción recomendada: archivo `.bat`

Desde el explorador, hacer doble clic en `compilar_y_ejecutar.bat`. El archivo compila los fuentes Java y luego inicia `ui.MainWindow`.

Para compilar sin abrir la aplicación, ejecutarlo desde PowerShell así:

```powershell
.\compilar_y_ejecutar.bat compile-only
```

Si JDK 21 está instalado en otra ruta, definir la variable de entorno `JDK_HOME` con la carpeta de instalación del JDK y volver a ejecutar el archivo.

### Desde Visual Studio Code

1. Abrir la carpeta `SistemaInventario`.
2. Seleccionar **Run and Debug**.
3. Ejecutar **Centro Médico Salud Vital**.

### Compilación manual en PowerShell

Ejecutar desde la carpeta del proyecto:

```powershell
$fuentes = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object FullName
& "$env:JDK_HOME\bin\javac.exe" -encoding UTF-8 -cp ".\lib\*" -d ".\bin" $fuentes
& "$env:JDK_HOME\bin\java.exe" -cp ".\bin;.\lib\*" ui.MainWindow
```

## Base de datos

La aplicación se conecta a `salud_vital` en `localhost:3306`. La configuración de conexión está en `src/config/DatabaseConfig.java`.

> **Precaución:** `sql/base.sql` elimina y vuelve a crear la base de datos. Ejecutarlo de nuevo borra los registros actuales. Úsalo solo cuando se quiera reiniciar la base desde cero.

## Accesos locales de demostración

- Administrador: `admin` / `admin123`
- Recepcionista: `recepcion` / `recep123`

## Médicos de ejemplo

| Registro | Médico | Especialidad |
|---|---|---|
| `RM-1001` | Laura Sandoval | Medicina General |
| `RM-1002` | Carlos Rojas | Cardiología |
| `RM-1003` | Maria Perez | Odontología |
| `RM-1004` | Andres Diaz | Urgencias |

## Datos ficticios de demostración

| Identificación | Nombre | Tipo |
|---|---|---|
| `DEMO-1001` | Ana Montoya | Particular |
| `DEMO-1002` | Juan Pardo | Convenio empresarial |
| `DEMO-1003` | Sara Lopez | Afiliado |
| `DEMO-1004` | Diego Cardenas | Afiliado |
| `DEMO-1005` | Valentina Ruiz | Convenio empresarial |
| `DEMO-1006` | Mateo Castillo | Particular |
| `DEMO-1007` | Camila Torres | Afiliado |
| `DEMO-1008` | Sofia Mendoza | Convenio empresarial |
| `DEMO-1009` | Carlos Fuentes | Particular |
| `DEMO-1010` | Lucia Herrera | Afiliado |

## Funcionalidades

- Registro y consulta de pacientes.
- Prevención de identificaciones repetidas y mensajes claros al validar registros.
- Revisión de posibles pacientes con el mismo nombre y citas repetidas.
- Consulta de médicos por especialidad y selección de su registro.
- Agendamiento de citas sin duplicar la hora de un paciente y orden cronológico en pantalla.
- Registro de llegada.
- Consulta de costos y aplicación de descuentos.
- Administración de costos y descuentos.
- Generación de factura y registro de deuda.
- Reportes de citas, servicios, especialidades y estadísticas.

La aplicación permite revisar posibles duplicados, pero no incluye una acción para borrarlos. La eliminación persistente requiere sentencias DML, que el equipo debe redactar y sustentar según la guía del curso. Los nombres coincidentes se muestran como candidatos para que el equipo verifique la identificación y no elimine personas distintas por error.

