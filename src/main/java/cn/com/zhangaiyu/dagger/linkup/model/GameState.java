package cn.com.zhangaiyu.dagger.linkup.model;

/**
 * 游戏状态枚举
 */
public enum GameState {
    NOT_STARTED("游戏未开始"),
    PLAYING("游戏中"),
    PAUSED("已暂停"),
    WON("胜利"),
    LOST("失败");

    private final String displayName;

    GameState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
