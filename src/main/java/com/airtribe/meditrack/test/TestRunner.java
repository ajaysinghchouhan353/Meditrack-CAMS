package com.airtribe.meditrack.test;

import com.airtribe.meditrack.constants.AppointmentStatus;
import com.airtribe.meditrack.constants.Specialization;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.service.NotificationService;
import com.airtribe.meditrack.util.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * TestRunner for manual testing of MediTrack functionality.
 * This class runs various tests without using a testing framework.
 */
public class TestRunner {
    private static DoctorService doctorService;
    private static PatientService patientService;
    private static AppointmentService appointmentService;
    
    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;

    public static void main(String[] args) {
        initializeServices();
        runAllTests();
        printTestSummary();
        if (failedTests > 0) {
            System.exit(1);
        }
    }

    private static void initializeServices() {
        DataStore<Doctor> doctorStore = new DataStore<>();
        DataStore<Patient> patientStore = new DataStore<>();
        DataStore<Appointment> appointmentStore = new DataStore<>();

        NotificationService notificationService = new NotificationService();
        
        doctorService = new DoctorService(doctorStore);
        patientService = new PatientService(patientStore);
        appointmentService = new AppointmentService(appointmentStore, doctorService, patientService, notificationService);
    }

    private static void runAllTests() {
        System.out.println("=====================================");
        System.out.println("  MEDITRACK - TEST RUNNER");
        System.out.println("=====================================\n");

        // Doctor Service Tests
        testDoctorRegistration();
        testDoctorRetrieval();
        testGetDoctorsBySpecialty();

        // Patient Service Tests
        testPatientRegistration();
        testPatientRetrieval();
        testGetPatientsByBloodGroup();

        // Appointment Service Tests
        testAppointmentBooking();
        testAppointmentRetrieval();
        testCancelAppointment();

        // Additional Appointment Tests (updated to match current implementation)
        testMarkAppointmentCompleted();
        testAddAppointmentNotes();
        testGetAppointmentsByStatus();

        // Utility Tests
        testValidation();
        testDateUtil();
        testCsvRoundTrip();
        testDataStoreIdentityAndIteration();
        testDataStoreConcurrentAccess();
        testCloneSemantics();
        testPatientAndDoctorCrud();
        testBillSummaryIsDefensive();
        testBillSerializationKeepsStrategy();
        testIdGenerator();
        testSingletonInitialization();
        testAIRecommendations();
        testAppointmentAndBillingEdgeCases();
    }

    private static void testDoctorRegistration() {
        test("Doctor Registration", () -> {
            Doctor doctor = doctorService.registerDoctor(
                "Dr. Test", "test@hospital.com", "9999999999",
                "Test City", "General", "LIC100", 10
            );
            return doctor != null && doctor.getId().startsWith("DOC");
        });
    }

