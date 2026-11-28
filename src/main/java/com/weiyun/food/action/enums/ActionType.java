package com.weiyun.food.action.enums;

import lombok.Getter;

/**
 * 行为类型及推荐权重（对齐旧 UserAction 设计）。
 */
@Getter
public enum ActionType {

    CLICK("click", 1, "点击"),
    LIKE("like", 2, "点赞"),
    COLLECT("collect", 3, "收藏"),
    COIN("coin", 4, "投币"),
    SHARE("share", 5, "转发"),
    FOLLOW("follow", 2, "关注");

    private final String action;
    private final int weight;
    private final String desc;

    ActionType(String action, int weight, String desc) {
        this.action = action;
        this.weight = weight;
        this.desc = desc;
    }

    public static int weightOf(String action) {
        for (ActionType t : values()) {
            if (t.action.equals(action)) {
                return t.weight;
            }
        }
        return 0;
    }
}
