package cn.com.zhangaiyu.dagger.linkup.view;

import cn.com.zhangaiyu.dagger.linkup.model.Path;
import cn.com.zhangaiyu.dagger.linkup.model.Position;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 路径绘制器
 * 负责绘制连接两个格子的路径
 */
public class PathPainter {
    private final int cellSize;
    private final int padding;

    private List<Path> pathsToDraw;
    private Color pathColor;
    private boolean animating;

    public PathPainter(int cellSize, int padding) {
        this.cellSize = cellSize;
        this.padding = padding;
        this.pathsToDraw = new ArrayList<>();
        this.pathColor = new Color(0, 200, 0);
        this.animating = false;
    }

    /**
     * 添加要绘制的路径
     */
    public void addPath(Path path) {
        pathsToDraw.add(path);
    }

    /**
     * 设置要绘制的路径列表
     */
    public void setPaths(List<Path> paths) {
        this.pathsToDraw = new ArrayList<>(paths);
    }

    /**
     * 清除所有路径
     */
    public void clearPaths() {
        pathsToDraw.clear();
    }

    /**
     * 设置路径颜色
     */
    public void setPathColor(Color color) {
        this.pathColor = color;
    }

    /**
     * 设置动画状态
     */
    public void setAnimating(boolean animating) {
        this.animating = animating;
    }

    /**
     * 判断是否正在动画
     */
    public boolean isAnimating() {
        return animating;
    }

    /**
     * 绘制所有路径
     */
    public void paintPaths(Graphics2D g) {
        if (pathsToDraw.isEmpty()) {
            return;
        }

        // 保存原始设置
        Stroke originalStroke = g.getStroke();
        Color originalColor = g.getColor();

        // 设置路径样式
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(pathColor);

        // 设置抗锯齿
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (Path path : pathsToDraw) {
            drawPath(g, path);
        }

        // 恢复原始设置
        g.setStroke(originalStroke);
        g.setColor(originalColor);
    }

    /**
     * 绘制单条路径
     */
    private void drawPath(Graphics2D g, Path path) {
        List<Position> points = path.getPoints();
        if (points.size() < 2) {
            return;
        }

        // 获取单元格中心点坐标
        int[] xPoints = new int[points.size()];
        int[] yPoints = new int[points.size()];

        for (int i = 0; i < points.size(); i++) {
            Position pos = points.get(i);
            xPoints[i] = getCenterX(pos);
            yPoints[i] = getCenterY(pos);
        }

        // 绘制路径线
        for (int i = 0; i < points.size() - 1; i++) {
            g.drawLine(xPoints[i], yPoints[i], xPoints[i + 1], yPoints[i + 1]);
        }

        // 在拐点处绘制圆点
        g.setColor(Color.YELLOW);
        for (int i = 1; i < points.size() - 1; i++) {
            g.fillOval(xPoints[i] - 5, yPoints[i] - 5, 10, 10);
        }

        // 起点和终点绘制特殊标记
        g.setColor(Color.GREEN);
        g.fillOval(xPoints[0] - 6, yPoints[0] - 6, 12, 12);
        g.fillOval(xPoints[points.size() - 1] - 6, yPoints[points.size() - 1] - 6, 12, 12);
    }

    /**
     * 获取单元格中心的X坐标
     */
    private int getCenterX(Position pos) {
        return padding + pos.col() * cellSize + cellSize / 2;
    }

    /**
     * 获取单元格中心的Y坐标
     */
    private int getCenterY(Position pos) {
        return padding + pos.row() * cellSize + cellSize / 2;
    }
}