    private static void testCsvRoundTrip() {
        test("CSV round-trip with escaped fields", () -> {
            Path directory = Files.createTempDirectory("meditrack-csv-test");
            Path doctorFile = directory.resolve("doctors.csv");
            Path patientFile = directory.resolve("patients.csv");
            Path appointmentFile = directory.resolve("appointments.csv");
            try {
                Doctor doctor = new Doctor("DOC-C1", "Dr. Cardio, \"A\"", "doctor@example.com",
                        "9876543210", "Address, Suite 2", "Cardiology", "LIC-C1", 8);
                doctor.setAvailable(false);
                Patient patient = new Patient("PAT-C1", "Patient, \"B\"", "patient@example.com",
                        "9876543211", "Line one,\nLine two", LocalDate.of(1990, 1, 1),
                        "Female", "O+");
                patient.setMedicalHistory("History, with \"quotes\"\nand a second line");
                patient.addMedicalHistoryEntry("Medication A, dosage 5");
                patient.addMedicalHistoryEntry("Line two\nwith details");
                Appointment appointment = new Appointment("APT-C1", doctor.getId(), patient.getId(),
                        LocalDateTime.of(2026, 12, 1, 10, 30), "Reason, \"quoted\"\ncontinued");
                appointment.addTag("follow-up, urgent");
                appointment.addTag("tag with \"quotes\"");

                CSVUtil.writeDoctorsToCSV(doctorFile.toString(), List.of(doctor));
                CSVUtil.writePatientsToCSV(patientFile.toString(), List.of(patient));
                CSVUtil.writeAppointmentsToCSV(appointmentFile.toString(), List.of(appointment));

                Doctor importedDoctor = CSVUtil.readDoctorsFromCSV(doctorFile.toString()).get(0);
                Patient importedPatient = CSVUtil.readPatientsFromCSV(patientFile.toString()).get(0);
                Appointment importedAppointment =
                        CSVUtil.readAppointmentsFromCSV(appointmentFile.toString()).get(0);
                return importedDoctor.getName().equals(doctor.getName())
                        && !importedDoctor.isAvailable()
                        && importedPatient.getAddress().equals(patient.getAddress())
                        && importedPatient.getMedicalHistory().equals(patient.getMedicalHistory())
                        && importedPatient.getMedicalHistoryEntries().equals(patient.getMedicalHistoryEntries())
                        && importedAppointment.getReason().equals(appointment.getReason())
                        && importedAppointment.getTags().equals(appointment.getTags())
                        && importedAppointment.getStatus() == appointment.getStatus();
            } finally {
                Files.deleteIfExists(doctorFile);
                Files.deleteIfExists(patientFile);
                Files.deleteIfExists(appointmentFile);
                Files.deleteIfExists(directory);
            }
        });
    }

    private static void testDataStoreIdentityAndIteration() {
        test("DataStore identity, uniqueness, iterator snapshot", () -> {
            DataStore<Patient> store = new DataStore<>();
            Patient first = new Patient("PAT-STORE-1", "First", "first@example.com",
                    "9876543210", "Address", LocalDate.of(1990, 1, 1), "Female", "A+");
            Patient sameIdentity = new Patient("PAT-STORE-1", "Different name", "other@example.com",
                    "9876543211", "Other address", LocalDate.of(1991, 1, 1), "Male", "B+");
            store.add(first);
            boolean duplicateRejected = false;
            try {
                store.add(sameIdentity);
            } catch (IllegalArgumentException expected) {
                duplicateRejected = true;
            }
            boolean valueEquality = first.equals(sameIdentity)
                    && first.hashCode() == sameIdentity.hashCode();
            var iterator = store.iterator();
            store.add(new Patient("PAT-STORE-2", "Second", "second@example.com",
                    "9876543212", "Address", LocalDate.of(1992, 1, 1), "Male", "O+"));
            int snapshotCount = 0;
            while (iterator.hasNext()) {
                iterator.next();
                snapshotCount++;
            }
            return duplicateRejected && valueEquality && snapshotCount == 1
                    && store.size() == 2 && first.hasId("PAT-STORE-1");
        });
    }

    private static void testDataStoreConcurrentAccess() {
        test("DataStore concurrent writes", () -> {
            DataStore<Patient> store = new DataStore<>();
            ExecutorService executor = Executors.newFixedThreadPool(4);
            try {
                List<Future<?>> tasks = new java.util.ArrayList<>();
                for (int worker = 0; worker < 4; worker++) {
                    final int workerId = worker;
                    tasks.add(executor.submit(() -> {
                        for (int index = 0; index < 100; index++) {
                            String id = "PAT-" + workerId + "-" + index;
                            store.add(new Patient(id, "Patient " + id, "p" + index + "@example.com",
                                    "9876543210", "Address", LocalDate.of(1990, 1, 1),
                                    "Female", "A+"));
                            store.filter(patient -> patient.getName().startsWith("Patient "));
                        }
                    }));
                }
                for (Future<?> task : tasks) {
                    task.get();
                }
                return store.size() == 400 && store.getAll().size() == 400;
            } finally {
                executor.shutdownNow();
            }
        });
    }

