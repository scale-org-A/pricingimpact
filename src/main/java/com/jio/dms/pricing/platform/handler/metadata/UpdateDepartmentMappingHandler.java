package com.jio.dms.pricing.platform.handler.metadata;

import com.fynd.dms.config.FyndClientConfig;
import com.jio.dms.pricing.ajio.util.DepartmentUtil;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.handler.BaseHandler;
import com.jio.dms.pricing.platform.repository.DepartmentMappingRepository;
import com.jio.dms.pricing.platform.repository.model.DepartmentMapping;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import com.sdk.platform.PlatformClient;
import com.sdk.platform.catalog.CatalogPlatformModels;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component("updateDepartmentMappingHandler")
@RequiredArgsConstructor
public class UpdateDepartmentMappingHandler implements BaseHandler<String, Boolean> {

    private final FyndClientConfig fyndClientConfig;
    private final DepartmentMappingRepository departmentMappingRepository;
    private final DepartmentUtil departmentUtil;

    @Override
    public Boolean handle(String data) {
        try {
            departmentMappingRepository.deleteAll();
            for (DepartmentMapping dm : departmentUtil.mappings()) {
                departmentMappingRepository.save(DepartmentMapping.builder()
                        .departmentName(dm.getDepartmentName())
                        .departmentUID(dm.getDepartmentUID())
                        .departmentSlug(dm.getDepartmentSlug())
                        .status(PriceStatus.ACTIVE)
                        .tenantName(data)
                        .build());
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    public Boolean handleByCallingFynd(String data) {
        try {
            PlatformClient.ApplicationClient applicationClient =
                    fyndClientConfig.getAjioCompanyFyndClient().getApplicationClient();
            CatalogPlatformModels.DepartmentResponse departmentResponse =
                    applicationClient.catalog.getDepartments();
            Set<DepartmentMapping> departments =
                    departmentResponse
                            .getItems()
                            .stream()
                            .map(
                                    dept ->
                                            DepartmentMapping.builder()
                                                    .departmentName(dept.getName())
                                                    .departmentUID(dept.getUid())
                                                    .departmentSlug(dept.getSlug())
                                                    .status(PriceStatus.ACTIVE)
                                                    .tenantName(data)
                                                    .build())
                            .collect(Collectors.toSet());
            departmentMappingRepository.deleteAll();
            departmentMappingRepository.saveAll(departments);
        } catch (FDKServerResponseError | FDKException e) {
            throw new RuntimeException(e);
        }
        return true;
    }
}
