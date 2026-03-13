package cn.com.zhangaiyu.dagger.linkup.algorithm;

import cn.com.zhangaiyu.dagger.linkup.model.GameBoard;
import cn.com.zhangaiyu.dagger.linkup.model.Pattern;
import cn.com.zhangaiyu.dagger.linkup.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 面板生成器测试类
 */
class BoardGeneratorTest {

    private BoardGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new BoardGenerator(12345); // 使用固定种子以便测试
    }

    @Test
    @DisplayName("测试生成面板 - 基本验证")
    void testGenerateBasicBoard() {
        int rows = 6;
        int cols = 8;
        int patternNum = 8;

        GameBoard board = generator.generate(rows, cols, patternNum);

        assertEquals(rows, board.getRows(), "行数应该正确");
        assertEquals(cols, board.getCols(), "列数应该正确");
        assertEquals(rows * cols / 2, board.getRemainingPairs(), "配对数应该正确");
    }

    @Test
    @DisplayName("测试生成面板 - 图案成对")
    void testGeneratePatternPairs() {
        int rows = 4;
        int cols = 6;
        int patternNum = 6;

        GameBoard board = generator.generate(rows, cols, patternNum);

        // 统计每种图案的数量
        Map<Pattern, Integer> patternCount = new HashMap<>();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Pattern pattern = board.getCell(row, col).getPattern();
                if (pattern != null) {
                    patternCount.merge(pattern, 1, Integer::sum);
                }
            }
        }

        // 验证每种图案都是成对的
        for (int count : patternCount.values()) {
            assertEquals(0, count % 2, "每种图案的数量应该是偶数（成对）");
        }
    }

    @Test
    @DisplayName("测试生成面板 - 使用图案数量")
    void testGeneratePatternCount() {
        int rows = 4;
        int cols = 6;
        int patternNum = 4;

        GameBoard board = generator.generate(rows, cols, patternNum);

        // 统计使用的图案种类
        int usedPatterns = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (board.getCell(row, col).getPattern() != null) {
                    usedPatterns++;
                }
            }
        }

        assertEquals(rows * cols, usedPatterns, "所有格子都应该有图案");
    }

    @Test
    @DisplayName("测试生成面板 - 奇数格子数应抛出异常")
    void testGenerateOddCellsShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> {
            generator.generate(3, 3, 3); // 3 * 3 = 9 (奇数)
        });
    }

    @Test
    @DisplayName("测试hasValidPair - 应该存在可消除对")
    void testHasValidPair() {
        int rows = 4;
        int cols = 4;
        int patternNum = 4;

        GameBoard board = generator.generate(rows, cols, patternNum);

        // 新生成的面板应该存在可消除的对
        assertTrue(generator.hasValidPair(board), "新生成的面板应该存在可消除的对");
    }

    @Test
    @DisplayName("测试findValidPair - 应该找到可消除对")
    void testFindValidPair() {
        int rows = 4;
        int cols = 4;
        int patternNum = 4;

        GameBoard board = generator.generate(rows, cols, patternNum);

        Position[] pair = generator.findValidPair(board);

        assertNotNull(pair, "应该能找到一对可消除的位置");
        assertEquals(2, pair.length, "应该返回两个位置");
        assertNotEquals(pair[0], pair[1], "两个位置应该不同");

        // 验证这对位置的图案相同
        Pattern p1 = board.getCell(pair[0]).getPattern();
        Pattern p2 = board.getCell(pair[1]).getPattern();
        assertEquals(p1, p2, "找到的配对应该是相同图案");
    }

    @Test
    @DisplayName("测试reshuffle - 保留图案数量")
    void testReshufflePreservesCount() {
        int rows = 4;
        int cols = 4;
        int patternNum = 4;

        GameBoard board = generator.generate(rows, cols, patternNum);

        // 统计原图案
        int originalCount = countActiveCells(board);

        // 洗牌
        GameBoard reshuffled = generator.reshuffle(board);

        // 统计洗牌后的图案
        int reshuffledCount = countActiveCells(reshuffled);

        assertEquals(originalCount, reshuffledCount, "洗牌后应该保留相同数量的图案");
    }

    @Test
    @DisplayName("测试reshuffle - 改变图案位置")
    void testReshuffleChangesPositions() {
        int rows = 4;
        int cols = 4;
        int patternNum = 4;

        GameBoard board = generator.generate(rows, cols, patternNum);

        // 记录原来的图案分布
        Pattern[][] originalPatterns = new Pattern[rows][cols];
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                originalPatterns[row][col] = board.getCell(row, col).getPattern();
            }
        }

        // 洗牌
        GameBoard reshuffled = generator.reshuffle(board);

        // 检查是否有变化（很小的概率完全相同）
        boolean changed = false;
        for (int row = 0; row < rows && !changed; row++) {
            for (int col = 0; col < cols && !changed; col++) {
                if (originalPatterns[row][col] != reshuffled.getCell(row, col).getPattern()) {
                    changed = true;
                }
            }
        }

        assertTrue(changed, "洗牌后图案位置应该发生变化");
    }

    @Test
    @DisplayName("测试洗牌后的面板仍然有解")
    void testReshuffledBoardHasSolution() {
        int rows = 4;
        int cols = 4;
        int patternNum = 4;

        GameBoard board = generator.generate(rows, cols, patternNum);
        GameBoard reshuffled = generator.reshuffle(board);

        assertTrue(generator.hasValidPair(reshuffled), "洗牌后的面板应该仍然有解");
    }

    /**
     * 计算活跃单元格数量
     */
    private int countActiveCells(GameBoard board) {
        int count = 0;
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                if (!board.isEmptyAt(row, col)) {
                    count++;
                }
            }
        }
        return count;
    }
}
