package com.cognizant.common.auth;

/**
 * Role — enum of all user roles in the system
 */
public enum Role {
    ADMIN,    // full access — manage products, view all orders
    USER,     // customer — browse, cart, order, pay, review
    MANAGER   // operations — update shipment status, reports
}
