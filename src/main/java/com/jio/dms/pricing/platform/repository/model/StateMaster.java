package com.jio.dms.pricing.platform.repository.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "state_master") @Getter @Builder public class StateMaster {

    @Id @Column(name = "state_master_id", unique = true) @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    private String code;
    private String name;
    private String gstCode;
}
