package edu.hitsz.application;

enum Difficulty {
    EASY("简单"), NORMAL("中等"), HARD("困难");

    final String label;

    Difficulty(String label) {
        this.label = label;
    }

    static Difficulty from(String value) {
        for (Difficulty difficulty : values()) {
            if (difficulty.name().equals(value)) return difficulty;
        }
        return EASY;
    }

    BaseGame createGame() {
        switch (this) {
            case NORMAL: return new NormalGame();
            case HARD: return new HardGame();
            default: return new EasyGame();
        }
    }
}
