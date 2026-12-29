package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.repository.dto.RuleAudit;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "rule_process_audit")
@Getter
@Setter
@Builder
public class RuleProcessAudit {

    private static final long serialVersionUID = 1L;

    @Id
    private String id;

    private String source;

    private String sourceDetails;

    private List<RuleAudit> affectedRecord;

    private Long processingStartTime;

    private Long processingEndTime;


}
