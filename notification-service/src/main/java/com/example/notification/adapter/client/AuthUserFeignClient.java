package com.example.notification.adapter.client;

import com.example.notification.adapter.client.dto.ShopDisplayInfoResponse;
import com.example.notification.adapter.client.dto.ShopStatusResponse;
import com.example.notification.adapter.client.dto.UserDisplayInfoResponse;
import com.example.notification.application.dto.response.CurrentUserInfoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// Dùng Authorization được FeignGlobalConfig chuyển tiếp từ request hiện tại.
@FeignClient(name = "auth-service")
public interface AuthUserFeignClient {
    @PostMapping("/api/internal/shop-info")
    List<ShopDisplayInfoResponse> getShopInfos(
            @RequestBody List<Long> shopIds);

    @PostMapping("/api/internal/user-info")
    List<UserDisplayInfoResponse> getUserDisplayInfosByIds(
            @RequestBody List<Long> userIds);

    @GetMapping("/api/internal/getInfoUser")
    CurrentUserInfoResponse getInfoUser();

    // API public nên gọi được từ Kafka consumer, nơi không có token để chuyển tiếp.
    @GetMapping("/api/internal/shops/statuses")
    List<ShopStatusResponse> getShopStatuses(@RequestParam("locked") boolean locked);

    @GetMapping("/api/internal/buyers/active-ids")
    List<Long> getActiveBuyerUserIds();

    @GetMapping("/api/internal/admins/active-ids")
    List<Long> getActiveAdminUserIds();
}
