package com.cognizant.common.event;

/**
 * EventType — Enum of all application events
 *
 * WHY ENUM:
 *   All event types are defined in one place.
 *   Adding a new event means adding one line here.
 *   No string-based event names that can have typos.
 *
 * EVENT FLOW:
 *   ORDER_PLACED   → fired by OrderServiceImpl    → heard by ShippingServiceImpl
 *   PAYMENT_DONE   → fired by PaymentServiceImpl  → heard by OrderServiceImpl
 *   ORDER_DELIVERED→ fired by ShippingServiceImpl → heard by (notification in V2)
 *
 * V3 MIGRATION NOTE:
 *   Each EventType becomes a Kafka topic name.
 *   "ORDER_PLACED" → Kafka topic "order-placed"
 */
public enum EventType {
    ORDER_PLACED,
    PAYMENT_DONE,
    PAYMENT_FAILED,
    ORDER_DELIVERED,
    ORDER_CANCELLED
}
