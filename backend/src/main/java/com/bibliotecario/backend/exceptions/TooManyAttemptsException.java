package com.bibliotecario.backend.exceptions;

public class TooManyAttemptsException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final long retryAfterSeconds;

	public TooManyAttemptsException(long retryAfterSeconds) {
		super("Muitas tentativas de login. Tente novamente em " + Math.max(1, (retryAfterSeconds + 59) / 60)
				+ " minuto(s)");
		this.retryAfterSeconds = retryAfterSeconds;
	}

	public long getRetryAfterSeconds() {
		return retryAfterSeconds;
	}
}
