# Sistema de Gestión de Pedidos y Entregas

## Documento del proyecto

**Asignatura:** Programación Orientada a Objetos  
**Modalidad:** Trabajo en equipo  
**Lenguaje:** Java 17+  
**Interfaz:** Consola  
**Persistencia:** En memoria

| Integrante | Responsabilidades principales |
|---|---|
| Joseph Contreras | Excepciones del negocio |
| Nicole Rodríguez | Modelo del dominio, modalidades de entrega y estados del pedido |
| Daniela Palma | Repositorio genérico, servicios y pruebas JUnit |
| Azael Charco | Interfaz de consola, integración de modalidades, diagrama y documento |

**Fecha:** diciembre de 2026

---

## 1. Introducción

Una empresa de comercialización y distribución necesita controlar los pedidos que recibe, los productos y cantidades que incluye cada uno, el costo total, la modalidad de entrega seleccionada y el estado en que se encuentra cada pedido. El proceso actual es poco estructurado y no permite aplicar de forma consistente las reglas del negocio.

Este proyecto implementa una aplicación de consola en Java que cubre el ciclo básico de un pedido: creación, incorporación y eliminación de productos, cálculo de subtotal y total, selección de la modalidad de entrega, confirmación, procesamiento, cancelación y consulta. Toda la información vive en memoria durante la ejecución; no se utiliza base de datos ni almacenamiento permanente.

El diseño separa el modelo del dominio, los servicios, el repositorio y la interfaz de consola, y aplica herencia, interfaces, genéricos, polimorfismo, excepciones propias y los patrones State y Strategy.

## 2. Objetivo y alcance

### 2.1 Objetivo general

Diseñar e implementar una aplicación orientada a objetos que permita gestionar el ciclo básico de creación, modificación, procesamiento y consulta de pedidos, aplicando las reglas del negocio y manteniendo una adecuada separación de responsabilidades.

### 2.2 Alcance

El sistema permite:

- registrar y consultar clientes;
- registrar y consultar productos;
- crear pedidos asociados a clientes existentes;
- agregar y eliminar productos de un pedido mientras su estado lo permita;
- calcular el subtotal de los productos y el costo de entrega;
- seleccionar entre retiro en establecimiento, entrega estándar y entrega express;
- confirmar, procesar y cancelar pedidos según las transiciones permitidas;
- consultar pedidos por identificador, por cliente, por estado o en su totalidad;
- informar los errores recuperables sin finalizar la aplicación.

Quedan fuera del alcance las bases de datos, el almacenamiento en archivos, la interfaz gráfica, la autenticación, los pagos reales, la facturación fiscal y las integraciones externas.

## 3. Requerimientos y trazabilidad

| Requerimiento | Historia de usuario | Implementación principal |
|---|---|---|
| FR-01 Registro de clientes | HU-01, HU-02 | `Cliente`, `ClienteService` |
| FR-02 Registro de productos | HU-03 | `Producto`, `ProductoService` |
| FR-03 Creación de pedidos | HU-04 | `PedidoService.crearPedido`, `EstadoCreado` |
| FR-04 Incorporación de productos | HU-05 | `Pedido.agregarProducto` |
| FR-05 Eliminación de productos | HU-06 | `Pedido.eliminarProducto` |
| FR-06 Cálculo del subtotal | HU-07 | `Pedido.getSubtotal`, `LineaPedido.getSubtotal` |
| FR-07 Modalidad de entrega | HU-08 | `ModalidadEntrega` y sus implementaciones |
| FR-08 Cálculo del total | HU-09 | `Pedido.getCostoEntrega`, `Pedido.getTotal` |
| FR-09 Confirmación | HU-10 | `EstadoCreado.confirmar` |
| FR-10 Procesamiento | HU-10 | `EstadoConfirmado.procesar` |
| FR-11 Cancelación | HU-11 | `EstadoCreado.cancelar` |
| FR-12 Consultas | HU-12 | `PedidoService.listar*` |

