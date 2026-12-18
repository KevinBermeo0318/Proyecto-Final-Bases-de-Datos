# Sistema de Gestión — Centro Médico "Salud Vital"

Aplicación de escritorio desarrollada en **Java Swing** con conexión **JDBC directa a MySQL**, diseñada para la gestión integral de pacientes, citas médicas, facturación y reportes operativos del Centro Médico "Salud Vital".

![Logo del Centro Médico Salud Vital](assets/logo_salud_vital.jpeg)

## Información Académica

| Campo | Detalle |
| :--- | :--- |
| **Institución** | Universidad del Valle — Sede Tuluá |
| **Asignatura** | Bases de Datos |
| **Periodo** | Agosto – Diciembre de 2026 |
| **Estudiante** | Kevin Smith Bermeo Rico (`202477363`) |

---

## Cumplimiento Técnico y Arquitectura

En estricto cumplimiento con la especificación del proyecto final del curso:
- **Sin ORMs ni frameworks de abstracción:** Toda la persistencia se realiza mediante **JDBC nativo** (`mysql-connector-j-8.4.0.jar`).
- **SQL Escrito a Mano:** Los scripts DDL y DML, así como las consultas de la aplicación, están implementados en SQL estándar utilizando **sentencias preparadas (`PreparedStatement`)** para garantizar la seguridad contra inyección SQL.
- **Integridad de Datos:** El modelo relacional está normalizado hasta la Tercera Forma Normal (**3FN**).

### Stack Tecnológico
- **Lenguaje / UI:** Java 21 & Java Swing
- **Base de Datos:** MySQL 8.4
- **Entorno:** Docker Desktop (contenedor local)

---

## Estructura del Proyecto

```text
├── assets/          # Recursos gráficos (logo institucional)
├── bin/             # Archivos compilados (.class)
├── lib/             # Dependencias externas (mysql-connector-j-8.4.0.jar)
├── sql/             # Scripts DDL/DML escritos a mano (ej. base.sql)
├── src/             # Código fuente Java
│   ├── config/      # Configuración de conexión (DatabaseConfig.java)
│   └── ui/          # Interfaces gráficas (MainWindow.java)
└── compilar_y_ejecutar.bat
```

---

## Funcionalidades Principales

### Perfil Recepcionista
- **Gestión de Pacientes:** Registro y consulta con validación de identificaciones únicas y detección de posibles homónimos/duplicados.
- **Agendamiento de Citas:** Asignación por especialidad y médico disponible, evitando cruces de horario para el mismo paciente y manteniendo orden cronológico.
- **Atención:** Registro de llegada del paciente (cambio de estado a *"en curso"*) y atención de turnos sin cita previa.
- **Facturación y Cartera:** Cálculo de costos según tipo de consulta/convenio, adición de servicios extra y generación de facturas (con registro automático de deuda si queda pendiente).

### Perfil Administrador y Dirección
- **Parametrización:** Gestión de costos por tipo de consulta y definición de descuentos para convenios empresariales.
- **Reportes e Indicadores:** Listado de servicios/especialidades, historial de citas por paciente, consolidado mensual de ingresos y estadísticas de ocupación médica.

> **Nota sobre eliminación de registros:** Por integridad de auditoría, la interfaz permite identificar posibles duplicados pero no los elimina automáticamente. El borrado persistente debe ejecutarse mediante sentencias DML directas sustentadas por el equipo.

---

## Guía de Instalación y Ejecución

### 1. Requisitos previos
- **JDK 21** instalado y configurado en el `PATH` (o mediante la variable `JDK_HOME`).
- **Docker Desktop** activo.
- Controlador `mysql-connector-j-8.4.0.jar` ubicado en la carpeta `lib/`.

### 2. Configuración de Base de Datos (Docker)
Ejecutar en PowerShell para levantar el motor MySQL en `localhost:3306`:

- **Primera vez (crear contenedor):**
  ```powershell
  docker run -d --name salud-vital-mysql -e MYSQL_ALLOW_EMPTY_PASSWORD=yes -p 3306:3306 mysql:8.4
  ```
- **Siguientes sesiones (iniciar contenedor):**
  ```powershell
  docker start salud-vital-mysql
  ```

> *Advertencia:* La contraseña vacía para `root` es exclusiva para este entorno local académico. Además, ejecutar `sql/base.sql` elimina y recrea el esquema `salud_vital`, borrando cualquier dato previo.

### 3. Compilar y Ejecutar

- **Opción A — Script automático (Recomendado en Windows):**
  Hacer doble clic en `compilar_y_ejecutar.bat`, o ejecutar desde terminal:
  ```powershell
  .\compilar_y_ejecutar.bat compile-only # Solo compilar
  ```

- **Opción B — Visual Studio Code:**
  Abrir la carpeta raíz del proyecto, ir a **Run and Debug** y lanzar la configuración **Centro Médico Salud Vital**.

- **Opción C — Compilación manual (PowerShell):**
  ```powershell
  $fuentes = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object FullName
  & "$env:JDK_HOME\bin\javac.exe" -encoding UTF-8 -cp ".\lib\*" -d ".\bin" $fuentes
  & "$env:JDK_HOME\bin\java.exe" -cp ".\bin;.\lib\*" ui.MainWindow
  ```

---

## Credenciales de Prueba Local

Una vez cargado el script `sql/base.sql` (el cual incluye médicos, pacientes y catálogos de ejemplo), puedes acceder con:

| Rol | Usuario | Contraseña |
| :--- | :--- | :--- |
| **Administrador** | `admin` | `admin123` |
| **Recepcionista** | `recepcion` | `recep123` |