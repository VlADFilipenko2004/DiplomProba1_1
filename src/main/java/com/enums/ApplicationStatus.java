package com.enums;

public enum ApplicationStatus {
    ZHES_REVIEW,      // На рассмотрении у ЖЭС
    BTI_REVIEW,       // На рассмотрении у БТИ
    APPEALED,         // Обжаловано (направлено в БТИ)
    APPROVED,         // Согласовано
    REJECTED_BY_ZHES, // Отказано ЖЭС
    REJECTED_BY_BTI   // Отказано БТИ
}