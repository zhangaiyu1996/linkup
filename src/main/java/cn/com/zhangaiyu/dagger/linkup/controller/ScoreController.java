package cn.com.zhangaiyu.dagger.linkup.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 得分控制器
 * 管理游戏得分计算
 */
public class ScoreController {
    private static final Logger logger = LoggerFactory.getLogger(ScoreController.class);

    // 基础配对得分
    private static final int BASE_PAIR_SCORE = 10;

    // 连击奖励阈值
    private static final int COMBO_THRESHOLD = 2;

    // 时间奖励阈值（秒）
    private static final int TIME_BONUS_THRESHOLD = 30;

    private int score;
    private int comboCount;
    private int lastMatchTime;

    public ScoreController() {
        this.score = 0;
        this.comboCount = 0;
        this.lastMatchTime = 0;
    }

    /**
     * 计算并添加配对得分
     *
     * @param currentTime 当前游戏时间（秒）
     * @return 本次获得的分数
     */
    public int addPairScore(int currentTime) {
        int pairScore = BASE_PAIR_SCORE;

        // 连击奖励
        if (currentTime - lastMatchTime < COMBO_THRESHOLD) {
            comboCount++;
            pairScore += comboCount * 5; // 连击奖励：连击次数 * 5
        } else {
            comboCount = 0;
        }

        // 更新得分和时间
        score += pairScore;
        lastMatchTime = currentTime;

        logger.debug("配对得分: {}, 连击: {}, 总分: {}", pairScore, comboCount, score);
        return pairScore;
    }

    /**
     * 添加时间奖励
     * 在关卡完成时根据剩余时间给予奖励
     *
     * @param remainingTime 剩余时间（秒）
     * @return 时间奖励分数
     */
    public int addTimeBonus(int remainingTime) {
        if (remainingTime <= 0) {
            return 0;
        }

        int bonus = remainingTime * 2;
        score += bonus;
        logger.debug("时间奖励: {}, 总分: {}", bonus, score);
        return bonus;
    }

    /**
     * 获取当前分数
     */
    public int getScore() {
        return score;
    }

    /**
     * 获取当前连击数
     */
    public int getComboCount() {
        return comboCount;
    }

    /**
     * 重置得分
     */
    public void reset() {
        score = 0;
        comboCount = 0;
        lastMatchTime = 0;
        logger.debug("得分控制器重置");
    }

    /**
     * 扣除提示分数
     *
     * @return 扣除的分数
     */
    public int deductHintScore() {
        int deduction = 20;
        score = Math.max(0, score - deduction);
        logger.debug("提示扣分: {}, 剩余分数: {}", deduction, score);
        return -deduction;
    }

    /**
     * 扣除洗牌分数
     *
     * @return 扣除的分数
     */
    public int deductReshuffleScore() {
        int deduction = 50;
        score = Math.max(0, score - deduction);
        logger.debug("洗牌扣分: {}, 剩余分数: {}", deduction, score);
        return -deduction;
    }
}