    private static void testPatientAndDoctorCrud() {
        test("Patient and doctor CRUD", () -> {
            Doctor doctor = doctorService.registerDoctor(
                    "CRUD Doctor", "crud-doctor@example.com", "9876543200",
                    "Clinic", "General", "LIC-CRUD", 4);
            Doctor changedDoctor = new Doctor(
                    doctor.getId(), "Updated Doctor", doctor.getEmail(), doctor.getPhoneNumber(),
                    doctor.getAddress(), doctor.getSpecialty(), doctor.getLicenseNumber(),
                    doctor.getYearsOfExperience());
            boolean doctorUpdated = doctorService.updateDoctor(doctor.getId(), changedDoctor);
            boolean doctorDeleted = doctorService.deleteDoctor(doctor.getId());

            Patient patient = patientService.registerPatient(
                    "CRUD Patient", "crud-patient@example.com", "9876543201",
                    "Clinic", LocalDate.of(1990, 1, 1), "Female", "A+");
            Patient changedPatient = new Patient(
                    patient.getId(), "Updated Patient", patient.getEmail(), patient.getPhoneNumber(),
                    patient.getAddress(), patient.getDateOfBirth(), patient.getGender(),
                    patient.getBloodGroup());
            boolean patientUpdated = patientService.updatePatient(patient.getId(), changedPatient);
            boolean patientDeleted = patientService.deletePatient(patient.getId());

            return doctorUpdated && doctorDeleted && patientUpdated && patientDeleted
                    && doctorService.getDoctorById(doctor.getId()).isEmpty()
                    && patientService.getPatientById(patient.getId()).isEmpty();
        });
    }

    private static void testCloneSemantics() {
        test("Patient and appointment shallow/deep copies", () -> {
            Patient patient = new Patient("PAT-CLONE-1", "Clone Patient", "clone@example.com",
                    "9876543210", "Address", LocalDate.of(1990, 1, 1), "Female", "O+");
            patient.addMedicalHistoryEntry("Initial entry");
            Patient shallowPatient = patient.shallowCopy();
            Patient deepPatient = patient.clone();
            patient.addMedicalHistoryEntry("Added after copy");

            Appointment appointment = new Appointment("APT-CLONE-1", "DOC-CLONE-1",
                    patient.getId(), LocalDateTime.of(2026, 12, 1, 11, 0), "Checkup");
            appointment.addTag("initial");
            Appointment shallowAppointment = appointment.shallowCopy();
            Appointment deepAppointment = appointment.clone();
            appointment.addTag("added after copy");

            return shallowPatient.getMedicalHistoryEntries().size() == 2
                    && deepPatient.getMedicalHistoryEntries().size() == 1
                    && shallowAppointment.getTags().size() == 2
                    && deepAppointment.getTags().size() == 1
                    && Patient.deepCopy(patient).getMedicalHistoryEntries().size() == 2
                    && Appointment.deepCopy(appointment).getTags().size() == 2;
        });
    }

    private static void testBillSummaryIsDefensive() {
        test("BillSummary immutable bill snapshots", () -> {
            Bill bill = new Bill("BILL-S1", "APT-S1", "PAT-S1", "DOC-S1", 500.0);
            bill.setLabCharges(100.0);
            BillSummary summary = new BillSummary("PAT-S1", "Patient", List.of(bill));
            double snapshotAmount = summary.getBills().get(0).totalAmount();
            bill.setConsultationFee(900.0);
            boolean listImmutable = false;
            try {
                summary.getBills().clear();
            } catch (UnsupportedOperationException expected) {
                listImmutable = true;
            }
            return listImmutable && summary.getBills().size() == 1
                    && bill.hasAmountDue()
                    && summary.getBills().get(0).totalAmount() == snapshotAmount
                    && summary.getTotalAmount() == snapshotAmount;
        });
    }

