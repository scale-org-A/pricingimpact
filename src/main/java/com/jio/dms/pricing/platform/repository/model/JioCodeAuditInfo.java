package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.enums.AuditJioCodeState;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JioCodeAuditInfo {
    private String brand;
    private AuditJioCodeState state;
    private String errorMessage;
}
