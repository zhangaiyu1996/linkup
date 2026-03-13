package cn.com.zhangaiyu.dagger.linkup.model;

/**
 * 位置坐标类，表示游戏面板上的一个位置
 */
public record Position(int row, int col) {

    /**
     * 判断两个位置是否在同一行
     */
    public boolean sameRow(Position other) {
        return this.row == other.row;
    }

    /**
     * 判断两个位置是否在同一列
     */
    public boolean sameCol(Position other) {
        return this.col == other.col;
    }

    /**
     * 获取相邻的上方的位置
     */
    public Position up() {
        return new Position(row - 1, col);
    }

    /**
     * 获取相邻的下方的位置
     */
    public Position down() {
        return new Position(row + 1, col);
    }

    /**
     * 获取相邻的左边的位置
     */
    public Position left() {
        return new Position(row, col - 1);
    }

    /**
     * 获取相邻的右边的位置
     */
    public Position right() {
        return new Position(row, col + 1);
    }

    /**
     * 计算到另一个位置的曼哈顿距离
     */
    public int manhattanDistance(Position other) {
        return Math.abs(this.row - other.row) + Math.abs(this.col - other.col);
    }

    @Override
    public String toString() {
        return "(" + row + ", " + col + ")";
    }
}
