package com.example.template.shared.user.domain.entities

/**
 * Defines the user roles for Role-Based Access Control (RBAC).
 * Roles define *who* a user is within the system's hierarchy.
 * The roles are organized from most to least privileged.
 */
enum class Role {
    /**
     * Super-user with full system control. Reserved for developers or system administrators.
     */
    SYSTEM_ADMIN,

    /**
     * Application administrator. Can manage users, business settings, and all content.
     */
    ADMIN,

    /**
     * Intermediate management role. Can manage content and users within a specific scope.
     * Examples: Forum moderator, team lead.
     */
    MANAGER,

    /**
     * Content-focused role. Can create, edit, and manage content, but not users or settings.
     * Examples: Blog author, content creator.
     */
    EDITOR,

    /**
     * Standard authenticated user. Can use the app's core features with limited creation/editing rights.
     * This is the base role for most customers.
     */
    USER,

    /**
     * Read-only role. Can view content but cannot interact with it.
     */
    VIEWER,

    /**
     * Represents an unauthenticated user with access only to public content.
     */
    GUEST
}
