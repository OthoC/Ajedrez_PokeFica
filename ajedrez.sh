#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/ajedrez"
if ! command -v javac >/dev/null; then
    for bin in "$HOME"/.vscode{,-oss}/extensions/redhat.java-*/jre/*/bin; do
        if [[ -x "$bin/javac" ]]; then
            export PATH="$bin:$PATH"
            break
        fi
    done
fi
if ! command -v javac >/dev/null; then
    echo "Se necesita un JDK 17 o posterior." >&2
    exit 1
fi
mkdir -p target/classes
cp -R src/main/resources/. target/classes/
mapfile -t fuentes < <(find src/main/java -name '*.java')
javac --release 17 -encoding UTF-8 -d target/classes "${fuentes[@]}"
if [[ ${1:-} == test ]]; then
    mkdir -p target/test-classes
    mapfile -t pruebas < <(find src/test/java -name '*.java')
    javac --release 17 -encoding UTF-8 -cp target/classes -d target/test-classes "${pruebas[@]}"
    for prueba in modelo.TableroPrueba modelo.ReglasPrueba vista.VistaPrueba; do
        java -Djava.awt.headless=true -cp target/classes:target/test-classes "com.progra2.$prueba"
    done
else
    java -cp target/classes com.progra2.aplicacion.Main
fi
