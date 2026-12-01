package com.example.producr_service.adapter.in.rest;

import com.example.common.error.ApiErrorDto;
import com.example.common.response.ApiResponse;
import com.example.producr_service.application.port.in.SyncProductSearchIndexUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@RestController
@RequestMapping("/api/products/search-index")
public class ProductSearchIndexController {
    private final SyncProductSearchIndexUseCase syncProductSearchIndexUseCase;
    private final ExecutorService executor;
    // Chỉ cho một lượt chạy một lúc, chạy chồng sẽ làm Gemini trả 429 nhiều hơn.
    private final AtomicBoolean running = new AtomicBoolean(false);

    public ProductSearchIndexController(SyncProductSearchIndexUseCase syncProductSearchIndexUseCase,
            @Qualifier("backgroundExecutor") ExecutorService executor) {
        this.syncProductSearchIndexUseCase = syncProductSearchIndexUseCase;
        this.executor = executor;
    }

    // Đồng bộ lại product_search và product_embedding từ bảng products, dùng sau khi nạp lại dữ liệu hoặc mất index.
    @PostMapping("/sync")
    public ResponseEntity<ApiResponse<Void>> syncAllProducts() {
        if (!running.compareAndSet(false, true)) {
            return error(HttpStatus.CONFLICT, "SEARCH_INDEX_SYNC_RUNNING",
                    "Đang có lượt đồng bộ index chạy, thử lại sau khi lượt này kết thúc");
        }
        try {
            executor.execute(this::runSync);
        } catch (RejectedExecutionException exception) {
            running.set(false);
            return error(HttpStatus.SERVICE_UNAVAILABLE, "SEARCH_INDEX_SYNC_BUSY",
                    "Hệ thống đang bận xử lý nền, thử lại sau");
        }
        return ResponseEntity.accepted()
                .body(ApiResponse.success("Đã bắt đầu đồng bộ index, theo dõi tiến độ trong log product-service", null));
    }

    private void runSync() {
        try {
            syncProductSearchIndexUseCase.syncAllProducts();
        } catch (RuntimeException exception) {
            log.error("Lượt đồng bộ index dừng vì lỗi", exception);
        } finally {
            running.set(false);
        }
    }

    private ResponseEntity<ApiResponse<Void>> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(ApiResponse.error(message, new ApiErrorDto(code, message)));
    }
}
