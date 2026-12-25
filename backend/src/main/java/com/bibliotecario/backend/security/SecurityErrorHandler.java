package com.bibliotecario.backend.security;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.bibliotecario.backend.exceptions.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

	@Autowired
	private ObjectMapper objectMapper;

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException ex) throws IOException {
		String message = request.getHeader("Authorization") == null
				? "Faca login e envie o token no cabecalho Authorization: Bearer <token>"
				: "Token invalido ou expirado. Faca login novamente";
		write(response, request, HttpStatus.UNAUTHORIZED, message);
	}

	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response,
			AccessDeniedException ex) throws IOException {
		write(response, request, HttpStatus.FORBIDDEN, "Seu perfil nao tem permissao para esta operacao");
	}

	private void write(HttpServletResponse response, HttpServletRequest request, HttpStatus status,
			String message) throws IOException {
		ApiError body = new ApiError(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message,
				request.getRequestURI(), null);
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		objectMapper.writeValue(response.getOutputStream(), body);
	}
}
