# Open592 Client

A Java client for RuneScape revision 592 with a RuneLite-based interface, GPU rendering, and optional 117 HD lighting, shadows, and water reflections.

## Run the client

Install JDK 8 and Gradle 8.14.6. From the repository root, run the client against a compatible server. The default address is `127.0.0.1:43594`.

```sh
gradle runClient
```

For rs-majula, check `server.host` and `server.port` in [config/majula.properties](config/majula.properties), then run the Majula profile.

```sh
gradle runMajula
```

## Build and test

```sh
gradle test :compileClientJava
gradle clientJar
```

The second command creates `client-current.jar` in the repository root.
