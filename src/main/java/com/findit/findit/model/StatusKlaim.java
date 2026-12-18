package com.findit.findit.model;

public enum StatusKlaim {
    MENUNGGU("Menunggu Verifikasi", "warning"),
    DISETUJUI("Disetujui", "success"),
    DITOLAK("Ditolak", "danger");

    private final String label;
    private final String badgeColor;

    StatusKlaim(String label, String badgeColor) {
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
