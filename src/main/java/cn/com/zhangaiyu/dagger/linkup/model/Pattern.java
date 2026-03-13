package cn.com.zhangaiyu.dagger.linkup.model;

import java.awt.*;

/**
 * 图案枚举，定义游戏中所有可用的图案
 * 使用颜色和形状来区分不同图案
 */
public enum Pattern {
    // 定义各种图案，每种图案有唯一的ID和对应的颜色
    CIRCLE(Color.RED, "圆形"),
    SQUARE(Color.BLUE, "方形"),
    TRIANGLE(Color.GREEN, "三角形"),
    DIAMOND(Color.ORANGE, "菱形"),
    STAR(Color.MAGENTA, "星形"),
    HEART(Color.PINK, "心形"),
    CROSS(Color.CYAN, "十字"),
    MOON(new Color(128, 0, 128), "月牙"),
    PENTAGON(new Color(0, 128, 128), "五边形"),
    HEXAGON(new Color(128, 128, 0), "六边形"),
    ARROW(new Color(64, 64, 64), "箭头"),
    BOLT(new Color(255, 165, 0), "闪电");

    private final Color color;
    private final String name;

    Pattern(Color color, String name) {
        this.color = color;
        this.name = name;
    }

    public Color getColor() {
        return color;
    }

    public String getDisplayName() {
        return name;
    }

    /**
     * 根据ID获取图案
     */
    public static Pattern fromId(int id) {
        if (id < 0 || id >= values().length) {
            throw new IllegalArgumentException("Invalid pattern id: " + id);
        }
        return values()[id];
    }

    /**
     * 获取图案总数
     */
    public static int getCount() {
        return values().length;
    }
}
