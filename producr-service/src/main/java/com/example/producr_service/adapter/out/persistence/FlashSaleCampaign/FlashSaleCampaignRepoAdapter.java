package com.example.producr_service.adapter.out.persistence.FlashSaleCampaign;

import com.example.producr_service.application.dto.response.CurrentFlashSaleCampaignResponse;
import com.example.producr_service.domain.model.FlashSaleItemStatus;

import com.example.producr_service.adapter.entity.FlashSaleCampaignEntity;
import org.springframework.data.domain.Page;
import com.example.producr_service.adapter.mapper.FlashSaleCampaignMapper;
import com.example.producr_service.adapter.out.persistence.ProductVariant.ProductVariantJpa;
import com.example.producr_service.application.port.out.repo.FlashSaleCampaignRepositoryPort;
import com.example.producr_service.application.dto.response.FlashSaleCampaignView;
import com.example.producr_service.application.dto.response.CompletedFlashSaleCampaignView;
import com.example.producr_service.adapter.out.persistence.projection.CompletedFlashSaleCampaignProjection;
import com.example.producr_service.domain.model.FlashSaleCampaign;
import com.example.producr_service.domain.model.FlashSaleCampaignStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;

import com.example.common.response.PageQuery;
import com.example.common.response.PageResponse;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FlashSaleCampaignRepoAdapter implements FlashSaleCampaignRepositoryPort {
    FlashSaleCampaignJpa flashSaleCampaignJpa;
    FlashSaleCampaignMapper flashSaleCampaignMapper;
    ProductVariantJpa productVariantJpa;

    @Override
    public Optional<FlashSaleCampaignView> findCurrent(LocalDateTime now) {
        return flashSaleCampaignJpa
                .findFirstByStatusAndStartsAtLessThanEqualAndEndsAtGreaterThanOrderByIdAsc(
                        FlashSaleCampaignStatus.PUBLISHED, now, now)
                .map(flashSaleCampaignMapper::toView);
    }

    @Override
    public List<CurrentFlashSaleCampaignResponse.Item> findCurrentItems(Long campaignId, FlashSaleItemStatus status, String keyword) {
        String escapedKeyword = keyword == null || keyword.isBlank() ? null
                : keyword.trim().replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return flashSaleCampaignJpa.findCurrentItems(campaignId, status, escapedKeyword).stream()
                .map(flashSaleCampaignMapper::toCurrentItem).toList();
    }

    @Override
    public void lockCampaignsForShare(Collection<Long> campaignIds) {
        for (Long campaignId : campaignIds.stream().distinct().sorted().toList()) {
            flashSaleCampaignJpa.findByIdForShare(campaignId)
                    .orElseThrow(() -> new IllegalStateException("Chương trình sale đã bị xóa: " + campaignId));
        }
    }

    @Override
    public PageResponse<CompletedFlashSaleCampaignView> findCompletedByShopId(
            Long shopId, PageQuery pageQuery, String keyword, LocalDateTime from, LocalDateTime to) {
        String escapedKeyword = keyword == null ? null
                : keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        Page<CompletedFlashSaleCampaignProjection> campaigns = flashSaleCampaignJpa.findCompletedByShopId(
                shopId, FlashSaleCampaignStatus.DONE, escapedKeyword, from, to,
                PageRequest.of(pageQuery.pageIndex(), pageQuery.size()));
        return new PageResponse<>(campaigns.getContent().stream()
                .map(flashSaleCampaignMapper::toCompletedView).toList(),
                campaigns.getNumber() + 1, campaigns.getSize(), campaigns.getTotalElements(), campaigns.getTotalPages());
    }

    @Override
    public Optional<FlashSaleCampaignView> findViewById(Long campaignId) {
        return flashSaleCampaignJpa.findById(campaignId).map(flashSaleCampaignMapper::toView);
    }

    @Override
    public boolean existsById(Long campaignId) {
        return flashSaleCampaignJpa.existsById(campaignId);
    }

    @Override
    public boolean existsOverlapping(LocalDateTime startsAt, LocalDateTime endsAt) {
        return flashSaleCampaignJpa.existsOverlapping(
                startsAt, endsAt, List.of(FlashSaleCampaignStatus.CANCELLED, FlashSaleCampaignStatus.DONE));
    }

    @Override
    public PageResponse<FlashSaleCampaignView> findAll(PageQuery pageQuery, LocalDateTime from,
                                                 LocalDateTime to, FlashSaleCampaignStatus status,
                                                 LocalDateTime now, Boolean registrationOpen, String keyword) {
        String escapedKeyword = keyword == null ? null
                : keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        Page<FlashSaleCampaignEntity> entityPage = flashSaleCampaignJpa.findCampaigns(
                from, to, status == null ? null : status.name(), now, registrationOpen, escapedKeyword,
                PageRequest.of(pageQuery.pageIndex(), pageQuery.size())
        );
        return new PageResponse<>(
                entityPage.getContent().stream().map(flashSaleCampaignMapper::toView).toList(),
                entityPage.getNumber() + 1,
                entityPage.getSize(),
                entityPage.getTotalElements(),
                entityPage.getTotalPages()
        );
    }

    // Khóa parent trước khi tải items để các request cập nhật không ghi đè nhau.
    @Override
    public Optional<FlashSaleCampaign> findByIdForUpdate(Long campaignId) {
        return flashSaleCampaignJpa.findByIdForUpdate(campaignId).map(flashSaleCampaignMapper::toDomain);
    }

    @Override
    public Optional<FlashSaleCampaign> findByIdForShare(Long campaignId) {
        return flashSaleCampaignJpa.findByIdForShare(campaignId).map(flashSaleCampaignMapper::toDomain);
    }

    // Phải giữ entity đang quản lý để không tạo lại ID hoặc mất lịch sử của item.
    @Override
    public Long save(FlashSaleCampaign campaign) {
        if (campaign.getId() == null) {
            return flashSaleCampaignJpa.save(flashSaleCampaignMapper.toEntity(campaign, productVariantJpa::getReferenceById)).getId();
        }
        FlashSaleCampaignEntity entity = flashSaleCampaignJpa.findById(campaign.getId())
                .orElseThrow(() -> new IllegalStateException("Chương trình đã tải không còn tồn tại"));
        flashSaleCampaignMapper.updateEntity(campaign, entity, productVariantJpa::getReferenceById);
        return flashSaleCampaignJpa.save(entity).getId();
    }

    // Chỉ đọc ID để lỗi dữ liệu của một chương trình không chặn cả lượt job.
    @Override
    public List<Long> findIdsDueForStatusTransition(LocalDateTime now) {
        return flashSaleCampaignJpa.findIdsDueForStatusTransition(now);
    }

    // Kết quả không có items nên chỉ được lưu qua saveStatus, không lưu lại toàn aggregate.
    @Override
    public Optional<FlashSaleCampaign> findStatusByIdForSkip(Long id) {
        return flashSaleCampaignJpa.findByIdForUpdateSkipLocked(id)
                .map(flashSaleCampaignMapper::toStatusDomain);
    }

    @Override
    public void saveStatus(Long id, FlashSaleCampaignStatus status) {
        FlashSaleCampaignEntity entity = flashSaleCampaignJpa.findById(id)
                .orElseThrow(() -> new IllegalStateException("Chương trình đã khóa không còn tồn tại"));
        entity.setStatus(status);
    }
}
