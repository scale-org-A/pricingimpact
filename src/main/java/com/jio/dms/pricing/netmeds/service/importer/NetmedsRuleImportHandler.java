package com.jio.dms.pricing.netmeds.service.importer;

import com.jio.dms.pricing.ajio.service.dto.ExcelErrors;
import com.jio.dms.pricing.netmeds.service.dto.AddDiscountNetmedsDTO;
import com.jio.dms.pricing.netmeds.service.dto.BaseDiscountNetmedsDTO;
import com.jio.dms.pricing.netmeds.service.processor.NetmedsAddDiscountProcessor;
import com.jio.dms.pricing.netmeds.service.validator.BaseValidator;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.importOrchestrator.BaseImportOrchestrator;
import com.jio.dms.pricing.platform.repository.AddDiscountRepository;
import com.jio.dms.pricing.platform.repository.BaseDiscountRepository;
import com.jio.dms.pricing.platform.repository.FileDataRequestLogRepository;
import com.jio.dms.pricing.platform.repository.ItemDetailsRepository;
import com.jio.dms.pricing.platform.repository.dto.ScheduleDTO;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.service.FyndFdkService;
import com.jio.dms.pricing.platform.service.impl.ExcelToDtoConverterServiceImpl;
import com.jio.dms.pricing.platform.util.CommonUtil;
import com.jio.dms.pricing.platform.util.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class NetmedsRuleImportHandler<T extends MultipartFile, E extends ExcelFileExtension>
  implements BaseImportOrchestrator<T, E> {

  private static final Logger logger = Logger.getLogger(NetmedsRuleImportHandler.class.getName());

  @Autowired
  private ExcelToDtoConverterServiceImpl<BaseDiscountNetmedsDTO> baseDiscountConverter;

  @Autowired
  private ExcelToDtoConverterServiceImpl<AddDiscountNetmedsDTO> addDiscountConverter;

  @Autowired
  @Qualifier("FyndFDKNetmedsServiceImpl")
  private FyndFdkService fdkService;

  @Autowired
  private FileUtil fileUtil;

  @Autowired
  private FileDataRequestLogRepository fileDataRequestLogRepository;

  @Autowired
  private UploadPostProcessor uploadPostProcessor;

  @Autowired
  private BaseDiscountRepository baseDiscountRepository;

  @Autowired
  private AddDiscountRepository addDiscountRepository;

  @Autowired
  private final BaseValidator<List<BaseDiscountNetmedsDTO>, ExcelErrors> baseDiscountValidator;

  @Autowired
  private final BaseValidator<List<AddDiscountNetmedsDTO>, ExcelErrors> addDiscountValidator;

  @Autowired
  private NetmedsAddDiscountProcessor netmedsAddDiscountProcessor;

  @Autowired
  private ItemDetailsRepository itemDetailsRepository;

  @Override
  public void uploadFile(String requestedBy, MultipartFile file, ExcelFileExtension excelType)
    throws IllegalArgumentException, OperationFailedException, IOException {
    String errorMessage = "";
    InputStream stream = file.getInputStream();
    InputStream streamCopy = file.getInputStream();
    checkInputFileType(stream, excelType);
    FileDataRequestLog fdrl = createLogObject(requestedBy, excelType);
//        File toBeUploadedFile = fileUtil.getFileFromMultipartFile(file);
//        String cdn_url = uploadFileToFynd(fdkService, toBeUploadedFile, file.getOriginalFilename(), CommonConstant.XLSX_MIME_TYPE);
//        fdrl.setUploadedFilePath(cdn_url);
    List<BaseDiscountNetmedsDTO> bdDto = baseDiscountConverter
      .convertToDto(stream, BaseDiscountNetmedsDTO.class, excelType)
      .stream().distinct().toList();
    List<AddDiscountNetmedsDTO> adDto = addDiscountConverter
      .convertToDto(streamCopy, AddDiscountNetmedsDTO.class, excelType)
      .stream().distinct().toList();
    ExcelErrors bdErrors = validateBaseDiscount(bdDto);
    ExcelErrors adErrors = validateAddDiscount(adDto);
    if (bdErrors.isError())
      errorMessage = "Errors in Base Discount File: " + bdErrors.getErrorMessage().stream().collect(Collectors.joining(", "));
    if (adErrors.isError())
      errorMessage = errorMessage + "Errors in Additional Discount File: " + adErrors.getErrorMessage().stream().collect(Collectors.joining(", "));
    if (bdErrors.isError() || adErrors.isError()) {
      String errorFileCdnUrl = uploadPostProcessor.createExcelFileAndUpload(bdErrors.getTotalRows(), adErrors.getTotalRows());
      fdrl.setErrorFilePath(errorFileCdnUrl);
      fdrl.setStatus(FileProcessingStatus.ERROR);
      fileDataRequestLogRepository.save(fdrl);
      throw new OperationFailedException(errorMessage);
    }
    insertBaseDiscountIntoDb(bdDto);
    insertAdditionalDiscountIntoDb(adDto);
    fdrl.setStatus(FileProcessingStatus.COMPLETED);
    fileDataRequestLogRepository.save(fdrl);
    try {
      for (AddDiscountNetmedsDTO uploadedRules : adDto) {
        PrecomputedItemPrices additionalDiscount = null;
        if (!CommonUtil.isNullOrBlank(uploadedRules.getItemCode())) {
          List<String> items = Stream.of(uploadedRules.getItemCode().split(","))
            .map(String::trim).collect(Collectors.toList());
          for (String item : items) {
            additionalDiscount = netmedsAddDiscountProcessor.processRuleForApplicableItemCode(item);
            if (additionalDiscount != null)
              netmedsAddDiscountProcessor.saveAdditionalDiscountToDb(additionalDiscount);
          }
        } else if (!CommonUtil.isNullOrBlank(uploadedRules.getBrandId())) {
          List<String> brands = Stream.of(uploadedRules.getBrandId().split(",")).map(String::trim).collect(Collectors.toList());
          for (String brandId : brands) {
            List<ItemDetails> items = itemDetailsRepository.findByBrandId(brandId);
            if (!items.isEmpty()) {
              for (ItemDetails item : items) {
                if (item.getBrandId() != null) {
                  additionalDiscount = netmedsAddDiscountProcessor.processRuleForApplicableItemCode(item.getItemCode());
                  if (additionalDiscount != null)
                    netmedsAddDiscountProcessor.saveAdditionalDiscountToDb(additionalDiscount);
                }
              }
            }
          }
        }
      }
    } catch (Exception e) {
      logger.severe("ERROR While rule processing " + e);
    }
//                        });
  }

  private void checkInputFileType(InputStream stream, ExcelFileExtension excelType) {
    if (stream == null || excelType == null) {
      throw new IllegalArgumentException("Input data and excel type are mandatory fields");
    }
  }

  private FileDataRequestLog createLogObject(String requestedBy, ExcelFileExtension excelType) {
    return FileDataRequestLog.builder()
      .requestedBy(requestedBy)
      .tenant(CommonConstant.NETMEDS)
      .actionType(FileUploadType.RULES_UPLOAD)
      .fileType(excelType.toString())
      .status(FileProcessingStatus.UPLOADED)
      .build();
  }

  private ExcelErrors validateBaseDiscount(List<BaseDiscountNetmedsDTO> mappingExcelDTOS) throws OperationFailedException {
    ExcelErrors excelErrors = null;
    try {
      excelErrors = baseDiscountValidator.validate(mappingExcelDTOS);
      return excelErrors;
    } catch (Exception e) {
      logger.severe(e.getMessage());
      return ExcelErrors.builder().error(true).errorMessage(List.of(e.getMessage())).build();
    }
  }

  private ExcelErrors validateAddDiscount(List<AddDiscountNetmedsDTO> mappingExcelDTOS) throws OperationFailedException {
    ExcelErrors excelErrors = null;
    try {
      excelErrors = addDiscountValidator.validate(mappingExcelDTOS);
      return excelErrors;
    } catch (Exception e) {
      logger.severe(e.toString());
      return ExcelErrors.builder().error(true).errorMessage(List.of(e.getMessage())).build();
    }
  }

  private void insertBaseDiscountIntoDb(List<BaseDiscountNetmedsDTO> req) {
    SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
    for (BaseDiscountNetmedsDTO dto : req) {
      try {
        List<ScheduleDTO> schedules = new ArrayList<>();
        if (!CommonUtil.isNullOrBlank(dto.getScheduleH()) && !dto.getScheduleH().equalsIgnoreCase("0"))
          schedules.add(ScheduleDTO.builder().schedule("h").discount(Double.parseDouble(dto.getScheduleH())).build());
        if (!CommonUtil.isNullOrBlank(dto.getScheduleH1()) && !dto.getScheduleH1().equalsIgnoreCase("0"))
          schedules.add(ScheduleDTO.builder().schedule("h1").discount(Double.parseDouble(dto.getScheduleH1())).build());
        if (!CommonUtil.isNullOrBlank(dto.getScheduleNP()) && !dto.getScheduleNP().equalsIgnoreCase("0"))
          schedules.add(ScheduleDTO.builder().schedule("np").discount(Double.parseDouble(dto.getScheduleNP())).build());
        if (!CommonUtil.isNullOrBlank(dto.getScheduleC()) && !dto.getScheduleC().equalsIgnoreCase("0"))
          schedules.add(ScheduleDTO.builder().schedule("c").discount(Double.parseDouble(dto.getScheduleC())).build());
        if (!CommonUtil.isNullOrBlank(dto.getScheduleC1()) && !dto.getScheduleC1().equalsIgnoreCase("0"))
          schedules.add(ScheduleDTO.builder().schedule("c1").discount(Double.parseDouble(dto.getScheduleC1())).build());
        if (!CommonUtil.isNullOrBlank(dto.getScheduleF()) && !dto.getScheduleF().equalsIgnoreCase("0"))
          schedules.add(ScheduleDTO.builder().schedule("f").discount(Double.parseDouble(dto.getScheduleF())).build());
        if (!CommonUtil.isNullOrBlank(dto.getScheduleM()) && !dto.getScheduleM().equalsIgnoreCase("0"))
          schedules.add(ScheduleDTO.builder().schedule("m").discount(Double.parseDouble(dto.getScheduleM())).build());
        if (!CommonUtil.isNullOrBlank(dto.getScheduleO()) && !dto.getScheduleO().equalsIgnoreCase("0"))
          schedules.add(ScheduleDTO.builder().schedule("o").discount(Double.parseDouble(dto.getScheduleO())).build());
        if (!CommonUtil.isNullOrBlank(dto.getScheduleX()) && !dto.getScheduleX().equalsIgnoreCase("0"))
          schedules.add(ScheduleDTO.builder().schedule("x").discount(Double.parseDouble(dto.getScheduleX())).build());
        if (!CommonUtil.isNullOrBlank(dto.getScheduleOTX()) && !dto.getScheduleOTX().equalsIgnoreCase("0"))
          schedules.add(ScheduleDTO.builder().schedule("otx").discount(Double.parseDouble(dto.getScheduleOTX())).build());
        baseDiscountRepository.save(BaseDiscount.builder()
          .userType(dto.getUserType())
          .assignment(dto.getAssignment())
          .assignmentValues(CommonUtil.isNullOrBlank(dto.getAssignmentValues()) ? null
            : Stream.of(dto.getAssignmentValues().split(","))
            .map(String::trim)
            .collect(Collectors.toList()))
          .dpco((CommonUtil.isNullOrBlank(dto.getDpco()) || dto.getDpco().equalsIgnoreCase("0"))
            ? null : Double.parseDouble(dto.getDpco()))
          .schedules(schedules)
          .startDate(df.parse(dto.getStartDate() + " " + dto.getStartTime()).getTime())
          .endDate(df.parse(dto.getEndDate() + " " + dto.getEndTime()).getTime())
          .status(true)
          .build());
      } catch (Exception e) {
        logger.severe("Failed to parse: " + e.getMessage());
      }
    }

  }

  private void insertAdditionalDiscountIntoDb(List<AddDiscountNetmedsDTO> req) {
    SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
    for (AddDiscountNetmedsDTO dto : req) {
      try {
        addDiscountRepository.save(AdditionalDiscount.builder()
          .userType(dto.getUserType())
          .assignment(dto.getAssignment())
          .assignmentValues(CommonUtil.isNullOrBlank(dto.getAssignmentValues()) ? null
            : Stream.of(dto.getAssignmentValues().split(","))
            .map(String::trim).collect(Collectors.toList()))
          .itemCode(CommonUtil.isNullOrBlank(dto.getItemCode()) ? null : Stream.of(dto.getItemCode().split(","))
            .map(String::trim).collect(Collectors.toList()))
          .brandId(CommonUtil.isNullOrBlank(dto.getBrandId()) ? null : Stream.of(dto.getBrandId().split(","))
            .map(String::trim).collect(Collectors.toList()))
          .l1(CommonUtil.isNullOrBlank(dto.getL1()) ? null : Stream.of(dto.getL1().split(","))
            .map(String::trim).collect(Collectors.toList()))
          .l2(CommonUtil.isNullOrBlank(dto.getL2()) ? null : Stream.of(dto.getL2().split(","))
            .map(String::trim).collect(Collectors.toList()))
          .l3(CommonUtil.isNullOrBlank(dto.getL3()) ? null : Stream.of(dto.getL3().split(","))
            .map(String::trim).collect(Collectors.toList()))
          .discount(Double.parseDouble(dto.getDiscount()))
          .startDate(df.parse(dto.getStartDate() + " " + dto.getStartTime()).toInstant().getEpochSecond())
          .endDate(df.parse(dto.getEndDate() + " " + dto.getEndTime()).toInstant().getEpochSecond())
          .status(true)
          .build());
      } catch (Exception e) {
        logger.severe("Failed to parse : " + e.getMessage());
      }
    }
  }

  @Override
  public String getType() {
    return "NetmedsRuleImportHandler";
  }
}
