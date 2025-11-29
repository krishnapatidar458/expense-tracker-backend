package com.expense.AuthService.controller;

import com.expense.AuthService.dtos.UserInfoDTO;
import com.expense.AuthService.entities.RefreshToken;
import com.expense.AuthService.response.JwtResponse;
import com.expense.AuthService.services.JwtService;
import com.expense.AuthService.services.RefreshTokenService;
import com.expense.AuthService.services.serviceImpl.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @PostMapping("auth/v1/signup")
    public ResponseEntity SignUp(@RequestBody UserInfoDTO userInfoDTO){
        try{
            Boolean isSignUp = userDetailsService.signUpUser(userInfoDTO);
            if(Boolean.FALSE.equals(isSignUp))
                return new ResponseEntity<>("Already Exist", HttpStatus.OK);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userInfoDTO.getUsername());
            String jwtToken = jwtService.generateToken(userInfoDTO.getUsername());
            return new ResponseEntity<>(JwtResponse.builder().accessToken(jwtToken).
                    token(refreshToken.getToken()).build(),HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>("Exception in User Service", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
