package com.christmastown.payroll;

public record Pay(String elfId, Week week, double amount, String kind) {
}
