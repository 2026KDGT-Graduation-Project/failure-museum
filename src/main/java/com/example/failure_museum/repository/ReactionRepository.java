package com.example.failure_museum.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.failure_museum.entity.Reaction;
import com.example.failure_museum.entity.ReactionType;

@Repository
public interface ReactionRepository extends JpaRepository<Reaction, Long> {
	Optional<Reaction> findByPostIdAndUserIdAndType(Long postId, UUID userId, ReactionType type);

	List<Reaction> findByPostIdAndUserId(Long postId, UUID userId);

	@Query("""
			select r.postId as postId, r.type as type, count(r) as total
			from Reaction r
			where r.postId in :postIds
			group by r.postId, r.type
			""")
	List<ReactionCount> countByPostIds(@Param("postIds") Collection<Long> postIds);

	interface ReactionCount {
		Long getPostId();

		ReactionType getType();

		Long getTotal();
	}
}
