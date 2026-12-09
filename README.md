# Sistema de Gestión de Pedidos y Entregas

Proyecto final de Programación Orientada a Objetos. Aplicación de consola en Java que gestiona clientes, productos, pedidos, modalidades de entrega y estados del pedido. Toda la información se guarda en memoria mientras el programa está en ejecución.

## Requisitos

- Java 17 o superior (probado con Java 21).
- Para las pruebas: el archivo `lib/junit-platform-console-standalone-1.11.4.jar` (incluido).

## Estructura

```
src/edu/ucab/app/
├── model/          Cliente, Producto, LineaPedido, Pedido, Identificable
│   ├── entrega/    ModalidadEntrega (Strategy) y sus implementaciones
│   └── estado/     EstadoPedido (State), sus subclases y TipoEstado
├── service/        ClienteService, ProductoService, PedidoService
├── repository/     Repositorio<T, ID> y RepositorioEnMemoria
├── exception/      NegocioException y sus subclases
└── console/        Main, menús y lectura de datos
test/edu/ucab/app/  Pruebas JUnit 5
docs/               Documento del proyecto y diagrama de clases
```

## Compilar y ejecutar

Desde la carpeta raíz del proyecto.

**Linux / macOS**

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out edu.ucab.app.console.Main
```

**Windows (PowerShell)**

```powershell
mkdir out -Force
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out edu.ucab.app.console.Main
```

Si los acentos se ven mal en la consola de Windows, ejecuta antes `chcp 65001`.

El programa arranca con datos de ejemplo: clientes `C1` y `C2`, y productos `A1`, `A2` y `A3`.

## Ejecutar las pruebas

**Linux / macOS**

```bash
mkdir -p out-test
javac -encoding UTF-8 -d out-test -cp lib/junit-platform-console-standalone-1.11.4.jar $(find src test -name "*.java")
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute -cp out-test --scan-classpath
```

**Windows (PowerShell)**

```powershell
mkdir out-test -Force
javac -encoding UTF-8 -d out-test -cp lib/junit-platform-console-standalone-1.11.4.jar (Get-ChildItem -Recurse src,test -Filter *.java).FullName
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute -cp out-test --scan-classpath
```

En IntelliJ IDEA: marca `src` como *Sources Root*, `test` como *Test Sources Root*, agrega el jar de `lib/` como librería y ejecuta `Main` o las pruebas con el botón verde.

## Uso rápido

1. Menú **Pedidos → Crear pedido** con el cliente `C1`. El sistema devuelve un id como `P-1`.
2. **Agregar producto** al pedido `P-1` (por ejemplo `A1`, cantidad 2).
3. **Seleccionar modalidad de entrega** y elegir una de la lista.
4. **Confirmar** y luego **Procesar** el pedido.
5. En **Consultas** se puede ver el pedido por id, todos, por cliente o por estado.

Los errores (cliente inexistente, producto repetido, operación no permitida en el estado actual, etc.) se muestran como mensaje y el programa sigue funcionando.
