package com.example.failure_museum.service;

import java.text.Normalizer;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.example.failure_museum.entity.RejectionReason;

@Component
public class NgWordChecker {
	private static final Pattern PHONE = Pattern.compile(
			"(?<!\\d)(0\\d{9,10}|0\\d{1,4}[-ー−]\\d{1,4}[-ー−]\\d{3,4})(?!\\d)");

	private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.-]+");

	private static final List<String> CRISIS_WORDS = List.of(
			"死にたい", "消えたい", "自殺", "生きていたくない", "いなくなりたい");

	private static final List<String> ABUSE_WORDS = List.of(
			"死ね", "殺す", "消えろ", "きもい", "キモい", "ブス", "クズ");

	private static final List<String> DANGER_WORDS = List.of(
			"爆破", "放火");

	public Optional<RejectionReason> check(String body) {
		String text = Normalizer.normalize(body, Normalizer.Form.NFKC).replaceAll("\\s", "");

		if (containsAny(text, CRISIS_WORDS)) {
			return Optional.of(RejectionReason.CRISIS);
		}
		if (PHONE.matcher(text).find() || EMAIL.matcher(text).find()) {
			return Optional.of(RejectionReason.PERSONAL_INFO);
		}
		if (containsAny(text, ABUSE_WORDS)) {
			return Optional.of(RejectionReason.ABUSE);
		}
		if (containsAny(text, DANGER_WORDS)) {
			return Optional.of(RejectionReason.DANGER);
		}
		return Optional.empty();
	}

	private boolean containsAny(String text, List<String> words) {
		for (String word : words) {
			if (text.contains(word)) {
				return true;
			}
		}
		return false;
	}
}
