package com.example.producr_service.adapter.out.persistence.Product;

import com.example.common.exception.BusinessException;
import com.example.common.response.PageResponse;
import com.example.producr_service.adapter.entity.BrandEntity;
import com.example.producr_service.adapter.entity.CategoryEntity;
import com.example.producr_service.adapter.entity.ProductEntity;
import com.example.producr_service.adapter.mapper.ProductMapper;
import com.example.producr_service.adapter.out.persistence.projection.ProductCatalogCountProjection;
import com.example.producr_service.adapter.out.persistence.Brand.BrandJpa;
import com.example.producr_service.adapter.out.persistence.Category.CategoryJpa;
import com.example.producr_service.application.dto.embedding.ProductPreferenceData;
import com.example.producr_service.application.dto.request.SellerProductFilter;
import com.example.producr_service.application.dto.response.ProductSummaryResponse;
import com.example.producr_service.application.dto.response.ProductSearchResponse;
import com.example.producr_service.application.dto.response.SellerProductOverviewResponse;
import com.example.producr_service.application.error.ProductError;
import com.example.producr_service.application.port.out.repo.ProductRepositoryPort;
import com.example.producr_service.application.port.out.storage.StoredFile;
import com.example.producr_service.domain.model.Product;
import com.example.producr_service.domain.model.ProductStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true,level = AccessLevel.PRIVATE)
// Triển khai port đọc và lưu sản phẩm bằng JPA; chỉ chuyển dữ liệu sang domain.
public class ProductRepoAdapter implements ProductRepositoryPort {
    ProductJpa productJpa;
    CategoryJpa categoryJpa;
    BrandJpa brandJpa;
    ProductMapper productMapper;

    @Override
    public int increaseTotalSold(Long productId, long quantity) {
        return productJpa.increaseTotalSold(productId, quantity);
    }

    @Override
    public int applyReview(Long productId, java.math.BigDecimal ratingAverage) {
        return productJpa.applyReview(productId, ratingAverage);
    }

    @Override
    public int decreaseTotalSold(Long productId, long quantity) {
        return productJpa.decreaseTotalSold(productId, quantity);
    }

    // Khóa SHARE chặn sửa/xóa sản phẩm nhưng vẫn cho mua đồng thời các phân loại khác nhau.
    @Override
    public void lockProductsForShare(Collection<Long> productIds) {
        for (Long productId : productIds.stream().distinct().sorted().toList()) {
            productJpa.findByIdForShare(productId);
        }
    }

    @Override
    public List<Long> findCategoryCandidateIds(Collection<Long> categoryIds, int limit) {
        return categoryIds.isEmpty() ? List.of() : productJpa.findCategoryCandidateIds(
                categoryIds, ProductStatus.ACTIVE, PageRequest.of(0, limit));
    }

    @Override
    public List<Long> findBrandCandidateIds(Collection<Long> brandIds, int limit) {
        return brandIds.isEmpty() ? List.of() : productJpa.findBrandCandidateIds(
                brandIds, ProductStatus.ACTIVE, PageRequest.of(0, limit));
    }

    @Override
    public Set<Long> findAvailableProductIds(Collection<Long> productIds) {
        return productIds.isEmpty() ? Set.of() : productJpa.findAvailableProductIds(productIds, ProductStatus.ACTIVE);
    }

    @Override
    public List<ProductSearchResponse> findAvailableSearchItemsByIds(Collection<Long> productIds) {
        return productIds.isEmpty() ? List.of() : productJpa
                .findAvailableSearchItemsByIds(productIds, ProductStatus.ACTIVE).stream()
                .map(productMapper::toSearchResponse).toList();
    }

    @Override
    public List<ProductSearchResponse> findTopSellingProducts(Long shopId, int limit) {
        return productJpa.findTopSellingProducts(ProductStatus.ACTIVE, shopId, PageRequest.of(0, limit)).stream()
                .map(productMapper::toSearchResponse).toList();
    }

    @Override
    public long countActiveByUserId(Long userId) {
        return productJpa.countByUserIdAndStatus(userId, ProductStatus.ACTIVE);
    }

    @Override
    public SellerProductOverviewResponse getSellerProductOverview(Long sellerUserId) {
        return productMapper.toSellerProductOverview(productJpa.getSellerProductOverview(sellerUserId));
    }

    // Lấy metadata theo lô cho cả sản phẩm đang bán và đã ngừng bán.
    @Override
    public List<ProductSummaryResponse> findProductSummariesByIds(List<Long> productIds) {
        return productIds.isEmpty() ? List.of() : productJpa.findProductSummariesByIds(productIds).stream()
                .map(productMapper::toSummary).toList();
    }

    // Đọc ID chủ sản phẩm bằng projection, không tải dữ liệu liên quan.
    @Override
    public Optional<Long> findOwnerIdById(Long productId) {
        return productJpa.findOwnerIdById(productId);
    }

    // Dùng truy vấn tồn tại của JPA, không tải dữ liệu sản phẩm và phân loại.
    @Override
    public boolean existsById(Long productId) {
        return productJpa.existsById(productId);
    }

    // Tái sử dụng mapper quản lý sản phẩm, không tải phân loại và ảnh phân loại tại đây.
    @Override
    public List<Product> findAllByUserId(Long userId) {
        return productJpa.findAllByUserId(userId).stream()
                .map(productMapper::toSellerDomain)
                .toList();
    }

