package com.example.notification.adapter.out.openFeign;

import com.example.notification.adapter.client.AuthUserFeignClient;
import com.example.notification.application.port.out.client.BuyerDirectoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BuyerDirectoryClientAdapter implements BuyerDirectoryPort {
    private final AuthUserFeignClient authUserFeignClient;

    @Override
    public List<Long> findActiveBuyerUserIds() {
        return authUserFeignClient.getActiveBuyerUserIds();
    }
}
