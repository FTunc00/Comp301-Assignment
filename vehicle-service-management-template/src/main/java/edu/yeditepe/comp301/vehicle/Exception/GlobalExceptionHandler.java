package edu.yeditepe.comp301.vehicle.Exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.awt.image.ImageProducer;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,Object>> handleexception(ResponseStatusException ex){
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("status",ex.getStatusCode().value(),"Message",ex.getReason()!=null ? ex.getReason() : "request failed"));
    }
    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<Map<String,Object>> handleexception1(HttpClientErrorException.NotFound ex){
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("status",ex.getStatusCode().value(),"Message","part not found"));
    }
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String,Object>> handleexception1(ResourceAccessException ex){
        return ResponseEntity.status(503).body(Map.of("status",503,"Message","parts inventory service is unavailable"));

    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handleexception1(MethodArgumentNotValidException ex){
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("status",ex.getStatusCode().value(),"Message","Invalid request data"));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String,Object>> handleexception1(HttpMessageNotReadableException ex){
        return ResponseEntity.status(400).body(Map.of("status",400,"Message","Message is unreadable"));
    }
}
