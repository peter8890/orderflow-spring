package com.petergerges.orderflow.domain;

import java.util.Set;

public enum OrderStatus {

    PENDING("قيد الانتظار", "chip chip-warning"),
    CONFIRMED("مؤكد", "chip chip-info"),
    SHIPPED("تم الشحن", "chip chip-primary"),
    DELIVERED("تم التسليم", "chip chip-success"),
    CANCELLED("ملغي", "chip chip-danger");

    private final String arabicLabel;
    private final String cssClass;

    OrderStatus(String arabicLabel, String cssClass) {
        this.arabicLabel = arabicLabel;
        this.cssClass = cssClass;
    }

    public String getArabicLabel() {
        return arabicLabel;
    }

    public String getCssClass() {
        return cssClass;
    }

    public String getActionLabel() {
        return switch (this) {
            case CONFIRMED -> "تأكيد الطلب";
            case SHIPPED -> "تسجيل الشحن";
            case DELIVERED -> "تم التسليم";
            case CANCELLED -> "إلغاء الطلب";
            default -> arabicLabel;
        };
    }

    public Set<OrderStatus> allowedNext() {
        return switch (this) {
            case PENDING -> Set.of(CONFIRMED, CANCELLED);
            case CONFIRMED -> Set.of(SHIPPED, CANCELLED);
            case SHIPPED -> Set.of(DELIVERED);
            default -> Set.of();
        };
    }

    public boolean canMoveTo(OrderStatus next) {
        return allowedNext().contains(next);
    }
}
