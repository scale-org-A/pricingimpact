package com.jio.dms.pricing.platform.handler.external.traffic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthTokenResponse {
    private String accessToken;
    private String expiresAt;
    private String refreshToken;
    private String refreshExpiresAt;
    private List<String> actionType;
}
