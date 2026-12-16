package com.labtrack.model;
import lombok.Data;
@Data public class User {
    private Long id; private String username, passwordHash, fullName;
    private Role role; private boolean active; private int failedLogins;
}
