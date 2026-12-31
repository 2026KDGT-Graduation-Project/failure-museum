package com.example.failure_museum.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categories")
public class Category {
	@Id
	private Integer id;

	@Column(nullable = false, length = 20)
	private String name;

	@Column(name = "sort_order", nullable = false)
	private Integer sortOrder;

	protected Category() {
	}

	public Integer getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}
}
