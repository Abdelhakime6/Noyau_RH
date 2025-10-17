package com.example.templateerp.config;

import java.math.BigDecimal;

public final class PayrollConfig {

    // Working days and hours
    public static final int STANDARD_WORK_DAYS_PER_MONTH = 22;
    public static int STANDARD_WORK_HOURS_PER_DAY = 8;
    public static BigDecimal OVERTIME_RATE = new BigDecimal("1.25"); // 25% premium

    // Tax and social security rates
    public static BigDecimal SOCIAL_SECURITY_RATE = new BigDecimal("0.0426"); // 4.26%
    public static BigDecimal INCOME_TAX_THRESHOLD = new BigDecimal("2500");
    public static BigDecimal INCOME_TAX_RATE = new BigDecimal("0.10"); // 10%

    // Allowances
    public static BigDecimal DEFAULT_TRANSPORT_ALLOWANCE = new BigDecimal("300");
    public static BigDecimal DEFAULT_MEAL_ALLOWANCE = new BigDecimal("200");

    // Leave policies
    public static final int ANNUAL_PAID_LEAVE_DAYS = 18;
    public static final int SICK_LEAVE_DAYS_PAID = 15;

    // Payment timing
    public static int PAYMENT_DAYS_AFTER_APPROVAL = 3;

    private PayrollConfig() {
    }
}