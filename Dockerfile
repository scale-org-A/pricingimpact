FROM --platform=linux/amd64 openjdk:19-jdk-alpine AS builder
# FROM --platform=linux/amd64 openjdk:19-jdk-alpine AS final
RUN echo $ENV
USER root
ENV APP_DIR=/app/dms-service
COPY . $APP_DIR
WORKDIR $APP_DIR
RUN sh mvnw clean package -s ./deployment/app/settings.xml -Dmaven.test.skip=true

FROM --platform=linux/amd64 openjdk:19-jdk-alpine AS final
ENV APP_DIR=/app/dms-service
WORKDIR $APP_DIR

RUN apk update
RUN apk upgrade
RUN apk --no-cache add curl unzip
RUN curl "https://download.newrelic.com/newrelic/java-agent/newrelic-agent/current/newrelic-java.zip" -o /tmp/newrelic.zip && unzip /tmp/newrelic.zip -d /opt/ && rm /tmp/newrelic.zip

# RUN adduser -u 1000 -D -S -G www-data www-data

RUN apk --no-cache add curl=8.5.0-r0 unzip
RUN apk add --update tzdata
ENV TZ Asia/Kolkata
RUN cp /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

COPY --from=builder $APP_DIR/target/dms-service-1.0.0-SNAPSHOT.jar dms-service.jar
COPY --from=builder $APP_DIR/deployment/startup.sh /tmp/startup.sh
COPY --from=builder $APP_DIR/deployment/app/newrelic.yml newrelic.yml
COPY --from=builder $APP_DIR/deployment/jar/opentelemetry-javaagent.jar opentelemetry-javaagent.jar
COPY --from=builder $APP_DIR/ci-test.sh ci-test.sh
COPY --from=builder $APP_DIR/deployment/keys/sandbox_kafka_truststore.jks /etc/sandbox_kafka_truststore.jks

#newrelic agent
RUN cp /opt/newrelic/newrelic.jar newrelic.jar

RUN chmod +x /tmp/startup.sh
VOLUME /tmp

ENTRYPOINT ["/tmp/startup.sh"]
