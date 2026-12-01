package com.example.auth_service.adapter.in.rest;

import com.example.auth_service.application.DTO.repone.ShopStatusResponse;
import com.example.auth_service.application.port.in.GetShopStatusesUseCase;
import com.example.auth_service.application.port.in.GetActiveBuyerUserIdsUseCase;
import com.example.auth_service.application.port.in.GetActiveAdminUserIdsUseCase;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.auth_service.application.DTO.repone.PublicShopInfoResponse;
import com.example.auth_service.application.DTO.repone.ShopInfoResponse;
import com.example.auth_service.application.DTO.repone.UserAvatarResponse;
import com.example.auth_service.application.DTO.repone.UserDisplayInfoResponse;
import com.example.auth_service.application.DTO.repone.UserInternaInfoRespone;
import com.example.auth_service.application.port.in.GetPublicShopInfoUseCase;
import com.example.auth_service.application.port.in.InternalGetUserInfoUseCase;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/internal")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true,level = AccessLevel.PRIVATE)
public class InternalUserController {
    private final InternalGetUserInfoUseCase internalGetUserInfoUseCase;
    private final GetPublicShopInfoUseCase getPublicShopInfoUseCase;
    private final GetShopStatusesUseCase getShopStatusesUseCase;
    private final GetActiveBuyerUserIdsUseCase getActiveBuyerUserIdsUseCase;
    private final GetActiveAdminUserIdsUseCase getActiveAdminUserIdsUseCase;

    @GetMapping("/shops/statuses")
    public List<ShopStatusResponse> getShopStatuses(
            @RequestParam(required = false)
            @Size(max = 500) List<@NotNull @Positive Long> shopIds,
            @RequestParam(required = false) Boolean locked) {
        return getShopStatusesUseCase.getShopStatuses(shopIds, locked);
    }

    @GetMapping("/buyers/active-ids")
    public List<Long> getActiveBuyerUserIds() {
        return getActiveBuyerUserIdsUseCase.getActiveBuyerUserIds();
    }

    @GetMapping("/admins/active-ids")
    public List<Long> getActiveAdminUserIds() {
        return getActiveAdminUserIdsUseCase.getActiveAdminUserIds();
    }

    // Cần xác thực, không yêu cầu role; chỉ trả ID, tên theo lô để không lộ thông tin liên hệ khi hiển thị chat.
    @PostMapping("user-info")
    List<UserDisplayInfoResponse> getUserDisplayInfosByIds(
            @RequestBody @Size(max = 50) List<@NotNull @Positive Long> userIds) {
        return internalGetUserInfoUseCase.getUserDisplayInfosByIds(userIds);
    }

    // Public cho service nội bộ gọi từ API công khai (vd. danh sách đánh giá); chỉ trả ID và URL avatar.
    @PostMapping("user-avatars")
    List<UserAvatarResponse> getUserAvatars(@RequestBody @Size(max = 50) List<@NotNull @Positive Long> userIds) {
        return internalGetUserInfoUseCase.getUserAvatars(userIds);
    }

    // Public, không cần đăng nhập; tách API một shop để trả đủ hồ sơ công khai và báo 404 khi không tồn tại.
    @GetMapping("/shops/{shopId}/info")
    public PublicShopInfoResponse getPublicShopInfo(@PathVariable("shopId") @Positive Long shopId) {
        return getPublicShopInfoUseCase.getPublicShopInfo(shopId);
    }
    // Cần xác thực, không yêu cầu role; lấy user từ token thay vì nhận ID để tránh truy vấn nhầm tài khoản.
    @GetMapping("getInfoUser")
    UserInternaInfoRespone getInfoUser(@RequestHeader("Authorization") String authorizationHeader){
        return internalGetUserInfoUseCase.getInfoUserInternal(authorizationHeader);
    }

    // Checkout công khai cần lấy tên và logo shop theo lô khi chưa đăng nhập.
    @PostMapping("shop-info")
    List<ShopInfoResponse> getShopInfos(@RequestBody List<Long> userIds) {
        return internalGetUserInfoUseCase.getShopInfos(userIds);
    }

}
