package com.jio.dms.pricing.platform.handler;

import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

public abstract class BaseUploadHandler {
	public void update(String tenant, ExcelFileExtension excelType, MultipartFile file) throws IllegalArgumentException, OperationFailedException, IOException {
			if(tenant == null || file == null){
				throw new IllegalArgumentException("Tenant or file can't be null.");
			}
			try{
				updateData(tenant, excelType, file);

			}catch (OperationFailedException e){
				throw new OperationFailedException("Error updating master data", e);
			}
		}
		abstract void updateData(String tenant, ExcelFileExtension excelType, MultipartFile file) throws OperationFailedException, IOException;
}
