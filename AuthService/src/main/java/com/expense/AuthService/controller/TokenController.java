package com.expense.AuthService.controller;

import com.expense.AuthService.entities.RefreshToken;
import com.expense.AuthService.repository.RefreshTokenRepository;
import com.expense.AuthService.request.AuthRequest;
import com.expense.AuthService.request.RefreshTokenRequest;
import com.expense.AuthService.response.JwtResponse;
import com.expense.AuthService.services.JwtService;
import com.expense.AuthService.services.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TokenController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private JwtService jwtService;

    @PostMapping("auth/v1/login")
    public ResponseEntity AuthenticateAndGetToken(@RequestBody AuthRequest authRequest){
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getUsername(),authRequest.getPassword()));
        if(authentication.isAuthenticated()){
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(authRequest.getUsername());
            String accessToken = jwtService.generateToken(authRequest.getUsername());
            refreshTokenRepository.save(refreshToken);

            return new ResponseEntity<>(JwtResponse
                    .builder()
                    .username(authRequest.getUsername())
                    .accessToken(accessToken)
                    .token(refreshToken.getToken())
                    .build(),
                    HttpStatus.OK
            );
        }else{
            return new ResponseEntity<>(JwtResponse.builder().build(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("auth/v1/refreshToken")
    public ResponseEntity<JwtResponse> refreshToken(@RequestBody RefreshTokenRequest refreshTokenRequest){
        return refreshTokenService.findByToken(refreshTokenRequest.getToken())
                .map(refreshTokenService::verifyTokenExpiry)
                .map(RefreshToken::getUserInfo)
                .map(userInfo -> JwtResponse.builder()
                        .accessToken(jwtService.generateToken(userInfo.getUsername()))
                        .build()
                ).map(ResponseEntity::ok)
                .orElseGet(()-> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(JwtResponse.builder()
                                .accessToken("")
                                .token("")
                                .build()));
    }

    @PostMapping("auth/v1/logout")
    public ResponseEntity<?> logout(@RequestBody RefreshTokenRequest refreshTokenRequest){
        try{
            if(refreshTokenRequest.getToken() == null || refreshTokenRequest.getToken().isEmpty()){
                return new ResponseEntity<>("Refesh token is required", HttpStatus.BAD_REQUEST);
            }

            refreshTokenService.deleteByToken(refreshTokenRequest.getToken());
            return ResponseEntity.ok("Successfully logged out");
        }catch(Exception ex){
            return new ResponseEntity<>("Error during logout", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
