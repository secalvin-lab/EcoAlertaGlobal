# EcoAlertaGlobal — Observatorio de Extinción y Delitos Ambientales

Aplicación de escritorio en **Java 21 + JavaFX (FXML + CSS)** con persistencia en **MySQL (JDBC)** bajo arquitectura en capas (**Modelo – Persistencia DAO/Repository – Controlador**).

## Requisitos previos
- **Java JDK 21** y **Maven**
- **MySQL** (XAMPP) corriendo en `localhost:3306`

## Configuración de Base de Datos
1. Iniciar **Apache** y **MySQL** en XAMPP.
2. Importar `database/ecoalerta_db.sql` en **phpMyAdmin**.
3. Credenciales por defecto en `ConexionBD.java`: usuario `root`, contraseña `""`.

## Ejecución
Ejecutar la clase `cl.ecoalerta.ecoalertaglobal.Launcher` desde IntelliJ IDEA.

## Funcionalidades
- CRUD de casos (`Tráfico y Caza Furtiva`, `Deforestación y Extracción`, `Patrulla de Fiscalización`) e inspectores (`+ Nuevo`).
- Validaciones de bitácora (C5), cálculo polimórfico de costos (C2), avance secuencial de estado (C6) y límites R2/R3.
- Búsqueda en tiempo real, filtro por tipo y diagrama MER en `database/MER_EcoAlertaGlobal.png`.