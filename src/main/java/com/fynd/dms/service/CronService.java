package com.fynd.dms.service;

import com.fynd.dms.enums.CronType;
import com.fynd.dms.model.dto.CronMeta;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface CronService {

  void runCron(String cron);

  void saveCronStatus(CronType cronType, Map<String, CronMeta> meta);

  void saveMeta(
      String key, String status, List<String> ids, HashMap<String, CronMeta> meta, String remark);
}
