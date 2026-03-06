FROM r.uzum.io/bank/i/gradle:8.6.0-jdk21-alpine

WORKDIR /opt/app

ARG SPRING_PROFILE
ARG SERVER_PORT
ARG DEBUG_PORT
ARG JAVA_OPTS
ARG EXTRA_ARGS

COPY build/libs/app.jar /opt/app/app.jar

ENTRYPOINT exec java $JAVA_OPTS \
  -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:$DEBUG_PORT \
  -jar app.jar $EXTRA_ARGS
