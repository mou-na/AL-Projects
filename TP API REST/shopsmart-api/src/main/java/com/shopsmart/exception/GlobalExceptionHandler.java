package com.shopsmart.exception;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {

		return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, List.of());
	}

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex, HttpServletRequest req) {

		return build(HttpStatus.CONFLICT, ex.getMessage(), req, List.of());
	}

	@ExceptionHandler(StockInsuffisantException.class)
	public ResponseEntity<ErrorResponse> handleStock(StockInsuffisantException ex, HttpServletRequest req) {

		return build(HttpStatus.valueOf(422), ex.getMessage(), req, List.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {

		List<String> details = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + " : " + error.getDefaultMessage()).toList();

		return build(HttpStatus.BAD_REQUEST, "Erreur de validation", req, details);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest req) {

		return build(HttpStatus.BAD_REQUEST, "Le corps de la requête est invalide", req, List.of());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleOther(Exception ex, HttpServletRequest req) {

		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue", req, List.of());
	}

	private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest req,
			List<String> details) {

		ErrorResponse response = new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(),
				message, req.getRequestURI(), details);

		return ResponseEntity.status(status).body(response);
	}
}