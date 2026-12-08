# Merbabu Base Camp - Client Tier (Java Swing, Maven)

Prasyarat: JDK 17+, Maven 3.8+, application-tier PHP dan MySQL sudah hidup (lihat `API.md` di repo application-tier).

## Struktur
```
pom.xml
src/main/java/
  Main.java
  model/  view/  controller/  worker/  api/
```

## Menjalankan
```
mvn compile exec:java
mvn compile exec:java -Dmerbabu.api=http://ALAMAT:PORT   # alamat server lain (default http://localhost:8080)
```

## Build jar siap jalan
```
mvn clean package
java -jar target/merbabu-realtime-client-tier-swing-1.0.0-all.jar
```
