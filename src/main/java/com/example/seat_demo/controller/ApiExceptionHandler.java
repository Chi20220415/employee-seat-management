package com.example.seat_demo.controller;

import java.sql.SQLException;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> handleDatabaseError(
            DataAccessException ex) {

        // 找出 JDBC 底層的 SQLException
        Throwable cause = ex;

        while (cause != null) {

            if (cause instanceof SQLException sqlEx) {
                String message = sqlEx.getMessage();

                // MySQL 唯一性限制衝突
                if (sqlEx.getErrorCode() == 1062) {
                    return ResponseEntity
                            .status(HttpStatus.CONFLICT)
                            .body(Map.of("message", "座位已被其他員工佔用"));
                }

                // Stored Procedure 主動回報的座位衝突
                if (message != null &&
                        message.contains("Seat already occupied")) {
                    return ResponseEntity
                            .status(HttpStatus.CONFLICT)
                            .body(Map.of("message", "座位已被其他員工佔用"));
                }

                if (message != null &&
                        message.contains("Employee not found")) {
                    return ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                            .body(Map.of("message", "找不到指定員工"));
                }

                if (message != null &&
                        message.contains("Seat not found")) {
                    return ResponseEntity
                            .badRequest()
                            .body(Map.of("message", "指定座位不存在"));
                }
            }

            cause = cause.getCause();
        }

        // 其他未預期的資料庫錯誤
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "資料庫操作失敗"));
    }
}
