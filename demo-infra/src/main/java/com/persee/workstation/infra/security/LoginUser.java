package com.persee.workstation.infra.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {

    private String userId;
    private String userName;
    private Set<String> roles;
    private Set<String> permissions;
}
