package com.example.failure_museum.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.failure_museum.entity.Post;
import com.example.failure_museum.entity.PostStatus;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
	Slice<Post> findByStatusOrderByPublishedAtDescIdDesc(PostStatus status, Pageable pageable);

	Slice<Post> findByStatusAndCategoryIdOrderByPublishedAtDescIdDesc(
			PostStatus status, Integer categoryId, Pageable pageable);

	Optional<Post> findByIdAndStatus(Long id, PostStatus status);

	List<Post> findByUserIdAndStatusOrderByPublishedAtDesc(UUID userId, PostStatus status);

	boolean existsByUserIdAndStatusNotAndCreatedAtAfter(
			UUID userId, PostStatus status, LocalDateTime since);
}
