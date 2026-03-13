package cn.com.zhangaiyu.dagger.linkup;

import cn.com.zhangaiyu.dagger.linkup.controller.GameController;
import cn.com.zhangaiyu.dagger.linkup.util.GameConfig;
import cn.com.zhangaiyu.dagger.linkup.view.GameFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

/**
 * 连连看游戏主入口
 * Link Up Game - A classic matching puzzle game
 *
 * @author Zhang AiYu
 */
public class LinkUpGame {
    private static final Logger logger = LoggerFactory.getLogger(LinkUpGame.class);

    /**
     * 程序入口
     */
    public static void main(String[] args) {
        logger.info("========================================");
        logger.info("连连看游戏启动");
        logger.info("========================================");

        // 打印配置信息
        GameConfig config = GameConfig.getInstance();
        logger.info("游戏配置: {}", config);

        // 设置外观
        setLookAndFeel();

        // 在事件调度线程中启动UI
        SwingUtilities.invokeLater(() -> {
            try {
                startGame();
            } catch (Exception e) {
                logger.error("游戏启动失败", e);
                showErrorDialog("游戏启动失败: " + e.getMessage());
            }
        });
    }

    /**
     * 设置外观
     */
    private static void setLookAndFeel() {
        try {
            // 尝试使用系统外观
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            logger.debug("使用系统外观");
        } catch (Exception e) {
            // 使用默认外观
            logger.warn("无法设置系统外观，使用默认外观");
        }

        // 设置一些UI属性
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.focusWidth", 1);
    }

    /**
     * 启动游戏
     */
    private static void startGame() {
        // 创建主窗口
        GameFrame frame = new GameFrame();

        // 创建控制器
        GameController controller = new GameController(frame);

        // 显示窗口
        frame.setVisible(true);

        logger.info("游戏窗口已创建");

        // 自动开始新游戏
        controller.startNewGame();
    }

    /**
     * 显示错误对话框
     */
    private static void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(
                null,
                message,
                "错误",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
