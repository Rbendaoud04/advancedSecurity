package com.rbd.advancedsecurity.enumeration;

import static com.rbd.advancedsecurity.constants.AuthorityConstants.*;

public enum Authority
{
    USER(USER_AUTHORITIES),
    ADMIN(ADMIN_AUTHORITIES),
    SUPER_ADMIN(SUPER_ADMIN_AUTHORITIES),
    MANAGER(MANAGER_AUTHORITIES),
    ;
    private String value;

    public String getValue() {
        return value;
    }

    Authority(String value) {
        this.value = value;
    }
}
