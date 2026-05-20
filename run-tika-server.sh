#!/usr/bin/env sh
set -eu

cd "$(dirname "$0")"

TIKA_VERSION="${TIKA_VERSION:-3.2.3}"
PORT="${PORT:-9998}"
TIKA_SERVER_JAR="lib/tika-server-standard-${TIKA_VERSION}.jar"
PARSER_JAR="target/drawio-tika-parser-1.0.0.jar"

mkdir -p lib

if [ ! -f "$TIKA_SERVER_JAR" ]; then
  mvn -q -Dtransitive=false dependency:get \
    -Dartifact="org.apache.tika:tika-server-standard:${TIKA_VERSION}" \
    -Ddest="$TIKA_SERVER_JAR"
fi

mvn -q -DskipTests package

exec java ${JAVA_OPTS:-} \
  -cp "${TIKA_SERVER_JAR}:${PARSER_JAR}" \
  org.apache.tika.server.core.TikaServerCli \
  --noFork \
  --host 127.0.0.1 \
  --port "${PORT}" \
  --config tika-config.xml
