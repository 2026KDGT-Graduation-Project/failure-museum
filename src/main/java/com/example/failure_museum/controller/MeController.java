package com.example.failure_museum.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;

import com.example.failure_museum.entity.Post;
import com.example.failure_museum.entity.ReactionType;
import com.example.failure_museum.filter.AnonymousIdFilter;
import com.example.failure_museum.service.ExhibitService;

@Controller
public class MeController {
	private final ExhibitService exhibitService;

	public MeController(ExhibitService exhibitService) {
		this.exhibitService = exhibitService;
	}

	@GetMapping("/me")
	public String me(@RequestAttribute(AnonymousIdFilter.ATTR) UUID userId, Model model) {
		List<Post> posts = exhibitService.myPosts(userId);
		model.addAttribute("posts", posts);
		model.addAttribute("counts", exhibitService.countReactions(
				posts.stream().map(Post::getId).toList()));
		model.addAttribute("reactionTypes", ReactionType.values());
		return "me";
	}
}
