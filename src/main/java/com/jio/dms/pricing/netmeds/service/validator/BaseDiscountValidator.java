package com.jio.dms.pricing.netmeds.service.validator;

import com.jio.dms.pricing.ajio.service.dto.ExcelErrors;
import com.jio.dms.pricing.netmeds.constant.CommonConstant;
import com.jio.dms.pricing.netmeds.service.dto.BaseDiscountNetmedsDTO;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

@Component("baseDiscountValidator")
@RequiredArgsConstructor
public class BaseDiscountValidator implements BaseValidator<List<BaseDiscountNetmedsDTO>, ExcelErrors> {

    @Autowired
    AddDiscountValidator adv;

    @Override
    public ExcelErrors validate(List<BaseDiscountNetmedsDTO> request) {

        Set<String> hashes = new HashSet<>();
        int row = 1;
        List<String> errorList = new ArrayList<>();

        List<Map<String, String>> totalRows = new ArrayList<>();

        if(request.isEmpty()){
            errorList.add("Could not read the excel. Please check the name of the sheet. " +
                    "It should be 'Base Discount'. Either the name is incorrect or the file is empty.");
            Map<String, String> rowInProcess = new HashMap<>();
            rowInProcess.put(com.jio.dms.pricing.ajio.constant.CommonConstant.ERROR_COLUMN, "Could not read the excel. " +
                    "Please check the name of the sheet. It should be 'Base Discount'. Either the name is incorrect or the file is empty");
            totalRows.add(rowInProcess);
        }

        for (BaseDiscountNetmedsDTO dto : request) {
            Map<String, String> rowInProcess = new HashMap<>();
            addDetailsToExcel(dto, rowInProcess);
            String errorMsg = "";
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
            if (CommonUtil.isNullOrBlank(dto.getDpco())) {
                errorMsg = errorMsg + "DPCO should not be empty.";
            } else if (!dto.getDpco().chars().allMatch(Character::isDigit)) {
                errorMsg = errorMsg + "DPCO should be a number.";
            }
            if ((dto.getScheduleH() != null && !dto.getScheduleH().chars().allMatch(Character::isDigit)) ||
                    (dto.getScheduleH1() != null && !dto.getScheduleH1().chars().allMatch(Character::isDigit)) ||
                    (dto.getScheduleNP() != null && !dto.getScheduleNP().chars().allMatch(Character::isDigit)) ||
                    (dto.getScheduleC() != null && !dto.getScheduleC().chars().allMatch(Character::isDigit)) ||
                    (dto.getScheduleC1() != null && !dto.getScheduleC1().chars().allMatch(Character::isDigit)) ||
                    (dto.getScheduleF() != null && !dto.getScheduleF().chars().allMatch(Character::isDigit)) ||
                    (dto.getScheduleM() != null && !dto.getScheduleM().chars().allMatch(Character::isDigit)) ||
                    (dto.getScheduleO() != null && !dto.getScheduleO().chars().allMatch(Character::isDigit)) ||
                    (dto.getScheduleX() != null && !dto.getScheduleX().chars().allMatch(Character::isDigit)) ||
                    (dto.getScheduleOTX() != null && !dto.getScheduleOTX().chars().allMatch(Character::isDigit))) {
                errorMsg = errorMsg + "All schedule percentages should be a number.";
            }
            if (CommonUtil.isNullOrBlank(dto.getStartDate())) {
                errorMsg = errorMsg + "Start Date should not be empty.";
            } else if (!adv.validateDate(dto.getStartDate())) {
                errorMsg = errorMsg + "Start Date is not proper, Please use format MM/dd/yyyy.";
            }
            if (CommonUtil.isNullOrBlank(dto.getStartTime())) {
                errorMsg = errorMsg + "Start Time should not be empty.";
            } else if (!adv.validateTime(dto.getStartTime())) {
                errorMsg = errorMsg + "Start Time is not proper, Please use format HH:mm.";
            }
            if (CommonUtil.isNullOrBlank(dto.getEndDate())) {
                errorMsg = errorMsg + "End Date should not be empty.";
            } else if (!adv.validateDate(dto.getEndDate())) {
                errorMsg = errorMsg + "End Date is not proper, Please use format MM/dd/yyyy.";
            }
            if (CommonUtil.isNullOrBlank(dto.getEndTime())) {
                errorMsg = errorMsg + "End Time should not be empty.";
            } else if (!adv.validateTime(dto.getEndTime())) {
                errorMsg = errorMsg + "End Time is not proper, Please use format HH:mm.";
            }
            String hashtext = hashAndCheck(dto);
            if (hashes.contains(hashtext)) {
                errorMsg = errorMsg + "\n This row is duplicate.";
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

    private void addDetailsToExcel(BaseDiscountNetmedsDTO dto, Map<String, String> rowInProcess) {
        rowInProcess.put(CommonConstant.USER_TYPE_COLUMN, dto.getUserType());
        rowInProcess.put(CommonConstant.ASSIGNMENT_COLUMN, dto.getAssignment());
        rowInProcess.put(CommonConstant.ASSIGNMENT_VALUES_COLUMN, dto.getAssignmentValues());
        rowInProcess.put(CommonConstant.DPCO_COLUMN, dto.getDpco());
        rowInProcess.put(CommonConstant.SCHEDULE_H_COLUMN, dto.getScheduleH());
        rowInProcess.put(CommonConstant.SCHEDULE_H1_COLUMN, dto.getScheduleH1());
        rowInProcess.put(CommonConstant.SCHEDULE_NP_COLUMN, dto.getScheduleNP());
        rowInProcess.put(CommonConstant.SCHEDULE_C_COLUMN, dto.getScheduleC());
        rowInProcess.put(CommonConstant.SCHEDULE_C1_COLUMN, dto.getScheduleC1());
        rowInProcess.put(CommonConstant.SCHEDULE_F_COLUMN, dto.getScheduleF());
        rowInProcess.put(CommonConstant.SCHEDULE_M_COLUMN, dto.getScheduleM());
        rowInProcess.put(CommonConstant.SCHEDULE_O_COLUMN, dto.getScheduleO());
        rowInProcess.put(CommonConstant.SCHEDULE_X_COLUMN, dto.getScheduleX());
        rowInProcess.put(CommonConstant.SCHEDULE_OTX_COLUMN, dto.getScheduleOTX());
        rowInProcess.put(CommonConstant.START_DATE_COLUMN, dto.getStartDate());
        rowInProcess.put(CommonConstant.START_TIME_COLUMN, dto.getStartTime());
        rowInProcess.put(CommonConstant.END_DATE_COLUMN, dto.getEndDate());
        rowInProcess.put(CommonConstant.END_TIME_COLUMN, dto.getEndTime());
    }

    private String hashAndCheck(BaseDiscountNetmedsDTO dto) {
        try {
            String input =
                    dto.getUserType()
                            + dto.getAssignment()
                            + dto.getAssignmentValues()
                            + dto.getDpco()
                            + dto.getScheduleH()
                            + dto.getScheduleH1()
                            + dto.getScheduleNP()
                            + dto.getScheduleC()
                            + dto.getScheduleC1()
                            + dto.getScheduleF()
                            + dto.getScheduleM()
                            + dto.getScheduleO()
                            + dto.getScheduleX()
                            + dto.getScheduleOTX()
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


}
