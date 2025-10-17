package com.example.templateerp.dao.enums;

public enum LeaveType {
    PAID_ANNUAL_LEAVE("Paid Annual Leave", true),
    UNPAID_LEAVE("Unpaid Leave", false),
    SICK_LEAVE("Sick Leave", true),
    MATERNITY_LEAVE("Maternity Leave", true),
    PATERNITY_LEAVE("Paternity Leave", true),
    EMERGENCY_LEAVE("Emergency Leave", true),
    STUDY_LEAVE("Study Leave", false);

    private final String displayName;
    private final boolean isPaid;

    LeaveType(String displayName, boolean isPaid) {
        this.displayName = displayName;
        this.isPaid = isPaid;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isPaid() {
        return isPaid;
    }

    public static LeaveType fromString(String typeConge) {
        if (typeConge == null) return PAID_ANNUAL_LEAVE;

        return switch (typeConge.toUpperCase()) {
            case "UNPAID", "UNPAID_LEAVE" -> UNPAID_LEAVE;
            case "SICK", "SICK_LEAVE" -> SICK_LEAVE;
            case "MATERNITY", "MATERNITY_LEAVE" -> MATERNITY_LEAVE;
            case "PATERNITY", "PATERNITY_LEAVE" -> PATERNITY_LEAVE;
            case "EMERGENCY", "EMERGENCY_LEAVE" -> EMERGENCY_LEAVE;
            case "STUDY", "STUDY_LEAVE" -> STUDY_LEAVE;
            default -> PAID_ANNUAL_LEAVE;
        };
    }
}