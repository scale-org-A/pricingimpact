package com.jio.dms.pricing.ajio.util;

import com.jio.dms.pricing.platform.handler.external.packExtension.client.PackExtensionClient;
import com.jio.dms.pricing.platform.handler.external.packExtension.model.ProductInfo;
import com.jio.dms.pricing.platform.handler.external.packExtension.model.VariantDetailsResponse;
import com.jio.dms.pricing.platform.handler.external.packExtension.model.Variants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.List;

@Component
public class PackExtensionUtil {

    @Autowired
    private PackExtensionClient packExtensionClient;
    @Value("${packExtension.hmac-secret}")
    public String SECRET_KEY;
    @Value("${packExtension.variant-api}")
    public String variantApiPath;
    public static final String ENCRYPTION_ALGORITHM = "HmacSHA256";
    private static final Logger logger = LoggerFactory.getLogger(PackExtensionUtil.class.getName());

    public ProductInfo getTotalQuantityOfVariants(String jioCode, String hsnCode) {

        int quantity = 0;
        String hsn = hsnCode;
        try {
            String hmacSignature = generateHmacSignature(HttpMethod.GET.name(), getVariantApiUrlForHmac(jioCode), "");
            VariantDetailsResponse variantDetailsResponse = packExtensionClient.getVariantDetails(jioCode, hmacSignature).getBody();
            if (variantDetailsResponse.getStatus() == 1) {
                List<Variants> variants = variantDetailsResponse.getResult();
                for (Variants variant : variants) {
                    quantity = quantity + variant.getQuantity();
                    hsn = String.valueOf(variant.getHsn());
                }
            }

        } catch (Exception e) {
            logger.error("Failed to get quantity from PAck extension : {}", e.getMessage());
        }
        if(quantity == 0)
            quantity = 1;
        return new ProductInfo(quantity, hsn);
    }

    private String getVariantApiUrlForHmac(String jioCode) {
        return UriComponentsBuilder.newInstance().path(variantApiPath).buildAndExpand(jioCode).toUriString();
    }

    public String generateHmacSignature(String name, String url, String requestBody) {
        String data = name + url + requestBody;
        return getHmacChecksum(data, SECRET_KEY);
    }
    private String getHmacChecksum(String message,String secret) {
        StringBuilder checkSumSbObj = new StringBuilder();
        try {
            Mac macObj = Mac.getInstance(ENCRYPTION_ALGORITHM);
            SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(), ENCRYPTION_ALGORITHM);
            macObj.init(secretKey);
            byte[] raw = macObj.doFinal(message.getBytes());

            for (int i = 0; i < raw.length; i++) {
                checkSumSbObj.append(convertCharToHex(raw[i]));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return checkSumSbObj.toString();
    }
    public String convertCharToHex(final byte x) {
        final char[] arr = {
                '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'
        };
        final char[] c = {arr[(x & 0xF0) >> 4], arr[x & 0x0F]};
        return (new String(c));
    }


}
