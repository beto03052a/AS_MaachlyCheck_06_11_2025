package com.tuempresa.machlycheckplus.model;

public class VerificationRecord {

    private String date;
    private String text;
    private double latitude;
    private double longitude;
    private float light;
    private boolean moving;

    public VerificationRecord(String date, String text, double latitude, double longitude, float light, boolean moving) {
        this.date = date;
        this.text = text;
        this.latitude = latitude;
        this.longitude = longitude;
        this.light = light;
        this.moving = moving;
    }

    // --- Getters ---
    public String getDate() {
        return date;
    }

    public String getText() {
        return text;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public float getLight() {
        return light;
    }

    public boolean isMoving() {
        return moving;
    }

    // --- Setters (opcional, por si los necesitas más adelante) ---
    public void setDate(String date) {
        this.date = date;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public void setLight(float light) {
        this.light = light;
    }

    public void setMoving(boolean moving) {
        this.moving = moving;
    }

    @Override
    public String toString() {
        return "VerificationRecord{" +
                "date='" + date + '\'' +
                ", text='" + text + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", light=" + light +
                ", moving=" + moving +
                '}';
    }
}