    private static void testBillSerializationKeepsStrategy() {
        test("Bill serialization preserves billing strategy", () -> {
            Path file = Files.createTempFile("meditrack-bill-test", ".ser");
            try {
                DataStore<Bill> source = new DataStore<>();
                Bill bill = new Bill("BILL-SERIAL-1", "APT-S1", "PAT-S1", "DOC-S1", 500.0);
                bill.setBillingStrategy(new BillingStrategies.StandardBillingStrategy());
                bill.setLabCharges(100.0);
                double expected = bill.getTotalAmount();
                source.add(bill);
                source.serialize(file.toString());

                DataStore<Bill> restored = new DataStore<>();
                restored.deserialize(file.toString());
                Bill restoredBill = restored.findById(bill.getId()).orElseThrow();
                restoredBill.setMedicineCharges(50.0);
                return restoredBill.getBillingStrategy() != null
                        && restoredBill.getTotalAmount() > expected;
            } finally {
                Files.deleteIfExists(file);
            }
        });
    }

    private static void testDoctorRetrieval() {
        test("Doctor Retrieval", () -> {
            Doctor doctor = doctorService.registerDoctor(
                "Dr. Retrieve", "retrieve@hospital.com", "8888888888",
                "Test City", "Cardiology", "LIC101", 8
            );
            Optional<Doctor> retrieved = doctorService.getDoctorById(doctor.getId());
            return retrieved.isPresent() && retrieved.get().getName().equals("Dr. Retrieve");
        });
    }

    private static void testGetDoctorsBySpecialty() {
        test("Get Doctors by Specialty", () -> {
            doctorService.registerDoctor(
                "Dr. Cardio", "cardio@hospital.com", "7777777777",
                "Test City", "Cardiology", "LIC102", 5
            );
            List<Doctor> cardio = doctorService.getDoctorsBySpecialty("Cardiology");
            return cardio.size() >= 1;
        });
    }

    private static void testPatientRegistration() {
        test("Patient Registration", () -> {
            Patient patient = patientService.registerPatient(
                "Test Patient", "patient@email.com", "9111111111",
                "Test City", LocalDate.of(1990, 1, 1), "Male", "O+"
            );
            return patient != null && patient.getId().startsWith("PAT");
        });
    }

    private static void testPatientRetrieval() {
        test("Patient Retrieval", () -> {
            Patient patient = patientService.registerPatient(
                "Retrieve Patient", "retrieve@email.com", "9222222222",
                "Test City", LocalDate.of(1995, 5, 5), "Female", "B+"
            );
            Optional<Patient> retrieved = patientService.getPatientById(patient.getId());
            return retrieved.isPresent() && retrieved.get().getName().equals("Retrieve Patient");
        });
    }

    private static void testGetPatientsByBloodGroup() {
        test("Get Patients by Blood Group", () -> {
            patientService.registerPatient(
                "Blood Type Test", "blood@email.com", "9333333333",
                "Test City", LocalDate.of(1998, 8, 8), "Male", "A+"
            );
            List<Patient> aPositive = patientService.getPatientsByBloodGroup("A+");
            return aPositive.size() >= 1;
        });
    }

    private static void testAppointmentBooking() {
        test("Appointment Booking", () -> {
            Doctor doctor = doctorService.registerDoctor(
                "Dr. Appointment", "apt@hospital.com", "9444444444",
                "Test City", "General", "LIC103", 7
            );
            Patient patient = patientService.registerPatient(
                "Apt Patient", "aptpatient@email.com", "9555555555",
                "Test City", LocalDate.of(2000, 1, 1), "Male", "O+"
            );
            Appointment apt = appointmentService.bookAppointment(
                doctor.getId(), patient.getId(),
                futureAppointmentTime(2, 10, 0),
                "Test appointment"
            );
            return apt != null && apt.getId().startsWith("APT");
        });
    }

