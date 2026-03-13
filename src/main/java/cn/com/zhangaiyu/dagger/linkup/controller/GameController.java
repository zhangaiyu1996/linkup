package cn.com.zhangaiyu.dagger.linkup.controller;

import cn.com.zhangaiyu.dagger.linkup.algorithm.BoardGenerator;
import cn.com.zhangaiyu.dagger.linkup.algorithm.LinkAlgorithm;
import cn.com.zhangaiyu.dagger.linkup.algorithm.PathFinder;
import cn.com.zhangaiyu.dagger.linkup.model.*;
import cn.com.zhangaiyu.dagger.linkup.util.GameConfig;
import cn.com.zhangaiyu.dagger.linkup.view.GameFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 主游戏控制器
 * 协调模型和视图，处理游戏逻辑
 */
public class GameController {
    private static final Logger logger = LoggerFactory.getLogger(GameController.class);

    private final GameFrame view;
    private final BoardGenerator boardGenerator;
    private final PathFinder pathFinder;
    private final TimerController timerController;
    private final ScoreController scoreController;
    private final GameConfig config;

    private GameBoard board;
    private GameState gameState;
    private int currentLevel;
    private Position selectedPosition;

    public GameController(GameFrame view) {
        this.view = view;
        this.boardGenerator = new BoardGenerator();
        this.pathFinder = new LinkAlgorithm();
        this.timerController = new TimerController();
        this.scoreController = new ScoreController();
        this.config = GameConfig.getInstance();
        this.gameState = GameState.NOT_STARTED;
        this.currentLevel = 1;
        this.selectedPosition = null;

        initializeCallbacks();
    }

    /**
     * 初始化回调函数
     */
    private void initializeCallbacks() {
        // 设置单元格点击回调
        view.setOnCellClick(this::handleCellClick);

        // 设置菜单和按钮回调
        view.setOnNewGame(e -> startNewGame());
        view.setOnPause(e -> togglePause());
        view.setOnHint(e -> showHint());
        view.setOnReshuffle(e -> reshuffleBoard());

        // 设置计时器回调
        timerController.setOnTick(seconds -> {
            view.updateTime(seconds);

            // 检查超时
            if (config.getMaxTime() > 0 && seconds >= config.getMaxTime()) {
                handleTimeout();
            }
        });
    }

    /**
     * 处理单元格点击
     */
    private void handleCellClick(int row, int col) {
        if (gameState != GameState.PLAYING) {
            return;
        }

        Position clickedPosition = new Position(row, col);
        Cell clickedCell = board.getCell(clickedPosition);

        if (clickedCell == null || clickedCell.isEmpty()) {
            return;
        }

        logger.debug("点击单元格: ({}, {})", row, col);

        if (selectedPosition == null) {
            // 第一次选择
            selectCell(clickedPosition);
        } else if (selectedPosition.equals(clickedPosition)) {
            // 点击同一个格子，取消选择
            deselectCell();
        } else {
            // 第二次选择，尝试匹配
            tryMatch(selectedPosition, clickedPosition);
        }
    }

    /**
     * 选择单元格
     */
    private void selectCell(Position position) {
        Cell cell = board.getCell(position);
        if (cell != null) {
            cell.setSelected(true);
            selectedPosition = position;
            view.refreshBoard();
            logger.debug("选中单元格: {}", position);
        }
    }

    /**
     * 取消选择
     */
    private void deselectCell() {
        if (selectedPosition != null) {
            Cell cell = board.getCell(selectedPosition);
            if (cell != null) {
                cell.setSelected(false);
            }
            selectedPosition = null;
            view.refreshBoard();
        }
    }

    /**
     * 尝试匹配两个单元格
     */
    private void tryMatch(Position pos1, Position pos2) {
        Cell cell1 = board.getCell(pos1);
        Cell cell2 = board.getCell(pos2);

        // 检查图案是否相同
        if (cell1.getPattern() != cell2.getPattern()) {
            // 图案不同，取消选择并选择新的
            deselectCell();
            selectCell(pos2);
            logger.debug("图案不同，重新选择");
            return;
        }

        // 查找连接路径
        Path path = pathFinder.findPath(board, pos1, pos2);

        if (path.isValid()) {
            // 匹配成功
            handleSuccessfulMatch(pos1, pos2, path);
        } else {
            // 无法连接，取消选择并选择新的
            deselectCell();
            selectCell(pos2);
            logger.debug("无法连接，重新选择");
        }
    }

