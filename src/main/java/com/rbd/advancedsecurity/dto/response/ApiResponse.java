package com.rbd.advancedsecurity.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Builder
public class ApiResponse {

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private final String time;

    private final int code;

    private final String path;

    private final HttpStatus status;

    private final String message;

    private final String exception;

    private final Map<?, ?> data;

    public static ApiResponse success(String path, String message, Map<?, ?> data) {
        return ApiResponse.builder()
                .time(LocalDateTime.now().toString())
                .code(HttpStatus.OK.value())
                .path(path)
                .status(HttpStatus.OK)
                .message(message)
                .exception(null)
                .data(data)
                .build();
    }

    public static ApiResponse error(String path, HttpStatus status, String message, Exception ex) {
        return ApiResponse.builder()
                .time(LocalDateTime.now().toString())
                .code(status.value())
                .path(path)
                .status(status)
                .message(message)
                .exception(ex.getClass().getSimpleName())
                .data(null)
                .build();
    }
}
