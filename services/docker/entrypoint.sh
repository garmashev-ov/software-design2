#!/bin/sh

set -eu

if [ -n "${SPRING_CLOUD_ZOOKEEPER_CONNECT_STRING:-}" ]; then
  ZK_HOST="${SPRING_CLOUD_ZOOKEEPER_CONNECT_STRING%:*}"
  ZK_PORT="${SPRING_CLOUD_ZOOKEEPER_CONNECT_STRING##*:}"

  if [ "${ZK_HOST}" = "${ZK_PORT}" ]; then
    ZK_PORT="2181"
  fi

  echo "Waiting for ZooKeeper at ${ZK_HOST}:${ZK_PORT}..."

  until getent hosts "${ZK_HOST}" >/dev/null 2>&1; do
    echo "ZooKeeper hostname is not resolvable yet, retrying..."
    sleep 2
  done

  until nc -z "${ZK_HOST}" "${ZK_PORT}" >/dev/null 2>&1; do
    echo "ZooKeeper port is not reachable yet, retrying..."
    sleep 2
  done
fi

exec java ${JAVA_OPTS:-} -jar /app/app.jar