    /**
     * 处理成功匹配
     */
    private void handleSuccessfulMatch(Position pos1, Position pos2, Path path) {
        // 显示连接路径
        view.showPath(path);

        // 延迟后消除配对
        javax.swing.Timer timer = new javax.swing.Timer(300, e -> {
            // 消除配对
            board.removePair(pos1, pos2);

            // 计算得分
            int points = scoreController.addPairScore(timerController.getElapsedSeconds());
            view.updateScore(scoreController.getScore());

            // 更新剩余配对数
            view.updatePairs(board.getRemainingPairs());

            // 清除选择
            selectedPosition = null;

            // 刷新显示
            view.refreshBoard();

            logger.info("配对消除成功: {} -> {}, 得分: {}", pos1, pos2, points);

            // 检查游戏是否结束
            checkGameCompletion();
        });
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * 检查游戏是否完成
     */
    private void checkGameCompletion() {
        if (board.isCompleted()) {
            handleWin();
        } else if (!boardGenerator.hasValidPair(board)) {
            handleNoSolution();
        }
    }

    /**
     * 处理胜利
     */
    private void handleWin() {
        gameState = GameState.WON;
        timerController.stop();

        // 添加时间奖励
        int timeBonus = scoreController.addTimeBonus(
                config.getMaxTime() - timerController.getElapsedSeconds());
        view.updateScore(scoreController.getScore());

        view.updateStatus(GameState.WON);
        logger.info("游戏胜利！总分: {}", scoreController.getScore());

        // 显示胜利消息
        javax.swing.Timer timer = new javax.swing.Timer(500, e -> {
            view.showWinMessage(scoreController.getScore(), timerController.getElapsedSeconds());
        });
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * 处理无解情况
     */
    private void handleNoSolution() {
        view.showNoSolutionMessage();
        logger.info("当前无解，需要洗牌");
    }

    /**
     * 处理超时
     */
    private void handleTimeout() {
        gameState = GameState.LOST;
        timerController.stop();
        view.updateStatus(GameState.LOST);
        view.showLoseMessage(scoreController.getScore());
        logger.info("游戏超时！总分: {}", scoreController.getScore());
    }

    /**
     * 开始新游戏
     */
    public void startNewGame() {
        logger.info("开始新游戏，关卡: {}", currentLevel);

        // 重置状态
        selectedPosition = null;
        scoreController.reset();
        timerController.stop();

        // 生成新面板
        int rows = config.getRows();
        int cols = config.getCols();
        int patternNum = Math.min(currentLevel + 5, Pattern.getCount());

        board = boardGenerator.generate(rows, cols, patternNum);

        // 更新视图
        view.setGameBoard(board);
        view.updateScore(0);
        view.updateLevel(currentLevel);
        view.updatePairs(board.getRemainingPairs());
        view.updateTime(0);
        view.resetInfo();

        // 开始游戏
        gameState = GameState.PLAYING;
        view.updateStatus(GameState.PLAYING);
        timerController.start();
    }

    /**
     * 切换暂停状态
     */
    public void togglePause() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
            timerController.pause();
            view.updateStatus(GameState.PAUSED);
            logger.info("游戏暂停");
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
            timerController.resume();
            view.updateStatus(GameState.PLAYING);
            logger.info("游戏继续");
        }
    }

    /**
     * 显示提示
     */
    public void showHint() {
        if (gameState != GameState.PLAYING) {
            return;
        }

        Position[] hint = boardGenerator.findValidPair(board);
        if (hint != null) {
            // 高亮提示的配对
            Cell cell1 = board.getCell(hint[0]);
            Cell cell2 = board.getCell(hint[1]);
            cell1.setSelected(true);
            cell2.setSelected(true);

            // 扣除分数
            scoreController.deductHintScore();
            view.updateScore(scoreController.getScore());

            view.refreshBoard();
            logger.info("显示提示: {} 和 {}", hint[0], hint[1]);

            // 延迟后取消高亮
            javax.swing.Timer timer = new javax.swing.Timer(1500, e -> {
                cell1.setSelected(false);
                cell2.setSelected(false);
                view.refreshBoard();
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            view.showNoSolutionMessage();
        }
    }

    /**
     * 重新洗牌
     */
    public void reshuffleBoard() {
        if (gameState != GameState.PLAYING) {
            return;
        }

        // 洗牌
        board = boardGenerator.reshuffle(board);
        view.setGameBoard(board);

        // 清除选择
        selectedPosition = null;

        // 扣除分数
        scoreController.deductReshuffleScore();
        view.updateScore(scoreController.getScore());

        logger.info("重新洗牌，扣分: 50");
    }

    /**
     * 设置关卡
     */
    public void setLevel(int level) {
        this.currentLevel = level;
    }

    /**
     * 获取当前游戏状态
     */
    public GameState getGameState() {
        return gameState;
    }

    /**
     * 获取当前分数
     */
    public int getScore() {
        return scoreController.getScore();
    }
}
