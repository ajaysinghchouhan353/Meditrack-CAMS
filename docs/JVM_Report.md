# JVM Report — MediTrack

Updated: 2026-11-27

MediTrack is compiled for Java 17. This report explains the JVM concepts needed to build and run the project; it does not claim unmeasured startup, memory, or throughput figures.

## JDK, JRE, and JVM

- **JDK (Java Development Kit):** the JVM, Java runtime libraries, compiler (`javac`), and development tools. Use a Java 17 JDK to build MediTrack.
- **JRE (Java Runtime Environment):** the JVM and runtime libraries needed to run Java applications. Some modern Java distributions do not provide a separate JRE installer.
- **JVM (Java Virtual Machine):** loads and executes Java bytecode (`.class` files). The JVM implementation is specific to an operating system and CPU architecture.

## Class loading

When MediTrack starts, the JVM loads classes as they are needed. The standard loader hierarchy includes:

1. **Bootstrap loader** — loads core Java platform classes.
2. **Platform loader** — loads platform modules and libraries.
3. **Application (system) loader** — loads application and dependency classes from the class path or module path.

The usual loading process is loading, linking (verification, preparation, and resolution), and initialization. Parent delegation lets a loader ask its parent before trying to load a class itself. MediTrack classes such as `com.airtribe.meditrack.Main` are available to the application loader from the project output and packaged JAR.

## Runtime data areas

| Area | Scope | Purpose |
|---|---|---|
| Heap | Shared by JVM threads | Objects and arrays, including MediTrack entities and collections. Garbage collection reclaims unreachable objects. |
| JVM stack | One per thread | Stack frames for method calls, local variables, and intermediate values. |
| PC register | One per thread | Identifies the current JVM instruction for that thread; its value is undefined while executing a native method. |
| Native method stack | Per thread (implementation-dependent) | Supports calls into native code. |
| Method area | Shared logical area | Class metadata, runtime constant pools, and method data. The JVM specification defines the area, not its physical implementation. HotSpot stores much class metadata in native Metaspace. |

For example, the `main` call and its local variables are associated with a stack frame; created `Doctor`, `Patient`, and `Appointment` instances are heap objects.

## Execution engine

After class loading and bytecode verification, the execution engine runs bytecode. A JVM can interpret bytecode, compile frequently executed methods to native machine code, and use garbage collection to reclaim unreachable heap objects. MediTrack does not configure a custom garbage collector; the selected Java 17 runtime uses its defaults unless the operator supplies JVM flags.

### Interpreter versus JIT compiler

| Interpreter | Just-in-time (JIT) compiler |
|---|---|
| Executes bytecode instructions without first compiling the whole method. | Compiles frequently used code to native instructions at runtime. |
| Avoids compilation work and is useful during startup or for code run only briefly. | Can improve throughput for hot code, at the cost of compilation work and native-code memory. |
| Repeated execution continues to incur interpretation work. | Uses runtime profiling and optimization; compilation timing and thresholds depend on the JVM. |

Modern HotSpot JVMs commonly use tiered compilation. The exact tiers, thresholds, and performance improvement are implementation- and workload-dependent; fixed invocation counts or speedup claims are not portable guarantees.

## “Write Once, Run Anywhere”

`javac` compiles Java source to platform-neutral bytecode. A compatible JVM for each target platform can execute that bytecode, so the same compiled application can usually run on different operating systems without recompiling its Java source.

This portability has limits: native libraries, file paths, environment variables, encodings, permissions, and behavior tied to a particular JDK or operating system may still require adaptation. MediTrack uses Java APIs and should be built and run with a compatible Java 17 runtime.

## JVM concepts used by MediTrack

- Maven compiles the source with Java 17 settings in `pom.xml`.
- The JAR manifest points to `com.airtribe.meditrack.Main`.
- `DataStore` protects its internal list and ID index during structural operations; iterators are snapshots.
- `IdGenerator` uses `AtomicLong` counters, which are advanced past IDs loaded from persisted data.
- `NotificationService` uses a daemon `Timer` for scheduled reminder tasks.
- `AppConfig` uses a `volatile` singleton reference and synchronization for lazy initialization.

These are educational examples, not evidence that the console application has been load-tested or is suitable for handling real patient data.

## Verification commands

```text
java -version
javac -version
mvn -version
mvn test
mvn exec:java "-Dexec.mainClass=com.airtribe.meditrack.test.TestRunner"
```

`mvn test` verifies compilation and runs configured automated tests (none are currently registered). `TestRunner` is a separate manual test harness; execute it explicitly with the final command.
