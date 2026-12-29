package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.enums.AuditSheetStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "audit_info") @Getter @Setter @NoArgsConstructor
//@CompoundIndex(name = "jiocode_sheetid_ruleid_idx", def = "{'jioCode': 1, 'sheetId': 1, 'ruleId': 1}")
public class AuditInfo extends AuditMetadata {
    @Id private String id;
    private String tenant;
    private String sheetId;
    private String ruleId;
    private String jioCode;
    private JioCodeAuditInfo jioCodeAuditInfo;
    private AuditSheetStatus status;
    private String error;
    private Object extras;

    public AuditInfo(String tenant, String sheetId, String ruleId, String jioCode, JioCodeAuditInfo jioCodeAuditInfo, AuditSheetStatus auditSheetStatus, String error, Object extras) {
        this.tenant = tenant;
        this.sheetId = sheetId;
        this.ruleId = ruleId;
        this.jioCode = jioCode;
        this.jioCodeAuditInfo = jioCodeAuditInfo;
        this.status = auditSheetStatus;
        this.error = error;
        this.extras = extras;
    }
}
