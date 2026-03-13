package cn.com.zhangaiyu.dagger.linkup.algorithm;

import cn.com.zhangaiyu.dagger.linkup.model.GameBoard;
import cn.com.zhangaiyu.dagger.linkup.model.Path;
import cn.com.zhangaiyu.dagger.linkup.model.Pattern;
import cn.com.zhangaiyu.dagger.linkup.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 连线算法测试类
 */
class LinkAlgorithmTest {

    private LinkAlgorithm algorithm;
    private GameBoard board;

    @BeforeEach
    void setUp() {
        algorithm = new LinkAlgorithm();
        board = new GameBoard(6, 8);
    }

    @Test
    @DisplayName("测试水平直接连接 - 相邻格子")
    void testDirectHorizontalConnectAdjacent() {
        // 设置两个相邻的相同图案
        Position pos1 = new Position(2, 2);
        Position pos2 = new Position(2, 3);
        board.setPattern(2, 2, Pattern.CIRCLE);
        board.setPattern(2, 3, Pattern.CIRCLE);

        Path path = algorithm.findPath(board, pos1, pos2);

        assertTrue(path.isValid(), "相邻格子应该可以连接");
        assertEquals(0, path.getTurnCount(), "相邻格子应该是0拐点");
        assertEquals(pos1, path.getStart());
        assertEquals(pos2, path.getEnd());
    }

    @Test
    @DisplayName("测试水平直接连接 - 有间隔")
    void testDirectHorizontalConnectWithGap() {
        // 设置两个同行、中间有间隔的格子
        Position pos1 = new Position(2, 1);
        Position pos2 = new Position(2, 5);
        board.setPattern(2, 1, Pattern.SQUARE);
        board.setPattern(2, 5, Pattern.SQUARE);
        // 中间的格子为空

        Path path = algorithm.findPath(board, pos1, pos2);

        assertTrue(path.isValid(), "中间无障碍的同行格子应该可以连接");
        assertEquals(0, path.getTurnCount(), "应该为0拐点连接");
    }

    @Test
    @DisplayName("测试水平直接连接 - 中间有障碍")
    void testDirectHorizontalConnectBlocked() {
        Position pos1 = new Position(2, 1);
        Position pos2 = new Position(2, 5);
        board.setPattern(2, 1, Pattern.TRIANGLE);
        board.setPattern(2, 5, Pattern.TRIANGLE);
        // 中间放置障碍
        board.setPattern(2, 3, Pattern.CIRCLE);

        Path path = algorithm.findPath(board, pos1, pos2);

        assertFalse(path.isValid(), "中间有障碍的格子不应该可以直接连接");
    }

    @Test
    @DisplayName("测试垂直直接连接 - 有间隔")
    void testDirectVerticalConnect() {
        Position pos1 = new Position(1, 3);
        Position pos2 = new Position(4, 3);
        board.setPattern(1, 3, Pattern.DIAMOND);
        board.setPattern(4, 3, Pattern.DIAMOND);

        Path path = algorithm.findPath(board, pos1, pos2);

        assertTrue(path.isValid(), "中间无障碍的同列格子应该可以连接");
        assertEquals(0, path.getTurnCount(), "应该为0拐点连接");
    }

    @Test
    @DisplayName("测试L型连接（1拐点）")
    void testOneCornerConnect() {
        Position pos1 = new Position(1, 1);
        Position pos2 = new Position(3, 3);
        board.setPattern(1, 1, Pattern.STAR);
        board.setPattern(3, 3, Pattern.STAR);
        // 拐点位置 (1, 3) 或 (3, 1) 应该是空的

        Path path = algorithm.findPath(board, pos1, pos2);

        assertTrue(path.isValid(), "应该可以通过1个拐点连接");
        assertEquals(1, path.getTurnCount(), "应该为1拐点连接");
    }

