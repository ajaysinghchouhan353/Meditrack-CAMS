# Design Decisions — MediTrack

Updated: 2026-11-27

## Structure and domain model

- Keep domain objects in `entity`, business operations in `service`, reusable code in `util`, and interfaces in `interfaces`.
- `Person` and `MedicalEntity` hold private state. IDs are immutable so the `DataStore` index and entity equality remain consistent.
- `AppointmentStatus` and `Specialization` are enums. Unknown values are rejected rather than silently converted to a default.
- `BillSummary` is a final value object containing immutable bill snapshots, not references to mutable `Bill` instances.

## Storage and persistence

- `DataStore<T extends Searchable>` keeps insertion order in an `ArrayList` and provides ID lookup through a `HashMap`. A single lock protects structural changes; returned lists and iterators are snapshots.
- Java serialization is the application's `--loadData` persistence mechanism. After loading, `IdGenerator` advances its atomic counters past IDs already present in each store.
- `CSVUtil` provides escaped CSV import/export for doctors, patients, and appointments. Quoting, embedded commas, quotes, and line breaks are handled by the CSV parser.
- Serialization is convenient for this learning project; it is not a long-term, schema-stable storage format.

## Services and validation

- Service classes (`DoctorService`, `PatientService`, `AppointmentService`, and `BillService`) own validation and use `DataStore` for entity operations.
- `Main` exposes create, read, update, and delete operations for doctors and patients. The services remain usable independently of the console UI.
- File access uses UTF-8 and try-with-resources. Invalid CSV fields and invalid enum values are reported instead of being silently defaulted.

## Patterns and concurrency examples

- Strategy and Factory: `BillingStrategy` implementations calculate bills, and `BillFactory` selects the strategy.
- Observer: `AppointmentListener` and `NotificationService` publish appointment events.
- Template Method: `AbstractReportTemplate` defines analytics report generation.
- Singleton: `AppConfig` demonstrates lazy initialization with a volatile reference and synchronization.
- Concurrency: `AtomicLong` protects ID counters; `DataStore` synchronizes internal collection updates; `NotificationService` schedules reminders with a daemon `Timer`.

These are educational concurrency examples. Entity objects returned by services remain mutable, so callers should not concurrently mutate the same entity instance without coordination.

## Testing and documentation

- `TestRunner` is the project's manual harness and covers CRUD, persistence counter restoration, CSV round-trips, immutable summaries, and concurrent store writes.
- `mvn test` compiles the project and runs any configured test-framework tests; the manual harness must be run separately.
- `Setup_Instructions.md` describes environment setup and where to add genuine host-specific screenshots. `JVM_Report.md` covers the requested JVM fundamentals.
