package com.jio.dms.pricing.platform.handler;

import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.enums.MasterDataType;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Component
@AllArgsConstructor
public class MasterDataHandler {
	@Autowired
	private CategoryUploadHandler categoryUploadHandler;
	@Autowired
	private BrandUploadHandler brandUploadHandler;
	public void update(MultipartFile file, ExcelFileExtension excelType, String tenant, MasterDataType type) throws OperationFailedException, IOException {
		switch (type){
			case BRAND -> brandUploadHandler.update(tenant, CommonUtil.getExcelFileType(file), file);
			case CATEGORY -> categoryUploadHandler.update(tenant, CommonUtil.getExcelFileType(file), file);
		}

	}
}
