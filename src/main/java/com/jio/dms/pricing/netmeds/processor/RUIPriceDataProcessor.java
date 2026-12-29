package com.jio.dms.pricing.netmeds.processor;

import com.jio.dms.pricing.netmeds.dto.RUIDataDTO;
import com.jio.dms.pricing.netmeds.dto.RUIPriceDTO;
import com.jio.dms.pricing.platform.processor.Processor;
import com.jio.dms.pricing.platform.repository.ItemDetailsRepository;
import com.jio.dms.pricing.platform.repository.model.ItemDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Component("RUIPriceDataProcessor")
@RequiredArgsConstructor
@Slf4j
public class RUIPriceDataProcessor implements Processor<RUIDataDTO> {
	private static final Logger logger = LoggerFactory.getLogger(RUIPriceDataProcessor.class.getName());
	@Autowired
	private ItemDetailsRepository itemDetailsRepository;
	@Override
	public void process(RUIDataDTO data) {
		if (data == null) {
			return;
		}
		logger.atError()
				.log("PRICE FEED processing : Received price for Netmeds**");
		try{
			List<RUIPriceDTO> priceDTOList = data.getReturnData();
			if(priceDTOList.isEmpty()){
				logger.atError()
						.log("NM PRICE FEED processing: Empty list found in returnData field");
				return;
			}
			Double mrpRate = priceDTOList.get(0).getMrpRate();
			Double ptr = priceDTOList.get(0).getPtr();
			for (RUIPriceDTO dto : priceDTOList) {
				Date expiryDate = new SimpleDateFormat("yyyy-MM-dd").parse(dto.getExpiryDate());
				if (expiryDate.after(Calendar.getInstance().getTime()) && dto.getCurrentQty() > 0 && mrpRate < dto.getMrpRate()) {
					mrpRate = dto.getMrpRate();
					ptr = dto.getPtr();
				}
			}
			Optional<ItemDetails> itemDetailsOptional = itemDetailsRepository.findFirstByItemCode(priceDTOList.get(0).getItemId());
			ItemDetails itemDetails;
			if (itemDetailsOptional.isPresent()) {
				itemDetails = itemDetailsOptional.get();
				if (itemDetails.getMrp() > mrpRate) {
					return;
				}
			} else {
				itemDetails = ItemDetails.builder().itemCode(priceDTOList.get(0).getItemId()).build();
			}
			itemDetails.setMrp(mrpRate);
			itemDetails.setPtr(ptr);
			itemDetailsRepository.save(itemDetails);
			logger.atError()
					.addKeyValue("itemCode", itemDetails.getItemCode())
					.log("PRICE FEED processing done : Price calculated for item:");
		}catch (Exception e){
			logger.atError()
					.log("Error processing Price feed");
		}

	}
}