    private static void testAppointmentRetrieval() {
        test("Appointment Retrieval", () -> {
            Doctor doctor = doctorService.registerDoctor(
                "Dr. AptRetrieve", "aptret@hospital.com", "9666666666",
                "Test City", "General", "LIC104", 6
            );
            Patient patient = patientService.registerPatient(
                "AptRetrieve Patient", "aptretrieve@email.com", "9777777777",
                "Test City", LocalDate.of(2001, 2, 2), "Female", "AB+"
            );
            Appointment apt = appointmentService.bookAppointment(
                doctor.getId(), patient.getId(),
                futureAppointmentTime(3, 14, 30),
                "Retrieval test"
            );
            Optional<Appointment> retrieved = appointmentService.getAppointmentById(apt.getId());
            return retrieved.isPresent();
        });
    }

    private static void testCancelAppointment() {
        test("Cancel Appointment", () -> {
            Doctor doctor = doctorService.registerDoctor(
                "Dr. Cancel", "cancel@hospital.com", "9888888888",
                "Test City", "General", "LIC105", 4
            );
            Patient patient = patientService.registerPatient(
                "Cancel Patient", "cancel@email.com", "9111111112",
                "Test City", LocalDate.of(2002, 3, 3), "Male", "A-"
            );
            Appointment apt = appointmentService.bookAppointment(
                doctor.getId(), patient.getId(),
                futureAppointmentTime(4, 11, 0),
                "Cancel test"
            );
            appointmentService.cancelAppointment(apt.getId());
            Optional<Appointment> cancelled = appointmentService.getAppointmentById(apt.getId());
            return cancelled.isPresent() && cancelled.get().getStatus().equals(AppointmentStatus.CANCELLED);
        });
    }

    private static LocalDateTime futureAppointmentTime(int daysAhead, int hour, int minute) {
        return LocalDateTime.now()
            .plusDays(daysAhead)
            .withHour(hour)
            .withMinute(minute)
            .withSecond(0)
            .withNano(0);
    }

    private static void testMarkAppointmentCompleted() {
        test("Mark Appointment Completed", () -> {
            Doctor doctor = doctorService.registerDoctor(
                "Dr. Complete", "complete@hospital.com", "9000000000",
                "Test City", "General", "LIC200", 3
            );
            Patient patient = patientService.registerPatient(
                "Complete Patient", "completepatient@email.com", "9110000000",
                "Test City", LocalDate.of(1999, 9, 9), "Male", "O+"
            );
            Appointment apt = appointmentService.bookAppointment(
                doctor.getId(), patient.getId(), futureAppointmentTime(1, 9, 0), "Complete test"
            );
            boolean updated = appointmentService.markAppointmentCompleted(apt.getId());
            Optional<Appointment> retrieved = appointmentService.getAppointmentById(apt.getId());
            return updated && retrieved.isPresent() && retrieved.get().getStatus().equals(AppointmentStatus.COMPLETED);
        });
    }

    private static void testAddAppointmentNotes() {
        test("Add Appointment Notes", () -> {
            Doctor doctor = doctorService.registerDoctor(
                "Dr. Notes", "notes@hospital.com", "9220000000",
                "Test City", "General", "LIC201", 2
            );
            Patient patient = patientService.registerPatient(
                "Notes Patient", "notespatient@email.com", "9330000000",
                "Test City", LocalDate.of(1992, 2, 2), "Female", "A+"
            );
            Appointment apt = appointmentService.bookAppointment(
                doctor.getId(), patient.getId(), futureAppointmentTime(2, 15, 0), "Notes test"
            );
            boolean updated = appointmentService.addAppointmentNotes(apt.getId(), "Patient showed symptoms");
            Optional<Appointment> retrieved = appointmentService.getAppointmentById(apt.getId());
            return updated && retrieved.isPresent() && retrieved.get().getNotes() != null && !retrieved.get().getNotes().isEmpty();
        });
    }

