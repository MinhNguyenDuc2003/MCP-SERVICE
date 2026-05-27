package com.minh.enumeration;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PermissionEnum {
    ADMIN("ADMIN"),
    USER("USER");

    private final String permission;

}
