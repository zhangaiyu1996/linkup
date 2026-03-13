package cn.com.zhangaiyu.dagger.linkup.algorithm;

import cn.com.zhangaiyu.dagger.linkup.model.GameBoard;
import cn.com.zhangaiyu.dagger.linkup.model.Path;
import cn.com.zhangaiyu.dagger.linkup.model.Position;

/**
 * 路径查找接口
 */
public interface PathFinder {

    /**
     * 查找两个位置之间的有效连接路径
     *
     * @param board  游戏面板
     * @param start  起点位置
     * @param end    终点位置
     * @return 如果存在有效路径则返回该路径，否则返回空路径
     */
    Path findPath(GameBoard board, Position start, Position end);

    /**
     * 判断两个位置是否可以连接
     *
     * @param board  游戏面板
     * @param start  起点位置
     * @param end    终点位置
     * @return 如果可以连接则返回true
     */
    default boolean canConnect(GameBoard board, Position start, Position end) {
        Path path = findPath(board, start, end);
        return path != null && path.isValid();
    }
}