    // Lưu aggregate sản phẩm cùng thuộc tính, phân loại và ảnh rồi trả về domain đã có ID.
    @Override
    public Product save(Product product) {

        CategoryEntity category = categoryJpa.findById(product.getCategoryId())
                .orElseThrow(() -> new IllegalStateException(
                        "Category id=" + product.getCategoryId() + " khong ton tai (loi du lieu)"));

        BrandEntity brand = product.getBrandId() != null
                ? brandJpa.findById(product.getBrandId()).orElse(null)
                : null;

        ProductEntity entity = productMapper.toEntity(product, category, brand);

        // Cascade lưu thuộc tính, giá trị, phân loại và ảnh cùng sản phẩm.
        ProductEntity saved = productJpa.save(entity);

        return productMapper.toDomain(saved);
    }

    // Áp dụng thay đổi trên entity đã có, không dựng lại graph với ID mới.
    @Override
    public Product update(Product product) {
        ProductEntity entity = productJpa.findById(product.getId())
                .orElseThrow(() -> new BusinessException(ProductError.PRODUCT_NOT_FOUND));
        CategoryEntity category = categoryJpa.findById(product.getCategoryId())
                .orElseThrow(() -> new BusinessException(ProductError.CATEGORY_NOT_FOUND));
        BrandEntity brand = product.getBrandId() == null ? null
                : brandJpa.findById(product.getBrandId())
                        .orElseThrow(() -> new BusinessException(ProductError.BRAND_NOT_FOUND));
        productMapper.updateEntity(product, entity, category, brand);
        productJpa.flush();
        return productMapper.toDomain(entity);
    }

    @Override
    public void updateStatus(Long productId, ProductStatus status, LocalDateTime updatedAt) {
        ProductEntity entity = productJpa.findById(productId)
                .orElseThrow(() -> new BusinessException(ProductError.PRODUCT_NOT_FOUND));
        entity.setStatus(status);
        entity.setUpdatedAt(updatedAt);
        productJpa.flush();
    }

    // Đọc một sản phẩm và chuyển toàn bộ dữ liệu liên quan sang domain.
    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        return productJpa.findById(id).map(productMapper::toDomain);
    }

    // Truy vấn một trang sản phẩm của người bán và chuyển sang domain để service xử lý.
    @Override
    public PageResponse<Product> findProductsFillter(Long sellerUserId, SellerProductFilter filter) {
        Page<ProductEntity> productEntityPage = productJpa.findSellerProducts(sellerUserId,
                filter.categoryId(),
                filter.status() == null ? null : filter.status().name(),
                ProductStatus.ACTIVE,
                ProductStatus.INACTIVE,
                filter.keyword(),
                PageRequest.of(
                        filter.pageQuery().pageIndex(),
                        filter.pageQuery().size()
                )
        );

        return  productMapper.toDomainPage(productEntityPage);
    }
    // Khóa sản phẩm và lấy ID người sở hữu để kiểm tra quyền xóa.
    @Override
    public Optional<Long> findOwnerIdByIdForUpdate(Long productId) {
        return productJpa.findByIdForLock(productId).map(ProductEntity::getUserId);
    }

    @Override
    public void deleteById(Long productId) {
        productJpa.deleteById(productId);
    }

    @Override
    public boolean existsByCategoryId(Long categoryId) {
        return productJpa.existsByCategory_Id(categoryId);
    }

    @Override
    public List<Long> findIdsByCategoryId(Long categoryId) {
        return productJpa.findIdsByCategoryId(categoryId);
    }

    @Override
    public List<Long> updateShopLock(Long shopId, boolean locked, LocalDateTime changedAt) {
        return productJpa.updateShopLock(shopId, locked, changedAt) == 0
                ? List.of() : productJpa.findIdsByShopLockChangedAt(shopId, changedAt);
    }

    @Override
    public List<Long> findIdsByBrandId(Long brandId) {
        return productJpa.findIdsByBrandId(brandId);
    }

    @Override
    public List<Long> findAllIds() {
        return productJpa.findAllIds();
    }

    @Override
    public Map<Long, Long> countProductsByCategoryIds(Collection<Long> categoryIds) {
        if (categoryIds.isEmpty()) {
            return Map.of();
        }
        return productJpa.countProductsByCategoryIds(categoryIds).stream()
                .collect(Collectors.toMap(ProductCatalogCountProjection::getCatalogId,
                        ProductCatalogCountProjection::getProductCount));
    }

    @Override
    public Map<Long, Long> countProductsByBrandIds(Collection<Long> brandIds) {
        if (brandIds.isEmpty()) {
            return Map.of();
        }
        return productJpa.countProductsByBrandIds(brandIds).stream()
                .collect(Collectors.toMap(ProductCatalogCountProjection::getCatalogId,
                        ProductCatalogCountProjection::getProductCount));
    }

    // Lấy ảnh bìa của sản phẩm đã khóa mà không tải các quan hệ con.
    @Override
    public StoredFile findCoverFile(Long productId) {
        ProductEntity product = productJpa.findById(productId)
                .orElseThrow(() -> new BusinessException(ProductError.PRODUCT_NOT_FOUND));
        return new StoredFile(
                product.getStorageBucket(),
                product.getObjectPath(),
                product.getImageUrl()
        );
    }

    @Override
    public List<ProductPreferenceData> findPreferenceDataByIds(Collection<Long> productIds) {
        if(productIds.isEmpty()){
            return List.of();
        }
        return productJpa.findPreferenceDataByIds(productIds)
                .stream()
                .map(productMapper::toPreferenceData)
                .toList();
    }

}
