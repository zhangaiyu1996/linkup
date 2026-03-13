package cn.com.zhangaiyu.dagger.linkup.model;

/**
 * 单元格类，表示游戏面板上的一个格子
 */
public class Cell {
    private final Position position;
    private Pattern pattern;
    private boolean removed;
    private boolean selected;

    /**
     * 创建一个新的单元格
     */
    public Cell(Position position, Pattern pattern) {
        this.position = position;
        this.pattern = pattern;
        this.removed = false;
        this.selected = false;
    }

    /**
     * 获取位置
     */
    public Position getPosition() {
        return position;
    }

    /**
     * 获取行号
     */
    public int getRow() {
        return position.row();
    }

    /**
     * 获取列号
     */
    public int getCol() {
        return position.col();
    }

    /**
     * 获取图案
     */
    public Pattern getPattern() {
        return pattern;
    }

    /**
     * 设置图案
     */
    public void setPattern(Pattern pattern) {
        this.pattern = pattern;
    }

    /**
     * 设置图案并重置状态
     */
    public void setPatternAndReset(Pattern pattern) {
        this.pattern = pattern;
        this.removed = false;
        this.selected = false;
    }

    /**
     * 判断是否已被消除
     */
    public boolean isRemoved() {
        return removed;
    }

    /**
     * 标记为已消除
     */
    public void remove() {
        this.removed = true;
        this.selected = false;
    }

    /**
     * 判断是否被选中
     */
    public boolean isSelected() {
        return selected;
    }

    /**
     * 设置选中状态
     */
    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    /**
     * 判断是否为空格子（无图案或已消除）
     */
    public boolean isEmpty() {
        return pattern == null || removed;
    }

    /**
     * 重置单元格状态
     */
    public void reset() {
        this.pattern = null;
        this.removed = false;
        this.selected = false;
    }
}
