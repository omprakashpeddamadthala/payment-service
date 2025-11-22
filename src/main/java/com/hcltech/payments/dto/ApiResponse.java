package com.hcltech.payments.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard API response wrapper")
public class ApiResponse<T> {
    
    @Schema(description = "Response status", example = "SUCCESS")
    private String status;
    
    @Schema(description = "Response timestamp")
    private LocalDateTime timestamp;
    
    @Schema(description = "Response data")
    private T data;
    
    @Schema(description = "Error message")
    private String message;
    
    @Schema(description = "Error details")
    private String details;
    
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .status("SUCCESS")
                .timestamp(LocalDateTime.now())
                .data(data)
                .build();
    }
    
    public static <T> ApiResponse<T> error(String message, String details) {
        return ApiResponse.<T>builder()
                .status("ERROR")
                .timestamp(LocalDateTime.now())
                .message(message)
                .details(details)
                .build();
    }
}