#!/bin/sh

# while true; do
#     inotifywait -e modify,create,delete,move -r ./src/ && ./mvnw compile
# done
while inotifywait -r -e modify ./src/;
do
  ./mvnw compile -o -DskipTests;
done >/dev/null 2>&1 &

./mvnw spring-boot:run
