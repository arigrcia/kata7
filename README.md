# Kata 7 – Tests, integración continua y release con GitHub Actions

## Objetivo

Construir un proyecto Maven multimódulo con un servicio web que calcula la sucesión de Fibonacci y un cliente que lo consume, cubrirlo con tests automáticos (JUnit 5) y configurar un workflow de GitHub Actions que:

- Ejecuta los tests en cada push a la rama principal.
- Genera los JAR del servicio y del cliente.
- Publica automáticamente una release en GitHub con los JAR cuando se sube un tag de versión (`v*`), solo si los tests pasan.

## Cómo compilar y ejecutar

Todo se hace desde IntelliJ IDEA, con la pestaña **Maven** (a la derecha):

- **Tests**: `kata7` → Lifecycle → doble clic en **test**. Ejecuta los tests de los dos módulos.
- **JAR**: `kata7` → Lifecycle → doble clic en **package**. Los JAR se generan en la carpeta `target` de cada módulo.

Para ejecutar el servicio, abre `Main.java` de `fibonacci-service` y pulsa la flecha verde ▶. Antes hay que poner sus argumentos en **Run → Edit Configurations… → Program arguments**: id del nodo, host, puerto y dirección de Consul (por ejemplo `node-1 localhost 7001 http://localhost:8500`).

Para ejecutar el cliente, abre `Main.java` de `fibonacci-client` y pulsa la flecha verde ▶. Hace peticiones a `http://localhost:8080/api/v1/fibonacci/` a través de NGINX.

Para ejecutar el sistema completo hacen falta Consul y NGINX (la infraestructura de la kata 5). Los tests no los necesitan: simulan Consul y el servidor con servidores HTTP locales.

## Dependencias y versiones de JDK

- **JDK 25**
- **Maven** (proyecto multimódulo)
- **Javalin 7.2.4**: servidor web del servicio
- **Gson 2.14.0**: conversión a JSON
- **JUnit Jupiter 5.11.4**: tests
- **maven-shade-plugin**: genera el JAR del servicio con todas sus dependencias
- **GitHub Actions**: `actions/checkout`, `actions/setup-java` (Temurin 25), `actions/upload-artifact` y `actions/download-artifact`

## Estructura y clases principales

```
kata7/
├── pom.xml                                  pom padre (módulos y configuración común)
├── .github/workflows/tests-and-release.yaml workflow de tests y release
└── applications/
    ├── fibonacci-service/
    │   ├── Fibonacci.java        calcula los n primeros términos
    │   ├── Webservice.java       rutas /, /health y registro en Consul
    │   ├── Main.java             arranca el servicio con los argumentos
    │   ├── FibonacciTest.java
    │   └── WebserviceTest.java
    └── fibonacci-client/
        ├── FibonacciClient.java  construye la petición y muestra la respuesta
        ├── Main.java             bucle de peticiones con n aleatorio (1–47)
        └── FibonacciClientTest.java
```

- **`Fibonacci`**: devuelve un array con los `n` primeros términos de la sucesión.
- **`Webservice`**: valida que `n` sea un entero entre 0 y 47 (el término 48 ya no cabe en un `int`), responde en JSON con la cabecera `X-Node` y se registra en Consul con un health check. Si Consul rechaza el registro, para el servidor y lanza una excepción.
- **`FibonacciClient`**: crea la petición GET con timeout de 5 segundos y muestra el nodo que respondió, o el código de error de NGINX.

## Ejemplo de entrada y salida

Petición correcta:

```
GET /?n=10
→ 200  X-Node: node-1
[0,1,1,2,3,5,8,13,21,34]
```

Petición no válida (`n` vacío, no numérico, negativo o mayor que 47):

```
GET /?n=48
→ 400
{"error":"n must be an integer between 0 and 47"}
```

Salida del cliente:

```
Node: node-1 | Body: [0,1,1,2,3,5,8,13,21,34]
NGINX response 503
```

## Repeticiones

La kata se ha realizado tres veces, cada una en su rama y en días diferentes:

- **`develop`**: primera repetición. Pequeño cambio: `Fibonacci` usa una variable auxiliar `next` para calcular el siguiente término.
- **`develop-2`**: segunda repetición. Pequeño cambio: el límite 47 del servicio pasa a ser la constante `MAX_TERMS`.
- **`develop-3`**: tercera repetición, con el código del profesor (paquete `kata7`).

**Versión final en `master`**, obtenida con el merge de `develop-3`. Release publicada: **`v1.0`**.

## Verificación

- 26 tests JUnit en total: `FibonacciTest` (2), `WebserviceTest` (15) y `FibonacciClientTest` (9).
- El workflow de GitHub Actions pasó en verde en `develop`, `develop-2`, `master` y en el tag `v1.0`.
- La release `v1.0` contiene `fibonacci-service-1.0.jar` y `fibonacci-client-1.0.jar`, generados y publicados automáticamente por el workflow.