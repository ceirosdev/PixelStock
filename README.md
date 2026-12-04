# PixelStock

Aplicación de escritorio para la gestión de inventario, ventas y devoluciones de una tienda de videojuegos, desarrollada en Java con JavaFX.

## 1. Descripción del proyecto

PixelStock permite gestionar un almacén de videojuegos físicos, accesorios y códigos digitales. La aplicación permite registrar productos, reponer existencias, consultar el inventario, realizar ventas con varios artículos, tramitar devoluciones parciales y consultar el historial de movimientos y tickets.

El proyecto se ha desarrollado a partir del enunciado de la práctica PixelStock, adaptando la aplicación de consola solicitada originalmente a una interfaz gráfica con JavaFX.

## 2. Tecnologías utilizadas

- **Lenguaje:** Java 26.
- **Interfaz gráfica:** JavaFX 26.0.2.
- **Gestión del proyecto:** Gradle 9.9.3.
- **Entorno de desarrollo:** IntelliJ IDEA.
- **Persistencia:** serialización de objetos Java.
- **Pruebas:** JUnit Jupiter 5.12.1.

## 3. Requisitos previos

Para compilar y ejecutar el proyecto se necesita:

- JDK 26.
- El repositorio del proyecto.
- Una conexión a Internet durante la primera compilación, si Gradle necesita descargar dependencias.

El proyecto incluye el Gradle Wrapper, por lo que no es necesario instalar Gradle manualmente.

## 4. Instalación y ejecución

### Clonar el repositorio

```bash
git clone https://github.com/ceirosdev/PixelStock.git
```

### Entrar en la carpeta del proyecto

```bash
cd PixelStock
```

### Compilar

En Windows:

```powershell
.\gradlew clean build
```

### Ejecutar

En Windows:

```powershell
.\gradlew run
```

### Importar en IntelliJ IDEA

1. Abrir IntelliJ IDEA.
2. Seleccionar **Open**.
3. Elegir la carpeta raíz del proyecto.
4. Esperar a que IntelliJ importe y sincronice Gradle.
5. Comprobar que está seleccionado un JDK compatible con la configuración del proyecto.

## 5. Funcionalidades

### Productos e inventario

La aplicación permite:

- Registrar videojuegos físicos, accesorios y códigos digitales.
- Validar y normalizar los SKU.
- Consultar productos.
- Listar el catálogo ordenado por SKU.
- Reponer existencias.
- Consultar productos con stock bajo.
- Consultar el stock disponible de cada producto.

El stock inicial de un producto nuevo es cero. Se considera que un producto tiene stock bajo cuando sus existencias son menores o iguales que su umbral.

### Ventas

La aplicación permite:

- Crear un borrador de venta.
- Añadir varios productos a una misma venta.
- Acumular las unidades cuando se añade varias veces el mismo SKU.
- Consultar el importe total antes de confirmar.
- Validar las existencias de todos los productos antes de aplicar la venta.
- Generar tickets numerados consecutivamente.
- Registrar un movimiento de salida por cada producto vendido.

Si una venta no puede realizarse por falta de existencias, no se descuenta stock ni se genera un ticket.

### Devoluciones

Se admiten devoluciones parciales de acuerdo con las condiciones de cada producto:

- **Videojuegos físicos:** se aceptan si están precintados.
- **Accesorios:** se aceptan si están sin usar.
- **Códigos digitales:** no admiten devoluciones.

El reembolso se calcula utilizando el precio unitario histórico registrado en el ticket original.

### Consulta de tickets y movimientos

La aplicación permite:

- Buscar tickets por su número.
- Consultar las líneas de cada ticket.
- Consultar el importe original, el importe reembolsado y el total neto.
- Consultar movimientos de inventario por SKU.
- Diferenciar entradas, salidas y devoluciones.
- Consultar el stock resultante de cada movimiento.

Las tablas de Inventario, Ventas y Movimientos incorporan paginación para facilitar la consulta de los registros.

### Página de inicio

La pantalla principal muestra información resumida del almacén:

- Número de productos registrados.
- Número de productos con stock bajo.
- Número de ventas.
- Actividad reciente del inventario.

## 6. Diseño y arquitectura

El proyecto separa la interfaz gráfica, la lógica de negocio, el modelo de datos y la persistencia.

