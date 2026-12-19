#!/usr/bin/env bash
# Компиляция и запуск (нужен JDK 17+). Для построения PNG нужен ещё Graphviz (macOS: brew install graphviz).
set -e
cd "$(dirname "$0")"
mkdir -p out lib
if [ ! -f lib/plantuml.jar ]; then
  echo "Скачиваю plantuml.jar ..."
  curl -L -s -o lib/plantuml.jar https://github.com/plantuml/plantuml/releases/download/v1.2024.7/plantuml-1.2024.7.jar || echo "Не удалось скачать plantuml.jar (PNG строиться не будут)"
fi
javac -encoding UTF-8 -d out src/university/*.java
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out university.Main "$@"
