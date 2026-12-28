package com.bibliotecario.backend.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalTime;
import java.util.Optional;

import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.bibliotecario.backend.config.SecurityConfig;
import com.bibliotecario.backend.modal.entites.Librarian;
import com.bibliotecario.backend.modal.entites.Role;
import com.bibliotecario.backend.modal.entites.Student;
import com.bibliotecario.backend.repositories.LibrarianRepository;
import com.bibliotecario.backend.repositories.StudentRepository;
import com.bibliotecario.backend.services.ArchiveService;
import com.bibliotecario.backend.services.AuthService;
import com.bibliotecario.backend.services.BookService;
import com.bibliotecario.backend.services.BookcaseService;
import com.bibliotecario.backend.services.BorrowService;
import com.bibliotecario.backend.services.CourseService;
import com.bibliotecario.backend.services.LibrarianService;
import com.bibliotecario.backend.services.PublisherService;
import com.bibliotecario.backend.services.StockEntryService;
import com.bibliotecario.backend.services.StudentService;
import com.bibliotecario.backend.services.TypeBookService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

@WebMvcTest
@Import({ SecurityConfig.class, SecurityErrorHandler.class, TokenUserConverter.class, TokenService.class })
@TestPropertySource(properties = {
		"app.jwt.secret=chave-de-teste-com-mais-de-32-caracteres-123456",
		"app.jwt.expiration-minutes=5",
		"app.cors.allowed-origins=http://localhost:5173" })
class SecurityRulesTest {

	private static final long ADMIN_ID = 1L;
	private static final long LIBRARIAN_ID = 2L;
	private static final long STUDENT_ID = 10L;

	@Autowired
	private MockMvc mvc;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private JwtEncoder jwtEncoder;

	@MockitoBean
	private LibrarianRepository librarianRepository;
	@MockitoBean
	private StudentRepository studentRepository;

	@MockitoBean
	private ArchiveService archiveService;
	@MockitoBean
	private AuthService authService;
	@MockitoBean
	private BookService bookService;
	@MockitoBean
	private BookcaseService bookcaseService;
	@MockitoBean
	private BorrowService borrowService;
	@MockitoBean
	private CourseService courseService;
	@MockitoBean
	private LibrarianService librarianService;
	@MockitoBean
	private PublisherService publisherService;
	@MockitoBean
	private StockEntryService stockEntryService;
	@MockitoBean
	private StudentService studentService;
	@MockitoBean
	private TypeBookService typeBookService;

	private Librarian admin;
	private Librarian librarian;
	private Student student;

	@BeforeEach
	void setUp() {
		admin = librarian(ADMIN_ID, Role.ADMIN);
		librarian = librarian(LIBRARIAN_ID, Role.LIBRARIAN);
		student = new Student();
		student.setCode("ABC23");
		student.setName("Aluno");
		student.setPassword("hash");
		when(librarianRepository.findById(ADMIN_ID)).thenReturn(Optional.of(admin));
		when(librarianRepository.findById(LIBRARIAN_ID)).thenReturn(Optional.of(librarian));
		when(studentRepository.findById(STUDENT_ID)).thenReturn(Optional.of(student));
	}

	@ParameterizedTest(name = "{0} {1} {2} -> {3}")
	@CsvSource({
			"ADMIN,     GET,    /librarians,     200",
			"ADMIN,     DELETE, /librarians/5,   204",
			"ADMIN,     DELETE, /courses/1,      204",
			"ADMIN,     GET,    /students,       200",
			"LIBRARIAN, GET,    /librarians,     200",
			"LIBRARIAN, DELETE, /librarians/5,   403",
			"LIBRARIAN, POST,   /librarians,     403",
			"LIBRARIAN, PUT,    /librarians/5,   403",
			"LIBRARIAN, GET,    /students,       200",
			"LIBRARIAN, GET,    /stock-entries,  200",
			"LIBRARIAN, DELETE, /courses/1,      204",
			"STUDENT,   GET,    /archives,       200",
			"STUDENT,   GET,    /books,          200",
			"STUDENT,   GET,    /book-types,     200",
			"STUDENT,   GET,    /publishers,     200",
			"STUDENT,   GET,    /bookcases,      200",
			"STUDENT,   GET,    /borrows,        200",
			"STUDENT,   GET,    /auth/me,        200",
			"STUDENT,   POST,   /auth/logout,    204",
			"STUDENT,   GET,    /students,       403",
			"STUDENT,   GET,    /courses,        403",
			"STUDENT,   GET,    /librarians,     403",
			"STUDENT,   GET,    /stock-entries,  403",
			"STUDENT,   POST,   /archives,       403",
			"STUDENT,   POST,   /books,          403",
			"STUDENT,   POST,   /borrows,        403",
			"STUDENT,   PUT,    /borrows/1,      403",
			"STUDENT,   POST,   /stock-entries,  403",
			"STUDENT,   DELETE, /courses/1,      403",
			"STUDENT,   DELETE, /archives/1,     403" })
	void accessByRole(Role role, String method, String path, int expected) throws Exception {
		mvc.perform(request(HttpMethod.valueOf(method), path)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(role))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
				.andExpect(status().is(expected));
	}

	@Test
	void studentCanChangeOwnPassword() throws Exception {
		mvc.perform(withToken(HttpMethod.PUT, "/auth/password", tokenFor(Role.STUDENT))
				.content("{\"currentPassword\":\"aluno123\",\"newPassword\":\"novaSenha9\"}"))
				.andExpect(status().isOk());
	}

