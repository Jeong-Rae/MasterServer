package org.codequistify.master.player.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public final class Player {
    private static final int EXPERIENCE_PER_LEVEL = 500;
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z가-힣0-9]+$");

    private final PlayerId id;
    private final String name;
    private final String email;
    private Integer experience;

    public Player(PlayerId id, String name, String email, Integer experience) {
        this.id = Objects.requireNonNull(id);
        this.name = name;
        this.email = email;
        this.experience = experience;
    }

    public PlayerId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public Integer experience() {
        return experience;
    }

    public int level() {
        return experience / EXPERIENCE_PER_LEVEL;
    }

    public static Player register(String name, String email, ProfanityFilter profanityFilter) {
        if (!isValidName(name, profanityFilter)) {
            throw new IllegalArgumentException("가입에 사용할 수 없는 플레이어 이름입니다.");
        }

        return create(name, email);
    }

    public static Player create(String name, String email) {
        return new Player(PlayerId.generate(), name, email, 0);
    }

    private static boolean isValidName(String name, ProfanityFilter profanityFilter) {
        return name != null && NAME_PATTERN.matcher(name).matches() && !profanityFilter.containsProfanity(name);
    }

    public void gainExperience(int points) {
        experience += points;
    }
}
