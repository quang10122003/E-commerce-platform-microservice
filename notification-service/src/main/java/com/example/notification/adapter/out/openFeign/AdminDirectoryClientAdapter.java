package com.example.notification.adapter.out.openFeign;

import com.example.notification.adapter.client.AuthUserFeignClient;
import com.example.notification.application.port.out.client.AdminDirectoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AdminDirectoryClientAdapter implements AdminDirectoryPort {
    private final AuthUserFeignClient authUserFeignClient;

    @Override
    public List<Long> findActiveAdminUserIds() {
        return authUserFeignClient.getActiveAdminUserIds();
    }
}
