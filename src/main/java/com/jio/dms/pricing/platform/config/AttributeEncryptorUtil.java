package com.jio.dms.pricing.platform.config;

import jakarta.persistence.AttributeConverter;
import org.springframework.util.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class AttributeEncryptorUtil implements AttributeConverter<String, String> {

  private static final String AES_ALGORITHM = "AES";
  private static final String AES_GCM_TRANSFORM = "AES/GCM/NoPadding";
  private static final int AES_GCM_TAG_LENGTH = 128;
  private static final int AES_GCM_IV_LENGTH = 12;
  private static final String SECRET_KEY = System.getenv("DB_ENCRYPTION_KEY");


  @Override
  public String convertToDatabaseColumn(String attribute) {
    if (!StringUtils.hasText(attribute)) {
      return null;
    }
    try {
      byte[] iv = new byte[AES_GCM_IV_LENGTH];
      SecureRandom random = new SecureRandom();
      random.nextBytes(iv);

      SecretKeySpec keySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), AES_ALGORITHM);
      Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORM);
      GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(AES_GCM_TAG_LENGTH, iv);
      cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmParameterSpec);

      byte[] encryptedData = cipher.doFinal(attribute.getBytes(StandardCharsets.UTF_8));

      // Concatenate the IV and encrypted data, and encode with Base64
      byte[] ivAndEncrypted = new byte[iv.length + encryptedData.length];
      System.arraycopy(iv, 0, ivAndEncrypted, 0, iv.length);
      System.arraycopy(encryptedData, 0, ivAndEncrypted, iv.length, encryptedData.length);

      return Base64.getEncoder().encodeToString(ivAndEncrypted);
    } catch (Exception e) {
//      throw new OperationFailedException("Failed to encrypt attribute", e);
      return null;
    }
  }

  @Override
  public String convertToEntityAttribute(String dbData) {
    if (!StringUtils.hasText(dbData)) {
      return null;
    }
    try {
      byte[] ivAndEncrypted = Base64.getDecoder().decode(dbData);

      byte[] iv = new byte[AES_GCM_IV_LENGTH];
      byte[] encryptedData = new byte[ivAndEncrypted.length - AES_GCM_IV_LENGTH];
      System.arraycopy(ivAndEncrypted, 0, iv, 0, AES_GCM_IV_LENGTH);
      System.arraycopy(ivAndEncrypted, AES_GCM_IV_LENGTH, encryptedData, 0, encryptedData.length);

      SecretKeySpec keySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), AES_ALGORITHM);
      Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORM);
      GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(AES_GCM_TAG_LENGTH, iv);
      cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmParameterSpec);

      byte[] decryptedData = cipher.doFinal(encryptedData);
      return new String(decryptedData, StandardCharsets.UTF_8);
    } catch (Exception e) {
      return null;
//      throw new OperationFailedException("Failed to decrypt attribute", e);
    }
  }
}
