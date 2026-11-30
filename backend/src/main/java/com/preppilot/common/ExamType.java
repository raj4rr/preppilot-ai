package com.preppilot.common;

import java.util.Locale;

public enum ExamType {
    IELTS, UPSC;

    public static ExamType from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("examType is required. Use IELTS or UPSC.");
        }
        try {
            return ExamType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported examType. Use IELTS or UPSC.");
        }
    }
}
