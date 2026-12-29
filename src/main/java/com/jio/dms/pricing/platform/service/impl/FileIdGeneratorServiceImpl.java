package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.platform.repository.FileDataRequestLogRepository;
import com.jio.dms.pricing.platform.service.FileIdGeneratorService;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Random;

@Service
public class FileIdGeneratorServiceImpl implements FileIdGeneratorService {

  private final char[] capitalAlphabet = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'};
  private final char[] numbers = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};

  @Autowired
  private FileDataRequestLogRepository fileDataRequestLogRepository;
  @Override
  public String generateUniqueFileId() {
    int SHORT_CODE_SIZE = 8;

    boolean fileDataExistsWithId = true;
    String uniqueShortCode = "";
    Random random = new SecureRandom();

    while (fileDataExistsWithId) {
      uniqueShortCode =  NanoIdUtils.randomNanoId(
              random,
              ArrayUtils.addAll(capitalAlphabet, numbers),
              SHORT_CODE_SIZE
      );

      fileDataExistsWithId = fileDataRequestLogRepository.existsById(uniqueShortCode);
    }

    return uniqueShortCode;
  }
}
