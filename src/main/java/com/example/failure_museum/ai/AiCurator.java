package com.example.failure_museum.ai;

import java.util.Optional;

import com.example.failure_museum.entity.RejectionReason;

public interface AiCurator {
	Optional<RejectionReason> moderate(String body);

	Exhibition curate(String body, String categoryName, int attempt);
}
