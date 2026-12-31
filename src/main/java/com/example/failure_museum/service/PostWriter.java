package com.example.failure_museum.service;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.failure_museum.ai.Exhibition;
import com.example.failure_museum.entity.Category;
import com.example.failure_museum.entity.JudgedBy;
import com.example.failure_museum.entity.Post;
import com.example.failure_museum.entity.PostStatus;
import com.example.failure_museum.entity.RejectionLog;
import com.example.failure_museum.entity.RejectionReason;
import com.example.failure_museum.repository.PostRepository;
import com.example.failure_museum.repository.RejectionLogRepository;

@Service
public class PostWriter {
	private final PostRepository postRepository;
	private final RejectionLogRepository rejectionLogRepository;

	public PostWriter(PostRepository postRepository, RejectionLogRepository rejectionLogRepository) {
		this.postRepository = postRepository;
		this.rejectionLogRepository = rejectionLogRepository;
	}

	@Transactional
	public void saveRejected(UUID userId, Category category, String body,
			RejectionReason reason, JudgedBy judgedBy) {
		Post post = postRepository.save(new Post(userId, category, body, PostStatus.REJECTED));
		rejectionLogRepository.save(new RejectionLog(post.getId(), reason, judgedBy));
	}

	@Transactional
	public Long saveChecking(UUID userId, Category category, String body) {
		return postRepository.save(new Post(userId, category, body, PostStatus.CHECKING)).getId();
	}

	@Transactional
	public void reject(Long postId, RejectionReason reason, JudgedBy judgedBy) {
		Post post = find(postId);
		post.reject();
		rejectionLogRepository.save(new RejectionLog(postId, reason, judgedBy));
	}

	@Transactional
	public void toPreview(Long postId, Exhibition exhibition) {
		find(postId).toPreview(exhibition.title(), exhibition.description());
	}

	@Transactional
	public void deleteHard(Long postId) {
		postRepository.deleteById(postId);
	}

	@Transactional
	public void regenerate(Long postId, UUID userId, Exhibition exhibition) {
		Post post = findOwned(postId, userId);
		checkRegeneratable(post);
		post.regenerate(exhibition.title(), exhibition.description());
	}

	@Transactional
	public void publish(Long postId, UUID userId) {
		Post post = findOwned(postId, userId);
		if (post.getStatus() != PostStatus.PREVIEW) {
			throw new ResponseStatusException(HttpStatus.CONFLICT);
		}
		post.publish();
	}

	@Transactional
	public Draft cancel(Long postId, UUID userId) {
		Post post = findOwned(postId, userId);
		if (post.getStatus() != PostStatus.PREVIEW) {
			throw new ResponseStatusException(HttpStatus.CONFLICT);
		}
		Draft draft = new Draft(post.getBody(), post.getCategory().getId());
		postRepository.delete(post);
		return draft;
	}

	@Transactional
	public void delete(Long postId, UUID userId) {
		Post post = findOwned(postId, userId);
		if (post.getStatus() != PostStatus.PUBLISHED) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		post.delete();
	}

	@Transactional(readOnly = true)
	public Post findOwned(Long postId, UUID userId) {
		Post post = postRepository.findById(postId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		if (post.getStatus() == PostStatus.DELETED || post.getStatus() == PostStatus.REJECTED) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		if (!post.isOwnedBy(userId)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}
		return post;
	}

	public static void checkRegeneratable(Post post) {
		if (post.getStatus() != PostStatus.PREVIEW || post.getRegenerateCount() >= 3) {
			throw new ResponseStatusException(HttpStatus.CONFLICT);
		}
	}

	private Post find(Long postId) {
		return postRepository.findById(postId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}
}
