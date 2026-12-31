package com.example.failure_museum.service;

import com.example.failure_museum.entity.RejectionReason;

public record SubmitResult(Outcome outcome, Long postId, RejectionReason reason) {
	public enum Outcome {
		PREVIEW, REJECTED, CRISIS, AI_ERROR
	}

	public static SubmitResult preview(Long postId) {
        return new SubmitResult(Outcome.PREVIEW, postId, null);
    }

    public static SubmitResult rejected(RejectionReason reason) {
        Outcome outcome = (reason == RejectionReason.CRISIS) ? Outcome.CRISIS : Outcome.REJECTED;
        return new SubmitResult(outcome, null, reason);
    }

    public static SubmitResult aiError() {
        return new SubmitResult(Outcome.AI_ERROR, null, null);
    }
}
