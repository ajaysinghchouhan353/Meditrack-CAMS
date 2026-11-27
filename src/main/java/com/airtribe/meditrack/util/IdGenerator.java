package com.airtribe.meditrack.util;

import com.airtribe.meditrack.interfaces.Searchable;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Utility class for generating unique IDs.
 */
public class IdGenerator {
    private static final AtomicInteger ID_GENERATION_REQUEST_COUNT = new AtomicInteger();
    private static final AtomicLong DOCTOR_ID_COUNTER = new AtomicLong(1000);
    private static final AtomicLong PATIENT_ID_COUNTER = new AtomicLong(2000);
    private static final AtomicLong APPOINTMENT_ID_COUNTER = new AtomicLong(3000);
    private static final AtomicLong BILL_ID_COUNTER = new AtomicLong(4000);

    private IdGenerator() {
        // Private constructor to prevent instantiation
    }

    /**
     * Generate a unique doctor ID.
     * @return unique doctor ID
     */
    public static String generateDoctorId() {
        ID_GENERATION_REQUEST_COUNT.incrementAndGet();
        return "DOC" + DOCTOR_ID_COUNTER.getAndIncrement();
    }

    /**
     * Generate a unique patient ID.
     * @return unique patient ID
     */
    public static String generatePatientId() {
        ID_GENERATION_REQUEST_COUNT.incrementAndGet();
        return "PAT" + PATIENT_ID_COUNTER.getAndIncrement();
    }

    /**
     * Generate a unique appointment ID.
     * @return unique appointment ID
     */
    public static String generateAppointmentId() {
        ID_GENERATION_REQUEST_COUNT.incrementAndGet();
        return "APT" + APPOINTMENT_ID_COUNTER.getAndIncrement();
    }

    /**
     * Generate a unique bill ID.
     * @return unique bill ID
     */
    public static String generateBillId() {
        ID_GENERATION_REQUEST_COUNT.incrementAndGet();
        return "BILL" + BILL_ID_COUNTER.getAndIncrement();
    }

    public static int getIdGenerationRequestCount() {
        return ID_GENERATION_REQUEST_COUNT.get();
    }

    public static void synchronizeCounters(Iterable<? extends Searchable> doctors,
                                           Iterable<? extends Searchable> patients,
                                           Iterable<? extends Searchable> appointments,
                                           Iterable<? extends Searchable> bills) {
        synchronizeCounter(DOCTOR_ID_COUNTER, doctors, "DOC");
        synchronizeCounter(PATIENT_ID_COUNTER, patients, "PAT");
        synchronizeCounter(APPOINTMENT_ID_COUNTER, appointments, "APT");
        synchronizeCounter(BILL_ID_COUNTER, bills, "BILL");
    }

    private static void synchronizeCounter(AtomicLong counter,
                                           Iterable<? extends Searchable> entities,
                                           String prefix) {
        Objects.requireNonNull(entities, "entities");
        long next = counter.get();
        for (Searchable entity : entities) {
            String id = entity.getId();
            if (id != null && id.startsWith(prefix)) {
                String suffix = id.substring(prefix.length());
                if (suffix.isEmpty() || !suffix.chars().allMatch(Character::isDigit)) {
                    continue;
                }
                try {
                    long value = Long.parseLong(suffix);
                    if (value == Long.MAX_VALUE) {
                        throw new IllegalArgumentException("ID counter exhausted for prefix " + prefix);
                    }
                    next = Math.max(next, value + 1);
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("Invalid persisted ID: " + id, exception);
                }
            }
        }
        counter.accumulateAndGet(next, Math::max);
    }

    /**
     * Reset ID counters (useful for testing).
     */
    public static void resetCounters() {
        ID_GENERATION_REQUEST_COUNT.set(0);
        DOCTOR_ID_COUNTER.set(1000);
        PATIENT_ID_COUNTER.set(2000);
        APPOINTMENT_ID_COUNTER.set(3000);
        BILL_ID_COUNTER.set(4000);
    }
}
