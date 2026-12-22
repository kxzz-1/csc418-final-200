FROM eclipse-temurin:17-jre-alpine
LABEL org.opencontainers.image.title="shopcalc"
WORKDIR /app
COPY target/shopcalc.jar /app/shopcalc.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/shopcalc.jar"]
