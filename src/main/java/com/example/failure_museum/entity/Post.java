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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "posts")
public class Post {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@ManyToOne(optional = false)
	@JoinColumn(name = "category_id")
	private Category category;

	@Column(nullable = false, length = 200)
	private String body;

	@Column(name = "ai_title", length = 20)
	private String aiTitle;

	@Column(name = "ai_description", length = 80)
	private String aiDescription;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PostStatus status;

	@Column(name = "regenerate_count", nullable = false)
	private int regenerateCount;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "published_at")
	private LocalDateTime publishedAt;

	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;

	protected Post() {
	}

	public Post(UUID userId, Category category, String body, PostStatus status) {
		this.userId = userId;
		this.category = category;
		this.body = body;
		this.status = status;
		this.regenerateCount = 0;
		this.createdAt = LocalDateTime.now();
	}

	public void reject() {
		this.status = PostStatus.REJECTED;
	}

	public void toPreview(String title, String description) {
		this.aiTitle = title;
		this.aiDescription = description;
		this.status = PostStatus.PREVIEW;
	}

	public void regenerate(String title, String description) {
		this.aiTitle = title;
		this.aiDescription = description;
		this.regenerateCount++;
	}

	public void publish() {
		this.status = PostStatus.PUBLISHED;
		this.publishedAt = LocalDateTime.now();
	}

	public void delete() {
		this.status = PostStatus.DELETED;
		this.deletedAt = LocalDateTime.now();
	}

	public boolean isOwnedBy(UUID userId) {
		return this.userId.equals(userId);
	}

	public Long getId() {
		return id;
	}

	public UUID getUserId() {
		return userId;
	}

	public Category getCategory() {
		return category;
	}

	public String getBody() {
		return body;
	}

	public String getAiTitle() {
		return aiTitle;
	}

	public String getAiDescription() {
		return aiDescription;
	}

	public PostStatus getStatus() {
		return status;
	}

	public int getRegenerateCount() {
		return regenerateCount;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getPublishedAt() {
		return publishedAt;
	}

	public LocalDateTime getDeletedAt() {
		return deletedAt;
	}
}
