package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.interfaces.BillingStrategy;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Bill entity with Strategy pattern implementation.
 * Supports multiple billing calculation strategies.
 */
public class Bill implements Searchable, Payable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String appointmentId;
    private String patientId;
    private String doctorId;
    private double consultationFee;
    private double labCharges;
    private double medicineCharges;
    private double totalAmount;
    private LocalDate billDate;
    private boolean paid;
    private BillingStrategy billingStrategy;

    public Bill(String id, String appointmentId, String patientId, String doctorId,
                double consultationFee) {
        requireNonNegativeAmount(consultationFee, "Consultation fee");
        this.id = id;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.consultationFee = consultationFee;
        this.labCharges = 0.0;
        this.medicineCharges = 0.0;
        this.billDate = LocalDate.now();
        this.paid = false;
        this.billingStrategy = null;
        calculateTotalAmount();
    }

    @Override
    public String getId() {
        return id;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        requireNonNegativeAmount(consultationFee, "Consultation fee");
        this.consultationFee = consultationFee;
        calculateTotalAmount();
    }

    public double getLabCharges() {
        return labCharges;
    }

    public void setLabCharges(double labCharges) {
        requireNonNegativeAmount(labCharges, "Lab charges");
        this.labCharges = labCharges;
        calculateTotalAmount();
    }

    public double getMedicineCharges() {
        return medicineCharges;
    }

    public void setMedicineCharges(double medicineCharges) {
        requireNonNegativeAmount(medicineCharges, "Medicine charges");
        this.medicineCharges = medicineCharges;
        calculateTotalAmount();
    }

    /**
     * Set the billing strategy for this bill.
     * @param billingStrategy the strategy to use
     */
    public void setBillingStrategy(BillingStrategy billingStrategy) {
        this.billingStrategy = billingStrategy;
        calculateTotalAmount();
    }

    /**
     * Get the billing strategy.
     * @return the current strategy or null
     */
    public BillingStrategy getBillingStrategy() {
        return billingStrategy;
    }

    @Override
    public double getAmount() {
        return totalAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double generateBill() {
        calculateTotalAmount();
        return totalAmount;
    }

    /**
     * Calculate total amount using strategy or default calculation.
     */
    private void calculateTotalAmount() {
        if (billingStrategy != null) {
            // Use strategy pattern to calculate amount
            this.totalAmount = billingStrategy.generateBill(this);
        } else {
            // Default calculation (no tax, just sum of all charges)
            this.totalAmount = consultationFee + labCharges + medicineCharges;
        }
    }

    public LocalDate getBillDate() {
        return billDate;
    }

    public void setBillDate(LocalDate billDate) {
        this.billDate = billDate;
    }

    public boolean isPaid() {
        return paid;
    }

    @Override
    public void markAsPaid() {
        this.paid = true;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    @Override
    public String toString() {
        return "Bill{" +
                "id='" + id + '\'' +
                ", patientId='" + patientId + '\'' +
                ", totalAmount=" + totalAmount +
                ", billDate=" + billDate +
                ", paid=" + paid +
                (billingStrategy != null ? ", strategy='" + billingStrategy.getStrategyName() + "'" : "") +
                '}';
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Bill that = (Bill) other;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    private static void requireNonNegativeAmount(double amount, String label) {
        if (!Double.isFinite(amount) || amount < 0.0) {
            throw new IllegalArgumentException(label + " must be a finite non-negative amount");
        }
    }
}
