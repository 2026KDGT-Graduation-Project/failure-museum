package com.example.failure_museum.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.failure_museum.repository.CategoryRepository;

@Controller
public class HomeController {
	private final CategoryRepository categoryRepository;

	public HomeController(CategoryRepository categoryRepository) {
		this.categoryRepository = categoryRepository;
	}

	@GetMapping("/")
	public String index(Model model) {
		model.addAttribute("categories", categoryRepository.findAllByOrderBySortOrderAsc());
		return "index";
	}

	@GetMapping("/support")
	public String support() {
		return "support";
	}
}
