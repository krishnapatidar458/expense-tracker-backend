package com.expense.AuthService.request;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthRequest{
    private String username;
    private String password;
}
