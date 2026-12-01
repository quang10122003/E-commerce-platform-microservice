package com.example.notification.adapter.out.openFeign;

import com.example.notification.adapter.client.AuthUserFeignClient;
import com.example.notification.adapter.client.dto.ShopStatusResponse;
import com.example.notification.application.port.out.client.ShopDirectoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ShopDirectoryClientAdapter implements ShopDirectoryPort {
    private final AuthUserFeignClient authUserFeignClient;

    @Override
    public List<Long> findActiveShopUserIds() {
        return authUserFeignClient.getShopStatuses(false).stream().map(ShopStatusResponse::shopId).toList();
    }
}
