package com.bibliotecario.backend.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bibliotecario.backend.exceptions.TooManyAttemptsException;

class LoginAttemptServiceTest {

	private static final String IP = "10.0.0.1";

	private MutableClock clock;
	private LoginAttemptService service;

	@BeforeEach
	void setUp() {
		clock = new MutableClock(Instant.parse("2026-12-28T12:00:00Z"));
		service = new LoginAttemptService(clock);
	}

	@Test
	void allowsUpToFourFailures() {
		fail("joao@teste.com", 4);
		assertThatCode(() -> service.checkAllowed("joao@teste.com", IP)).doesNotThrowAnyException();
	}

	@Test
	void blocksAfterFiveFailures() {
		fail("joao@teste.com", 5);
		assertThatThrownBy(() -> service.checkAllowed("joao@teste.com", IP))
				.isInstanceOf(TooManyAttemptsException.class)
				.satisfies(e -> assertThat(((TooManyAttemptsException) e).getRetryAfterSeconds()).isEqualTo(900));
	}

	@Test
	void blockIgnoresLetterCase() {
		fail("joao@teste.com", 5);
		assertThatThrownBy(() -> service.checkAllowed("  JOAO@Teste.com ", "outro-ip"))
				.isInstanceOf(TooManyAttemptsException.class);
	}

	@Test
	void blockEndsAfterFifteenMinutes() {
		fail("joao@teste.com", 5);
		clock.advance(Duration.ofMinutes(15).plusSeconds(1));
		assertThatCode(() -> service.checkAllowed("joao@teste.com", IP)).doesNotThrowAnyException();
	}

	@Test
	void successResetsCounter() {
		fail("joao@teste.com", 4);
		service.recordSuccess("joao@teste.com");
		fail("joao@teste.com", 4);
		assertThatCode(() -> service.checkAllowed("joao@teste.com", IP)).doesNotThrowAnyException();
	}

	@Test
	void oldFailuresExpireWithWindow() {
		fail("joao@teste.com", 4);
		clock.advance(Duration.ofMinutes(16));
		fail("joao@teste.com", 4);
		assertThatCode(() -> service.checkAllowed("joao@teste.com", IP)).doesNotThrowAnyException();
	}

	@Test
	void blocksIpTryingManyLogins() {
		for (int i = 0; i < 20; i++) {
			service.recordFailure("usuario" + i + "@teste.com", IP);
		}
		assertThatThrownBy(() -> service.checkAllowed("nunca-tentado@teste.com", IP))
				.isInstanceOf(TooManyAttemptsException.class);
		assertThatCode(() -> service.checkAllowed("nunca-tentado@teste.com", "10.0.0.2")).doesNotThrowAnyException();
	}

	private void fail(String login, int times) {
		for (int i = 0; i < times; i++) {
			service.recordFailure(login, IP);
		}
	}

	private static final class MutableClock extends Clock {
		private Instant now;

		private MutableClock(Instant now) {
			this.now = now;
		}

		private void advance(Duration d) {
			now = now.plus(d);
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}
	}
}
