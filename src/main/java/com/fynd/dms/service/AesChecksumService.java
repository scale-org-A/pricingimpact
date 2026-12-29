package com.fynd.dms.service;

public interface AesChecksumService {

  String encrypt(String channelId);

  String decrypt(String strToDecrypt);
}
