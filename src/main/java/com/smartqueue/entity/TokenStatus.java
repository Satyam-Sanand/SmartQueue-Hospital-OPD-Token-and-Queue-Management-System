package com.smartqueue.entity;

/**
 * Replaces the raw ENUM('WAITING','IN_PROGRESS','COMPLETED','CANCELLED')
 * column in the original schema. Using a real Java enum instead of
 * comparing status strings everywhere gives compile-time safety.
 */
public enum TokenStatus {
    WAITING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
