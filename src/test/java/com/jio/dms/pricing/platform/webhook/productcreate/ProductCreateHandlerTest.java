package com.jio.dms.pricing.platform.webhook.productcreate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import com.fynd.dms.entity.Tenant;
import com.fynd.dms.repository.TenantRepository;
import com.jio.dms.pricing.ajio.ingestor.webhook.AjioProductDataConsumer;
import com.jio.dms.pricing.netmeds.ingestor.webhook.NetmedsProductDataConsumer;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.handler.metadata.UpdateBrandMappingHandler;
import com.jio.dms.pricing.platform.handler.metadata.UpdateCategoryMappingHandler;
import com.jio.dms.pricing.platform.repository.BrandMappingRedisRepository;
import com.jio.dms.pricing.platform.repository.CategoryMappingMongoRepository;
import com.jio.dms.pricing.platform.repository.ProductsRepository;
import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import com.jio.dms.pricing.platform.repository.model.BrandMappingRedis;
import com.jio.dms.pricing.platform.repository.model.CategoryMapping;
import com.mongodb.BasicDBObject;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.Optional;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {ProductCreateHandler.class})
@ExtendWith(SpringExtension.class)
class ProductCreateHandlerTest {
  @MockBean private BrandMappingRedisRepository brandMappingRepository;

  @MockBean private CategoryMappingMongoRepository categoryMappingRepository;

  @MockBean private AjioProductDataConsumer ajioProductDataConsumer;

  @MockBean private NetmedsProductDataConsumer netmedsProductDataConsumer;

  @MockBean private Environment environment;

  @Autowired private ProductCreateHandler productCreateHandler;

  @MockBean private ProductsRepository productsRepository;

  @MockBean private TenantRepository tenantRepository;

  @MockBean(name = "updateBrandMappingHandler")
  private UpdateBrandMappingHandler updateBrandMappingHandler;

  @MockBean(name = "updateCategoryMappingHandler")
  private UpdateCategoryMappingHandler updateCategoryMappingHandler;

  /** Method under test: {@link ProductCreateHandler#handle(String, Object, String, String)} */
  @Test
  void testHandle() {
    when(environment.getProperty(Mockito.<String>any())).thenReturn("");
    productCreateHandler.handle("Event Name", "Body", "42", "42");
    verify(environment).getProperty(Mockito.<String>any());
  }

  /** Method under test: {@link ProductCreateHandler#handle(String, Object, String, String)} */
  @Test
  void testHandle2() throws JSONException {
    when(environment.getProperty(Mockito.<String>any())).thenReturn("Property");
    JSONObject jsonObject = mock(JSONObject.class);
    when(jsonObject.get(Mockito.<String>any())).thenReturn(new JSONObject());
    assertThrows(
        JSONException.class,
        () -> productCreateHandler.handle("Event Name", jsonObject, "42", "42"));
    verify(environment).getProperty(Mockito.<String>any());
    verify(jsonObject).get(Mockito.<String>any());
  }

  /** Method under test: {@link ProductCreateHandler#handle(String, Object, String, String)} */
  @Test
  void testHandle3() throws JSONException {
    when(environment.getProperty(Mockito.<String>any())).thenReturn("Property");
    JSONObject jsonObject = mock(JSONObject.class);
    when(jsonObject.get(Mockito.<String>any())).thenReturn(null);
    productCreateHandler.handle("Event Name", jsonObject, "42", "42");
    verify(environment).getProperty(Mockito.<String>any());
    verify(jsonObject).get(Mockito.<String>any());
  }

  /** Method under test: {@link ProductCreateHandler#handle(String, Object, String, String)} */
  @Test
  void testHandle4() throws JSONException {
    when(environment.getProperty(Mockito.<String>any())).thenReturn("Property");
    JSONObject jsonObject = mock(JSONObject.class);
    when(jsonObject.get(Mockito.<String>any())).thenReturn("Get");
    JSONObject jsonObject2 = mock(JSONObject.class);
    when(jsonObject2.get(Mockito.<String>any())).thenReturn(jsonObject);
    assertThrows(
        RuntimeException.class,
        () -> productCreateHandler.handle("Event Name", jsonObject2, "42", "42"));
    verify(environment).getProperty(Mockito.<String>any());
    verify(jsonObject2).get(Mockito.<String>any());
    verify(jsonObject).get(Mockito.<String>any());
  }

  /** Method under test: {@link ProductCreateHandler#handle(String, Object, String, String)} */
  @Test
  void testHandle5() throws JSONException {
    when(environment.getProperty(Mockito.<String>any())).thenReturn("payload");
    JSONObject jsonObject = mock(JSONObject.class);
    when(jsonObject.get(Mockito.<String>any())).thenReturn("Get");
    JSONObject jsonObject2 = mock(JSONObject.class);
    when(jsonObject2.get(Mockito.<String>any())).thenReturn(jsonObject);
    assertThrows(
        RuntimeException.class,
        () -> productCreateHandler.handle("Event Name", jsonObject2, "42", "42"));
    verify(environment).getProperty(Mockito.<String>any());
    verify(jsonObject2).get(Mockito.<String>any());
    verify(jsonObject).get(Mockito.<String>any());
  }

  /** Method under test: {@link ProductCreateHandler#handle(String, Object, String, String)} */
  @Test
  void testHandle6() throws JSONException {
    when(environment.getProperty(Mockito.<String>any())).thenReturn("Property");
    JSONObject jsonObject = mock(JSONObject.class);
    when(jsonObject.get(Mockito.<String>any())).thenReturn(1);
    JSONObject jsonObject2 = mock(JSONObject.class);
    when(jsonObject2.get(Mockito.<String>any())).thenReturn(jsonObject);
    assertThrows(
        RuntimeException.class,
        () -> productCreateHandler.handle("Event Name", jsonObject2, "42", "42"));
    verify(environment).getProperty(Mockito.<String>any());
    verify(jsonObject2).get(Mockito.<String>any());
    verify(jsonObject).get(Mockito.<String>any());
  }

