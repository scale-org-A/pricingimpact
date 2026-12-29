package com.jio.dms.pricing.netmeds.ingestor.webhook;

import com.jio.dms.pricing.netmeds.constant.CommonConstant;
import com.jio.dms.pricing.netmeds.service.processor.NetmedsBaseDiscountProcessor;

import com.jio.dms.pricing.platform.repository.CustomBrandMappingRepository;
import com.jio.dms.pricing.platform.repository.CustomCategoryMappingRepository;
import com.jio.dms.pricing.platform.repository.ItemDetailsRepository;
import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import com.jio.dms.pricing.platform.repository.model.CategoryMapping;
import com.jio.dms.pricing.platform.repository.model.ItemDetails;
import com.jio.dms.pricing.platform.util.CommonUtil;
import com.jio.dms.pricing.platform.webhook.productcreate.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class NetmedsProductDataConsumer {
  private final ItemDetailsRepository itemDetailsRepository;
  private final CustomBrandMappingRepository brandMappingRepository;
  private final CustomCategoryMappingRepository categoryMappingRepository;

  private final NetmedsBaseDiscountProcessor baseDiscountProcessor;

  public void process(Product fyndProduct, String ignoredEventName) {

    String l3Slug = fyndProduct.getCategorySlug();
    String brandUID = String.valueOf(fyndProduct.getBrandUid());

    ItemDetails product = getProductToUpdate(fyndProduct, l3Slug, brandUID);
    if (product == null) {
      log.atError()
          .addKeyValue("l3Slug", l3Slug)
          .addKeyValue("brandUid", brandUID)
          .log();
      return;
    }

    Optional<ItemDetails> existingProduct =
            itemDetailsRepository.findByItemCode(fyndProduct.getJioocode());
    existingProduct.ifPresent(value -> {
      product.setId(value.getId());
      product.setCreatedDate(value.getCreatedDate());
    });
    itemDetailsRepository.save(product);

    // TODO: This returns the precomputed prices. Persist it to DB
    baseDiscountProcessor.process(product.getItemCode());
  }



  @Nullable
  private ItemDetails getProductToUpdate(
          Product product,
          String l3Slug,
          String brandUID) {
    log.atInfo().addKeyValue("brandUid", brandUID).log();
    /*
      TODO: Below line to be removed.
      Hardcoding for now because there is a mismatch in brandMapping on jmpx2 netmeds.
    */
    l3Slug = "pet-grooming";
    Optional<BrandMapping> brandMappingOptional =
            brandMappingRepository
                    .findByBrandUID(brandUID);

    Optional<CategoryMapping> categoryMappingOptional =
            categoryMappingRepository
                    .findByL3CategorySlug(l3Slug);
    if (categoryMappingOptional.isEmpty() || brandMappingOptional.isEmpty()) {
      log.atError()
          .addKeyValue("jioCode", product.getJioocode())
          .addKeyValue("brandUid", brandUID)
          .addKeyValue("category", product.getCategorySlug())
          .log("Product not created because brand or category is null");
      return null;
    }

    log.atInfo()
        .addKeyValue("brandName", brandMappingOptional.get().getBrandName())
        .log();

    return buildProduct(
            product,
            l3Slug,
            brandMappingOptional.get(),
            categoryMappingOptional.get());
  }

  @NotNull
  private static ItemDetails buildProduct(
          Product fyndProduct,
          String l3Slug,
          BrandMapping brandMapping,
          CategoryMapping categoryMapping) {
    ItemDetails product =
            ItemDetails.builder()
                    .itemCode(fyndProduct.getJioocode())
                    .l3(l3Slug)
                    .itemUid(String.valueOf(fyndProduct.getItemUID()))
                    .dpcoStatus(fyndProduct.getTags().contains(CommonConstant.IS_DPCO))
                    .build();
    product.setL1(categoryMapping.getL1CategorySlug());
    product.setL2(categoryMapping.getL2CategorySlug());
    product.setBrandId(brandMapping.getBrandUID());
    product.setDepartment(categoryMapping.getDepartment());

    for (String tag : fyndProduct.getTags()){
      if(CommonConstant.SCHEDULES_MAP.containsKey(tag)) {
        product.setSchedule(CommonConstant.SCHEDULES_MAP.get(tag));
        break;
      }
    }

    if(CommonUtil.isNullOrBlank(product.getSchedule())) {
      log.atWarn().addKeyValue("itemCode", product.getItemCode())
          .log("unable to find any schedule mapped to product");
    }

    return product;
  }
}
