#!/bin/bash
set -e
cd "$(dirname "$0")"
echo "Compiling BMSCE OOPS Lab Java + SQLite JDBC Project..."
javac -cp ".:lib/*" db/DBConnection.java transaction/Account.java reports/TransactionReport.java LabPrograms.java LabServer.java
echo "Compilation successful! Starting server on http://localhost:8080 ..."
java -cp ".:lib/*" LabServer