Los requerimientos no funcionales se cumplen así: Java como tecnología (NFR-01), consola como interfaz (NFR-02), `Map` en memoria (NFR-03), paquetes por responsabilidad (NFR-04), conceptos de orientación a objetos (NFR-05), extensibilidad mediante `ModalidadEntrega` (NFR-06), principios SOLID documentados (NFR-07), patrones State y Strategy (NFR-08), manejo controlado de errores (NFR-09) y nombres descriptivos sin concentrar la lógica en una sola clase (NFR-10).

## 4. Historias de usuario

### HU-01 — Registrar clientes

**Como** administrador de la empresa,  
**quiero** registrar clientes con un identificador único, nombre y teléfono,  
**para** poder asociarles pedidos y consultarlos posteriormente.

**Criterios de aceptación:**

- Un cliente con datos válidos se registra correctamente.
- No se permiten dos clientes con el mismo identificador.
- El nombre y el identificador no pueden estar vacíos.
- El cliente registrado puede consultarse de inmediato.

### HU-02 — Consultar clientes

**Como** administrador,  
**quiero** listar todos los clientes y buscar uno por su identificador,  
**para** verificar quiénes están registrados antes de crear un pedido.

**Criterios de aceptación:**

- Se muestra la lista completa de clientes registrados.
- La búsqueda por identificador devuelve el cliente correspondiente.
- Si el cliente no existe, se informa el error sin cerrar el programa.
- La consulta no modifica los datos almacenados.

### HU-03 — Registrar productos

**Como** administrador,  
**quiero** registrar productos con identificador, descripción y precio,  
**para** que puedan formar parte de los pedidos.

**Criterios de aceptación:**

- El identificador del producto es único.
- El precio debe ser mayor que cero.
- La descripción y el identificador no pueden estar vacíos.
- Un producto inválido no se incorpora al sistema.
- Los productos registrados pueden listarse y buscarse.

### HU-04 — Crear pedido

**Como** vendedor,  
**quiero** crear un pedido para un cliente registrado,  
**para** comenzar a cargar los productos que desea comprar.

**Criterios de aceptación:**

- No se crea un pedido para un cliente inexistente.
- Cada pedido recibe un identificador único generado por el sistema.
- El pedido nuevo comienza en estado `CREADO`.
- El pedido puede crearse vacío y no puede confirmarse mientras lo esté.

### HU-05 — Agregar productos al pedido

**Como** vendedor,  
**quiero** agregar un producto a un pedido indicando la cantidad,  
**para** reflejar lo que el cliente solicita.

**Criterios de aceptación:**

- El producto debe existir previamente.
- La cantidad debe ser mayor que cero.
- Un mismo producto no puede agregarse dos veces al mismo pedido.
- Solo se permiten modificaciones en estado `CREADO`.
- El subtotal y el total se actualizan al agregar el producto.

### HU-06 — Eliminar productos del pedido

**Como** vendedor,  
**quiero** retirar un producto de un pedido,  
**para** corregir la solicitud antes de confirmarla.

**Criterios de aceptación:**

- No se elimina un producto que no pertenece al pedido.
- Solo se permite eliminar mientras el pedido está en estado `CREADO`.
- El producto deja de formar parte del pedido.
- El subtotal y el total se recalculan después de la eliminación.

### HU-07 — Consultar el subtotal

**Como** vendedor,  
**quiero** ver el subtotal de los productos de un pedido,  
**para** conocer el monto antes de la entrega.

**Criterios de aceptación:**

- El subtotal es la suma de precio por cantidad de cada línea.
- Un pedido vacío tiene subtotal cero.
- La eliminación de un producto se refleja en el subtotal.
- El subtotal se calcula en el momento y no se almacena.

### HU-08 — Seleccionar modalidad de entrega

**Como** vendedor,  
**quiero** elegir cómo se entregará el pedido,  
**para** aplicar el costo correspondiente.

**Criterios de aceptación:**

- Se ofrecen retiro en establecimiento, entrega estándar y entrega express.
- Retiro no tiene costo; estándar cuesta 5.00; express cuesta 10.00 más el 5 % del subtotal.
- La modalidad puede cambiarse mientras el pedido está en estado `CREADO`.
- No se acepta una modalidad nula.
- El diseño permite agregar modalidades nuevas sin modificar `Pedido`.

### HU-09 — Consultar el total

