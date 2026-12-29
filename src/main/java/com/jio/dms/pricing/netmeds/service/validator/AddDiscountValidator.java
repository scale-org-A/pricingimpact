package com.jio.dms.pricing.netmeds.service.validator;

import com.jio.dms.pricing.ajio.service.dto.ExcelErrors;
import com.jio.dms.pricing.netmeds.constant.CommonConstant;
import com.jio.dms.pricing.netmeds.service.dto.AddDiscountNetmedsDTO;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component("addDiscountValidator")
@RequiredArgsConstructor
@Slf4j
public class AddDiscountValidator implements BaseValidator<List<AddDiscountNetmedsDTO>, ExcelErrors> {

    @Override
    public ExcelErrors validate(List<AddDiscountNetmedsDTO> request) {
        Set<String> hashes = new HashSet<>();
        int row = 1;
        List<String> errorList = new ArrayList<>();
        List<Map<String, String>> totalRows = new ArrayList<>();
        if(request.isEmpty()){
            errorList.add("Could not read the excel. Please check the name of the sheet. It should be 'Additional Discount'." +
                    " Either the name is incorrect or the file is empty");
            Map<String, String> rowInProcess = new HashMap<>();
            rowInProcess.put(com.jio.dms.pricing.ajio.constant.CommonConstant.ERROR_COLUMN, "Could not read the excel. " +
                    "Please check the name of the sheet. It should be 'Additional Discount'. Either the name is incorrect or the file is empty");
            totalRows.add(rowInProcess);
        }

        for (AddDiscountNetmedsDTO dto : request) {
            Map<String, String> rowInProcess = new HashMap<>();
            String errorMsg = "";
            addDetailsToExcel(dto, rowInProcess);
            if (CommonUtil.isNullOrBlank(dto.getUserType())) {
                errorMsg = errorMsg + "User Type should not be empty.";
            } else if (!CommonConstant.USER_TYPE_LIST.contains(dto.getUserType())) {
                String value = String.join(", ", CommonConstant.USER_TYPE_LIST);
                errorMsg = errorMsg + "USer Type should be one among the following " + value + ".";
            }
            if (CommonUtil.isNullOrBlank(dto.getAssignment())) {
                errorMsg = errorMsg + "Assignment should not be empty.";
            } else if (!CommonConstant.ASSIGNMENT_LIST.contains(dto.getAssignment())) {
                String value = String.join(", ", CommonConstant.ASSIGNMENT_LIST);
                errorMsg = errorMsg + "Assignment should be one among the following " + value + ".";
            }
            if (CommonUtil.isNullOrBlank(dto.getAssignmentValues())) {
                errorMsg = errorMsg + "Assignment Values should not be empty.";
            }
            if (CommonUtil.isNullOrBlank(dto.getStartDate())) {
                errorMsg = errorMsg + "Start Date should not be empty.";
            } else if (!validateDate(dto.getStartDate())) {
                errorMsg = errorMsg + "Start Date is not proper, Please use format MM/dd/yyyy.";
            }
            if (CommonUtil.isNullOrBlank(dto.getStartTime())) {
                errorMsg = errorMsg + "Start Time should not be empty.";
            } else if (!validateTime(dto.getStartTime())) {
                errorMsg = errorMsg + "Start Time is not proper, Please use format HH:mm.";
            }
            if (CommonUtil.isNullOrBlank(dto.getEndDate())) {
                errorMsg = errorMsg + "End Date should not be empty.";
            } else if (!validateDate(dto.getEndDate())) {
                errorMsg = errorMsg + "End Date is not proper, Please use format MM/dd/yyyy.";
            }
            if (CommonUtil.isNullOrBlank(dto.getEndTime())) {
                errorMsg = errorMsg + "End Time should not be empty.";
            } else if (!validateTime(dto.getEndTime())) {
                errorMsg = errorMsg + "End Time is not proper, Please use format HH:mm.";
            }
            if (CommonUtil.isNullOrBlank(dto.getDiscount())) {
                errorMsg = errorMsg + "Discount should not be empty.";
            } else {
                try {
                    Double.parseDouble(dto.getDiscount());
                } catch (Exception e) {
                    errorMsg = errorMsg + "Discount is not proper, Please add a number without percentage symbol";
                }
            }
            String hashtext = hashAndCheck(dto);
            if (hashes.contains(hashtext)) {
                errorMsg = errorMsg + "\n This row is duplicate";
            }
            hashes.add(hashtext);
            rowInProcess.put(CommonConstant.ERROR_COLUMN, errorMsg);
            totalRows.add(rowInProcess);
            row++;
            if (!errorMsg.isEmpty()) {
                List<String> list = Arrays.stream(errorMsg.split("\\."))
                        .map(String::trim).collect(Collectors.toList());
                errorList.addAll(list);
            }
        }
        if (!errorList.isEmpty())
            return ExcelErrors.builder().
                    totalRows(totalRows).
                    errorMessage(errorList).
                    error(true).
                    build();
        return ExcelErrors.builder().
                totalRows(totalRows).
                error(false).
                build();
    }

