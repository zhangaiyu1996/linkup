package cn.com.zhangaiyu.dagger.linkup.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 游戏面板模型
 * 管理所有格子的数据
 */
public class GameBoard {
    private static final Logger logger = LoggerFactory.getLogger(GameBoard.class);

    private final int rows;
    private final int cols;
    private final Cell[][] cells;
    private int remainingPairs;

    /**
     * 创建游戏面板
     */
    public GameBoard(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.cells = new Cell[rows][cols];
        this.remainingPairs = 0;

        // 初始化所有格子
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                cells[row][col] = new Cell(new Position(row, col), null);
            }
        }

        logger.debug("创建游戏面板: {}行 x {}列", rows, cols);
    }

    /**
     * 获取行数
     */
    public int getRows() {
        return rows;
    }

    /**
     * 获取列数
     */
    public int getCols() {
        return cols;
    }

    /**
     * 获取指定位置的单元格
     */
    public Cell getCell(int row, int col) {
        if (isValidPosition(row, col)) {
            return cells[row][col];
        }
        return null;
    }

    /**
     * 获取指定位置的单元格
     */
    public Cell getCell(Position position) {
        return getCell(position.row(), position.col());
    }

    /**
     * 判断位置是否有效
     */
    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    /**
     * 判断位置是否有效
     */
    public boolean isValidPosition(Position position) {
        return isValidPosition(position.row(), position.col());
    }

    /**
     * 判断位置是否为空（可以通行）
     * 包括：超出边界的区域、已消除的格子
     */
    public boolean isEmptyAt(int row, int col) {
        // 超出边界的位置认为是空的（可以通行）
        if (!isValidPosition(row, col)) {
            return true;
        }
        return cells[row][col].isEmpty();
    }

    /**
     * 判断位置是否为空
     */
    public boolean isEmptyAt(Position position) {
        return isEmptyAt(position.row(), position.col());
    }

    /**
     * 设置单元格的图案
     */
    public void setPattern(int row, int col, Pattern pattern) {
        if (isValidPosition(row, col)) {
            cells[row][col].setPatternAndReset(pattern);
        }
    }

    /**
     * 获取所有未消除的单元格
     */
    public List<Cell> getActiveCells() {
        List<Cell> activeCells = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (!cells[row][col].isEmpty()) {
                    activeCells.add(cells[row][col]);
                }
            }
        }
        return activeCells;
    }

    /**
     * 消除两个匹配的单元格
     */
    public void removePair(Position pos1, Position pos2) {
        Cell cell1 = getCell(pos1);
        Cell cell2 = getCell(pos2);

        if (cell1 != null && cell2 != null) {
            cell1.remove();
            cell2.remove();
            remainingPairs--;
            logger.debug("消除配对: {} 和 {}, 剩余配对数: {}", pos1, pos2, remainingPairs);
        }
    }

    /**
     * 设置剩余配对数
     */
    public void setRemainingPairs(int pairs) {
        this.remainingPairs = pairs;
    }

    /**
     * 获取剩余配对数
     */
    public int getRemainingPairs() {
        return remainingPairs;
    }

    /**
     * 判断是否已完成
     */
    public boolean isCompleted() {
        return remainingPairs <= 0;
    }

    /**
     * 清除所有选中状态
     */
    public void clearSelections() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                cells[row][col].setSelected(false);
            }
        }
    }

    /**
     * 获取选中的单元格
     */
    public List<Cell> getSelectedCells() {
        List<Cell> selected = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (cells[row][col].isSelected() && !cells[row][col].isEmpty()) {
                    selected.add(cells[row][col]);
                }
            }
        }
        return selected;
    }

    /**
     * 重置面板
     */
    public void reset() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                cells[row][col].reset();
            }
        }
        remainingPairs = 0;
    }
}