### Estructura de paquetes

```text
src/main/java/org/ceirosdev/pixelstock/
│
├── controlador/
│   ├── ConsultarTicketsController.java
│   ├── DevolucionesController.java
│   ├── InicioController.java
│   ├── InventarioController.java
│   ├── MovimientosController.java
│   ├── NuevaVentaController.java
│   ├── PrincipalController.java
│   ├── ProductosController.java
│   └── VentasController.java
│
├── modelo/
│   ├── movimiento/
│   │   ├── Movimiento.java
│   │   └── TipoMovimiento.java
│   │
│   ├── producto/
│   │   ├── Accesorio.java
│   │   ├── CodigoDigital.java
│   │   ├── Devolvible.java
│   │   ├── Producto.java
│   │   └── VideojuegoFisico.java
│   │
│   ├── venta/
│   │   ├── LineaVenta.java
│   │   └── Ticket.java
│   │
│   ├── Inventario.java
│   └── Tienda.java
│
├── repositorio/
│   ├── RepositorioEstado.java
│   └── RepositorioFichero.java
│
├── servicio/
│   ├── ServicioInventario.java
│   └── ServicioVentas.java
│
├── Launcher.java
├── PixelStockApplication.java
└── module-info.java
```

Los recursos gráficos se encuentran en:

```text
src/main/resources/org/ceirosdev/pixelstock/
│
├── css/
│   └── estilos.css
│
└── vista/
    ├── componentes/
    │   ├── header.fxml
    │   └── sidebar.fxml
    │
    ├── paginas/
    │   ├── devoluciones-view.fxml
    │   ├── inicio-view.fxml
    │   ├── inventario-view.fxml
    │   ├── movimientos-view.fxml
    │   ├── productos-view.fxml
    │   ├── ventas-view.fxml
    │   │
    │   └── ventas/
    │       ├── nueva-venta.fxml
    │       └── consultar-tickets.fxml
    │
    └── principal-view.fxml
```

### Responsabilidades principales

| Elemento | Responsabilidad |
|---|---|
| `Producto` | Clase abstracta que contiene los datos y operaciones comunes de los productos. |
| `VideojuegoFisico` | Representa un videojuego físico y aplica su política de devolución. |
| `Accesorio` | Representa un accesorio y aplica su política de devolución. |
| `CodigoDigital` | Representa un código digital, que no admite devoluciones. |
| `Devolvible` | Interfaz que define la comprobación de las condiciones de devolución. |
| `Inventario` | Gestiona el catálogo de productos mediante su SKU. |
| `LineaVenta` | Representa una línea de ticket y controla las unidades devueltas. |
| `Ticket` | Contiene las líneas de una venta y calcula sus importes. |
| `Movimiento` | Registra entradas, salidas y devoluciones de existencias. |
| `Tienda` | Coordina las operaciones de venta, devolución e inventario. |
| `ServicioInventario` | Proporciona las operaciones de consulta y gestión del inventario a la interfaz. |
| `ServicioVentas` | Proporciona las operaciones de venta, consulta de tickets y devolución. |
| `RepositorioEstado` | Define las operaciones de carga y guardado del estado. |
| `RepositorioFichero` | Implementa la persistencia del estado en un fichero. |
| Controladores JavaFX | Gestionan los eventos de la interfaz y conectan las vistas con los servicios. |

### Diagrama de clases