	@Test
	void weakNewPasswordIsRejected() throws Exception {
		mvc.perform(withToken(HttpMethod.PUT, "/auth/password", tokenFor(Role.STUDENT))
				.content("{\"currentPassword\":\"aluno123\",\"newPassword\":\"semnumero\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void loginIsPublic() throws Exception {
		mvc.perform(request(HttpMethod.POST, "/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"x@x.com\",\"password\":\"qualquer1\"}"))
				.andExpect(status().isOk());
	}

	@Test
	void withoutTokenIs401() throws Exception {
		mvc.perform(request(HttpMethod.GET, "/archives")).andExpect(status().isUnauthorized());
	}

	@Test
	void garbageTokenIs401() throws Exception {
		mvc.perform(withToken(HttpMethod.GET, "/archives", "abc.def.ghi")).andExpect(status().isUnauthorized());
	}

	@Test
	void tokenSignedWithAnotherKeyIs401() throws Exception {
		byte[] otherKey = "outra-chave-qualquer-com-mais-de-32-caracteres".getBytes(StandardCharsets.UTF_8);
		JwtEncoder forger = new NimbusJwtEncoder(new ImmutableSecret<>(new SecretKeySpec(otherKey, "HmacSHA256")));
		String token = encode(forger, claims(Role.ADMIN, ADMIN_ID, 0, TokenService.ISSUER, Instant.now().plusSeconds(300)));
		mvc.perform(withToken(HttpMethod.GET, "/librarians", token)).andExpect(status().isUnauthorized());
	}

	@Test
	void expiredTokenIs401() throws Exception {
		String token = encode(jwtEncoder,
				claims(Role.ADMIN, ADMIN_ID, 0, TokenService.ISSUER, Instant.now().minusSeconds(600)));
		mvc.perform(withToken(HttpMethod.GET, "/archives", token)).andExpect(status().isUnauthorized());
	}

	@Test
	void tokenFromAnotherIssuerIs401() throws Exception {
		String token = encode(jwtEncoder, claims(Role.ADMIN, ADMIN_ID, 0, "outro-sistema", Instant.now().plusSeconds(300)));
		mvc.perform(withToken(HttpMethod.GET, "/archives", token)).andExpect(status().isUnauthorized());
	}

	@Test
	void revokedTokenIs401() throws Exception {
		String token = tokenFor(Role.STUDENT);
		student.invalidateTokens();
		mvc.perform(withToken(HttpMethod.GET, "/archives", token)).andExpect(status().isUnauthorized());
	}

	@Test
	void deletedUserTokenIs401() throws Exception {
		String token = tokenFor(Role.LIBRARIAN);
		when(librarianRepository.findById(LIBRARIAN_ID)).thenReturn(Optional.empty());
		mvc.perform(withToken(HttpMethod.GET, "/archives", token)).andExpect(status().isUnauthorized());
	}

	@Test
	void demotedAdminTokenIs401() throws Exception {
		String token = tokenFor(Role.ADMIN);
		admin.setRole(Role.LIBRARIAN);
		mvc.perform(withToken(HttpMethod.DELETE, "/librarians/5", token)).andExpect(status().isUnauthorized());
	}

	@Test
	void forgedRoleClaimIs401() throws Exception {
		String token = tokenService.generate("ABC23", STUDENT_ID, "Aluno", Role.LIBRARIAN, 0);
		mvc.perform(withToken(HttpMethod.GET, "/students", token)).andExpect(status().isUnauthorized());
	}

	@Test
	void corsAllowsConfiguredOrigin() throws Exception {
		mvc.perform(request(HttpMethod.OPTIONS, "/archives")
				.header(HttpHeaders.ORIGIN, "http://localhost:5173")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));
	}

	@Test
	void corsRejectsUnknownOrigin() throws Exception {
		mvc.perform(request(HttpMethod.OPTIONS, "/archives")
				.header(HttpHeaders.ORIGIN, "http://site-malicioso.com")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
				.andExpect(status().isForbidden());
	}

	private MockHttpServletRequestBuilder withToken(HttpMethod method, String path, String token) {
		return request(method, path)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON);
	}

	private String tokenFor(Role role) {
		return switch (role) {
			case ADMIN -> tokenService.generate("admin@teste.com", ADMIN_ID, "Admin", Role.ADMIN, 0);
			case LIBRARIAN -> tokenService.generate("bib@teste.com", LIBRARIAN_ID, "Bib", Role.LIBRARIAN, 0);
			case STUDENT -> tokenService.generate("ABC23", STUDENT_ID, "Aluno", Role.STUDENT, 0);
		};
	}

	private static JwtClaimsSet claims(Role role, long uid, int version, String issuer, Instant expiresAt) {
		return JwtClaimsSet.builder()
				.issuer(issuer)
				.issuedAt(expiresAt.minusSeconds(300))
				.expiresAt(expiresAt)
				.subject("teste")
				.claim("uid", uid)
				.claim("name", "Teste")
				.claim("role", role.name())
				.claim("ver", version)
				.build();
	}

	private static String encode(JwtEncoder encoder, JwtClaimsSet claims) {
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	private static Librarian librarian(long id, Role role) {
		Librarian l = new Librarian(id, "Nome", "email" + id + "@teste.com", LocalTime.of(8, 0), LocalTime.of(17, 0));
		l.setPassword("hash");
		l.setRole(role);
		return l;
	}
}
