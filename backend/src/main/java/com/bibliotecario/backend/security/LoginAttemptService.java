package com.bibliotecario.backend.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.bibliotecario.backend.exceptions.TooManyAttemptsException;

@Service
public class LoginAttemptService {

	static final int MAX_FAILURES_PER_LOGIN = 5;
	static final int MAX_FAILURES_PER_IP = 20;
	static final Duration WINDOW = Duration.ofMinutes(15);
	static final Duration BLOCK = Duration.ofMinutes(15);
	private static final int CLEANUP_THRESHOLD = 10_000;

	private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();
	private final Clock clock;

	public LoginAttemptService() {
		this(Clock.systemUTC());
	}

	LoginAttemptService(Clock clock) {
		this.clock = clock;
	}

	public void checkAllowed(String login, String ip) {
		Instant now = clock.instant();
		Instant until = later(blockedUntil(loginKey(login), now), blockedUntil(ipKey(ip), now));
		if (until != null) {
			long seconds = Math.max(1, Duration.between(now, until).toSeconds());
			throw new TooManyAttemptsException(seconds);
		}
	}

	public void recordFailure(String login, String ip) {
		Instant now = clock.instant();
		register(loginKey(login), MAX_FAILURES_PER_LOGIN, now);
		register(ipKey(ip), MAX_FAILURES_PER_IP, now);
		if (attempts.size() > CLEANUP_THRESHOLD) {
			attempts.entrySet().removeIf(e -> e.getValue().isExpired(now));
		}
	}

	public void recordSuccess(String login) {
		attempts.remove(loginKey(login));
	}

	private void register(String key, int max, Instant now) {
		attempts.compute(key, (k, current) -> {
			Attempts a = current == null || current.isExpired(now) ? new Attempts(now) : current;
			a.failures++;
			if (a.failures >= max) {
				a.blockedUntil = now.plus(BLOCK);
			}
			return a;
		});
	}

	private Instant blockedUntil(String key, Instant now) {
		Attempts a = attempts.get(key);
		return a != null && a.blockedUntil != null && a.blockedUntil.isAfter(now) ? a.blockedUntil : null;
	}

	private static Instant later(Instant a, Instant b) {
		if (a == null) {
			return b;
		}
		return b == null || a.isAfter(b) ? a : b;
	}

	private static String loginKey(String login) {
		return "login:" + (login == null ? "" : login.trim().toLowerCase());
	}

	private static String ipKey(String ip) {
		return "ip:" + ip;
	}

	private static final class Attempts {
		private final Instant windowStart;
		private int failures;
		private Instant blockedUntil;

		private Attempts(Instant windowStart) {
			this.windowStart = windowStart;
		}

		private boolean isExpired(Instant now) {
			boolean windowOver = now.isAfter(windowStart.plus(WINDOW));
			boolean notBlocked = blockedUntil == null || !blockedUntil.isAfter(now);
			return windowOver && notBlocked;
		}
	}
}
