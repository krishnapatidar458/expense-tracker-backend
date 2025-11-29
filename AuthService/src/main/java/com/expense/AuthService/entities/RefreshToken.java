package com.expense.AuthService.entities;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.antlr.v4.runtime.misc.NotNull;

import java.time.Instant;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Table(name="tokens")
public class RefreshToken{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "token_id",nullable = false)
    private Long tokenId;

    @Column(name = "token",nullable = false,unique = true)
    private String token;

    @Column(name = "expiry_date",nullable = false)
    private Instant expiryDate;

    @OneToOne
    @JoinColumn(name = "token_id",referencedColumnName = "user_id")
    private UserInfo userInfo;
}
