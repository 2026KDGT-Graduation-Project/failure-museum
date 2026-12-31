package com.example.failure_museum.service;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.failure_museum.entity.Post;
import com.example.failure_museum.entity.PostStatus;
import com.example.failure_museum.entity.Reaction;
import com.example.failure_museum.entity.ReactionType;
import com.example.failure_museum.repository.PostRepository;
import com.example.failure_museum.repository.ReactionRepository;

@Service
public class ReactionService {
	private final PostRepository postRepository;
	private final ReactionRepository reactionRepository;

	public ReactionService(PostRepository postRepository, ReactionRepository reactionRepository) {
		this.postRepository = postRepository;
		this.reactionRepository = reactionRepository;
	}

	@Transactional
	public void toggle(Long postId, UUID userId, ReactionType type) {
		Post post = postRepository.findByIdAndStatus(postId, PostStatus.PUBLISHED)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

		if (post.isOwnedBy(userId)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}

		reactionRepository.findByPostIdAndUserIdAndType(postId, userId, type)
				.ifPresentOrElse(
						reactionRepository::delete,
						() -> reactionRepository.save(new Reaction(postId, userId, type)));
	}
}
