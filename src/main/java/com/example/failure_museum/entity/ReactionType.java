package com.example.failure_museum.entity;

public enum ReactionType {
	EMPATHY("共感", "🤝"), LOL("わかる笑", "😂"), SAVED("救われた", "🌱");

	private final String label;
	private final String icon;

	ReactionType(String label, String icon) {
		this.label = label;
		this.icon = icon;
	}

	public String getLabel() {
		return label;
	}

	public String getIcon() {
		return icon;
	}
}
