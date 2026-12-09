
package com.productinventory.enums;

import java.util.Locale;

public enum Role {

    ADMIN(1),
    MANAGER(2),
    ANALYST(3),
    USER(4);

    private final int code;

    Role(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static Role fromCode(Integer code) {

        for (Role role : values()) {
            if (code != null && role.getCode() == code) {
                return role;
            }
        }

        throw new IllegalArgumentException(
            "Invalid role code"
        );
    }

    public boolean canLogin() {
        return this == ADMIN
            || this == MANAGER
            || this == ANALYST;
    }

    public String getRoleName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
