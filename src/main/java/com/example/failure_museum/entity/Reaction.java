package com.example.failure_museum.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "reactions")
public class Reaction {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "post_id", nullable = false)
	private Long postId;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private ReactionType type;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	protected Reaction() {
	}

	public Reaction(Long postId, UUID userId, ReactionType type) {
		this.postId = postId;
		this.userId = userId;
		this.type = type;
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public Long getPostId() {
		return postId;
	}

	public UUID getUserId() {
		return userId;
	}

	public ReactionType getType() {
		return type;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}
