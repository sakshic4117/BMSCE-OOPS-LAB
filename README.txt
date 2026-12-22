BMSCE Department of Computer Science — OOPS Lab Program (Java + SQLite JDBC)
=============================================================================
Programs included: 1, 2, 3a, 3b, 4, 5, 6, 7, 8, 9, 10a, 10b

HOW TO RUN IN 3 STEPS:
1. Place your downloaded SQLite JDBC JAR file (e.g., sqlite-jdbc-3.54.1.0.jar)
   inside the 'lib/' folder.
   Download from: https://github.com/xerial/sqlite-jdbc/releases

2. Compile and start the Java server:
   - Windows: Double-click 'run_windows.bat'
     OR run in terminal inside this folder:
       javac -cp ".;lib/*" db/DBConnection.java transaction/Account.java reports/TransactionReport.java LabPrograms.java LabServer.java
       java -cp ".;lib/*" LabServer

   - macOS / Linux: Run in terminal inside this folder:
       chmod +x run_mac_linux.sh && ./run_mac_linux.sh
     OR:
       javac -cp ".:lib/*" db/DBConnection.java transaction/Account.java reports/TransactionReport.java LabPrograms.java LabServer.java
       java -cp ".:lib/*" LabServer

3. Open your browser and go to:
   http://localhost:8080

Check that the top-right badge turns GREEN:
"CONNECTED: SQLite JDBC (bmsce_oops_lab.db)"
