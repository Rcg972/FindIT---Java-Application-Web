package com.findit.findit.model;

public enum StatusLaporan {
    TERBUKA("Terbuka", "primary"),
    TERVERIFIKASI("Terverifikasi", "info"),
    DIKLAIM("Diklaim", "warning"),
    SELESAI("Selesai", "success");

    private final String label;
    private final String badgeColor;

    StatusLaporan(String label, String badgeColor) {
        this.label = label;
        this.badgeColor = badgeColor;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeColor() {
        return badgeColor;
    }
}
