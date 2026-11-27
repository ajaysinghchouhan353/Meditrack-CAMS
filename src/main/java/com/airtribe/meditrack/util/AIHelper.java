package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.AppointmentStatus;
import com.airtribe.meditrack.constants.Specialization;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Doctor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Rule-based doctor recommendations and appointment-slot suggestions.
 */
public final class AIHelper {
    private AIHelper() {
    }

    public static Specialization recommendSpecialization(String symptoms) {
        if (symptoms == null || symptoms.trim().isEmpty()) {
            return Specialization.GENERAL;
        }
        String text = symptoms.toLowerCase(Locale.ROOT);
        if (matches(text, "chest", "heart", "blood pressure", "palpitation")) {
            return Specialization.CARDIOLOGY;
        }
        if (matches(text, "headache", "seizure", "brain", "dizziness", "nerve")) {
            return Specialization.NEUROLOGY;
        }
        if (matches(text, "bone", "fracture", "joint", "knee", "back pain")) {
            return Specialization.ORTHOPEDICS;
        }
        if (matches(text, "skin", "rash", "itch", "hair", "acne")) {
            return Specialization.DERMATOLOGY;
        }
        if (matches(text, "child", "infant", "fever", "vaccin")) {
            return Specialization.PEDIATRICS;
        }
        if (matches(text, "anxiety", "depression", "stress", "mental")) {
            return Specialization.PSYCHIATRY;
        }
        if (matches(text, "operation", "injury", "wound", "surgery")) {
            return Specialization.SURGERY;
        }
        return Specialization.GENERAL;
    }

    public static List<Doctor> recommendDoctors(String symptoms, List<Doctor> doctors) {
        if (doctors == null) {
            return List.of();
        }
        Specialization recommended = recommendSpecialization(symptoms);
        return doctors.stream()
                .filter(Doctor::isAvailable)
                .filter(doctor -> doctor.getSpecialty() == recommended)
                .sorted(Comparator
                        .comparingInt(Doctor::getYearsOfExperience)
                        .reversed()
                        .thenComparing(Doctor::getName))
                .toList();
    }

    public static List<LocalDateTime> suggestAppointmentSlots(
            String doctorId,
            LocalDate date,
            List<Appointment> appointments,
            int numberOfSlots) {
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("Doctor ID cannot be blank");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Appointment date cannot be in the past");
        }
        if (appointments == null) {
            appointments = List.of();
        }
        if (numberOfSlots < 1) {
            return List.of();
        }

        List<LocalDateTime> suggestions = new ArrayList<>();
        for (int hour = 9; hour <= 16 && suggestions.size() < numberOfSlots; hour++) {
            for (int minute : new int[]{0, 30}) {
                LocalDateTime candidate = date.atTime(hour, minute);
                if (candidate.isBefore(LocalDateTime.now())) {
                    continue;
                }
                if (isOccupied(candidate, doctorId, appointments)) {
                    continue;
                }
                suggestions.add(candidate);
                if (suggestions.size() == numberOfSlots) {
                    break;
                }
            }
        }
        return List.copyOf(suggestions);
    }

    public static String suggestDoctors(String specialty) {
        return "Rule-based recommendation: review available " + specialty
                + " doctors by experience and availability.";
    }

    public static String predictOptimalSlots(String doctorId) {
        return "Rule-based slot suggestion: check 09:00-17:00 on future dates "
                + "and exclude times already booked for doctor " + doctorId + ".";
    }

    private static boolean isOccupied(LocalDateTime candidate, String doctorId,
                                      List<Appointment> appointments) {
        LocalDateTime candidateEnd = candidate.plusMinutes(30);
        for (Appointment appointment : appointments) {
            if (!doctorId.equals(appointment.getDoctorId())
                    || appointment.getStatus() == AppointmentStatus.CANCELLED
                    || appointment.getStatus() == AppointmentStatus.COMPLETED
                    || appointment.getStatus() == AppointmentStatus.NO_SHOW) {
                continue;
            }
            LocalDateTime start = appointment.getAppointmentDateTime();
            LocalDateTime end = start.plusMinutes(30);
            if (candidate.isBefore(end) && candidateEnd.isAfter(start)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matches(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
