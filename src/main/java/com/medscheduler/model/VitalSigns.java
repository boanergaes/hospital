package com.medscheduler.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class VitalSigns implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String patientId;
    private int systolicBp;
    private int diastolicBp;
    private int heartRate;
    private double temperatureCelsius;
    private double weightKg;
    private double heightCm;
    private LocalDateTime recordedAt;
    private String notes;

    public VitalSigns(String patientId) {
        this.id = UUID.randomUUID().toString();
        this.patientId = patientId;
        this.recordedAt = LocalDateTime.now();
    }

    public VitalSigns(String patientId, int systolicBp, int diastolicBp, int heartRate,
                      double temperatureCelsius, double weightKg, double heightCm) {
        this(patientId);
        this.systolicBp = systolicBp;
        this.diastolicBp = diastolicBp;
        this.heartRate = heartRate;
        this.temperatureCelsius = temperatureCelsius;
        this.weightKg = weightKg;
        this.heightCm = heightCm;
    }

    public String getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public int getSystolicBp() {
        return systolicBp;
    }

    public void setSystolicBp(int systolicBp) {
        this.systolicBp = systolicBp;
    }

    public int getDiastolicBp() {
        return diastolicBp;
    }

    public void setDiastolicBp(int diastolicBp) {
        this.diastolicBp = diastolicBp;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(double temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = weightKg;
    }

    public double getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(double heightCm) {
        this.heightCm = heightCm;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getBloodPressureDisplay() {
        return systolicBp + "/" + diastolicBp + " mmHg";
    }

    public double getBmi() {
        if (heightCm <= 0) {
            return 0;
        }
        double heightM = heightCm / 100.0;
        return weightKg / (heightM * heightM);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VitalSigns that)) {
            return false;
        }
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("VitalSigns{BP=%s, HR=%d, Temp=%.1f°C, recorded=%s}",
                getBloodPressureDisplay(), heartRate, temperatureCelsius, recordedAt);
    }
}
