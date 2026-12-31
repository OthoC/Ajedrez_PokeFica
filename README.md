# Ajedrez PokeFica

Ajedrez local para dos personas o contra la computadora. Usa Java 17 y Swing, sin dependencias externas. La computadora juega con negras y evalúa capturas, respuestas inmediatas, jaques y control del centro.

## Ejecutar

Desde la raíz en Linux con Bash y un JDK 17 o posterior, ejecuta `./ajedrez.sh`. Si el compilador no está en el PATH, el script también busca el de la extensión de Java de VS Code y VSCodium.

En el editor abre `ajedrez/src/main/java/com/progra2/aplicacion/Main.java` y ejecuta `main`. En PowerShell puedes compilar así.

```powershell
New-Item -ItemType Directory -Force ajedrez/target/classes
$archivosJava = Get-ChildItem -Path ajedrez/src/main/java -Recurse -Filter *.java
javac -encoding UTF-8 --release 17 -d ajedrez/target/classes $archivosJava.FullName
java -cp ajedrez/target/classes com.progra2.aplicacion.Main
```

## Jugar

1. Escribe nombres distintos, elige el rival y selecciona el tiempo por jugador o «Sin reloj». Al iniciar, los nombres quedan registrados localmente.
2. Haz clic en una pieza y en su destino. El verde indica un movimiento, el naranja una captura con destino ocupado y el rojo un rey en jaque. Vuelve a pulsar la pieza para cancelar. Al pasar el cursor se muestran la casilla, la pieza y su nombre temático.
3. Para enrocar, mueve el rey dos casillas hacia la torre. Para capturar al paso, mueve el peón a la casilla que el rival acaba de saltar. Al coronar elige reina, torre, alfil o caballo.
4. El historial usa coordenadas de origen y destino. Por ejemplo, e2e4 indica el avance del peón de e2 a e4. Las promociones añaden q, r, b o n respectivamente.
5. «Deshacer» restaura la posición y el reloj del instante anterior al movimiento. Contra la CPU vuelve a tu turno. «Reiniciar» crea otra partida con la misma configuración.
6. «Guardar» conserva una partida a la vez. Para recuperarla vuelve al menú y pulsa «Cargar partida». Al cerrar la ventana se pierden los cambios sin guardar.

El reloj sigue corriendo durante los diálogos. La partida termina por mate, tiempo, ahogado, material insuficiente, triple repetición o 50 movimientos por bando sin captura ni avance de peón. Las dos últimas causas producen tablas automáticamente. El control de material cubre reyes solos, una pieza menor contra rey y alfiles de un solo color de casilla.

## Datos y gráficos

La carpeta `~/.pokefica/` contiene `partida.properties` y `jugadores.properties`. Los nombres son perfiles locales sin contraseña. «Victorias por jugador» cuenta un ganador por identificador de partida. Reabrir una partida anterior o deshacer su final actualiza el resultado de esa misma partida.

Las fichas predeterminadas usan símbolos de ajedrez de las fuentes instaladas. Puedes añadir imágenes PNG propias en `~/.pokefica/piezas/`. Usa el prefijo `blancas-` o `negras-` seguido de `Rey`, `Reina`, `Torre`, `Alfil`, `Caballo` o `Peon` y la extensión `.png`. Ejemplos válidos son `blancas-Rey.png` y `negras-Peon.png`. Reinicia la aplicación para recargarlas. Los efectos de sonido se pueden desactivar en la barra lateral.

## Organización

El código principal está en `ajedrez/src/main/java/com/progra2/`.

```text
com/progra2/
├── aplicacion/          Main
├── controlador/         Controlador
├── modelo/              Tablero, Movimiento, Color, Partida, EstadoPartida, Computadora
│   └── piezas/          Pieza, Peon, Torre, Caballo, Alfil, Reina, Rey
└── vista/               VentanaAjedrez
    ├── pantallas/       MenuInicio, Clasificacion, Resultado
    ├── tablero/         Casilla, Ficha, PanelPartida, TableroAnimado
    └── animaciones/     Sprite, EfectoCaptura
```

Para cambiar cómo ataca una pieza, abre su clase en `modelo/piezas`. Las reglas
que dependen de otras piezas, como los bloqueos y el jaque, se comprueban en
`modelo/Tablero`. El reloj y las partidas guardadas se gestionan en `modelo/Partida`.

`VentanaAjedrez` conecta las pantallas con el tablero. `TableroAnimado` coordina
los movimientos, `Sprite` lee las imágenes de `src/main/resources` y
`EfectoCaptura` dibuja el impacto.

## Pruebas

Ejecuta `./ajedrez.sh test` o los métodos `main` de las siguientes clases en `ajedrez/src/test/java/com/progra2/`. Son pruebas sin JUnit, independientes de Maven.

- `modelo/TableroPrueba` contiene las 99 comprobaciones originales.
- `modelo/ReglasPrueba` cuenta las jugadas a profundidad 1, 2 y 3 y comprueba reglas especiales, CPU, reloj, estadísticas y archivos.
- `vista/VistaPrueba` inicia la partida, mueve un peón, dibuja la interfaz y deshace la jugada sin abrir una ventana.

### Peones y reyes animados

Los peones (Pikachu) y los reyes (Mewtwo) usan las hojas aportadas de [PMD Sprite Repository](https://sprites.pmdcollab.org/) en `ajedrez/src/main/resources/pikachu/` y `ajedrez/src/main/resources/mewtwo/`. El paquete recibido no incluye un archivo de créditos individuales. Se mantienen las hojas originales y los tiempos relativos de `AnimData.xml`. El script copia los recursos al compilar. Si compilas manualmente, copia el contenido de `src/main/resources` a `target/classes` dentro de `ajedrez`.

En reposo, los personajes blancos miran hacia arriba y los negros hacia abajo. Ambos saltan al seleccionarlos, caminan hacia el destino, atacan al capturar y celebran si ganan. Pikachu también reacciona al ser capturado. El reloj se pausa durante el desplazamiento. Las animaciones tienen prioridad sobre los PNG estáticos de peón y rey. Las demás piezas conservan sus gráficos habituales.
