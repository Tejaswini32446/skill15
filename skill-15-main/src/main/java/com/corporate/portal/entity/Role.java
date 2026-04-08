package com.corporate.portal.entity;

/**
 * Roles available in the Corporate Portal.
 *
 * ADMIN    -> Can manage employee records (/admin/**)
 * EMPLOYEE -> Can access profile-related data (/employee/**)
 */
public enum Role {
    ADMIN,
    EMPLOYEE
}
