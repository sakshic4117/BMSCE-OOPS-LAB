FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app
COPY . .
RUN javac -cp ".:lib/*" db/DBConnection.java transaction/Account.java reports/TransactionReport.java LabPrograms.java LabServer.java
EXPOSE 8080
CMD ["java", "-cp", ".:lib/*", "LabServer"]
