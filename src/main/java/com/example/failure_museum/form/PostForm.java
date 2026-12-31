package com.example.failure_museum.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PostForm {
	@NotBlank(message = "本文を入力してください")
	@Size(max = 200, message = "本文は200文字以内で入力してください")
	private String body;

	@NotNull(message = "カテゴリを選択してください")
	private Integer categoryId;

	public PostForm() {
	}

	public PostForm(String body, Integer categoryId) {
		setBody(body);
		this.categoryId = categoryId;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = (body == null) ? null : body.replace("\r\n", "\n");
	}

	public Integer getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Integer categoryId) {
		this.categoryId = categoryId;
	}
}
