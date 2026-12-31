package com.example.failure_museum.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.failure_museum.ai.AiCurator;
import com.example.failure_museum.ai.AiUnavailableException;
import com.example.failure_museum.ai.Exhibition;
import com.example.failure_museum.entity.Category;
import com.example.failure_museum.entity.JudgedBy;
import com.example.failure_museum.entity.Post;
import com.example.failure_museum.entity.PostStatus;
import com.example.failure_museum.entity.RejectionReason;
import com.example.failure_museum.repository.CategoryRepository;
import com.example.failure_museum.repository.PostRepository;

@Service
public class PostService {
	private static final int TITLE_MAX = 20;
	private static final int DESCRIPTION_MAX = 80;

	private final PostRepository postRepository;
	private final CategoryRepository categoryRepository;
	private final PostWriter postWriter;
	private final NgWordChecker ngWordChecker;
	private final AiCurator aiCurator;

	public PostService(PostRepository postRepository, CategoryRepository categoryRepository,
			PostWriter postWriter, NgWordChecker ngWordChecker, AiCurator aiCurator) {
		this.postRepository = postRepository;
		this.categoryRepository = categoryRepository;
		this.postWriter = postWriter;
		this.ngWordChecker = ngWordChecker;
		this.aiCurator = aiCurator;
	}

	public SubmitResult submit(UUID userId, String body, Integer categoryId) {
		LocalDateTime oneMinuteAgo = LocalDateTime.now().minusMinutes(1);
		if (postRepository.existsByUserIdAndStatusNotAndCreatedAtAfter(
				userId, PostStatus.REJECTED, oneMinuteAgo)) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
		}

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));

		Optional<RejectionReason> ng = ngWordChecker.check(body);
		if (ng.isPresent()) {
			postWriter.saveRejected(userId, category, body, ng.get(), JudgedBy.NG_WORD);
			return SubmitResult.rejected(ng.get());
		}

		Long postId = postWriter.saveChecking(userId, category, body);
		try {
			Optional<RejectionReason> aiNg = aiCurator.moderate(body);
			if (aiNg.isPresent()) {
				postWriter.reject(postId, aiNg.get(), JudgedBy.AI);
				return SubmitResult.rejected(aiNg.get());
			}
			Exhibition exhibition = limit(aiCurator.curate(body, category.getName(), 0));
			postWriter.toPreview(postId, exhibition);
			return SubmitResult.preview(postId);

		} catch (AiUnavailableException e) {
			postWriter.deleteHard(postId);
			return SubmitResult.aiError();
		}
	}

	public Post getPreview(Long postId, UUID userId) {
		return postWriter.findOwned(postId, userId);
	}

	public void regenerate(Long postId, UUID userId) {
		Post post = postWriter.findOwned(postId, userId);
		PostWriter.checkRegeneratable(post);
		Exhibition exhibition = limit(aiCurator.curate(
				post.getBody(), post.getCategory().getName(), post.getRegenerateCount() + 1));
		postWriter.regenerate(postId, userId, exhibition);
	}

	public void publish(Long postId, UUID userId) {
		postWriter.publish(postId, userId);
	}

	public Draft cancel(Long postId, UUID userId) {
		return postWriter.cancel(postId, userId);
	}

	public void delete(Long postId, UUID userId) {
		postWriter.delete(postId, userId);
	}

	private static Exhibition limit(Exhibition e) {
		return new Exhibition(cut(e.title(), TITLE_MAX), cut(e.description(), DESCRIPTION_MAX));
	}

	private static String cut(String text, int max) {
		if (text == null) {
			return "";
		}
		String trimmed = text.strip();
		if (trimmed.codePointCount(0, trimmed.length()) <= max) {
			return trimmed;
		}
		int end = trimmed.offsetByCodePoints(0, max);
		return trimmed.substring(0, end);
	}
}
