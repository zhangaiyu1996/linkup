package cn.com.zhangaiyu.dagger.linkup.algorithm;

import cn.com.zhangaiyu.dagger.linkup.model.GameBoard;
import cn.com.zhangaiyu.dagger.linkup.model.Path;
import cn.com.zhangaiyu.dagger.linkup.model.Position;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 连线算法实现
 * 判断两个相同图案的格子是否可以通过最多2个拐点的路径连接
 * <p>
 * 算法思路：
 * 1. 直接连接（0拐点）：两点在同一直线上，中间无障碍
 * 2. 一个拐点（L型）：通过一个拐点连接
 * 3. 两个拐点（Z/U型）：从起点沿某方向延伸，再转向到达终点
 */
public class LinkAlgorithm implements PathFinder {
    private static final Logger logger = LoggerFactory.getLogger(LinkAlgorithm.class);

    @Override
    public Path findPath(GameBoard board, Position start, Position end) {
        // 起点和终点相同，无效
        if (start.equals(end)) {
            return Path.empty();
        }

        // 尝试0拐点（直接连接）
        Path path = tryDirectConnect(board, start, end);
        if (path.isValid()) {
            logger.debug("找到直接连接路径: {}", path);
            return path;
        }

        // 尝试1拐点（L型连接）
        path = tryOneCornerConnect(board, start, end);
        if (path.isValid()) {
            logger.debug("找到1拐点连接路径: {}", path);
            return path;
        }

        // 尝试2拐点（Z/U型连接）
        path = tryTwoCornerConnect(board, start, end);
        if (path.isValid()) {
            logger.debug("找到2拐点连接路径: {}", path);
            return path;
        }

        logger.debug("未找到有效连接路径: {} -> {}", start, end);
        return Path.empty();
    }

    /**
     * 尝试直接连接（0拐点）
     */
    private Path tryDirectConnect(GameBoard board, Position start, Position end) {
        // 同一行
        if (start.sameRow(end)) {
            if (canConnectHorizontal(board, start, end)) {
                return createDirectPath(start, end);
            }
        }

        // 同一列
        if (start.sameCol(end)) {
            if (canConnectVertical(board, start, end)) {
                return createDirectPath(start, end);
            }
        }

        return Path.empty();
    }

    /**
     * 尝试1拐点连接（L型）
     */
    private Path tryOneCornerConnect(GameBoard board, Position start, Position end) {
        // 尝试两个可能的拐点位置
        // 拐点1: (start.row, end.col)
        Position corner1 = new Position(start.row(), end.col());
        if (canUseCorner(board, start, corner1, end)) {
            return createOneCornerPath(start, corner1, end);
        }

        // 拐点2: (end.row, start.col)
        Position corner2 = new Position(end.row(), start.col());
        if (canUseCorner(board, start, corner2, end)) {
            return createOneCornerPath(start, corner2, end);
        }

        return Path.empty();
    }

    /**
     * 尝试2拐点连接（Z/U型）
     * 思路：从起点向四个方向延伸到边界，对于每个延伸点，再尝试用1拐点连接到终点
     */
    private Path tryTwoCornerConnect(GameBoard board, Position start, Position end) {
        // 向上延伸
        Path path = tryExtendAndConnect(board, start, end, -1, 0);
        if (path.isValid()) return path;

        // 向下延伸
        path = tryExtendAndConnect(board, start, end, 1, 0);
        if (path.isValid()) return path;

        // 向左延伸
        path = tryExtendAndConnect(board, start, end, 0, -1);
        if (path.isValid()) return path;

        // 向右延伸
        path = tryExtendAndConnect(board, start, end, 0, 1);
        if (path.isValid()) return path;

        return Path.empty();
    }

    /**
     * 从起点沿某方向延伸，尝试找到可以通过2拐点连接到终点的路径
     */
    private Path tryExtendAndConnect(GameBoard board, Position start, Position end,
                                     int rowDir, int colDir) {
        // 从起点开始沿指定方向延伸
        int currentRow = start.row() + rowDir;
        int currentCol = start.col() + colDir;

        // 一直延伸到边界或障碍物
        while (board.isEmptyAt(currentRow, currentCol)) {
            Position intermediate = new Position(currentRow, currentCol);

            // 尝试从中间点用1拐点连接到终点
            Path path = tryOneCornerFromIntermediate(board, start, intermediate, end);
            if (path.isValid()) {
                return path;
            }

            currentRow += rowDir;
            currentCol += colDir;
        }

        return Path.empty();
    }

