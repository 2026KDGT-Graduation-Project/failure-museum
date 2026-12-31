package com.example.failure_museum.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.failure_museum.ai.AiUnavailableException;
import com.example.failure_museum.entity.Post;
import com.example.failure_museum.entity.PostStatus;
import com.example.failure_museum.entity.RejectionReason;
import com.example.failure_museum.filter.AnonymousIdFilter;
import com.example.failure_museum.form.PostForm;
import com.example.failure_museum.repository.CategoryRepository;
import com.example.failure_museum.service.Draft;
import com.example.failure_museum.service.PostService;
import com.example.failure_museum.service.SubmitResult;

@Controller
public class PostController {

	private static final int REGENERATE_MAX = 3;

	private final PostService postService;
	private final CategoryRepository categoryRepository;

	public PostController(PostService postService, CategoryRepository categoryRepository) {
		this.postService = postService;
		this.categoryRepository = categoryRepository;
	}

	@GetMapping("/posts/new")
	public String newForm(Model model) {
		if (!model.containsAttribute("postForm")) {
			model.addAttribute("postForm", new PostForm());
		}
		return showForm(model);
	}

	@PostMapping("/posts")
	public String create(@RequestAttribute(AnonymousIdFilter.ATTR) UUID userId,
			@Valid @ModelAttribute("postForm") PostForm form,
			BindingResult bindingResult,
			Model model) {
		if (form.getCategoryId() != null && !categoryRepository.existsById(form.getCategoryId())) {
			bindingResult.rejectValue("categoryId", "invalid", "カテゴリを選んでください");
		}
		if (bindingResult.hasErrors()) {
			return showForm(model);
		}

		SubmitResult result = postService.submit(userId, form.getBody(), form.getCategoryId());

		return switch (result.outcome()) {
		case PREVIEW -> "redirect:/posts/" + result.postId() + "/preview";
		case CRISIS -> "redirect:/support";
		case REJECTED -> {
			model.addAttribute("errorMessage", messageFor(result.reason()));
			yield showForm(model);
		}
		case AI_ERROR -> {
			model.addAttribute("errorMessage", "今は展示化できません。少し時間をおいてから、もう一度お試しください。");
			yield showForm(model);
		}
		};
	}

	@GetMapping("/posts/{id}/preview")
	public String preview(@PathVariable("id") Long id,
			@RequestAttribute(AnonymousIdFilter.ATTR) UUID userId,
			Model model) {
		Post post = postService.getPreview(id, userId);
		if (post.getStatus() == PostStatus.PUBLISHED) {
			return "redirect:/posts/" + id;
		}
		model.addAttribute("post", post);
		model.addAttribute("remaining", REGENERATE_MAX - post.getRegenerateCount());
		return "posts/preview";
	}

	@PostMapping("/posts/{id}/regenerate")
	public String regenerate(@PathVariable("id") Long id,
			@RequestAttribute(AnonymousIdFilter.ATTR) UUID userId,
			RedirectAttributes redirectAttributes) {
		try {
			postService.regenerate(id, userId);
		} catch (AiUnavailableException e) {
			redirectAttributes.addFlashAttribute("aiMessage",
					"今は作り直しできません。少し時間をおいてから、もう一度お試しください。");
		}
		return "redirect:/posts/" + id + "/preview";
	}

	@PostMapping("/posts/{id}/publish")
	public String publish(@PathVariable("id") Long id,
			@RequestAttribute(AnonymousIdFilter.ATTR) UUID userId) {
		postService.publish(id, userId);
		return "redirect:/posts/" + id;
	}

	@PostMapping("/posts/{id}/cancel")
	public String cancel(@PathVariable("id") Long id,
			@RequestAttribute(AnonymousIdFilter.ATTR) UUID userId,
			RedirectAttributes redirectAttributes) {
		Draft draft = postService.cancel(id, userId);
		redirectAttributes.addFlashAttribute("postForm", new PostForm(draft.body(), draft.categoryId()));
		return "redirect:/posts/new";
	}

	@PostMapping("/posts/{id}/delete")
	public String delete(@PathVariable("id") Long id,
			@RequestAttribute(AnonymousIdFilter.ATTR) UUID userId) {
		postService.delete(id, userId);
		return "redirect:/me";
	}

	private String showForm(Model model) {
		model.addAttribute("categories", categoryRepository.findAllByOrderBySortOrderAsc());
		return "posts/new";
	}

	private String messageFor(RejectionReason reason) {
		return switch (reason) {
		case PERSONAL_INFO -> "名前や個人が特定できる内容が含まれている可能性があります。書き直してください。";
		case ABUSE -> "人を傷つける可能性のある言葉が含まれているため、公開できません。書き直してください。";
		case DANGER -> "危険な内容が含まれている可能性があるため、公開できません。書き直してください。";
		case CRISIS -> "";
		};
	}
}
