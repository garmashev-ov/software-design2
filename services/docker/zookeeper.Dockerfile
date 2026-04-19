FROM curlimages/curl:8.12.1 AS jmx-downloader

ARG JMX_EXPORTER_VERSION=0.20.0

RUN curl -fL --retry 5 --retry-delay 2 \
    "https://repo.maven.apache.org/maven2/io/prometheus/jmx/jmx_prometheus_javaagent/${JMX_EXPORTER_VERSION}/jmx_prometheus_javaagent-${JMX_EXPORTER_VERSION}.jar" \
    -o /tmp/jmx_prometheus_javaagent.jar \
    && test -s /tmp/jmx_prometheus_javaagent.jar

FROM zookeeper:3.9.5

RUN mkdir -p /opt/jmx
COPY --from=jmx-downloader /tmp/jmx_prometheus_javaagent.jar /opt/jmx/jmx_prometheus_javaagent.jar
COPY monitoring/zookeeper/config.yaml /opt/jmx/config.yaml
