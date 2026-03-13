package cn.com.zhangaiyu.dagger.linkup.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 图片加载器
 * 负责加载和缓存游戏图片资源
 */
public class ImageLoader {
    private static final Logger logger = LoggerFactory.getLogger(ImageLoader.class);

    private static ImageLoader instance;
    private final Map<String, Image> imageCache;

    private ImageLoader() {
        this.imageCache = new HashMap<>();
    }

    /**
     * 获取单例实例
     */
    public static synchronized ImageLoader getInstance() {
        if (instance == null) {
            instance = new ImageLoader();
        }
        return instance;
    }

    /**
     * 加载图片
     *
     * @param path 图片路径（相对于resources目录）
     * @return 加载的图片，如果加载失败则返回null
     */
    public Image loadImage(String path) {
        // 检查缓存
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        // 从资源加载
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
            if (is != null) {
                BufferedImage image = ImageIO.read(is);
                imageCache.put(path, image);
                logger.debug("加载图片成功: {}", path);
                return image;
            } else {
                logger.warn("图片资源不存在: {}", path);
            }
        } catch (IOException e) {
            logger.error("加载图片失败: {}", path, e);
        }

        return null;
    }

    /**
     * 加载并缩放图片
     *
     * @param path   图片路径
     * @param width  目标宽度
     * @param height 目标高度
     * @return 缩放后的图片
     */
    public Image loadImageScaled(String path, int width, int height) {
        String cacheKey = path + "_" + width + "x" + height;

        if (imageCache.containsKey(cacheKey)) {
            return imageCache.get(cacheKey);
        }

        Image original = loadImage(path);
        if (original != null) {
            Image scaled = original.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            imageCache.put(cacheKey, scaled);
            return scaled;
        }

        return null;
    }

    /**
     * 创建默认图案图片
     * 当无法加载图片时使用代码绘制的图案
     *
     * @param color  图案颜色
     * @param size   图案大小
     * @param type   图案类型
     * @return 创建的图片
     */
    public BufferedImage createDefaultPattern(Color color, int size, PatternType type) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(color);

        int margin = 4;
        int shapeSize = size - margin * 2;
        int centerX = size / 2;
        int centerY = size / 2;

        switch (type) {
            case CIRCLE:
                g.fillOval(margin, margin, shapeSize, shapeSize);
                break;
            case SQUARE:
                g.fillRect(margin, margin, shapeSize, shapeSize);
                break;
            case TRIANGLE:
                int[] xPoints = {centerX, margin, size - margin};
                int[] yPoints = {margin, size - margin, size - margin};
                g.fillPolygon(xPoints, yPoints, 3);
                break;
            case DIAMOND:
                int[] dxPoints = {centerX, size - margin, centerX, margin};
                int[] dyPoints = {margin, centerY, size - margin, centerY};
                g.fillPolygon(dxPoints, dyPoints, 4);
                break;
            case STAR:
                drawStar(g, centerX, centerY, shapeSize / 2);
                break;
            default:
                g.fillOval(margin, margin, shapeSize, shapeSize);
        }

        g.dispose();
        return image;
    }

    /**
     * 绘制星形
     */
    private void drawStar(Graphics2D g, int cx, int cy, int radius) {
        int[] xPoints = new int[10];
        int[] yPoints = new int[10];

        for (int i = 0; i < 10; i++) {
            double angle = Math.PI / 2 + i * Math.PI / 5;
            int r = (i % 2 == 0) ? radius : radius / 2;
            xPoints[i] = (int) (cx + r * Math.cos(angle));
            yPoints[i] = (int) (cy + r * Math.sin(angle));
        }

        g.fillPolygon(xPoints, yPoints, 10);
    }

    /**
     * 清除缓存
     */
    public void clearCache() {
        imageCache.clear();
        logger.debug("图片缓存已清除");
    }

    /**
     * 图案类型枚举
     */
    public enum PatternType {
        CIRCLE,
        SQUARE,
        TRIANGLE,
        DIAMOND,
        STAR,
        HEART,
        CROSS,
        MOON,
        PENTAGON,
        HEXAGON,
        ARROW,
        BOLT
    }
}
