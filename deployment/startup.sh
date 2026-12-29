#!/bin/sh

exec java -XX:+PrintFlagsFinal -XX:+UnlockExperimentalVMOptions -XX:+UseG1GC -javaagent:newrelic.jar -Dspring.profiles.active=$ENV -jar dms-service.jar --server.port=80