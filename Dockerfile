FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app

# The uploaded project contained a placeholder instead of the SQLite JDBC JAR.
# Download the pinned driver during the Docker build.
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl ca-certificates \
    && mkdir -p lib \
    && curl -fL https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.54.1.0/sqlite-jdbc-3.54.1.0.jar \
       -o lib/sqlite-jdbc-3.54.1.0.jar \
    && rm -rf /var/lib/apt/lists/*

COPY . .

RUN javac -cp ".:lib/*" db/DBConnection.java transaction/Account.java reports/TransactionReport.java LabPrograms.java LabServer.java

EXPOSE 10000

CMD ["java", "-cp", ".:lib/*", "LabServer"]