```mermaid
classDiagram
    class Producto {
        <<abstract>>
        -String sku
        -String nombre
        -BigDecimal precio
        -int stock
        -int umbral
        +reponerStock(int)
        +retirarStock(int)
        +tieneStockBajo()
        +detalle()* 
    }

    class VideojuegoFisico {
        -String plataforma
        +aceptaDevolucion(boolean, boolean)
        +detalle()
    }

    class Accesorio {
        -String compatibilidad
        +aceptaDevolucion(boolean, boolean)
        +detalle()
    }

    class CodigoDigital {
        -String plataformaCanje
        +detalle()
    }

    class Devolvible {
        <<interface>>
        +aceptaDevolucion(boolean, boolean)
    }

    class Inventario {
        -Map productos
        +registrarProducto(Producto)
        +buscarProducto(String)
        +reponerStock(String, int)
        +listarProductos()
        +listarStockBajo()
    }

    class LineaVenta {
        -String sku
        -String nombre
        -int unidades
        -BigDecimal precioUnitario
        -int unidadesDevueltas
        +registrarDevolucion(int)
        +getUnidadesPendientes()
        +getSubtotal()
        +getImporteReembolsado()
    }

    class Ticket {
        -String numero
        -LocalDateTime fechaHora
        -List lineas
        +getTotalOriginal()
        +getTotalReembolsado()
        +getTotalNeto()
    }

    class Movimiento {
        -LocalDateTime fechaHora
        -String sku
        -TipoMovimiento tipo
        -int cantidad
        -int stockResultante
        -String referenciaTicket
    }

    class TipoMovimiento {
        <<enumeration>>
        ENTRADA
        SALIDA
        DEVOLUCION
    }

    class Tienda {
        -Inventario inventario
        -List tickets
        -List movimientos
        -int siguienteNumeroTicket
        +registrarProducto(Producto)
        +reponerStock(String, int)
        +vender(List)
        +devolver(String, String, int, boolean, boolean)
    }

    class RepositorioEstado {
        <<interface>>
        +guardar(Tienda)
        +cargar()
        +existeArchivo()
    }

    class RepositorioFichero {
        -Path ruta
        +guardar(Tienda)
        +cargar()
        +existeArchivo()
    }

    Producto <|-- VideojuegoFisico
    Producto <|-- Accesorio
    Producto <|-- CodigoDigital

    Devolvible <|.. VideojuegoFisico
    Devolvible <|.. Accesorio

    Inventario o-- Producto
    Ticket *-- LineaVenta
    Tienda *-- Inventario
    Tienda o-- Ticket
    Tienda o-- Movimiento
    Movimiento --> TipoMovimiento
    RepositorioEstado <|.. RepositorioFichero
    Tienda ..> RepositorioEstado
```

## 7. Persistencia de datos

La aplicación utiliza serialización de objetos Java para conservar el estado completo de la tienda.

El fichero de datos se guarda en:

```text
datos/pixelstock.dat
```

Se almacenan:

- Productos y sus existencias.
- Umbrales de stock.
- Tickets y sus líneas.
- Unidades devueltas.
- Movimientos del inventario.
- Siguiente número de ticket.

La persistencia se implementa mediante:

- `RepositorioEstado`: interfaz que define las operaciones de persistencia.
- `RepositorioFichero`: implementación basada en ficheros.

El guardado utiliza un fichero temporal en el mismo directorio y después sustituye el fichero definitivo, evitando reemplazarlo antes de completar la escritura.

Al iniciar la aplicación:

- Si no existe un fichero de datos, se inicia un inventario vacío.
- Si la carga se realiza correctamente, se recupera el estado anterior.
- Si el fichero existe, pero no puede cargarse, se muestra un error y no se inicia la aplicación con datos incompletos.

Al cerrar correctamente la aplicación se guardan los datos.

**Importante:** la carpeta `datos/` está excluida de Git mediante `.gitignore`. Por tanto, al clonar el repositorio en otro equipo, la aplicación comenzará sin datos guardados. Los productos de prueba deben registrarse de nuevo o debe proporcionarse un fichero de datos válido.

## 8. Validaciones y reglas de negocio

Entre las validaciones implementadas se encuentran:

- SKU de entre 3 y 12 caracteres, compuesto por letras mayúsculas, números y guiones.
- Normalización del SKU mediante eliminación de espacios exteriores y conversión a mayúsculas.
- Nombre y datos propios del producto obligatorios.
- Precio positivo con un máximo de dos decimales.
- Umbral de stock mayor o igual que cero.
- Cantidades de reposición, venta y devolución enteras y positivas.
- Control de desbordamiento al incrementar existencias.
- Validación del stock de todas las líneas antes de confirmar una venta.
- Control de unidades pendientes de devolución.
- Aplicación de las condiciones de devolución específicas de cada categoría.

## 9. Pruebas realizadas

Se realizaron las pruebas funcionales correspondientes a los casos del enunciado.

Los productos utilizados como datos de prueba fueron:

| SKU | Producto | Precio | Stock inicial | Umbral |
|---|---|---:|---:|---:|
| VG-101 | Circuito Lunar | 39,90 € | 5 | 3 |
| AC-210 | Mando Neo | 24,50 € | 4 | 3 |
| CD-055 | Pase Nebulosa | 15,00 € | 2 | 1 |

