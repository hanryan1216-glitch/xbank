package com.xbank.card;

public enum 信用卡状态 {
    正常("ACTIVE"), 已冻结("FROZEN"), 已被盗("STOLEN");

    private final String 代码;

    信用卡状态(String 代码) {
        this.代码 = 代码;
    }

    public String 获取代码() {
        return 代码;
    }

    public static 信用卡状态 根据代码获取(String 代码) {
        for (信用卡状态 状态 : values()) {
            if (状态.代码.equals(代码)) return 状态;
        }
        throw new IllegalArgumentException("无效的信用卡状态");
    }
}
