package com.example.property.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

// بيمسك الأخطاء اللي بتحصل قبل ما الطلب يوصل للـ Controller ويرجّعها كـ JSON واضح.
// من غيره Spring بيرجّع 400 فاضي من غير ما يقول الغلط فين.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // بيتنفذ لما @Valid يلاقي بيانات غلط في الـ DTO
    // مثال الرد: { "status": 400, "error": "Validation failed", "fields": { "price": "Price must be greater than 0" } }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fields.put(error.getField(), error.getDefaultMessage()));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation failed");
        body.put("fields", fields);
        return ResponseEntity.badRequest().body(body);
    }

    // بيتنفذ لو الـ JSON نفسه غلط (قوس ناقص) أو القيمة نوعها غلط (price: "abc")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadable(HttpMessageNotReadableException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Request body is missing or is not valid JSON (check the field types)");
        return ResponseEntity.badRequest().body(body);
    }
}
