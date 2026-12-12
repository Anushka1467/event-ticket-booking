package com.incubyte.eventbooking.dto.auth;

import com.incubyte.eventbooking.enums.Role;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String userId;
    private String name;
    private String email;
    private Role role;
}