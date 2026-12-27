FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
WORKDIR /app
ADD --checksum=sha256:c46fbaabf77d87c73e434ae00e671ef12d1f7a8be26bed7c5870fe97aa403292 --chmod=644 https://github.com/aws-observability/aws-otel-java-instrumentation/releases/download/v2.33.0/aws-opentelemetry-agent.jar /opt/aws-opentelemetry-agent.jar
COPY person-microservice.jar person-microservice.jar
RUN chown -R appuser:appgroup /app
ENV JAVA_OPTS="-XX:+UseCompactObjectHeaders -XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError -XX:+HeapDumpOnOutOfMemoryError -Djava.security.egd=file:/dev/./urandom"
USER appuser
ENTRYPOINT [ "/bin/sh", "-c", "exec /opt/java/openjdk/bin/java $JAVA_OPTS -jar /app/person-microservice.jar" ]
