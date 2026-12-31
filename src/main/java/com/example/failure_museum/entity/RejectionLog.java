package com.example.failure_museum.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rejection_logs")
public class RejectionLog {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "post_id", nullable = false, unique = true)
	private Long postId;

	@Enumerated(EnumType.STRING)
	@Column(name = "reason_type", nullable = false, length = 20)
	private RejectionReason reasonType;

	@Enumerated(EnumType.STRING)
	@Column(name = "judged_by", nullable = false, length = 10)
	private JudgedBy judgedBy;

	@Column(name = "judged_at", nullable = false)
	private LocalDateTime judgedAt;

	protected RejectionLog() {
	}

	public RejectionLog(Long postId, RejectionReason reasonType, JudgedBy judgedBy) {
		this.postId = postId;
		this.reasonType = reasonType;
		this.judgedBy = judgedBy;
		this.judgedAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public Long getPostId() {
		return postId;
	}

	public RejectionReason getReasonType() {
		return reasonType;
	}

	public JudgedBy getJudgedBy() {
		return judgedBy;
	}

	public LocalDateTime getJudgedAt() {
		return judgedAt;
	}
}
