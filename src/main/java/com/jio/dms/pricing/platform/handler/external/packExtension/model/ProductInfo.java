package com.jio.dms.pricing.platform.handler.external.packExtension.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductInfo {
    private int quantity;
    private String hsn;
}
