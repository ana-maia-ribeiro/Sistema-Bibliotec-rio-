package com.bibliotecario.backend.exceptions;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.JsonMappingException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private static final Pattern DUPLICATE = Pattern.compile("Duplicate entry '(.*?)'");

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ApiError> notFound(NotFoundException ex, HttpServletRequest req) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, null);
	}

	@ExceptionHandler(UnauthorizedException.class)
	public ResponseEntity<ApiError> unauthorized(UnauthorizedException ex, HttpServletRequest req) {
		return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), req, null);
	}

	@ExceptionHandler(TooManyAttemptsException.class)
	public ResponseEntity<ApiError> tooManyAttempts(TooManyAttemptsException ex, HttpServletRequest req) {
		ResponseEntity<ApiError> response = build(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage(), req, null);
		return ResponseEntity.status(response.getStatusCode())
				.header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfterSeconds()))
				.body(response.getBody());
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiError> forbidden(AccessDeniedException ex, HttpServletRequest req) {
		return build(HttpStatus.FORBIDDEN, "Seu perfil nao tem permissao para esta operacao", req, null);
	}

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
		return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req, null);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
		Map<String, String> fields = new LinkedHashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(e -> fields.putIfAbsent(e.getField(), e.getDefaultMessage()));
		return build(HttpStatus.BAD_REQUEST, "Dados invalidos", req, fields);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiError> constraint(ConstraintViolationException ex, HttpServletRequest req) {
		Map<String, String> fields = ex.getConstraintViolations().stream()
				.collect(Collectors.toMap(v -> v.getPropertyPath().toString(), v -> v.getMessage(),
						(a, b) -> a, LinkedHashMap::new));
		return build(HttpStatus.BAD_REQUEST, "Dados invalidos", req, fields);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException ex, HttpServletRequest req) {
		String message = "JSON invalido ou mal formatado";
		if (ex.getCause() instanceof JsonMappingException jme && !jme.getPath().isEmpty()) {
			String field = jme.getPath().stream()
					.map(r -> r.getFieldName() != null ? r.getFieldName() : "[" + r.getIndex() + "]")
					.collect(Collectors.joining("."));
			message = "Valor invalido no campo '" + field + "'";
		}
		return build(HttpStatus.BAD_REQUEST, message, req, null);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiError> typeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
		return build(HttpStatus.BAD_REQUEST,
				"Valor invalido '" + ex.getValue() + "' para o parametro '" + ex.getName() + "'", req, null);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiError> integrity(DataIntegrityViolationException ex, HttpServletRequest req) {
		String detail = ex.getMostSpecificCause().getMessage();
		String message = "Operacao recusada pelo banco de dados";
		if (detail != null) {
			Matcher m = DUPLICATE.matcher(detail);
			if (m.find()) {
				message = "Ja existe um registro com o valor '" + m.group(1) + "'";
			} else if (detail.contains("foreign key constraint fails")) {
				message = "Este registro esta ligado a outro (ex.: curso com alunos) e nao pode ser excluido ou alterado";
			} else if (detail.contains("cannot be null")) {
				message = "Campo obrigatorio nao informado";
			}
		}
		return build(HttpStatus.CONFLICT, message, req, null);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ApiError> responseStatus(ResponseStatusException ex, HttpServletRequest req) {
		return build(ex.getStatusCode(), ex.getReason(), req, null);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiError> generic(Exception ex, HttpServletRequest req) {
		if (ex instanceof ErrorResponse er) {
			String message = switch (er.getStatusCode().value()) {
				case 404 -> "Rota nao encontrada: " + req.getRequestURI();
				case 405 -> "Metodo " + req.getMethod() + " nao permitido nesta rota";
				default -> er.getBody().getDetail();
			};
			return build(er.getStatusCode(), message, req, null);
		}
		log.error("Erro inesperado em {} {}", req.getMethod(), req.getRequestURI(), ex);
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno no servidor", req, null);
	}

	private ResponseEntity<ApiError> build(HttpStatusCode status, String message, HttpServletRequest req,
			Map<String, String> fields) {
		HttpStatus resolved = HttpStatus.resolve(status.value());
		String error = resolved != null ? resolved.getReasonPhrase() : String.valueOf(status.value());
		ApiError body = new ApiError(LocalDateTime.now(), status.value(), error, message,
				req.getRequestURI(), fields);
		return ResponseEntity.status(status).body(body);
	}
}
