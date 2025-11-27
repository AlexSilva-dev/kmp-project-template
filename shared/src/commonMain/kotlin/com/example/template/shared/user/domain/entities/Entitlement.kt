package com.example.template.shared.user.domain.entities

/**
 * Defines granular entitlements (permissions) for feature access, decoupled from roles.
 * Entitlements define *what* a user can do or access, often determined by their subscription plan.
 */
enum class Entitlement {
    /**
     * Allows user to access basic features.
     */
    HAS_FEATURE_BASIC,

    /*
    // Below are examples of other possible entitlements for different project types.

    /**
     * Allows user to view and use the advanced analytics dashboard.
     */
    HAS_ADVANCED_ANALYTICS_ACCESS,

    /**
     * Allows user to create and manage an unlimited number of projects.
     * A user without this might be restricted to a limited number.
     */
    CAN_CREATE_UNLIMITED_PROJECTS,

    /**
     * Allows content to be exported in PDF format.
     */
    CAN_EXPORT_TO_PDF,

    /**
     * Allows content to be exported in CSV format.
     */
    CAN_EXPORT_TO_CSV
    */
}
