package com.example.failure_museum.service;

import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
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
@Transactional(readOnly = true)
public class ExhibitService {
	public static final int PAGE_SIZE = 20;

	private final PostRepository postRepository;
	private final ReactionRepository reactionRepository;

	public ExhibitService(PostRepository postRepository, ReactionRepository reactionRepository) {
		this.postRepository = postRepository;
		this.reactionRepository = reactionRepository;
	}

	public Slice<Post> list(Integer categoryId, int page) {
		if (page < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}
		Pageable pageable = PageRequest.of(page, PAGE_SIZE);
		if (categoryId == null) {
			return postRepository.findByStatusOrderByPublishedAtDescIdDesc(PostStatus.PUBLISHED, pageable);
		}
		return postRepository.findByStatusAndCategoryIdOrderByPublishedAtDescIdDesc(
				PostStatus.PUBLISHED, categoryId, pageable);
	}

	public Post getPublished(Long id) {
		return postRepository.findByIdAndStatus(id, PostStatus.PUBLISHED)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	public List<Post> myPosts(UUID userId) {
		return postRepository.findByUserIdAndStatusOrderByPublishedAtDesc(userId, PostStatus.PUBLISHED);
	}

	public Map<ReactionType, Long> countReactions(Long postId) {
		return countReactions(List.of(postId)).get(postId);
	}

	public Map<Long, Map<ReactionType, Long>> countReactions(Collection<Long> postIds) {
		Map<Long, Map<ReactionType, Long>> result = new HashMap<>();
		for (Long id : postIds) {
			Map<ReactionType, Long> counts = new EnumMap<>(ReactionType.class);
			for (ReactionType type : ReactionType.values()) {
				counts.put(type, 0L);
			}
			result.put(id, counts);
		}
		if (!postIds.isEmpty()) {
			for (var row : reactionRepository.countByPostIds(postIds)) {
				result.get(row.getPostId()).put(row.getType(), row.getTotal());
			}
		}
		return result;
	}

	public Set<ReactionType> myReactions(Long postId, UUID userId) {
		Set<ReactionType> types = EnumSet.noneOf(ReactionType.class);
		for (Reaction r : reactionRepository.findByPostIdAndUserId(postId, userId)) {
			types.add(r.getType());
		}
		return types;
	}
}
