# Ajedrez PokeFica

Segunda etapa de un ajedrez con tematica Pokemon, hecho con Java basico y Swing.
Las piezas se representan con nombres, sin imagenes ni dependencias externas.

## Ejecutar

En VS Code, abre `ajedrez/src/main/java/com/progra2/aplicacion/Main.java` y pulsa Run sobre `main`.
Necesitas un JDK 17 o posterior y soporte Java en VS Code.

Tambien puedes ejecutar estos comandos desde la carpeta raiz del repositorio:

```powershell
New-Item -ItemType Directory -Force ajedrez/target/classes
$archivosJava = Get-ChildItem -Path ajedrez/src/main/java -Recurse -Filter *.java
javac -encoding UTF-8 --release 17 -d ajedrez/target/classes $archivosJava.FullName
java -cp ajedrez/target/classes com.progra2.aplicacion.Main
```

## Como jugar esta etapa

- Dos personas usan la misma ventana. Empiezan las blancas (azul).
- Haz clic en una pieza propia y despues en un destino resaltado en verde.
- Otro clic en la pieza seleccionada cancela la seleccion.
- Se validan desplazamientos, bloqueos, turnos y capturas.
- El rey amenazado se resalta y aparece un aviso de jaque.
- No puedes mover si dejas a tu propio rey en jaque.
- El jaque mate muestra al ganador y bloquea el tablero.
- El ahogado termina la partida en tablas.
- Un peon que llega al extremo se convierte automaticamente en reina.
- Reiniciar pide confirmacion y restaura el tablero.

Todavia faltan enroque, captura al paso, elegir la promocion y otras causas de
tablas (por ejemplo, repeticion y material insuficiente). El mate y el ahogado
se calculan con los movimientos implementados en esta etapa. No permite capturar al rey.

## Organizacion por carpetas

```text
Ajedrez_PokeFica/
|-- README.md
|-- .gitignore
|-- .github/                       Configuracion del repositorio
`-- ajedrez/
    |-- pom.xml                   Configuracion de Maven y Java
    |-- src/main/java/com/progra2/
    |   |-- aplicacion/
    |   |   `-- Main.java          Punto de entrada
    |   |-- modelo/
    |   |   |-- Pieza.java         Datos de cada pieza
    |   |   `-- Tablero.java       Estado y reglas del tablero
    |   `-- vista/
    |       `-- VentanaAjedrez.java Ventana y botones
    |-- src/test/java/com/progra2/modelo/
    |   `-- TableroPrueba.java     Pruebas sencillas con main
    `-- target/                   Archivos generados al compilar
```

Cada carpeta de clases corresponde a un paquete Java. `aplicacion` inicia la
ventana de `vista`, y `vista` utiliza las clases de `modelo`. El modelo no depende
de la interfaz grafica. Los archivos de `target` son generados y no se editan.

## Clases y conceptos

- `Main`: inicia la aplicacion. El pequeno bloque Runnable inicia Swing correctamente.
- `Pieza`: atributos privados, constructor y metodos para consultar una pieza.
- `Tablero`: matriz `Pieza[8][8]`, arreglo inicial, turnos y movimientos.
- `VentanaAjedrez`: matriz `JButton[8][8]`, ventana y respuesta a los clics.

Se usan objetos, arreglos, matrices, condicionales, ciclos y metodos.
No se usan listas, mapas, streams, bases de datos ni frameworks.
Swing es la biblioteca grafica incluida en Java; ActionListener recibe los clics.

## Piezas

Rey: Mewtwo. Reina: Mew. Torres: Snorlax. Alfiles: Alakazam.
Caballos: Rapidash. Peones: Pikachu. Ambos equipos usan los mismos Pokemon.

## Comprobar las reglas

Ejecuta `TableroPrueba.main` desde VS Code o usa estos comandos en la raiz:

```powershell
New-Item -ItemType Directory -Force ajedrez/target/pruebas
$fuentesPrueba = Get-ChildItem -Path ajedrez/src/main/java,ajedrez/src/test/java -Recurse -Filter *.java
javac -encoding UTF-8 --release 17 -d ajedrez/target/pruebas $fuentesPrueba.FullName
java -cp ajedrez/target/pruebas com.progra2.modelo.TableroPrueba
```

Son pruebas manuales con `main`, sin JUnit ni listas. Maven no las ejecuta
automaticamente. Cubren movimientos iniciales, bloqueo y captura para salir del
jaque, mate de ambos equipos, fin de partida y reinicio.

## Como se comprueba el jaque

`estaEnJaque` busca el rey en la matriz y recorre las piezas rivales para comprobar
si lo amenazan. `puedeMover` prueba el movimiento, consulta el jaque y restaura
las casillas. Al terminar un turno, si no hay movimientos legales, es mate si
hay jaque y ahogado si no lo hay. Todo se hace con ciclos y condicionales.

## Siguiente etapa

Incorporar las reglas especiales: enroque, captura al paso y eleccion de promocion.
