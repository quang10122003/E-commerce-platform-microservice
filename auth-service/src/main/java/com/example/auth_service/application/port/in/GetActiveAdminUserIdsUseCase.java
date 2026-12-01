package com.example.auth_service.application.port.in;

import java.util.List;

public interface GetActiveAdminUserIdsUseCase {
    List<Long> getActiveAdminUserIds();
}