    private static void testGetAppointmentsByStatus() {
        test("Get Appointments by Status", () -> {
            // Create confirmed and cancelled appointments
            Doctor doctor = doctorService.registerDoctor(
                "Dr. Status", "status@hospital.com", "9440000000",
                "Test City", "General", "LIC202", 1
            );
            Patient patient = patientService.registerPatient(
                "Status Patient", "statuspatient@email.com", "9550000000",
                "Test City", LocalDate.of(1990, 4, 4), "Male", "B+"
            );
            Appointment apt1 = appointmentService.bookAppointment(doctor.getId(), patient.getId(), futureAppointmentTime(3, 10, 0), "Status1");
            Appointment apt2 = appointmentService.bookAppointment(doctor.getId(), patient.getId(), futureAppointmentTime(4, 11, 0), "Status2");
            // Cancel one
            appointmentService.cancelAppointment(apt2.getId());
            // Mark first as completed
            appointmentService.markAppointmentCompleted(apt1.getId());
            // Verify
            int completed = appointmentService.getAppointmentsByStatus(AppointmentStatus.COMPLETED).size();
            int cancelled = appointmentService.getAppointmentsByStatus(AppointmentStatus.CANCELLED).size();
            return completed >= 1 && cancelled >= 1;
        });
    }

    private static void testValidation() {
        test("Email Validation", () -> Validator.isValidEmail("test@email.com"));
        test("Phone Validation", () -> Validator.isValidPhoneNumber("9876543210"));
        test("Not Empty Validation", () -> Validator.isNotEmpty("valid"));
    }

    private static void testIdGenerator() {
        test("Doctor ID Generation", () -> {
            IdGenerator.resetCounters();
            Doctor importedDoctor = new Doctor("DOC-IMPORTED", "Imported", "imported@example.com",
                    "9876543210", "Address", "General", "LIC-I", 1);
            Doctor persistedDoctor = new Doctor("DOC1234", "Persisted", "persisted@example.com",
                    "9876543210", "Address", "General", "LIC-P", 5);
            IdGenerator.synchronizeCounters(
                    List.of(importedDoctor, persistedDoctor), List.of(), List.of(), List.of());
            String id = IdGenerator.generateDoctorId();
            IdGenerator.resetCounters();
            return id.equals("DOC1235");
        });
    }

    private static void testSingletonInitialization() {
        test("Eager and lazy singleton initialization", () ->
                EagerAppConfig.getInstance() == EagerAppConfig.getInstance()
                        && AppConfig.getInstance() == AppConfig.getInstance());
    }

    private static void testAIRecommendations() {
        test("Rule-based doctor and slot recommendations", () -> {
            Doctor cardio = new Doctor(
                    "DOC-AI", "Dr. Heart", "heart@example.com", "9876543210",
                    "Mumbai", Specialization.CARDIOLOGY, "LIC-AI", 12);
            Doctor general = new Doctor(
                    "DOC-GENERAL", "Dr. General", "general@example.com", "9876543211",
                    "Mumbai", Specialization.GENERAL, "LIC-G", 8);

            List<Doctor> recommendations = AIHelper.recommendDoctors(
                    "chest pain and heartbeat irregularity",
                    List.of(general, cardio));

            LocalDate date = LocalDate.now().plusDays(7);
            LocalDateTime occupied = date.atTime(9, 0);
            Appointment appointment = new Appointment(
                    "APT-AI", "DOC-AI", "PAT-AI", occupied, "Cardiology consultation");
            List<LocalDateTime> slots = AIHelper.suggestAppointmentSlots(
                    "DOC-AI", date, List.of(appointment), 3);

            return recommendations.size() == 1
                    && recommendations.get(0).getId().equals("DOC-AI")
                    && slots.size() == 3
                    && !slots.contains(occupied)
                    && AIHelper.recommendDoctors("unrecognized symptoms", null).isEmpty();
        });

        test("AtomicInteger ID-generation counter", () -> {
            IdGenerator.resetCounters();
            IdGenerator.generateDoctorId();
            IdGenerator.generatePatientId();
            IdGenerator.generateAppointmentId();
            boolean counted = IdGenerator.getIdGenerationRequestCount() == 3;
            IdGenerator.resetCounters();
            return counted;
        });
    }