### Resumen de los casos

| Caso | Prueba | Resultado comprobado |
|---:|---|---|
| 1 | Registrar un SKU duplicado con distinta combinación de mayúsculas. | Rechazo del producto duplicado. |
| 2 | Reponer cero, una cantidad negativa o texto. | Rechazo de la cantidad inválida. |
| 3 | Vender 2 unidades de VG-101 y 1 de AC-210. | Ticket V0001 por 104,30 €. |
| 4 | Devolver 1 VG-101 precintado de V0001. | Reembolso de 39,90 € y reposición de stock. |
| 5 | Intentar devolver más unidades de las pendientes. | Devolución rechazada. |
| 6 | Intentar vender una cantidad superior al stock disponible en una de las líneas. | Venta completa rechazada, sin descontar existencias. |
| 7 | Añadir varias veces el mismo SKU al borrador, superando después el stock disponible. | Cantidades acumuladas y venta rechazada al revisar. |
| 8 | Consultar productos con stock bajo. | Se muestra AC-210 con 3 unidades. |
| 9 | Vender un código digital e intentar devolverlo. | Venta V0002 por 15,00 € y devolución rechazada. |
| 10 | Guardar, cerrar y volver a abrir la aplicación. | Recuperación de productos, existencias y tickets. |
| 11 | Comprar 1 unidad de AC-210 y confirmar. | Ticket V0003 por 24,50 €. |
| 12 | Intentar devolver el accesorio usado. | Devolución rechazada. |
| 13 | Arrancar con un fichero de datos truncado. | Se muestra el error de carga; posteriormente se restauró la copia de seguridad y se comprobó que la aplicación recuperaba los datos. |

En el caso 13 se comprobó el rechazo de la carga dañada. Después del intento de carga, el hash SHA-256 del fichero principal coincidió con el de la copia dañada de 20 bytes, por lo que se verificó que la aplicación no modificó el fichero. Finalmente, se restauró la copia válida y se comprobó que recuperó su hash SHA-256 original.

### Evidencias

### Evidencia 1. Inventario de productos

La siguiente captura muestra los productos registrados y sus existencias actuales.

![Inventario de productos](docs/evidencias/01-inventario-productos.png)

### Evidencia 2. Venta correcta y ticket generado

Consulta del ticket V0001, correspondiente a la venta de dos unidades de VG-101 y una unidad de AC-210. Se muestra el detalle de las líneas y los importes de la operación.

![Venta correcta y consulta del ticket V0001](docs/evidencias/02-venta-correcta-ticket.png)
### Evidencia 3. Devolución parcial

Consulta del ticket `V0001` tras realizar una devolución parcial de una unidad del videojuego `VG-101` (Circuito Lunar). Se muestra la cantidad de unidades vendidas y devueltas, junto con el importe reembolsado y el total neto de la operación.

![Devolución parcial del ticket V0001](docs/evidencias/03-devolucion-parcial.png)

### Evidencia 4. Venta rechazada por falta de existencias

Se prepara una venta con una unidad de `AC-210` (Mando Neo) y cinco unidades de `VG-101` (Circuito Lunar). Al revisar el borrador, PixelStock detecta que no hay existencias suficientes de `VG-101` y cancela la venta completa, sin descontar stock ni generar un ticket.

![Venta rechazada por falta de existencias](docs/evidencias/04-venta-rechazada-stock.png)

### Evidencia 5. Comprobación del stock tras una venta rechazada

Consulta del inventario después de rechazar una venta por falta de existencias. Se comprueba que la operación no descontó unidades de los productos afectados: `VG-101` (Circuito Lunar) conserva 4 unidades y `AC-210` (Mando Neo) conserva 3 unidades en el momento de la prueba.

![Stock conservado tras una venta rechazada](docs/evidencias/05-stock-tras-venta-rechazada.png)

### Evidencia 6. Acumulación de cantidades en el borrador de venta

Se añaden dos líneas del mismo producto (`VG-101`, Circuito Lunar): primero 3 unidades y después 2 unidades. PixelStock acumula ambas cantidades y comprueba el stock total solicitado. Como se necesitan 5 unidades y solo hay 4 disponibles, la venta se rechaza y no se confirma.