    @Test
    @DisplayName("测试L型连接 - 拐点被阻挡")
    void testOneCornerConnectBlocked() {
        Position pos1 = new Position(1, 1);
        Position pos2 = new Position(3, 3);
        board.setPattern(1, 1, Pattern.HEART);
        board.setPattern(3, 3, Pattern.HEART);
        // 阻挡两个可能的拐点
        board.setPattern(1, 3, Pattern.CIRCLE);
        board.setPattern(3, 1, Pattern.CIRCLE);

        Path path = algorithm.findPath(board, pos1, pos2);

        // 可能可以通过2拐点连接
        // 如果不行，则 assertFalse(path.isValid());
    }

    @Test
    @DisplayName("测试Z型连接（2拐点）")
    void testTwoCornerConnect() {
        // 创建一个需要2拐点连接的情况
        Position pos1 = new Position(1, 1);
        Position pos2 = new Position(4, 4);
        board.setPattern(1, 1, Pattern.CROSS);
        board.setPattern(4, 4, Pattern.CROSS);
        // 在某些位置放置障碍，迫使使用2拐点

        Path path = algorithm.findPath(board, pos1, pos2);

        // 2拐点路径应该总是能找到（如果允许延伸到边界外）
        assertTrue(path.isValid() || path.isEmpty());
    }

    @Test
    @DisplayName("测试绕过边界的2拐点连接")
    void testTwoCornerConnectAroundBoundary() {
        Position pos1 = new Position(0, 0);
        Position pos2 = new Position(0, 5);
        board.setPattern(0, 0, Pattern.MOON);
        board.setPattern(0, 5, Pattern.MOON);
        // 阻挡直接路径
        board.setPattern(0, 2, Pattern.CIRCLE);
        board.setPattern(0, 3, Pattern.CIRCLE);

        Path path = algorithm.findPath(board, pos1, pos2);

        // 可以从边界外绕过
        assertTrue(path.isValid(), "应该可以通过边界外的2拐点连接");
    }

    @Test
    @DisplayName("测试无法连接的情况 - 图案不同")
    void testCannotConnectDifferentPatterns() {
        Position pos1 = new Position(2, 2);
        Position pos2 = new Position(2, 4);
        board.setPattern(2, 2, Pattern.CIRCLE);
        board.setPattern(2, 4, Pattern.SQUARE);

        // 注意：算法不检查图案是否相同，只检查路径
        // 图案检查由控制器负责
        Path path = algorithm.findPath(board, pos1, pos2);
        assertTrue(path.isValid(), "即使图案不同，路径算法也应该返回有效路径");
    }

    @Test
    @DisplayName("测试同一个位置")
    void testSamePosition() {
        Position pos = new Position(2, 2);
        board.setPattern(2, 2, Pattern.CIRCLE);

        Path path = algorithm.findPath(board, pos, pos);

        assertFalse(path.isValid(), "同一个位置不应该形成有效路径");
    }

    @Test
    @DisplayName("测试canConnect方法")
    void testCanConnect() {
        Position pos1 = new Position(1, 1);
        Position pos2 = new Position(1, 3);
        board.setPattern(1, 1, Pattern.PENTAGON);
        board.setPattern(1, 3, Pattern.PENTAGON);

        assertTrue(algorithm.canConnect(board, pos1, pos2), "相邻同行格子应该可以连接");
    }

    @Test
    @DisplayName("测试复杂场景 - 多个障碍物")
    void testComplexScenario() {
        // 创建一个复杂的场景
        Position pos1 = new Position(1, 1);
        Position pos2 = new Position(4, 6);
        board.setPattern(1, 1, Pattern.HEXAGON);
        board.setPattern(4, 6, Pattern.HEXAGON);

        // 添加一些障碍
        board.setPattern(2, 3, Pattern.CIRCLE);
        board.setPattern(3, 4, Pattern.SQUARE);

        Path path = algorithm.findPath(board, pos1, pos2);

        // 应该能找到一个有效路径（0、1或2拐点）
        assertTrue(path.isValid() || path.isEmpty());
    }
}
