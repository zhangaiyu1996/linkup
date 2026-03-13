package cn.com.zhangaiyu.dagger.linkup.view;

import cn.com.zhangaiyu.dagger.linkup.model.Cell;
import cn.com.zhangaiyu.dagger.linkup.model.GameBoard;
import cn.com.zhangaiyu.dagger.linkup.model.Path;
import cn.com.zhangaiyu.dagger.linkup.model.Position;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * 游戏面板视图
 * 显示游戏网格和处理用户点击
 */
public class BoardPanel extends JPanel {
    private static final int DEFAULT_CELL_SIZE = 50;
    private static final int DEFAULT_PADDING = 20;

    private GameBoard board;
    private final int cellSize;
    private final int padding;
    private final CellRenderer cellRenderer;
    private final PathPainter pathPainter;

    private BiConsumer<Integer, Integer> onCellClick;
    private List<Path> currentPaths;

    public BoardPanel() {
        this(DEFAULT_CELL_SIZE, DEFAULT_PADDING);
    }

    public BoardPanel(int cellSize, int padding) {
        this.cellSize = cellSize;
        this.padding = padding;
        this.cellRenderer = new CellRenderer(cellSize);
        this.pathPainter = new PathPainter(cellSize, padding);
        this.currentPaths = new ArrayList<>();

        setBackground(new Color(220, 230, 240));
        setLayout(null);

        // 添加鼠标点击监听器
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    /**
     * 设置游戏面板数据
     */
    public void setGameBoard(GameBoard board) {
        this.board = board;
        updateSize();
        repaint();
    }

    /**
     * 设置单元格点击回调
     */
    public void setOnCellClick(BiConsumer<Integer, Integer> callback) {
        this.onCellClick = callback;
    }

    /**
     * 显示连接路径
     */
    public void showPath(Path path) {
        currentPaths.clear();
        if (path != null && path.isValid()) {
            currentPaths.add(path);
            pathPainter.addPath(path);
        }
        repaint();

        // 延迟后清除路径
        if (!currentPaths.isEmpty()) {
            Timer timer = new Timer(300, e -> {
                currentPaths.clear();
                pathPainter.clearPaths();
                repaint();
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    /**
     * 清除所有显示的路径
     */
    public void clearPaths() {
        currentPaths.clear();
        pathPainter.clearPaths();
        repaint();
    }

    /**
     * 更新面板大小
     */
    private void updateSize() {
        if (board != null) {
            int width = board.getCols() * cellSize + padding * 2;
            int height = board.getRows() * cellSize + padding * 2;
            setPreferredSize(new Dimension(width, height));
            revalidate();
        }
    }

    /**
     * 处理鼠标点击
     */
    private void handleMouseClick(int x, int y) {
        if (board == null || onCellClick == null) {
            return;
        }

        Position cellPos = getCellPosition(x, y);
        if (cellPos != null && board.isValidPosition(cellPos)) {
            Cell cell = board.getCell(cellPos);
            if (cell != null && !cell.isEmpty()) {
                onCellClick.accept(cellPos.row(), cellPos.col());
            }
        }
    }

    /**
     * 根据鼠标坐标获取单元格位置
     */
    private Position getCellPosition(int x, int y) {
        int col = (x - padding) / cellSize;
        int row = (y - padding) / cellSize;

        if (row >= 0 && col >= 0 && board != null &&
                row < board.getRows() && col < board.getCols()) {
            return new Position(row, col);
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (board == null) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g;

        // 绘制所有单元格
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Cell cell = board.getCell(row, col);
                int x = padding + col * cellSize;
                int y = padding + row * cellSize;
                cellRenderer.render(g2d, cell, x, y);
            }
        }

        // 绘制连接路径
        pathPainter.paintPaths(g2d);
    }

    /**
     * 获取单元格大小
     */
    public int getCellSize() {
        return cellSize;
    }

    /**
     * 获取内边距
     */
    public int getPadding() {
        return padding;
    }
}