    /**
     * 从中间点尝试1拐点连接到终点
     * 注意：中间点到拐点必须也是直通的
     */
    private Path tryOneCornerFromIntermediate(GameBoard board, Position start,
                                              Position intermediate, Position end) {
        // 尝试两个可能的拐点位置
        // 拐点1: (intermediate.row, end.col)
        Position corner1 = new Position(intermediate.row(), end.col());
        if (canUseCornerForIntermediate(board, intermediate, corner1, end)) {
            return createTwoCornerPath(start, intermediate, corner1, end);
        }

        // 拐点2: (end.row, intermediate.col)
        Position corner2 = new Position(end.row(), intermediate.col());
        if (canUseCornerForIntermediate(board, intermediate, corner2, end)) {
            return createTwoCornerPath(start, intermediate, corner2, end);
        }

        return Path.empty();
    }

    /**
     * 判断是否可以通过拐点连接起点和终点（用于1拐点）
     */
    private boolean canUseCorner(GameBoard board, Position start, Position corner, Position end) {
        // 拐点必须是空的
        if (!board.isEmptyAt(corner)) {
            return false;
        }

        // 起点到拐点必须直通
        boolean canReachCorner = (start.sameRow(corner) && canConnectHorizontal(board, start, corner)) ||
                (start.sameCol(corner) && canConnectVertical(board, start, corner));

        if (!canReachCorner) {
            return false;
        }

        // 拐点到终点必须直通
        return (corner.sameRow(end) && canConnectHorizontal(board, corner, end)) ||
                (corner.sameCol(end) && canConnectVertical(board, corner, end));
    }

    /**
     * 判断是否可以通过拐点连接中间点和终点（用于2拐点）
     */
    private boolean canUseCornerForIntermediate(GameBoard board, Position intermediate,
                                                Position corner, Position end) {
        // 拐点必须是空的（或者是终点本身）
        if (!board.isEmptyAt(corner) && !corner.equals(end)) {
            return false;
        }

        // 中间点到拐点必须直通
        boolean canReachCorner = (intermediate.sameRow(corner) &&
                canConnectHorizontalExcludingEnd(board, intermediate, corner)) ||
                (intermediate.sameCol(corner) &&
                        canConnectVerticalExcludingEnd(board, intermediate, corner));

        if (!canReachCorner) {
            return false;
        }

        // 拐点到终点必须直通
        return (corner.sameRow(end) && canConnectHorizontalExcludingEnd(board, corner, end)) ||
                (corner.sameCol(end) && canConnectVerticalExcludingEnd(board, corner, end));
    }

    /**
     * 判断水平方向是否可连接
     */
    private boolean canConnectHorizontal(GameBoard board, Position start, Position end) {
        int row = start.row();
        int minCol = Math.min(start.col(), end.col());
        int maxCol = Math.max(start.col(), end.col());

        for (int col = minCol + 1; col < maxCol; col++) {
            if (!board.isEmptyAt(row, col)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断水平方向是否可连接（不包括端点检查，用于2拐点路径）
     */
    private boolean canConnectHorizontalExcludingEnd(GameBoard board, Position start, Position end) {
        int row = start.row();
        int minCol = Math.min(start.col(), end.col());
        int maxCol = Math.max(start.col(), end.col());

        for (int col = minCol + 1; col < maxCol; col++) {
            if (!board.isEmptyAt(row, col)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断垂直方向是否可连接
     */
    private boolean canConnectVertical(GameBoard board, Position start, Position end) {
        int col = start.col();
        int minRow = Math.min(start.row(), end.row());
        int maxRow = Math.max(start.row(), end.row());

        for (int row = minRow + 1; row < maxRow; row++) {
            if (!board.isEmptyAt(row, col)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断垂直方向是否可连接（不包括端点检查）
     */
    private boolean canConnectVerticalExcludingEnd(GameBoard board, Position start, Position end) {
        int col = start.col();
        int minRow = Math.min(start.row(), end.row());
        int maxRow = Math.max(start.row(), end.row());

        for (int row = minRow + 1; row < maxRow; row++) {
            if (!board.isEmptyAt(row, col)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 创建直接连接路径
     */
    private Path createDirectPath(Position start, Position end) {
        List<Position> points = new ArrayList<>();
        points.add(start);
        points.add(end);
        return new Path(points);
    }

    /**
     * 创建1拐点路径
     */
    private Path createOneCornerPath(Position start, Position corner, Position end) {
        List<Position> points = new ArrayList<>();
        points.add(start);
        points.add(corner);
        points.add(end);
        return new Path(points);
    }

    /**
     * 创建2拐点路径
     */
    private Path createTwoCornerPath(Position start, Position intermediate,
                                     Position corner, Position end) {
        List<Position> points = new ArrayList<>();
        points.add(start);
        points.add(intermediate);
        points.add(corner);
        points.add(end);
        return new Path(points);
    }
}
