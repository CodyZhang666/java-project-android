package edu.hitsz.application;

enum Difficulty {
    EASY("简单", "云海巡航"), NORMAL("中等", "峡谷突围"), HARD("困难", "赤岩攻坚");

    final String label;
    final String sector;

    Difficulty(String label, String sector) {
        this.label = label;
        this.sector = sector;
    }

    static Difficulty from(String value) {
        for (Difficulty difficulty : values()) {
            if (difficulty.name().equals(value)) return difficulty;
        }
        return EASY;
    }

    GameRules createGame() {
        switch (this) {
            case NORMAL: return new NormalGame();
            case HARD: return new HardGame();
            default: return new EasyGame();
        }
    }
}
