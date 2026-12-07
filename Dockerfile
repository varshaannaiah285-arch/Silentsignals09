FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY lib ./lib
COPY src ./src
COPY web ./web

RUN mkdir -p out data && \
    javac -cp "lib/*" -d out \
      src/com/silentsignals/model/*.java \
      src/com/silentsignals/db/*.java \
      src/com/silentsignals/service/*.java \
      src/com/silentsignals/web/*.java \
      src/com/silentsignals/test/*.java \
      src/com/silentsignals/Main.java

EXPOSE 8080

CMD ["java", "-cp", "out:lib/*", "com.silentsignals.Main"]