    public boolean validateDate(String date) {
        try {
            SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy");
            df.parse(date);
            int month = Integer.parseInt(date.substring(0, date.indexOf("/")));
            int dates = Integer.parseInt(date.substring(date.indexOf("/")+1, date.lastIndexOf("/")));
            int year = Integer.parseInt(date.substring(date.lastIndexOf("/")+1));
            if (month > 0 && month < 13 && dates > 0 && dates < 32 && year > 2000 && year < 2099)
                return true;
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    public boolean validateTime(String time) {
        try {
            String regex = "^(?:[01]?[0-9]|2[0-3]):[0-5]?[0-9](?::[0-5]?[0-9])?$";
            Pattern p = Pattern.compile(regex);
            Matcher m = p.matcher(time);
            return m.matches();
        } catch (Exception e) {
            return false;
        }
    }

    private void addDetailsToExcel(AddDiscountNetmedsDTO dto, Map<String, String> rowInProcess) {
        rowInProcess.put(CommonConstant.USER_TYPE_COLUMN, dto.getUserType());
        rowInProcess.put(CommonConstant.ASSIGNMENT_COLUMN, dto.getAssignment());
        rowInProcess.put(CommonConstant.ASSIGNMENT_VALUES_COLUMN, dto.getAssignmentValues());
        rowInProcess.put(CommonConstant.ITEM_CODE_COLUMN, dto.getItemCode());
        rowInProcess.put(CommonConstant.BRAND_ID_COLUMN, dto.getBrandId());
        rowInProcess.put(CommonConstant.L1_COLUMN, dto.getL1());
        rowInProcess.put(CommonConstant.L2_COLUMN, dto.getL2());
        rowInProcess.put(CommonConstant.L3_COLUMN, dto.getL3());
        rowInProcess.put(CommonConstant.DISCOUNT_COLUMN, dto.getDiscount());
        rowInProcess.put(CommonConstant.START_DATE_COLUMN, dto.getStartDate());
        rowInProcess.put(CommonConstant.START_TIME_COLUMN, dto.getStartTime());
        rowInProcess.put(CommonConstant.END_DATE_COLUMN, dto.getEndDate());
        rowInProcess.put(CommonConstant.END_TIME_COLUMN, dto.getEndTime());
    }

    private String hashAndCheck(AddDiscountNetmedsDTO dto) {
        try {
            String input =
                    dto.getUserType()
                            + dto.getAssignment()
                            + dto.getAssignmentValues()
                            + dto.getItemCode()
                            + dto.getBrandId()
                            + dto.getL1()
                            + dto.getL2()
                            + dto.getL3()
                            + dto.getDiscount()
                            + dto.getStartDate()
                            + dto.getEndDate();
            String hashtext = null;
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(input.getBytes());
            hashtext = convertToHex(messageDigest);
            return hashtext;
        } catch (Exception e) {
            return "";
        }
    }

    private String convertToHex(final byte[] messageDigest) {
        BigInteger bigint = new BigInteger(1, messageDigest);
        String hexText = bigint.toString(16);
        while (hexText.length() < 32) {
            hexText = "0".concat(hexText);
        }
        return hexText;
    }

//
//  private boolean validateStyle(String style) {
//    String[] s = {style};
//    List<Products> products = productsRepository.findAnyOfTheseStyles(s);
//    if (products.size() > 0) return true;
//    else return false;
//  }

//
//  private boolean validateBrand(String brand) {
//    Optional<BrandMapping> brandMappingOptional = brandMappingRepository.findByBrandUID(brand);
//    if (brandMappingOptional.isPresent()) return true;
//    else return false;
//  }
//
//  private boolean validateL3(String l3) {
//    Optional<CategoryMapping> categoryMappingOptional =
//            categoryMappingRepository.findByL3CategorySlug(l3);
//    if (categoryMappingOptional.isPresent()) return true;
//    else return false;
//  }
//
//  private boolean validateL2(String l2) {
//    Optional<CategoryMapping> categoryMappingOptional =
//            categoryMappingRepository.findByL2CategorySlug(l2);
//    if (categoryMappingOptional.isPresent()) return true;
//    else return false;
//  }
//
//  private boolean validateL1(String l1) {
//    Optional<CategoryMapping> categoryMappingOptional =
//            categoryMappingRepository.findByL1CategorySlug(l1);
//    if (categoryMappingOptional.isPresent()) return true;
//    else return false;
//  }

}
