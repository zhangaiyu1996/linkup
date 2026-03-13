package cn.com.zhangaiyu.dagger.linkup.view;

import cn.com.zhangaiyu.dagger.linkup.model.GameState;

import javax.swing.*;
import java.awt.*;

/**
 * 信息面板
 * 显示游戏信息：分数、时间、关卡、剩余配对数
 */
public class InfoPanel extends JPanel {
    private final JLabel scoreLabel;
    private final JLabel timeLabel;
    private final JLabel levelLabel;
    private final JLabel pairsLabel;
    private final JLabel statusLabel;

    public InfoPanel() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 30, 10));
        setBackground(new Color(60, 60, 80));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建标签
        scoreLabel = createInfoLabel("分数: 0");
        timeLabel = createInfoLabel("时间: 0:00");
        levelLabel = createInfoLabel("关卡: 1");
        pairsLabel = createInfoLabel("剩余: 0");
        statusLabel = createInfoLabel("状态: 就绪");

        add(scoreLabel);
        add(timeLabel);
        add(levelLabel);
        add(pairsLabel);
        add(statusLabel);
    }

    /**
     * 创建信息标签
     */
    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.BOLD, 16));
        label.setForeground(Color.WHITE);
        label.setPreferredSize(new Dimension(120, 30));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    /**
     * 更新分数
     */
    public void updateScore(int score) {
        scoreLabel.setText("分数: " + score);
    }

    /**
     * 更新时间（秒）
     */
    public void updateTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        timeLabel.setText(String.format("时间: %d:%02d", minutes, secs));
    }

    /**
     * 更新关卡
     */
    public void updateLevel(int level) {
        levelLabel.setText("关卡: " + level);
    }

    /**
     * 更新剩余配对数
     */
    public void updatePairs(int pairs) {
        pairsLabel.setText("剩余: " + pairs);
    }

    /**
     * 更新游戏状态
     */
    public void updateStatus(GameState state) {
        statusLabel.setText("状态: " + state.getDisplayName());

        // 根据状态改变颜色
        switch (state) {
            case PLAYING:
                statusLabel.setForeground(new Color(100, 255, 100));
                break;
            case WON:
                statusLabel.setForeground(new Color(255, 215, 0));
                break;
            case LOST:
                statusLabel.setForeground(Color.RED);
                break;
            case PAUSED:
                statusLabel.setForeground(Color.YELLOW);
                break;
            default:
                statusLabel.setForeground(Color.WHITE);
        }
    }

    /**
     * 重置所有显示
     */
    public void reset() {
        scoreLabel.setText("分数: 0");
        timeLabel.setText("时间: 0:00");
        levelLabel.setText("关卡: 1");
        pairsLabel.setText("剩余: 0");
        statusLabel.setText("状态: 就绪");
        statusLabel.setForeground(Color.WHITE);
    }
}
