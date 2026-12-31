package com.example.failure_museum.controller;

import java.util.UUID;

import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.failure_museum.entity.Post;
import com.example.failure_museum.entity.ReactionType;
import com.example.failure_museum.filter.AnonymousIdFilter;
import com.example.failure_museum.repository.CategoryRepository;
import com.example.failure_museum.service.ExhibitService;

@Controller
public class ExhibitController {
	private final ExhibitService exhibitService;
	private final CategoryRepository categoryRepository;

	public ExhibitController(ExhibitService exhibitService, CategoryRepository categoryRepository) {
		this.exhibitService = exhibitService;
		this.categoryRepository = categoryRepository;
	}

	@GetMapping("/posts")
	public String list(@RequestParam(name = "categoryId", required = false) Integer categoryId,
			@RequestParam(name = "page", defaultValue = "0") int page,
			Model model) {
		Slice<Post> posts = exhibitService.list(categoryId, page);
		model.addAttribute("posts", posts.getContent());
		model.addAttribute("hasNext", posts.hasNext());
		model.addAttribute("page", page);
		model.addAttribute("categoryId", categoryId);
		model.addAttribute("categories", categoryRepository.findAllByOrderBySortOrderAsc());
		return "posts/list";
	}

	@GetMapping("/posts/{id:\\d+}")
	public String detail(@PathVariable("id") Long id,
			@RequestAttribute(AnonymousIdFilter.ATTR) UUID userId,
			Model model) {
		Post post = exhibitService.getPublished(id);
		model.addAttribute("post", post);
		model.addAttribute("counts", exhibitService.countReactions(id));
		model.addAttribute("myReactions", exhibitService.myReactions(id, userId));
		model.addAttribute("mine", post.isOwnedBy(userId));
		model.addAttribute("reactionTypes", ReactionType.values());
		return "posts/detail";
	}
}
