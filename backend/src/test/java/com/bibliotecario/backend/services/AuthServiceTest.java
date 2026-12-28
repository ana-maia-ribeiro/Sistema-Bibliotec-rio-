package com.bibliotecario.backend.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bibliotecario.backend.exceptions.BusinessException;
import com.bibliotecario.backend.exceptions.TooManyAttemptsException;
import com.bibliotecario.backend.exceptions.UnauthorizedException;
import com.bibliotecario.backend.modal.dto.ChangePasswordRequest;
import com.bibliotecario.backend.modal.dto.LoginRequest;
import com.bibliotecario.backend.modal.entites.Librarian;
import com.bibliotecario.backend.modal.entites.Role;
import com.bibliotecario.backend.modal.entites.Student;
import com.bibliotecario.backend.repositories.LibrarianRepository;
import com.bibliotecario.backend.repositories.StudentRepository;
import com.bibliotecario.backend.security.CurrentUser;
import com.bibliotecario.backend.security.LoginAttemptService;
import com.bibliotecario.backend.security.PasswordHasher;
import com.bibliotecario.backend.security.TokenService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	private static final String IP = "10.0.0.1";

	@Mock
	private LibrarianRepository librarianRepository;
	@Mock
	private StudentRepository studentRepository;
	@Mock
	private PasswordHasher passwordHasher;
	@Mock
	private TokenService tokenService;
	@Mock
	private CurrentUser currentUser;
	@Mock
	private LoginAttemptService loginAttempts;

	@InjectMocks
	private AuthService authService;

	@Test
	void unknownEmailStillChecksPasswordAndCountsFailure() {
		when(librarianRepository.findFirstByEmailIgnoreCase("nao@existe.com")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> authService.login(new LoginRequest("nao@existe.com", "senha123"), IP))
				.isInstanceOf(UnauthorizedException.class)
				.hasMessage("Login ou senha invalidos");

		verify(passwordHasher).simulateCheck("senha123");
		verify(loginAttempts).recordFailure("nao@existe.com", IP);
	}

	@Test
	void wrongPasswordCountsFailureWithSameMessage() {
		Librarian l = librarian();
		when(librarianRepository.findFirstByEmailIgnoreCase("bib@teste.com")).thenReturn(Optional.of(l));
		when(passwordHasher.matches("errada1", "hash")).thenReturn(false);

		assertThatThrownBy(() -> authService.login(new LoginRequest("bib@teste.com", "errada1"), IP))
				.isInstanceOf(UnauthorizedException.class)
				.hasMessage("Login ou senha invalidos");

		verify(loginAttempts).recordFailure("bib@teste.com", IP);
		verify(tokenService, never()).generate(anyString(), any(), anyString(), any(), any());
	}

	@Test
	void blockedLoginDoesNotEvenQueryDatabase() {
		doThrow(new TooManyAttemptsException(600)).when(loginAttempts).checkAllowed("bib@teste.com", IP);

		assertThatThrownBy(() -> authService.login(new LoginRequest("bib@teste.com", "senha123"), IP))
				.isInstanceOf(TooManyAttemptsException.class);

		verifyNoInteractions(librarianRepository, passwordHasher);
	}

	@Test
	void studentLoginUsesUppercaseRaAndTokenVersion() {
		Student s = new Student();
		s.setCode("ABC23");
		s.setName("Aluno");
		s.setPassword("hash");
		s.invalidateTokens();
		when(studentRepository.findByCode("ABC23")).thenReturn(List.of(s));
		when(passwordHasher.matches("aluno123", "hash")).thenReturn(true);
		when(tokenService.generate("ABC23", null, "Aluno", Role.STUDENT, 1)).thenReturn("token");

		assertThat(authService.login(new LoginRequest("abc23", "aluno123"), IP).token()).isEqualTo("token");
		verify(loginAttempts).recordSuccess("abc23");
	}

	@Test
	void changePasswordRevokesOldTokens() {
		Librarian l = librarian();
		when(currentUser.login()).thenReturn("bib@teste.com");
		when(currentUser.isStudent()).thenReturn(false);
		when(currentUser.userId()).thenReturn(2L);
		when(librarianRepository.findById(2L)).thenReturn(Optional.of(l));
		when(passwordHasher.matches("senha123", "hash")).thenReturn(true);
		when(passwordHasher.hash("novaSenha9")).thenReturn("novo-hash");

		authService.changePassword(new ChangePasswordRequest("senha123", "novaSenha9"), IP);

		assertThat(l.getPassword()).isEqualTo("novo-hash");
		assertThat(l.getTokenVersion()).isEqualTo(1);
		verify(librarianRepository).save(l);
	}

	@Test
	void changePasswordWithWrongCurrentPasswordCountsFailure() {
		Librarian l = librarian();
		when(currentUser.login()).thenReturn("bib@teste.com");
		when(currentUser.isStudent()).thenReturn(false);
		when(currentUser.userId()).thenReturn(2L);
		when(librarianRepository.findById(2L)).thenReturn(Optional.of(l));
		when(passwordHasher.matches("errada12", "hash")).thenReturn(false);

		assertThatThrownBy(() -> authService.changePassword(new ChangePasswordRequest("errada12", "novaSenha9"), IP))
				.isInstanceOf(BusinessException.class);

		verify(loginAttempts).recordFailure("bib@teste.com", IP);
		assertThat(l.getPassword()).isEqualTo("hash");
	}

	@Test
	void logoutRevokesTokens() {
		Student s = new Student();
		s.setPassword("hash");
		when(currentUser.isStudent()).thenReturn(true);
		when(currentUser.userId()).thenReturn(10L);
		when(studentRepository.findById(10L)).thenReturn(Optional.of(s));

		authService.logout();

		assertThat(s.getTokenVersion()).isEqualTo(1);
		verify(studentRepository).save(s);
	}

	private static Librarian librarian() {
		Librarian l = new Librarian(2L, "Bib", "bib@teste.com", LocalTime.of(8, 0), LocalTime.of(17, 0));
		l.setPassword("hash");
		l.setRole(Role.LIBRARIAN);
		return l;
	}
}
