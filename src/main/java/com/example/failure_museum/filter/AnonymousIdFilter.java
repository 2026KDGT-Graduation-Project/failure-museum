package com.example.failure_museum.filter;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.failure_museum.entity.Role;
import com.example.failure_museum.entity.User;
import com.example.failure_museum.repository.UserRepository;

@Component
public class AnonymousIdFilter extends OncePerRequestFilter {

	public static final String COOKIE_NAME = "anon_Id";
	public static final String ATTR = "anonUserId";

	private final UserRepository userRepository;

	public AnonymousIdFilter(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getRequestURI();
		return path.startsWith("/css/")
				|| path.startsWith("/js/")
				|| path.startsWith("/images/")
				|| path.equals("/favicon.ico")
				|| path.equals("/error");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request,
			HttpServletResponse response,
			FilterChain chain)
			throws ServletException, IOException {
		UUID userId = readCookie(request);
		boolean isNewUser = false;

		if (userId == null || !userRepository.existsById(userId)) {
			userId = UUID.randomUUID();
			userRepository.save(new User(userId, Role.USER));
			addCookie(response, userId);
			isNewUser = true;
		}

		request.setAttribute(ATTR, userId);

		if (isNewUser && !request.getRequestURI().equals("/welcome")) {
			response.sendRedirect(request.getContextPath() + "/welcome");
			return;
		}

		chain.doFilter(request, response);
	}

	private UUID readCookie(HttpServletRequest request) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return null;
		}
		for (Cookie cookie : cookies) {
			if (COOKIE_NAME.equals(cookie.getName())) {
				try {
					return UUID.fromString(cookie.getValue());
				} catch (IllegalArgumentException e) {
					return null;
				}
			}
		}
		return null;
	}

	private void addCookie(HttpServletResponse response, UUID userId) {
		ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, userId.toString())
				.httpOnly(true)
				.sameSite("Lax")
				.path("/")
				.maxAge(Duration.ofDays(365))
				.secure(false)
				.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}
}