  /** Method under test: {@link ProductCreateHandler#handle(String, Object, String, String)} */
  @Test
  @Disabled
  void testHandle7() throws JSONException {
    Tenant tenant = new Tenant();
    tenant.setAdminEmailId("42");
    tenant.setAdminMobile("Admin Mobile");
    tenant.setAdminName("Admin Name");
    tenant.setCreatedAt(
        Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
    tenant.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant.setDmsThemeMap(new BasicDBObject());
    tenant.setId("42");
    tenant.setMeta("Meta");
    tenant.setTenantName("Tenant Name");
    tenant.setUpdatedAt(
        Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
    tenant.setUpdatedBy("2020-03-01");
    when(tenantRepository.findByTenantName(Mockito.<String>any())).thenReturn(tenant);
    when(brandMappingRepository.findByBrandUID(Mockito.<String>any()))
        .thenThrow(new IllegalStateException("payload"));
    when(environment.getProperty(Mockito.<String>any())).thenReturn("Property");
    JSONObject jsonObject = mock(JSONObject.class);
    when(jsonObject.get(Mockito.<String>any())).thenReturn(new JSONObject());
    JSONObject jsonObject2 = mock(JSONObject.class);
    when(jsonObject2.get(Mockito.<String>any())).thenReturn(jsonObject);
    assertThrows(
        IllegalStateException.class,
        () -> productCreateHandler.handle("Event Name", jsonObject2, "42", "42"));
    verify(tenantRepository).findByTenantName(Mockito.<String>any());
    verify(brandMappingRepository).findByBrandUID(Mockito.<String>any());
    verify(environment).getProperty(Mockito.<String>any());
    verify(jsonObject2).get(Mockito.<String>any());
    verify(jsonObject).get(Mockito.<String>any());
  }

  /** Method under test: {@link ProductCreateHandler#handle(String, Object, String, String)} */
  @Test
  @Disabled
  void testHandle8() throws JSONException {
    Tenant tenant = new Tenant();
    tenant.setAdminEmailId("42");
    tenant.setAdminMobile("Admin Mobile");
    tenant.setAdminName("Admin Name");
    tenant.setCreatedAt(
        Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
    tenant.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant.setDmsThemeMap(new BasicDBObject());
    tenant.setId("42");
    tenant.setMeta("Meta");
    tenant.setTenantName("Tenant Name");
    tenant.setUpdatedAt(
        Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
    tenant.setUpdatedBy("2020-03-01");
    when(tenantRepository.findByTenantName(Mockito.<String>any())).thenReturn(tenant);
    when(categoryMappingRepository.save(Mockito.<CategoryMapping>any()))
        .thenReturn(
            CategoryMapping.builder()
                .department("Department")
                .family("Family")
                .id("42")
                .l1CategorySlug("L1 Category Slug")
                .l2CategorySlug("L2 Category Slug")
                .l3CategorySlug("L3 Category Slug")
                .status(PriceStatus.PENDING)
                .tenantName("Tenant Name")
                .build());
    Optional<CategoryMapping> emptyResult = Optional.empty();
    when(categoryMappingRepository.findByL3CategorySlug(Mockito.<String>any()))
        .thenReturn(emptyResult);
    when(brandMappingRepository.save(Mockito.<BrandMappingRedis>any()))
        .thenReturn(
            BrandMappingRedis.builder()
                .brandName("Brand Name")
                .brandUID("1234")
                .id("42")
                .slug("Slug")
                .status(PriceStatus.PENDING)
                .tenantName("Tenant Name")
                .build());
    Optional<BrandMappingRedis> ofResult =
        Optional.of(
            BrandMappingRedis.builder()
                .brandName("Brand Name")
                .brandUID("1234")
                .id("42")
                .slug("Slug")
                .status(PriceStatus.PENDING)
                .tenantName("Tenant Name")
                .build());
    when(brandMappingRepository.findByBrandUID(Mockito.<String>any())).thenReturn(ofResult);
    when(updateCategoryMappingHandler.handle(Mockito.<String>any())).thenReturn(true);
    when(environment.getProperty(Mockito.<String>any())).thenReturn("Property");
    JSONObject jsonObject = mock(JSONObject.class);
    when(jsonObject.get(Mockito.<String>any())).thenReturn(new JSONObject());
    JSONObject jsonObject2 = mock(JSONObject.class);
    when(jsonObject2.get(Mockito.<String>any())).thenReturn(jsonObject);
    productCreateHandler.handle("Event Name", jsonObject2, "42", "42");
//    verify(tenantRepository).findByTenantName(Mockito.<String>any());
    verify(categoryMappingRepository).save(Mockito.<CategoryMapping>any());
    verify(categoryMappingRepository, atLeast(1)).findByL3CategorySlug(Mockito.<String>any());
    verify(brandMappingRepository).save(Mockito.<BrandMappingRedis>any());
    verify(brandMappingRepository).findByBrandUID(Mockito.<String>any());
    verify(updateCategoryMappingHandler).handle(Mockito.<String>any());
    verify(environment).getProperty(Mockito.<String>any());
    verify(jsonObject2).get(Mockito.<String>any());
    verify(jsonObject).get(Mockito.<String>any());
  }
}
