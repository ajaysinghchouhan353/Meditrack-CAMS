# MediTrack Project Summary

Updated: 2026-11-27

## Purpose and status

MediTrack is an educational Java 17 console application for learning object-oriented programming, collections, persistence, concurrency basics, and design patterns. It is not a production medical system and must not be used to store real patient information.

## Implemented functionality

- Doctor, patient, appointment, and billing models with validation and service-layer operations.
- Console workflows for doctor and patient CRUD, appointment booking/cancellation, searching, and billing.
- Enum-based appointment statuses and medical specializations.
- Generic, synchronized `DataStore<T>` with ID lookup and snapshot iteration.
- CSV import/export with escaped fields, and Java serialization persistence loaded with `--loadData`.
- Patient and appointment shallow/deep-copy examples; immutable `BillSummary` snapshots.
- Billing strategies, bill factory, appointment observer notifications, and eager/lazy Singleton examples.
- Streams/lambdas, comparators, custom exceptions, and rule-based doctor recommendations.

## Package overview

| Package | Responsibility |
|---|---|
| `com.airtribe.meditrack` | Console entry point and menus |
| `entity` | Medical entities and billing value objects |
| `service` | Doctor, patient, appointment, notification, and billing logic |
| `util` | Validation, CSV, persistence support, ID generation, data storage, and patterns |
| `interfaces` | Search, payment, billing strategy, and notification contracts |
| `constants` | Application constants and enums |
| `exception` | Domain-specific exceptions |
| `test` | Standalone manual regression runner |

## Build and verification

Requires a Java 17 JDK and Maven.

```text
mvn test
mvn exec:java "-Dexec.mainClass=com.airtribe.meditrack.test.TestRunner"
mvn exec:java "-Dexec.mainClass=com.airtribe.meditrack.Main"
```

`mvn test` compiles the project; no JUnit tests are currently registered. Run the separate `TestRunner` command to execute the manual regression checks.

## Documentation

- [README](../README.md) — setup, usage, structure, and feature overview.
- [Setup Instructions](Setup_Instructions.md) — Java/Maven setup and screenshot checklist.
- [JVM Report](JVM_Report.md) — class loading, runtime areas, execution engine, JIT, and portability.
- [Design Decisions](Design_Decisions.md) — implementation choices and trade-offs.

The setup guide calls for screenshots captured on the mentee's actual machine; no fabricated screenshots are included.

## Limitations

- This is a learning project, not a clinically validated or production-hardened application.
- The manual runner is not a substitute for a maintained automated unit/integration test suite.
- `AIHelper` provides rule-based suggestions; it is not an AI/ML integration.
