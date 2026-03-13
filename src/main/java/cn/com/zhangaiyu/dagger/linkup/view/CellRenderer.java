package cn.com.zhangaiyu.dagger.linkup.view;

import cn.com.zhangaiyu.dagger.linkup.model.Cell;
import cn.com.zhangaiyu.dagger.linkup.model.Pattern;

import java.awt.*;

/**
 * 单元格渲染器
 * 负责绘制单个单元格
 */
public class CellRenderer {
    private final int cellSize;
    private final int margin;

    public CellRenderer(int cellSize) {
        this.cellSize = cellSize;
        this.margin = 4;
    }

    /**
     * 渲染单元格
     */
    public void render(Graphics2D g, Cell cell, int x, int y) {
        // 设置抗锯齿
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (cell.isRemoved()) {
            // 已消除的格子，绘制背景
            drawEmptyCell(g, x, y);
        } else {
            // 绘制有图案的格子
            drawPatternCell(g, cell, x, y);
        }
    }

    /**
     * 绘制空格子
     */
    private void drawEmptyCell(Graphics2D g, int x, int y) {
        // 绘制淡色背景
        g.setColor(new Color(240, 240, 240));
        g.fillRect(x, y, cellSize, cellSize);

        // 绘制边框
        g.setColor(new Color(200, 200, 200));
        g.drawRect(x, y, cellSize, cellSize);
    }

    /**
     * 绘制有图案的格子
     */
    private void drawPatternCell(Graphics2D g, Cell cell, int x, int y) {
        // 绘制背景
        if (cell.isSelected()) {
            // 选中状态：高亮背景
            g.setColor(new Color(255, 255, 150));
            g.fillRect(x, y, cellSize, cellSize);
            g.setColor(new Color(255, 200, 0));
            g.drawRect(x + 1, y + 1, cellSize - 3, cellSize - 3);
            g.drawRect(x, y, cellSize, cellSize);
        } else {
            // 正常状态
            g.setColor(Color.WHITE);
            g.fillRect(x, y, cellSize, cellSize);
            g.setColor(new Color(180, 180, 180));
            g.drawRect(x, y, cellSize, cellSize);
        }

        // 绘制图案
        Pattern pattern = cell.getPattern();
        if (pattern != null) {
            drawPattern(g, pattern, x + margin, y + margin, cellSize - margin * 2);
        }
    }

    /**
     * 绘制图案
     */
    private void drawPattern(Graphics2D g, Pattern pattern, int x, int y, int size) {
        g.setColor(pattern.getColor());

        int centerX = x + size / 2;
        int centerY = y + size / 2;
        int shapeSize = size - 4;

        switch (pattern) {
            case CIRCLE:
                g.fillOval(x + 2, y + 2, shapeSize, shapeSize);
                break;

            case SQUARE:
                g.fillRect(x + 2, y + 2, shapeSize, shapeSize);
                break;

            case TRIANGLE:
                int[] xPoints = {centerX, x + 2, x + size - 2};
                int[] yPoints = {y + 2, y + size - 2, y + size - 2};
                g.fillPolygon(xPoints, yPoints, 3);
                break;

            case DIAMOND:
                int[] dxPoints = {centerX, x + size - 2, centerX, x + 2};
                int[] dyPoints = {y + 2, centerY, y + size - 2, centerY};
                g.fillPolygon(dxPoints, dyPoints, 4);
                break;

            case STAR:
                drawStar(g, centerX, centerY, shapeSize / 2);
                break;

            case HEART:
                drawHeart(g, centerX, centerY, shapeSize);
                break;

            case CROSS:
                int thickness = shapeSize / 3;
                g.fillRect(centerX - thickness / 2, y + 2, thickness, shapeSize);
                g.fillRect(x + 2, centerY - thickness / 2, shapeSize, thickness);
                break;

            case MOON:
                drawMoon(g, centerX, centerY, shapeSize);
                break;

            case PENTAGON:
                drawPolygon(g, centerX, centerY, shapeSize / 2, 5);
                break;

            case HEXAGON:
                drawPolygon(g, centerX, centerY, shapeSize / 2, 6);
                break;

            case ARROW:
                drawArrow(g, centerX, centerY, shapeSize);
                break;

            case BOLT:
                drawBolt(g, x + 2, y + 2, shapeSize);
                break;

            default:
                g.fillOval(x + 2, y + 2, shapeSize, shapeSize);
        }
    }

    /**
     * 绘制星形
     */
    private void drawStar(Graphics2D g, int cx, int cy, int radius) {
        int[] xPoints = new int[10];
        int[] yPoints = new int[10];

        for (int i = 0; i < 10; i++) {
            double angle = Math.PI / 2 + i * Math.PI / 5;
            int r = (i % 2 == 0) ? radius : radius / 2;
            xPoints[i] = (int) (cx + r * Math.cos(angle));
            yPoints[i] = (int) (cy + r * Math.sin(angle));
        }

        g.fillPolygon(xPoints, yPoints, 10);
    }

    /**
     * 绘制心形
     */
    private void drawHeart(Graphics2D g, int cx, int cy, int size) {
        int width = size / 2;
        int height = size * 2 / 3;

        g.fillOval(cx - width, cy - height / 2, width, height / 2);
        g.fillOval(cx, cy - height / 2, width, height / 2);

        int[] xPoints = {cx - width, cx, cx + width};
        int[] yPoints = {cy, cy + height / 2, cy};
        g.fillPolygon(xPoints, yPoints, 3);
    }

    /**
     * 绘制月牙
     */
    private void drawMoon(Graphics2D g, int cx, int cy, int size) {
        int radius = size / 2;
        g.fillArc(cx - radius, cy - radius, size, size, 60, 240);
        g.setColor(Color.WHITE);
        g.fillOval(cx - radius / 3, cy - radius, radius + radius / 2, size);
        g.setColor(g.getColor());
    }

    /**
     * 绘制正多边形
     */
    private void drawPolygon(Graphics2D g, int cx, int cy, int radius, int sides) {
        int[] xPoints = new int[sides];
        int[] yPoints = new int[sides];

        for (int i = 0; i < sides; i++) {
            double angle = Math.PI / 2 + i * 2 * Math.PI / sides;
            xPoints[i] = (int) (cx + radius * Math.cos(angle));
            yPoints[i] = (int) (cy + radius * Math.sin(angle));
        }

        g.fillPolygon(xPoints, yPoints, sides);
    }

    /**
     * 绘制箭头
     */
    private void drawArrow(Graphics2D g, int cx, int cy, int size) {
        int width = size / 3;
        int halfWidth = width / 2;

        int[] xPoints = {cx - halfWidth, cx - halfWidth, cx - width, cx, cx + width, cx + halfWidth, cx + halfWidth};
        int[] yPoints = {cy, cy - size / 3, cy - size / 3, cy - size / 2, cy - size / 3, cy - size / 3, cy};

        g.fillPolygon(xPoints, yPoints, 7);
        g.fillRect(cx - halfWidth, cy, width, size / 3);
    }

    /**
     * 绘制闪电
     */
    private void drawBolt(Graphics2D g, int x, int y, int size) {
        int[] xPoints = {x + size * 2 / 5, x + size / 5, x + size / 2, x + size * 2 / 5, x + size * 4 / 5, x + size / 2};
        int[] yPoints = {y, y + size * 2 / 5, y + size * 2 / 5, y + size, y + size * 2 / 5, y + size * 2 / 5};

        g.fillPolygon(xPoints, yPoints, 6);
    }
}
