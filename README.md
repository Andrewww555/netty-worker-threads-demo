# Netty worker-threads demo

How to build (from repo root):

```
./mvnw -f Netty/pom.xml -DskipTests package
```
On Windows PowerShell:
```
./mvnw.cmd -f Netty\pom.xml -DskipTests package
```

Run server:
- 1 worker thread:
```
java -Dorg.slf4j.simpleLogger.defaultLogLevel=debug -jar target/netty-http-server-1.0.0-shaded.jar 8080 1 2000
```
- 2 worker threads:
```
java -Dorg.slf4j.simpleLogger.defaultLogLevel=debug -jar target/netty-http-server-1.0.0-shaded.jar 8080 2 2000
```

Clients:
- One-shot client:
```
java -cp target/netty-http-server-1.0.0-shaded.jar org.example.netty.ClientRunner http://localhost:8080
```
- Load client (POST then GET, multi-threaded):
```
java -cp target/netty-http-server-1.0.0-shaded.jar org.example.netty.LoadClient http://localhost:8080 2 10
```

Expected:
- With 1 worker: GET waits for blocking POST (~delay).
- With 2 workers: GET completes faster in parallel with POST.
