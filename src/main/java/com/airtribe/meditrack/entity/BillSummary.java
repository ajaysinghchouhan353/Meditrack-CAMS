package com.airtribe.meditrack.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Immutable BillSummary entity representing an aggregated bill summary.
 */
public final class BillSummary implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String patientId;
    private final String patientName;
    private final List<BillSnapshot> bills;
    private final double totalAmount;
    private final int totalBills;
    private final LocalDate summaryDate;

    public BillSummary(String patientId, String patientName, List<Bill> bills) {
        this.patientId = patientId;
        this.patientName = patientName;
        this.bills = bills.stream()
                .map(BillSnapshot::from)
                .toList();
        this.totalAmount = bills.stream().mapToDouble(Bill::getTotalAmount).sum();
        this.totalBills = bills.size();
        this.summaryDate = LocalDate.now();
    }

    public String getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public List<BillSnapshot> getBills() {
        return bills;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public int getTotalBills() {
        return totalBills;
    }

    public LocalDate getSummaryDate() {
        return summaryDate;
    }

    public double getAverageBillAmount() {
        return totalBills > 0 ? totalAmount / totalBills : 0.0;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        BillSummary that = (BillSummary) other;
        return Double.compare(totalAmount, that.totalAmount) == 0
                && totalBills == that.totalBills
                && Objects.equals(patientId, that.patientId)
                && Objects.equals(patientName, that.patientName)
                && Objects.equals(bills, that.bills)
                && Objects.equals(summaryDate, that.summaryDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patientId, patientName, bills, totalAmount, totalBills, summaryDate);
    }

    public record BillSnapshot(
            String id,
            String appointmentId,
            String patientId,
            String doctorId,
            double totalAmount,
            LocalDate billDate,
            boolean paid
    ) implements Serializable {
        private static final long serialVersionUID = 1L;

        private static BillSnapshot from(Bill bill) {
            return new BillSnapshot(
                    bill.getId(),
                    bill.getAppointmentId(),
                    bill.getPatientId(),
                    bill.getDoctorId(),
                    bill.getTotalAmount(),
                    bill.getBillDate(),
                    bill.isPaid()
            );
        }
    }

    @Override
    public String toString() {
        return "BillSummary{" +
                "patientId='" + patientId + '\'' +
                ", patientName='" + patientName + '\'' +
                ", totalAmount=" + totalAmount +
                ", totalBills=" + totalBills +
                ", summaryDate=" + summaryDate +
                '}';
    }
}
