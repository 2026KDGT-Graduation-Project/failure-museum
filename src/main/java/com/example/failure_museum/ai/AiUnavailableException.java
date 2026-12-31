package com.example.failure_museum.ai;

public class AiUnavailableException extends RuntimeException {
	public AiUnavailableException(String message) {
		super(message);
	}

	public AiUnavailableException(String message, Throwable cause) {
		super(message, cause);
	}
}
