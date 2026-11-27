package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;

import java.util.Comparator;

public final class EntityComparators {
    public static final Comparator<Doctor> DOCTORS_BY_NAME =
            Comparator.comparing(Doctor::getName, Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER))
                    .thenComparing(Doctor::getId);

    public static final Comparator<Patient> PATIENTS_BY_NAME =
            Comparator.comparing(Patient::getName, Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER))
                    .thenComparing(Patient::getId);

    public static final Comparator<Appointment> APPOINTMENTS_BY_TIME =
            Comparator.comparing(Appointment::getAppointmentDateTime,
                            Comparator.nullsFirst(Comparator.naturalOrder()))
                    .thenComparing(Appointment::getId);

    private EntityComparators() {
    }
}
