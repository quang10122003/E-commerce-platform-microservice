package com.example.producr_service.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Configuration
public class ThreadPoolConfig {
    // Core size phải đủ cho việc chạy lâu (đồng bộ index) cộng việc ngắn (gửi outbox), vì pool chỉ tạo thêm thread khi hàng đợi đầy.
    // shutdownNow ngắt luôn việc đang chạy khi tắt service; mặc định Spring gọi close() sẽ chờ lượt đồng bộ index chạy xong.
    @Bean(destroyMethod = "shutdownNow")
    ExecutorService backgroundExecutor() {
        return new ThreadPoolExecutor(4, 8, 60, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1000), Thread.ofPlatform().name("background-", 0).factory());
    }
}
