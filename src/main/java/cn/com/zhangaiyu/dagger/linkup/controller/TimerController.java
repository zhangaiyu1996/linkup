package cn.com.zhangaiyu.dagger.linkup.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.util.function.Consumer;

/**
 * 计时器控制器
 * 管理游戏计时
 */
public class TimerController {
    private static final Logger logger = LoggerFactory.getLogger(TimerController.class);

    private Timer timer;
    private int elapsedSeconds;
    private boolean running;
    private Consumer<Integer> onTick;

    public TimerController() {
        this.elapsedSeconds = 0;
        this.running = false;
        this.timer = new Timer(1000, e -> {
            elapsedSeconds++;
            if (onTick != null) {
                onTick.accept(elapsedSeconds);
            }
        });
    }

    /**
     * 启动计时器
     */
    public void start() {
        if (!running) {
            running = true;
            timer.start();
            logger.debug("计时器启动");
        }
    }

    /**
     * 暂停计时器
     */
    public void pause() {
        if (running) {
            running = false;
            timer.stop();
            logger.debug("计时器暂停，已计时: {}秒", elapsedSeconds);
        }
    }

    /**
     * 继续计时器
     */
    public void resume() {
        if (!running) {
            running = true;
            timer.start();
            logger.debug("计时器继续");
        }
    }

    /**
     * 停止并重置计时器
     */
    public void stop() {
        running = false;
        timer.stop();
        elapsedSeconds = 0;
        logger.debug("计时器停止并重置");
    }

    /**
     * 切换暂停/继续状态
     */
    public void togglePause() {
        if (running) {
            pause();
        } else {
            resume();
        }
    }

    /**
     * 获取已用时间（秒）
     */
    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    /**
     * 判断计时器是否正在运行
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * 设置每秒回调
     */
    public void setOnTick(Consumer<Integer> callback) {
        this.onTick = callback;
    }

    /**
     * 格式化时间显示
     */
    public String getFormattedTime() {
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}
