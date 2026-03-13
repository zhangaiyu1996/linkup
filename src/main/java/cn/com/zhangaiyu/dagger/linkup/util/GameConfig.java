package cn.com.zhangaiyu.dagger.linkup.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * 游戏配置类
 * 管理游戏的各项配置参数
 */
public class GameConfig {
    private static final Logger logger = LoggerFactory.getLogger(GameConfig.class);
    private static final String CONFIG_FILE = "config.properties";

    private static GameConfig instance;

    // 默认配置
    private int rows = 8;
    private int cols = 10;
    private int cellSize = 50;
    private int maxTime = 300; // 5分钟，0表示无限制
    private int initialPatterns = 8;
    private boolean soundEnabled = true;

    private GameConfig() {
        loadConfig();
    }

    /**
     * 获取单例实例
     */
    public static synchronized GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }

    /**
     * 加载配置文件
     */
    private void loadConfig() {
        Properties props = new Properties();

        try (InputStream is = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                props.load(is);
                logger.info("加载配置文件: {}", CONFIG_FILE);

                // 读取配置
                rows = getIntProperty(props, "game.rows", rows);
                cols = getIntProperty(props, "game.cols", cols);
                cellSize = getIntProperty(props, "game.cellSize", cellSize);
                maxTime = getIntProperty(props, "game.maxTime", maxTime);
                initialPatterns = getIntProperty(props, "game.initialPatterns", initialPatterns);
                soundEnabled = getBooleanProperty(props, "game.soundEnabled", soundEnabled);

            } else {
                logger.warn("配置文件不存在，使用默认配置");
            }
        } catch (IOException e) {
            logger.warn("加载配置文件失败，使用默认配置: {}", e.getMessage());
        }

        // 验证配置
        validateConfig();
    }

    /**
     * 获取整数属性
     */
    private int getIntProperty(Properties props, String key, int defaultValue) {
        try {
            String value = props.getProperty(key);
            if (value != null) {
                return Integer.parseInt(value.trim());
            }
        } catch (NumberFormatException e) {
            logger.warn("配置项 {} 格式错误，使用默认值: {}", key, defaultValue);
        }
        return defaultValue;
    }

    /**
     * 获取布尔属性
     */
    private boolean getBooleanProperty(Properties props, String key, boolean defaultValue) {
        String value = props.getProperty(key);
        if (value != null) {
            return Boolean.parseBoolean(value.trim());
        }
        return defaultValue;
    }

    /**
     * 验证配置
     */
    private void validateConfig() {
        // 确保行列数为正数
        rows = Math.max(2, rows);
        cols = Math.max(2, cols);

        // 确保总格子数为偶数
        if ((rows * cols) % 2 != 0) {
            cols++; // 增加一列使其为偶数
            logger.info("调整列数为 {} 以确保总格子数为偶数", cols);
        }

        cellSize = Math.max(30, cellSize);
        maxTime = Math.max(0, maxTime);
        initialPatterns = Math.max(2, initialPatterns);
    }

    // Getters

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getCellSize() {
        return cellSize;
    }

    public int getMaxTime() {
        return maxTime;
    }

    public int getInitialPatterns() {
        return initialPatterns;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    // Setters (用于动态调整配置)

    public void setRows(int rows) {
        this.rows = Math.max(2, rows);
    }

    public void setCols(int cols) {
        this.cols = Math.max(2, cols);
    }

    public void setMaxTime(int maxTime) {
        this.maxTime = Math.max(0, maxTime);
    }

    public void setInitialPatterns(int initialPatterns) {
        this.initialPatterns = Math.max(2, initialPatterns);
    }

    public void setSoundEnabled(boolean soundEnabled) {
        this.soundEnabled = soundEnabled;
    }

    /**
     * 获取总格子数
     */
    public int getTotalCells() {
        return rows * cols;
    }

    /**
     * 获取配对数
     */
    public int getTotalPairs() {
        return getTotalCells() / 2;
    }

    @Override
    public String toString() {
        return "GameConfig{" +
                "rows=" + rows +
                ", cols=" + cols +
                ", cellSize=" + cellSize +
                ", maxTime=" + maxTime +
                ", initialPatterns=" + initialPatterns +
                ", soundEnabled=" + soundEnabled +
                '}';
    }
}
