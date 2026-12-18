package com.smmagency.auth;

import java.io.Serializable;

/** The logged-in user, stored in the HTTP session. */
public record SessionUser(Long id, String name, String email, UserType type) implements Serializable {

    public static final String SESSION_KEY = "currentUser";

    public boolean isAdmin() {
        return type == UserType.ADMIN;
    }
}
