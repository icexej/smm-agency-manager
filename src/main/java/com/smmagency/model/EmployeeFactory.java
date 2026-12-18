package com.smmagency.model;

/** Factory pattern: creates the right Employee subclass for a role. */
public final class EmployeeFactory {

    private EmployeeFactory() {
    }

    public static Employee create(Role role) {
        return switch (role) {
            case SMM_MANAGER -> new SocialMediaManager();
            case CONTENT_CREATOR -> new ContentCreator();
            case TARGETOLOGIST -> new Targetologist();
        };
    }
}