**Como** vendedor,  
**quiero** ver el total del pedido con el costo de entrega incluido,  
**para** informar el monto final al cliente.

**Criterios de aceptación:**

- El total es igual al subtotal más el costo de entrega.
- El total se actualiza al cambiar productos o modalidad.
- Si no hay modalidad seleccionada, el costo de entrega es cero.
- El total se calcula a partir de los datos vigentes, sin valores duplicados.

### HU-10 — Confirmar y procesar pedidos

**Como** operador,  
**quiero** confirmar un pedido y luego procesarlo,  
**para** avanzar en su ciclo de vida.

**Criterios de aceptación:**

- Un pedido vacío no puede confirmarse.
- Un pedido sin modalidad de entrega no puede confirmarse.
- Solo un pedido `CONFIRMADO` puede procesarse.
- Un pedido confirmado no puede confirmarse de nuevo ni modificarse.
- Un pedido procesado no puede volver a procesarse.

### HU-11 — Cancelar pedidos

**Como** operador,  
**quiero** cancelar un pedido que aún no ha sido confirmado,  
**para** anularlo cuando el cliente desiste.

**Criterios de aceptación:**

- Solo un pedido en estado `CREADO` puede cancelarse.
- Un pedido confirmado, procesado o ya cancelado no puede cancelarse.
- Después de cancelado no se puede confirmar ni procesar.
- La cancelación deja el pedido en estado `CANCELADO`.

### HU-12 — Consultar pedidos

**Como** supervisor,  
**quiero** consultar pedidos por identificador, por cliente o por estado,  
**para** hacer seguimiento a la operación.

**Criterios de aceptación:**

- Se puede consultar un pedido por su identificador.
- Se pueden listar todos los pedidos registrados.
- Se pueden listar los pedidos de un cliente existente.
- Se pueden listar los pedidos en un estado determinado.
- Una búsqueda inexistente se informa sin alterar el sistema.

## 5. Diagrama de clases

El siguiente diagrama refleja la solución final: el modelo del dominio, las estrategias de entrega, la jerarquía de estados, el repositorio genérico, los servicios, las excepciones y la capa de consola. La fuente editable está en `diagrama-clases.drawio`.

![Diagrama de clases](diagrama-clases.png)

Relaciones principales:

- `Cliente`, `Producto` y `Pedido` implementan `Identificable<ID>`, lo que permite almacenarlos en el repositorio genérico.
- Un `Cliente` realiza de cero a muchos `Pedido`; cada `Pedido` pertenece a un único cliente.
- Un `Pedido` contiene de cero a muchas `LineaPedido`; cada línea referencia un `Producto` y una cantidad.
- `Pedido` usa una `ModalidadEntrega` (composición de la estrategia) y mantiene un `EstadoPedido` que determina las operaciones permitidas.
- `EstadoPedido` es abstracta y tiene cuatro subclases; las transiciones se representan con dependencias: `CREADO → CONFIRMADO → PROCESADO` y `CREADO → CANCELADO`.
- `RepositorioEnMemoria` implementa `Repositorio<T, ID>` y guarda las entidades en un `Map`.
- Los servicios dependen de la interfaz `Repositorio`, no de la implementación concreta.
- `Menu` es abstracta y las cinco clases de menú heredan de ella; `Entrada` concentra la lectura y `FormatoPedido` la presentación de un pedido.
- Todas las excepciones del negocio heredan de `NegocioException`.

## 6. Estructura del proyecto

```
src/edu/ucab/app/
├── model/            Cliente, Producto, LineaPedido, Pedido, Identificable, Validaciones
│   ├── entrega/      ModalidadEntrega (Strategy) y sus implementaciones
│   └── estado/       EstadoPedido (State), sus subclases y TipoEstado
├── service/          ClienteService, ProductoService, PedidoService
├── repository/       Repositorio<T, ID> y RepositorioEnMemoria
├── exception/        NegocioException y sus subclases
└── console/          Main, menús, Entrada y FormatoPedido
test/edu/ucab/app/    Pruebas JUnit 5
docs/                 Documento del proyecto y diagrama de clases
```

