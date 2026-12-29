package com.jio.dms.pricing.platform.handler.external.traffic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthTokenResponseWrapper {
    private String status;
    private AuthTokenResponse result;
}