![Borrador con SKU repetido y venta rechazada](docs/evidencias/06-borrador-duplicados.png)

### Evidencia 7. Comprobación del stock tras rechazar un borrador

Consulta del inventario después de rechazar una venta que acumulaba 5 unidades de `VG-101` (Circuito Lunar), cuando solo había 4 disponibles. Se comprueba que la operación no modificó las existencias y que el producto conserva sus 4 unidades.

![Stock conservado tras rechazar el borrador de venta](docs/evidencias/07-stock-tras-borrador-rechazado.png)

### Evidencia 8. Consulta de productos con stock bajo

Consulta de los productos cuyas existencias son iguales o inferiores a su umbral mínimo. En el caso 8, el resultado muestra únicamente `AC-210` (Mando Neo), con 3 unidades en stock y un umbral de 3 unidades.

![Consulta de productos con stock bajo](docs/evidencias/08-stock-bajo.png)

### Evidencia 9. Venta de código digital y devolución rechazada

Consulta del ticket `V0002`, correspondiente a la venta de una unidad del código digital `CD-055` (Pase Nebulosa), por un importe de 15,00 €. A continuación, se intenta tramitar su devolución. La operación es rechazada porque los códigos digitales no admiten devoluciones.

![Devolución de código digital rechazada](docs/evidencias/09-devolucion-digital-rechazada.png)

### Evidencia 10. Persistencia y recuperación de datos

Comprobación de la persistencia de PixelStock. Se muestra la ubicación del fichero `datos/pixelstock.dat`, utilizado para almacenar el estado de la aplicación, junto con la aplicación en ejecución y el mensaje de confirmación «Datos recuperados.».

Esta prueba verifica que los datos guardados pueden recuperarse correctamente al iniciar una nueva sesión.

![Persistencia y recuperación de datos de PixelStock](docs/evidencias/10-persistencia-recuperada.png)

### Evidencia 11. Venta de accesorio y generación del ticket V0003

Consulta del ticket `V0003`, generado tras la venta de una unidad del accesorio `AC-210` (Mando Neo). Se muestra el detalle de la operación, con un precio unitario y un importe total de 24,50 €. Tras la venta, el stock del accesorio queda en 2 unidades.

![Venta de accesorio y ticket V0003](docs/evidencias/11-venta-accesorio-v0003.png)

### Evidencia 12. Devolución rechazada de un accesorio usado

Se intenta devolver una unidad del accesorio `AC-210` (Mando Neo), correspondiente al ticket `V0003`, indicando que el producto ha sido usado. La aplicación rechaza la operación porque los accesorios solo admiten devoluciones cuando no han sido usados.

El stock permanece en 2 unidades y no se registra ningún movimiento de devolución.

![Devolución rechazada de un accesorio usado](docs/evidencias/12-devolucion-accesorio-usado-rechazada.png)

### Evidencia 13. Detección de un fichero de persistencia dañado

Se realiza una prueba de recuperación utilizando una copia truncada de 20 bytes del fichero de persistencia `pixelstock.dat`.

Al iniciar la aplicación, PixelStock detecta el problema y muestra el mensaje de error de persistencia, evitando cargar datos incorrectos.

Después del intento de carga, se comparan los hashes SHA-256 del fichero principal y de la copia dañada de 20 bytes. Ambos coinciden, lo que confirma que la aplicación no modificó el fichero durante la carga.

Finalmente, se restaura la copia de seguridad válida y se verifica que su hash SHA-256 vuelve a coincidir con el original:

`2BABE27FBEFFA9B55D8E1F07E329A020C49BAA4E448BE46CEEC857CE031E683C`

![Detección de fichero de persistencia dañado](docs/evidencias/13-carga-fichero-danado.png)

## 10. Control de versiones

El proyecto utiliza Git para el control de versiones.

El fichero `.gitignore` excluye los archivos generados por Gradle, la configuración local de IntelliJ IDEA y los datos locales de la aplicación.

Entre los elementos que no se versionan se encuentran:

- `.idea/`
- `.gradle/`
- `build/`
- `datos/`

## 11. Autoría

**Proyecto:** PixelStock  
**Tipo:** Aplicación de gestión de inventario y ventas  
**Lenguaje:** Java  
**Interfaz:** JavaFX