| Paquete | Responsabilidad |
|---|---|
| `model` | Conceptos del dominio y reglas que protegen sus propios datos. |
| `model.entrega` | Estrategias de cálculo del costo de entrega. |
| `model.estado` | Estados del pedido y transiciones permitidas. |
| `service` | Coordinación de operaciones y búsqueda de entidades. |
| `repository` | Almacenamiento temporal y recuperación de entidades. |
| `exception` | Errores propios del negocio. |
| `console` | Interacción con el usuario y punto de entrada. |

## 7. Decisiones de diseño

### 7.1 Responsabilidad única (SRP)

Cada componente tiene una razón clara para cambiar:

- el modelo protege sus invariantes (por ejemplo, un producto siempre tiene precio positivo);
- los servicios coordinan casos de uso y búsquedas;
- el repositorio se encarga únicamente del almacenamiento;
- la consola lee, muestra y traduce las acciones del usuario;
- las excepciones describen errores del negocio.

Gracias a esta separación, la interfaz de consola no contiene reglas de negocio y el modelo no depende de `Scanner` ni de `System.out`.

### 7.2 Abierto/cerrado e inversión de dependencias (OCP y DIP)

`ModalidadEntrega` es una interfaz con dos operaciones: `getNombre()` y `calcularCosto(subtotal)`. `Pedido` solo conoce la interfaz; las clases `RetiroEnEstablecimiento`, `EntregaEstandar` y `EntregaExpress` encapsulan cada cálculo. Agregar una modalidad nueva consiste en crear una clase que implemente la interfaz, sin modificar `Pedido` ni los servicios.

De forma análoga, los servicios reciben un `Repositorio<T, ID>` en su constructor. `Main` decide inyectar `RepositorioEnMemoria`. Así las capas superiores dependen de una abstracción y no de una implementación concreta, lo que facilita cambiar el almacenamiento en el futuro.

### 7.3 Patrón State

Los estados del pedido se modelan con la jerarquía `EstadoPedido`. La clase base rechaza por defecto todas las operaciones y cada subclase sobrescribe solo las que permite:

- `EstadoCreado`: permite modificar, confirmar (si hay productos y modalidad) y cancelar;
- `EstadoConfirmado`: permite procesar;
- `EstadoProcesado` y `EstadoCancelado`: no permiten ninguna operación.

`Pedido` delega en su estado actual (`estado.confirmar(this)`, `estado.procesar()`, `estado.cancelar()`) y recibe el nuevo estado. El problema que resuelve es evitar cadenas de `if` o `switch` repartidas por el código y garantizar que cada transición viva en un solo lugar. Se prefirió frente a una solución condicional porque agregar un estado nuevo no obliga a modificar todos los métodos del pedido.

### 7.4 Patrón Strategy

El costo de entrega varía según la modalidad y puede crecer con nuevas alternativas. `Pedido.getCostoEntrega()` delega el cálculo en la estrategia seleccionada: `modalidad.calcularCosto(getSubtotal())`. Sin este patrón, el pedido tendría que conocer cada modalidad y sus fórmulas. Con la interfaz, cada fórmula queda aislada y el cálculo se compone de forma polimórfica.

### 7.5 Patrón Template Method en la consola

`Menu.iniciar()` define el esqueleto del ciclo de interacción: mostrar el título, listar opciones, leer una opción válida, ejecutar la acción y repetir. Las subclases solo implementan `cantidadOpciones()`, `mostrarOpciones()` y `ejecutar(int)`. Además, el método base atrapa `NegocioException` y el fin de entrada, por lo que todos los menús heredan el mismo comportamiento robusto sin repetir `try/catch`.

### 7.6 Herencia e interfaces

- `EstadoPedido` es una clase abstracta porque comparte comportamiento y obliga a definir `getTipo()`.
- `ModalidadEntrega`, `Identificable` y `Repositorio` son interfaces porque describen contratos sin estado.
- `NegocioException` es abstracta y agrupa los errores del negocio.
- La herencia se usa donde existe una relación “es un”: `EstadoCreado` es un `EstadoPedido` y `EntregaExpress` es una `ModalidadEntrega`.

### 7.7 Genéricos

