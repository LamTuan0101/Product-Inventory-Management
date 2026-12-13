
package com.productinventory.enums;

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
        if (code == null) {
            throw new IllegalArgumentException("Role code cannot be null");
        }

        for (Role role : values()) {
            if (role.code == code) {
                return role;
            }
        }

        throw new IllegalArgumentException("Invalid role code: " + code);
    }
}
