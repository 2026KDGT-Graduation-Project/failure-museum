package com.example.failure_museum.controller;

import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;

import com.example.failure_museum.entity.ReactionType;
import com.example.failure_museum.filter.AnonymousIdFilter;
import com.example.failure_museum.service.ReactionService;

@Controller
public class ReactionController {
	private final ReactionService reactionService;

	public ReactionController(ReactionService reactionService) {
		this.reactionService = reactionService;
	}

	@PostMapping("/posts/{id}/reactions/{type}")
	public String toggle(@PathVariable("id") Long id,
			@PathVariable("type") ReactionType type,
			@RequestAttribute(AnonymousIdFilter.ATTR) UUID userId) {
		reactionService.toggle(id, userId, type);
		return "redirect:/posts/" + id;
	}
}