`Identificable<ID>` declara `ID getId()` y `Repositorio<T extends Identificable<ID>, ID>` reutiliza el mismo identificador para guardar, buscar y verificar existencia. Gracias a los genéricos, el repositorio sirve para clientes, productos y pedidos sin duplicar código y sin conversiones inseguras de tipo.

### 7.8 Manejo de excepciones

Las reglas del negocio lanzan excepciones no verificadas que heredan de `NegocioException`: entidad no encontrada, identificador duplicado, dato inválido, producto repetido, pedido vacío y operación no permitida. El modelo y los servicios no imprimen mensajes ni deciden cómo recuperarse; solo informan el problema.

La consola atrapa `NegocioException` en `Menu.iniciar()`, muestra `Error: <mensaje>` y continúa con el ciclo. El fin de la entrada (`NoSuchElementException`) se trata como una salida ordenada. De este modo, una operación incorrecta no finaliza el programa (NFR-09) y los errores quedan separados de la presentación.

### 7.9 Cálculos derivados

`Pedido` no almacena subtotal ni total: los calcula cada vez que se consultan a partir de las líneas y de la modalidad vigente. Esto evita estados inconsistentes cuando se agrega o elimina un producto, o cuando se cambia la entrega (FR-08). `getLineas()` devuelve `List.copyOf(...)` para que nadie modifique el pedido sin pasar por sus reglas.

### 7.10 Resumen de principios SOLID

| Principio | Aplicación |
|---|---|
| SRP | Separación entre modelo, servicio, repositorio, excepciones y consola. |
| OCP | Nuevas modalidades de entrega sin modificar `Pedido`. |
| LSP | Cualquier `EstadoPedido` o `ModalidadEntrega` sustituye a su abstracción. |
| ISP | Interfaces pequeñas: `Identificable` con un solo método y `Repositorio` con operaciones de almacenamiento. |
| DIP | Servicios y consola dependen de `Repositorio`, no de `RepositorioEnMemoria`. |

## 8. Participación

| Integrante | Responsabilidades principales |
|---|---|
| Joseph Contreras | Diseño e implementación de la jerarquía de excepciones del negocio (`NegocioException` y sus seis subclases). |
| Nicole Rodríguez | Cliente, Producto, LineaPedido y Pedido; modalidades de entrega con patrón Strategy; estados del pedido con patrón State. |
| Daniela Palma | Repositorio genérico en memoria, servicios de clientes, productos y pedidos, y las 32 pruebas automáticas con JUnit 5. |
| Azael Charco | Interfaz de consola (`Main`, menús, `Entrada`, `FormatoPedido`), integración del paquete de entrega, diagrama de clases y documento del proyecto. |

## 9. Compilación y ejecución

Desde la raíz del proyecto, con Java 17 o superior:

```powershell
mkdir out -Force
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out edu.ucab.app.console.Main
```

En Linux o macOS:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out edu.ucab.app.console.Main
```

Si los acentos se ven mal en la consola de Windows, ejecutar antes `chcp 65001`.

Para las pruebas:

```powershell
mkdir out-test -Force
javac -encoding UTF-8 -d out-test -cp lib/junit-platform-console-standalone-1.11.4.jar (Get-ChildItem -Recurse src,test -Filter *.java).FullName
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute -cp out-test --scan-classpath
```

El programa arranca con los clientes `C1` y `C2`, y los productos `A1`, `A2` y `A3`. La secuencia recomendada es: crear un pedido, agregar productos, seleccionar la modalidad de entrega, confirmar, procesar y consultar el resultado.

## 10. Conclusiones

La solución cumple los requerimientos funcionales del enunciado y mantiene las reglas del negocio dentro del modelo y los servicios, separadas de la consola. El uso de State y Strategy permite que los estados y las modalidades evolucionen sin reescribir el núcleo del sistema, mientras que el repositorio genérico y las excepciones propias mantienen el código reutilizable y robusto.

Las 32 pruebas automáticas verifican las reglas principales: unicidad de identificadores, validación de precios y cantidades, cálculos de subtotal y total, transiciones de estado, consultas y protección de las colecciones internas. El resultado es una aplicación compilable, ejecutable y extensible, coherente con su diagrama de clases y con las decisiones de diseño documentadas.
