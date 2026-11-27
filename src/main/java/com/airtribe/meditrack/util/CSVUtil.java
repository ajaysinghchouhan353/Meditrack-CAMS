package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.AppointmentStatus;
import com.airtribe.meditrack.constants.Specialization;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

/**
 * CSV import and export helpers for MediTrack records.
 */
public final class CSVUtil {
    private CSVUtil() {
    }

    public static void writeDoctorsToCSV(String filePath, List<Doctor> doctors) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        for (Doctor doctor : doctors) {
            rows.add(values(
                    doctor.getId(), doctor.getName(), doctor.getEmail(), doctor.getPhoneNumber(),
                    doctor.getAddress(), doctor.getSpecialty().getName(), doctor.getLicenseNumber(),
                    Integer.toString(doctor.getYearsOfExperience()), Boolean.toString(doctor.isAvailable())
            ));
        }
        writeRows(filePath,
                values("ID", "Name", "Email", "Phone", "Address", "Specialty", "License",
                        "Experience", "Available"),
                rows);
    }

    public static void writePatientsToCSV(String filePath, List<Patient> patients) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        for (Patient patient : patients) {
            rows.add(values(
                    patient.getId(), patient.getName(), patient.getEmail(), patient.getPhoneNumber(),
                    patient.getAddress(), patient.getDateOfBirth().toString(), patient.getGender(),
                    patient.getBloodGroup(), patient.getMedicalHistory(),
                    encodeItems(patient.getMedicalHistoryEntries())
            ));
        }
        writeRows(filePath,
                values("ID", "Name", "Email", "Phone", "Address", "DOB", "Gender",
                        "BloodGroup", "MedicalHistory", "MedicalHistoryEntries"),
                rows);
    }

    public static void writeAppointmentsToCSV(String filePath, List<Appointment> appointments)
            throws IOException {
        List<List<String>> rows = new ArrayList<>();
        for (Appointment appointment : appointments) {
            rows.add(values(
                    appointment.getId(), appointment.getDoctorId(), appointment.getPatientId(),
                    DateUtil.formatDateTime(appointment.getAppointmentDateTime()),
                    appointment.getStatus().getCode(), appointment.getReason(), appointment.getNotes(),
                    encodeItems(appointment.getTags())
            ));
        }
        writeRows(filePath,
                values("ID", "DoctorID", "PatientID", "DateTime", "Status", "Reason", "Notes", "Tags"),
                rows);
    }

    public static void writeBillsToCSV(String filePath, List<Bill> bills) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        for (Bill bill : bills) {
            rows.add(values(
                    bill.getId(), bill.getAppointmentId(), bill.getPatientId(), bill.getDoctorId(),
                    String.format(Locale.ROOT, "%.2f", bill.getConsultationFee()),
                    String.format(Locale.ROOT, "%.2f", bill.getLabCharges()),
                    String.format(Locale.ROOT, "%.2f", bill.getMedicineCharges()),
                    String.format(Locale.ROOT, "%.2f", bill.getTotalAmount()),
                    bill.getBillDate().toString(), Boolean.toString(bill.isPaid())
            ));
        }
        writeRows(filePath,
                values("ID", "AppointmentID", "PatientID", "DoctorID", "ConsultationFee",
                        "LabCharges", "MedicineCharges", "TotalAmount", "BillDate", "Paid"),
                rows);
    }

    public static List<Doctor> readDoctorsFromCSV(String filePath) throws IOException {
        List<Doctor> doctors = new ArrayList<>();
        for (List<String> row : dataRows(filePath)) {
            Doctor doctor = new Doctor(
                    field(row, 0), field(row, 1), field(row, 2), field(row, 3), field(row, 4),
                    parseSpecialization(field(row, 5)), field(row, 6),
                    Integer.parseInt(field(row, 7))
            );
            doctor.setAvailable(parseBoolean(field(row, 8), "Available"));
            doctors.add(doctor);
        }
        return doctors;
    }

    public static List<Patient> readPatientsFromCSV(String filePath) throws IOException {
        List<Patient> patients = new ArrayList<>();
        for (List<String> row : dataRows(filePath)) {
            Patient patient = new Patient(
                    field(row, 0), field(row, 1), field(row, 2), field(row, 3), field(row, 4),
                    LocalDate.parse(field(row, 5)), field(row, 6), field(row, 7)
            );
            if (row.size() > 8) {
                patient.setMedicalHistory(row.get(8));
            }
            if (row.size() > 9) {
                patient.setMedicalHistoryEntries(decodeItems(row.get(9)));
            }
            patients.add(patient);
        }
        return patients;
    }

    public static List<Appointment> readAppointmentsFromCSV(String filePath) throws IOException {
        List<Appointment> appointments = new ArrayList<>();
        for (List<String> row : dataRows(filePath)) {
            Appointment appointment = new Appointment(
                    field(row, 0), field(row, 1), field(row, 2),
                    DateUtil.parseDateTime(field(row, 3)), field(row, 5)
            );
            appointment.setStatus(parseAppointmentStatus(field(row, 4)));
            appointment.setNotes(field(row, 6));
            if (row.size() > 7) {
                appointment.setTags(decodeItems(row.get(7)));
            }
            appointments.add(appointment);
        }
        return appointments;
    }

    /**
     * Read physical lines for callers that need the original text representation.
     */
    public static List<String> readCSV(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        return Files.exists(path) ? Files.readAllLines(path, StandardCharsets.UTF_8) : new ArrayList<>();
    }

    public static List<List<String>> readCSVRecords(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            return List.of();
        }
        return parseCSV(Files.readString(path, StandardCharsets.UTF_8));
    }

    public static List<List<String>> parseCSV(String content) {
        if (content == null) {
            throw new IllegalArgumentException("CSV content cannot be null");
        }
        List<List<String>> records = new ArrayList<>();
        List<String> record = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean closedQuote = false;

        for (int i = 0; i < content.length(); i++) {
            char current = content.charAt(i);
            if (quoted) {
                if (current == '"') {
                    if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        quoted = false;
                        closedQuote = true;
                    }
                } else {
                    field.append(current);
                }
                continue;
            }

            if (closedQuote) {
                if (current == ',') {
                    record.add(field.toString());
                    field.setLength(0);
                    closedQuote = false;
                } else if (current == '\r' || current == '\n') {
                    records.add(finishRecord(record, field));
                    closedQuote = false;
                    if (current == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') {
                        i++;
                    }
                } else {
                    throw new IllegalArgumentException("Unexpected character after a quoted CSV field");
                }
                continue;
            }

            if (current == '"') {
                if (field.length() != 0) {
                    throw new IllegalArgumentException("Quote in an unquoted CSV field");
                }
                quoted = true;
            } else if (current == ',') {
                record.add(field.toString());
                field.setLength(0);
            } else if (current == '\r' || current == '\n') {
                records.add(finishRecord(record, field));
                if (current == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') {
                    i++;
                }
            } else {
                field.append(current);
            }
        }

        if (quoted) {
            throw new IllegalArgumentException("Unterminated quoted CSV field");
        }
        if (closedQuote || field.length() > 0 || !record.isEmpty()) {
            records.add(finishRecord(record, field));
        }
        return records;
    }

    private static List<String> finishRecord(List<String> record, StringBuilder field) {
        record.add(field.toString());
        List<String> completed = List.copyOf(record);
        record.clear();
        field.setLength(0);
        return completed;
    }

    private static List<List<String>> dataRows(String filePath) throws IOException {
        List<List<String>> records = readCSVRecords(filePath);
        if (records.isEmpty()) {
            return List.of();
        }
        return records.subList(1, records.size());
    }

    private static String field(List<String> row, int index) {
        if (index >= row.size()) {
            throw new IllegalArgumentException("CSV row is missing column " + (index + 1));
        }
        return row.get(index);
    }

    private static Specialization parseSpecialization(String value) {
        String specializationName = value.split(" - ", 2)[0].trim();
        for (Specialization specialization : Specialization.values()) {
            if (specialization.getName().equalsIgnoreCase(specializationName)
                    || specialization.name().equalsIgnoreCase(specializationName)) {
                return specialization;
            }
        }
        throw new IllegalArgumentException("Unknown doctor specialization: " + value);
    }

    private static boolean parseBoolean(String value, String columnName) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException("Invalid boolean in CSV column " + columnName + ": " + value);
    }

    private static String encodeItems(List<String> items) {
        return items.stream()
                .map(item -> ":" + Base64.getUrlEncoder().withoutPadding()
                        .encodeToString(item.getBytes(StandardCharsets.UTF_8)))
                .collect(java.util.stream.Collectors.joining(","));
    }

    private static List<String> decodeItems(String value) {
        if (value.isEmpty()) {
            return List.of();
        }
        List<String> items = new ArrayList<>();
        for (String encoded : value.split(",", -1)) {
            if (!encoded.startsWith(":")) {
                throw new IllegalArgumentException("Invalid encoded CSV list item");
            }
            byte[] bytes = Base64.getUrlDecoder().decode(encoded.substring(1));
            items.add(new String(bytes, StandardCharsets.UTF_8));
        }
        return items;
    }

    private static AppointmentStatus parseAppointmentStatus(String value) {
        String code = value.split(" - ", 2)[0].trim();
        for (AppointmentStatus status : AppointmentStatus.values()) {
            if (status.getCode().equalsIgnoreCase(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown appointment status: " + value);
    }

    private static void writeRows(String filePath, List<String> header, List<List<String>> rows)
            throws IOException {
        Path path = Paths.get(filePath);
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writeRow(writer, header);
            for (List<String> row : rows) {
                writeRow(writer, row);
            }
        }
    }

    private static void writeRow(BufferedWriter writer, List<String> fields) throws IOException {
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) {
                writer.write(',');
            }
            writer.write(escape(fields.get(i)));
        }
        writer.newLine();
    }

    private static String escape(String value) {
        String field = value == null ? "" : value;
        if (field.indexOf(',') >= 0 || field.indexOf('"') >= 0
                || field.indexOf('\n') >= 0 || field.indexOf('\r') >= 0) {
            return '"' + field.replace("\"", "\"\"") + '"';
        }
        return field;
    }

    private static List<String> values(String... fields) {
        return Arrays.asList(fields);
    }
}
