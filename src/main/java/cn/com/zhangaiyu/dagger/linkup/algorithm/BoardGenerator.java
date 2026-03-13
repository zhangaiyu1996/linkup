package cn.com.zhangaiyu.dagger.linkup.algorithm;

import cn.com.zhangaiyu.dagger.linkup.model.GameBoard;
import cn.com.zhangaiyu.dagger.linkup.model.Pattern;
import cn.com.zhangaiyu.dagger.linkup.model.Position;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 游戏面板生成器
 * 负责生成成对的图案并随机分布到面板上
 */
public class BoardGenerator {
    private static final Logger logger = LoggerFactory.getLogger(BoardGenerator.class);

    private final Random random;
    private final PathFinder pathFinder;

    public BoardGenerator() {
        this.random = new Random();
        this.pathFinder = new LinkAlgorithm();
    }

    public BoardGenerator(long seed) {
        this.random = new Random(seed);
        this.pathFinder = new LinkAlgorithm();
    }

    /**
     * 生成游戏面板
     *
     * @param rows        行数
     * @param cols        列数
     * @param patternNum  使用的图案数量
     * @return 生成的游戏面板
     */
    public GameBoard generate(int rows, int cols, int patternNum) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("行数和列数必须大于0");
        }

        int totalCells = rows * cols;
        if (totalCells % 2 != 0) {
            throw new IllegalArgumentException("格子总数必须是偶数");
        }

        int pairs = totalCells / 2;
        if (patternNum > pairs) {
            patternNum = pairs;
        }
        if (patternNum > Pattern.getCount()) {
            patternNum = Pattern.getCount();
        }

        GameBoard board = new GameBoard(rows, cols);

        // 生成成对的图案列表
        List<Pattern> patterns = generatePatternPairs(pairs, patternNum);

        // 洗牌
        Collections.shuffle(patterns, random);

        // 放置到面板上
        int index = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                board.setPattern(row, col, patterns.get(index++));
            }
        }

        board.setRemainingPairs(pairs);

        logger.info("生成游戏面板: {}行 x {}列, 使用{}种图案, 共{}对",
                rows, cols, patternNum, pairs);

        return board;
    }

    /**
     * 生成成对的图案列表
     *
     * @param pairs       配对数量
     * @param patternNum  使用的图案种类数
     * @return 图案列表，每个图案出现两次
     */
    private List<Pattern> generatePatternPairs(int pairs, int patternNum) {
        List<Pattern> patterns = new ArrayList<>();

        // 计算每种图案应该出现多少次
        int baseCount = pairs / patternNum;
        int remainder = pairs % patternNum;

        // 分配图案
        int[] counts = new int[patternNum];
        for (int i = 0; i < patternNum; i++) {
            counts[i] = baseCount;
            if (i < remainder) {
                counts[i]++;
            }
        }

        // 生成图案列表（每种图案添加两次，形成配对）
        for (int i = 0; i < patternNum; i++) {
            Pattern pattern = Pattern.fromId(i);
            for (int j = 0; j < counts[i]; j++) {
                patterns.add(pattern);
                patterns.add(pattern); // 添加两次形成配对
            }
        }

        return patterns;
    }

    /**
     * 重新洗牌面板（保留现有图案，只改变位置）
     * 当没有可消除的配对时使用
     *
     * @param board  原始面板
     * @return 洗牌后的面板
     */
    public GameBoard reshuffle(GameBoard board) {
        int rows = board.getRows();
        int cols = board.getCols();

        // 收集所有未消除的图案
        List<Pattern> remainingPatterns = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (!board.isEmptyAt(row, col)) {
                    remainingPatterns.add(board.getCell(row, col).getPattern());
                }
            }
        }

        // 洗牌
        Collections.shuffle(remainingPatterns, random);

        // 创建新面板
        GameBoard newBoard = new GameBoard(rows, cols);
        int index = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (!board.isEmptyAt(row, col)) {
                    newBoard.setPattern(row, col, remainingPatterns.get(index++));
                }
            }
        }

        newBoard.setRemainingPairs(board.getRemainingPairs());

        logger.info("重新洗牌面板");
        return newBoard;
    }

    /**
     * 检查面板上是否存在可消除的配对
     *
     * @param board  游戏面板
     * @return 如果存在可消除的配对则返回true
     */
    public boolean hasValidPair(GameBoard board) {
        List<Position> activePositions = new ArrayList<>();

        // 收集所有未消除的位置
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                if (!board.isEmptyAt(row, col)) {
                    activePositions.add(new Position(row, col));
                }
            }
        }

        // 检查每对位置
        for (int i = 0; i < activePositions.size(); i++) {
            for (int j = i + 1; j < activePositions.size(); j++) {
                Position pos1 = activePositions.get(i);
                Position pos2 = activePositions.get(j);

                // 检查图案是否相同
                if (board.getCell(pos1).getPattern() == board.getCell(pos2).getPattern()) {
                    // 检查是否可连接
                    if (pathFinder.canConnect(board, pos1, pos2)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * 找到一对可消除的配对（用于提示功能）
     *
     * @param board  游戏面板
     * @return 可消除的配对位置数组，如果不存在则返回null
     */
    public Position[] findValidPair(GameBoard board) {
        List<Position> activePositions = new ArrayList<>();

        // 收集所有未消除的位置
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                if (!board.isEmptyAt(row, col)) {
                    activePositions.add(new Position(row, col));
                }
            }
        }

        // 检查每对位置
        for (int i = 0; i < activePositions.size(); i++) {
            for (int j = i + 1; j < activePositions.size(); j++) {
                Position pos1 = activePositions.get(i);
                Position pos2 = activePositions.get(j);

                // 检查图案是否相同
                if (board.getCell(pos1).getPattern() == board.getCell(pos2).getPattern()) {
                    // 检查是否可连接
                    if (pathFinder.canConnect(board, pos1, pos2)) {
                        return new Position[]{pos1, pos2};
                    }
                }
            }
        }

        return null;
    }
}