    private static void testAppointmentAndBillingEdgeCases() {
        test("Appointment overlap and confirmation edge cases", () -> {
            Optional<Appointment> existingAppointment = appointmentService.getAllAppointments().stream().findFirst();
            if (existingAppointment.isEmpty()) {
                return false;
            }
            Appointment first = existingAppointment.get();
            Optional<Doctor> doctorResult = doctorService.getDoctorById(first.getDoctorId());
            if (doctorResult.isEmpty()) {
                return false;
            }
            Doctor doctor = doctorResult.get();
            doctor.setAvailable(true);
            doctorService.updateDoctor(doctor.getId(), doctor);

            boolean confirmed = appointmentService.confirmAppointment(first.getId());

            boolean overlapRejected = false;
            try {
                appointmentService.bookAppointment(
                        first.getDoctorId(),
                        first.getPatientId(),
                        first.getAppointmentDateTime().plusMinutes(15),
                        "Overlap");
            } catch (InvalidDataException expected) {
                overlapRejected = true;
            }

            doctorService.setDoctorAvailability(doctor.getId(), false);
            boolean unavailableRejected = false;
            try {
                appointmentService.bookAppointment(
                        first.getDoctorId(), first.getPatientId(),
                        first.getAppointmentDateTime().plusDays(1), "Unavailable");
            } catch (InvalidDataException expected) {
                unavailableRejected = true;
            }

            return confirmed
                    && overlapRejected
                    && unavailableRejected
                    && first.getStatus() == AppointmentStatus.CONFIRMED;
        });

        test("Bill rejects invalid and non-finite amounts", () -> {
            boolean invalidFeeRejected = false;
            try {
                new Bill("BILL-EDGE", "APT-EDGE", "PAT-EDGE", "DOC-EDGE", -1.0);
            } catch (IllegalArgumentException expected) {
                invalidFeeRejected = true;
            }

            Bill bill = new Bill("BILL-EDGE-2", "APT-EDGE", "PAT-EDGE", "DOC-EDGE", 500.0);
            boolean invalidLabRejected = false;
            try {
                bill.setLabCharges(Double.NaN);
            } catch (IllegalArgumentException expected) {
                invalidLabRejected = true;
            }
            return invalidFeeRejected && invalidLabRejected;
        });
    }

    private static void testDateUtil() {
        test("Date Formatting", () -> {
            LocalDate date = LocalDate.of(2026, 3, 5);
            String formatted = DateUtil.formatDate(date);
            return formatted.equals("2026-03-05");
        });

        test("Date Parsing", () -> {
            LocalDate parsed = DateUtil.parseDate("2026-03-05");
            return parsed.getYear() == 2026 && parsed.getMonthValue() == 3;
        });
    }

    private static void test(String testName, TestCondition condition) {
        totalTests++;
        try {
            boolean result = condition.evaluate();
            if (result) {
                System.out.println("✓ PASS: " + testName);
                passedTests++;
            } else {
                System.out.println("✗ FAIL: " + testName);
                failedTests++;
            }
        } catch (Exception e) {
            System.out.println("✗ ERROR: " + testName + " - " + e.getMessage());
            failedTests++;
        }
    }

    private static void printTestSummary() {
        System.out.println("\n=====================================");
        System.out.println("  TEST SUMMARY");
        System.out.println("=====================================");
        System.out.println("Total Tests: " + totalTests);
        System.out.println("Passed: " + passedTests);
        System.out.println("Failed: " + failedTests);
        System.out.println("Success Rate: " + (totalTests > 0 ? 
            (passedTests * 100 / totalTests) + "%" : "0%"));
        System.out.println("=====================================");
    }

    /**
     * Functional interface for test conditions.
     */
    @FunctionalInterface
    interface TestCondition {
        boolean evaluate() throws Exception;
    }
}
