package com.expense.AuthService.response;

import lombok.*;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtResponse {
    private String username;
    private String password;
    private String accessToken;
    private String token;
}
