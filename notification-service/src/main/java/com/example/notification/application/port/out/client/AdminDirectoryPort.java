package com.example.notification.application.port.out.client;

import java.util.List;

public interface AdminDirectoryPort {
    List<Long> findActiveAdminUserIds();
}
