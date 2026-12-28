package com.bibliotecario.backend.resources;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bibliotecario.backend.modal.dto.ChangePasswordRequest;
import com.bibliotecario.backend.modal.dto.LoginRequest;
import com.bibliotecario.backend.modal.dto.LoginResponse;
import com.bibliotecario.backend.modal.dto.MeResponse;
import com.bibliotecario.backend.services.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private AuthService authService;

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
		return ResponseEntity.ok(authService.login(request, http.getRemoteAddr()));
	}

	@GetMapping("/me")
	public ResponseEntity<MeResponse> me() {
		return ResponseEntity.ok(authService.me());
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout() {
		authService.logout();
		return ResponseEntity.noContent().build();
	}

	@PutMapping("/password")
	public ResponseEntity<LoginResponse> changePassword(@Valid @RequestBody ChangePasswordRequest request,
			HttpServletRequest http) {
		return ResponseEntity.ok(authService.changePassword(request, http.getRemoteAddr()));
	}
}
