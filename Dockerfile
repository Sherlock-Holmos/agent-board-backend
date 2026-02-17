FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

ARG SERVICE_DIR

COPY pom.xml .

COPY eureka-8001/pom.xml eureka-8001/pom.xml
COPY eureka-8002/pom.xml eureka-8002/pom.xml
COPY eureka-8003/pom.xml eureka-8003/pom.xml
COPY provider-8201/pom.xml provider-8201/pom.xml
COPY provider-8202/pom.xml provider-8202/pom.xml
COPY provider-8203/pom.xml provider-8203/pom.xml
COPY todo-service/pom.xml todo-service/pom.xml
COPY ai-service/pom.xml ai-service/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml

RUN mvn -pl ${SERVICE_DIR} -am dependency:go-offline -B

COPY ${SERVICE_DIR}/src ${SERVICE_DIR}/src

RUN mvn -pl ${SERVICE_DIR} -am clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

ARG SERVICE_DIR

COPY --from=build /app/${SERVICE_DIR}/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
