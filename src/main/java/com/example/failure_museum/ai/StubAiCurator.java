package com.example.failure_museum.ai;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.failure_museum.entity.RejectionReason;

@Component
public class StubAiCurator implements AiCurator {

	private static final List<String> TITLES = List.of(
			"誰にでもある、小さな事件",
			"あの日のつまずき",
			"いつか笑い話になる日まで",
			"今日の展示品");

	private static final List<String> DESCRIPTIONS = List.of(
			"この失敗は、きっと誰かの「自分だけじゃない」になる。",
			"恥ずかしさの奥に、その人らしさが光る一品です。",
			"うまくいかなかった日の記録は、明日の誰かの支えになります。",
			"小さな失敗ほど、見る人の心をそっと軽くしてくれます。");

	private final boolean fail;

	public StubAiCurator(@Value("${app.ai.stub-fail:false}") boolean fail) {
		this.fail = fail;
	}

	@Override
	public Optional<RejectionReason> moderate(String body) {
		if (fail) {
			throw new AiUnavailableException("仮のAIが停止中です");
		}
		return Optional.empty();
	}

	@Override
	public Exhibition curate(String body, String categoryName, int attempt) {
		if (fail) {
			throw new AiUnavailableException("仮のAIが停止中です");
		}
		int i = attempt % TITLES.size();
		return new Exhibition(TITLES.get(i), DESCRIPTIONS.get(i));
	}
}
