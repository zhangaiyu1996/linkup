package cn.com.zhangaiyu.dagger.linkup.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 路径类，表示连接两个格子的路径
 * 路径由一系列位置点组成，拐点数不能超过2个
 */
public class Path {
    private final List<Position> points;
    private final int turnCount;

    /**
     * 创建一个路径
     */
    public Path(List<Position> points) {
        this.points = new ArrayList<>(points);
        this.turnCount = calculateTurnCount();
    }

    /**
     * 获取路径上的所有点
     */
    public List<Position> getPoints() {
        return Collections.unmodifiableList(points);
    }

    /**
     * 获取起点
     */
    public Position getStart() {
        return points.isEmpty() ? null : points.get(0);
    }

    /**
     * 获取终点
     */
    public Position getEnd() {
        return points.isEmpty() ? null : points.get(points.size() - 1);
    }

    /**
     * 获取拐点数量
     */
    public int getTurnCount() {
        return turnCount;
    }

    /**
     * 判断路径是否有效（拐点数不超过2）
     */
    public boolean isValid() {
        return turnCount <= 2 && !points.isEmpty();
    }

    /**
     * 获取路径长度（点的数量）
     */
    public int getLength() {
        return points.size();
    }

    /**
     * 计算拐点数量
     */
    private int calculateTurnCount() {
        if (points.size() <= 2) {
            return 0;
        }

        int turns = 0;
        // 计算初始方向
        Position first = points.get(0);
        Position second = points.get(1);
        int prevDir = getDirection(first, second);

        for (int i = 2; i < points.size(); i++) {
            int currentDir = getDirection(points.get(i - 1), points.get(i));
            if (currentDir != prevDir) {
                turns++;
                prevDir = currentDir;
            }
        }

        return turns;
    }

    /**
     * 获取从一个点到另一个点的方向
     * 0: 水平方向移动, 1: 垂直方向移动
     */
    private int getDirection(Position from, Position to) {
        if (from.row() != to.row()) {
            return 1; // 垂直移动
        }
        return 0; // 水平移动
    }

    /**
     * 创建一个空路径（表示无法连接）
     */
    public static Path empty() {
        return new Path(Collections.emptyList());
    }

    /**
     * 判断是否为空路径
     */
    public boolean isEmpty() {
        return points.isEmpty();
    }

    @Override
    public String toString() {
        return "Path{points=" + points + ", turns=" + turnCount + "}";
    }
}
