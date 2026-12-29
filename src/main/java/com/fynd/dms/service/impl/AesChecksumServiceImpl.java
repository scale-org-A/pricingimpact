package com.fynd.dms.service.impl;

import com.fynd.dms.constants.CommonConstants;
import com.fynd.dms.service.AesChecksumService;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

//@Service
public class AesChecksumServiceImpl implements AesChecksumService {

  @Value("${aes256.salt}")
  private String SALT;

  @Value("${aes256.secret}")
  private String SECRET;

  @Override
  public String encrypt(String userDetails) {
    try {
      Key key = new SecretKeySpec(SECRET.getBytes(), CommonConstants.ALGORITHM_KEY);
      Cipher cipher = Cipher.getInstance(CommonConstants.ALGORITHM_KEY);
      String attribute = SALT + userDetails;
      if (StringUtils.isBlank(attribute)) {
        return null;
      }
      cipher.init(Cipher.ENCRYPT_MODE, key);
      return Base64.getEncoder().encodeToString(cipher.doFinal(attribute.getBytes()));
    } catch (IllegalBlockSizeException
        | BadPaddingException
        | InvalidKeyException
        | NoSuchAlgorithmException
        | NoSuchPaddingException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public String decrypt(String strToDecrypt) {
    try {
      Key key = new SecretKeySpec(SECRET.getBytes(), CommonConstants.ALGORITHM_KEY);
      Cipher cipher = Cipher.getInstance(CommonConstants.ALGORITHM_KEY);
      if (StringUtils.isBlank(strToDecrypt)) {
        return null;
      }
      cipher.init(Cipher.DECRYPT_MODE, key);
      return new String(cipher.doFinal(Base64.getDecoder().decode(strToDecrypt)));
    } catch (InvalidKeyException
        | BadPaddingException
        | IllegalBlockSizeException
        | NoSuchAlgorithmException
        | NoSuchPaddingException e) {
      throw new IllegalStateException(e);
    }
  }
}
