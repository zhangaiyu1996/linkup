package cn.com.zhangaiyu.dagger.linkup.view;

import cn.com.zhangaiyu.dagger.linkup.model.GameBoard;
import cn.com.zhangaiyu.dagger.linkup.model.GameState;
import cn.com.zhangaiyu.dagger.linkup.model.Path;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/**
 * 主游戏窗口
 */
public class GameFrame extends JFrame {
    private static final String TITLE = "连连看 - Link Up Game";

    private BoardPanel boardPanel;
    private InfoPanel infoPanel;
    private JMenuBar menuBar;

    private Consumer<ActionEvent> onNewGame;
    private Consumer<ActionEvent> onPause;
    private Consumer<ActionEvent> onHint;
    private Consumer<ActionEvent> onReshuffle;
    private Runnable onCellClickCallback;

    public GameFrame() {
        initializeFrame();
        initializeMenu();
        initializeComponents();
        layoutComponents();
    }

    /**
     * 初始化窗口
     */
    private void initializeFrame() {
        setTitle(TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setLocationRelativeTo(null);

        // 设置窗口图标（可选）
        try {
            setIconImage(createDefaultIcon());
        } catch (Exception e) {
            // 忽略图标设置错误
        }
    }

    /**
     * 创建默认图标
     */
    private Image createDefaultIcon() {
        // 创建一个简单的图标
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        g.setColor(new Color(70, 130, 180));
        g.fillOval(4, 4, 24, 24);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("L", 10, 22);
        g.dispose();
        return icon;
    }

    /**
     * 初始化菜单
     */
    private void initializeMenu() {
        menuBar = new JMenuBar();

        // 游戏菜单
        JMenu gameMenu = new JMenu("游戏");
        gameMenu.setMnemonic('G');

        JMenuItem newGameItem = new JMenuItem("新游戏");
        newGameItem.setMnemonic('N');
        newGameItem.setAccelerator(KeyStroke.getKeyStroke("ctrl N"));
        newGameItem.addActionListener(e -> {
            if (onNewGame != null) onNewGame.accept(e);
        });
        gameMenu.add(newGameItem);

        JMenuItem pauseItem = new JMenuItem("暂停/继续");
        pauseItem.setMnemonic('P');
        pauseItem.setAccelerator(KeyStroke.getKeyStroke("ctrl P"));
        pauseItem.addActionListener(e -> {
            if (onPause != null) onPause.accept(e);
        });
        gameMenu.add(pauseItem);

        gameMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.setMnemonic('X');
        exitItem.addActionListener(e -> System.exit(0));
        gameMenu.add(exitItem);

        menuBar.add(gameMenu);

        // 工具菜单
        JMenu toolsMenu = new JMenu("工具");
        toolsMenu.setMnemonic('T');

        JMenuItem hintItem = new JMenuItem("提示");
        hintItem.setMnemonic('H');
        hintItem.setAccelerator(KeyStroke.getKeyStroke("ctrl H"));
        hintItem.addActionListener(e -> {
            if (onHint != null) onHint.accept(e);
        });
        toolsMenu.add(hintItem);

        JMenuItem reshuffleItem = new JMenuItem("重新洗牌");
        reshuffleItem.setMnemonic('R');
        reshuffleItem.setAccelerator(KeyStroke.getKeyStroke("ctrl R"));
        reshuffleItem.addActionListener(e -> {
            if (onReshuffle != null) onReshuffle.accept(e);
        });
        toolsMenu.add(reshuffleItem);

        menuBar.add(toolsMenu);

        // 帮助菜单
        JMenu helpMenu = new JMenu("帮助");
        helpMenu.setMnemonic('H');

        JMenuItem aboutItem = new JMenuItem("关于");
        aboutItem.setMnemonic('A');
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        JMenuItem rulesItem = new JMenuItem("游戏规则");
        rulesItem.setMnemonic('R');
        rulesItem.addActionListener(e -> showRulesDialog());
        helpMenu.add(rulesItem);

        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    /**
     * 初始化组件
     */
    private void initializeComponents() {
        boardPanel = new BoardPanel();
        infoPanel = new InfoPanel();
    }

    /**
     * 布局组件
     */
    private void layoutComponents() {
        setLayout(new BorderLayout());

        // 添加信息面板到顶部
        add(infoPanel, BorderLayout.NORTH);

        // 添加游戏面板到中心
        JScrollPane scrollPane = new JScrollPane(boardPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);

        // 添加按钮面板到底部
        add(createButtonPanel(), BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(400, 450));
    }

    /**
     * 创建按钮面板
     */
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(80, 80, 100));

        JButton newGameButton = createButton("新游戏", e -> {
            if (onNewGame != null) onNewGame.accept(e);
        });
        JButton hintButton = createButton("提示", e -> {
            if (onHint != null) onHint.accept(e);
        });
        JButton reshuffleButton = createButton("洗牌", e -> {
            if (onReshuffle != null) onReshuffle.accept(e);
        });
        JButton pauseButton = createButton("暂停", e -> {
            if (onPause != null) onPause.accept(e);
        });

        buttonPanel.add(newGameButton);
        buttonPanel.add(hintButton);
        buttonPanel.add(reshuffleButton);
        buttonPanel.add(pauseButton);

        return buttonPanel;
    }

    /**
     * 创建按钮
     */
    private JButton createButton(String text, Consumer<ActionEvent> action) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setPreferredSize(new Dimension(80, 30));
        button.addActionListener(e -> action.accept(e));
        return button;
    }

    /**
     * 设置游戏面板
     */
    public void setGameBoard(GameBoard board) {
        boardPanel.setGameBoard(board);
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * 设置单元格点击回调
     */
    public void setOnCellClick(java.util.function.BiConsumer<Integer, Integer> callback) {
        boardPanel.setOnCellClick(callback);
    }

    /**
     * 显示连接路径
     */
    public void showPath(Path path) {
        boardPanel.showPath(path);
    }

    /**
     * 刷新面板显示
     */
    public void refreshBoard() {
        boardPanel.repaint();
    }

    /**
     * 更新分数
     */
    public void updateScore(int score) {
        infoPanel.updateScore(score);
    }

    /**
     * 更新时间
     */
    public void updateTime(int seconds) {
        infoPanel.updateTime(seconds);
    }

    /**
     * 更新关卡
     */
    public void updateLevel(int level) {
        infoPanel.updateLevel(level);
    }

    /**
     * 更新剩余配对数
     */
    public void updatePairs(int pairs) {
        infoPanel.updatePairs(pairs);
    }

    /**
     * 更新游戏状态
     */
    public void updateStatus(GameState state) {
        infoPanel.updateStatus(state);
    }

    /**
     * 重置信息面板
     */
    public void resetInfo() {
        infoPanel.reset();
    }

    // 设置回调方法
    public void setOnNewGame(Consumer<ActionEvent> callback) {
        this.onNewGame = callback;
    }

    public void setOnPause(Consumer<ActionEvent> callback) {
        this.onPause = callback;
    }

    public void setOnHint(Consumer<ActionEvent> callback) {
        this.onHint = callback;
    }

    public void setOnReshuffle(Consumer<ActionEvent> callback) {
        this.onReshuffle = callback;
    }

    /**
     * 显示关于对话框
     */
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "连连看游戏 v1.0\n\n" +
                        "一款经典的配对消除游戏\n\n" +
                        "作者: Zhang AiYu\n" +
                        "技术: Java Swing",
                "关于连连看",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 显示游戏规则对话框
     */
    private void showRulesDialog() {
        JOptionPane.showMessageDialog(this,
                "游戏规则：\n\n" +
                        "1. 点击两个相同图案的方块\n" +
                        "2. 如果它们可以通过不超过2个拐点的路径连接，则可以消除\n" +
                        "3. 消除所有方块即可获胜\n\n" +
                        "快捷键：\n" +
                        "Ctrl+N - 新游戏\n" +
                        "Ctrl+P - 暂停/继续\n" +
                        "Ctrl+H - 提示\n" +
                        "Ctrl+R - 重新洗牌",
                "游戏规则",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 显示胜利消息
     */
    public void showWinMessage(int score, int time) {
        int minutes = time / 60;
        int seconds = time % 60;
        JOptionPane.showMessageDialog(this,
                String.format("恭喜过关！\n\n得分: %d\n用时: %d:%02d", score, minutes, seconds),
                "胜利！",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 显示失败消息
     */
    public void showLoseMessage(int score) {
        JOptionPane.showMessageDialog(this,
                String.format("游戏结束！\n\n最终得分: %d", score),
                "游戏结束",
                JOptionPane.WARNING_MESSAGE);
    }

    /**
     * 显示无解提示
     */
    public void showNoSolutionMessage() {
        JOptionPane.showMessageDialog(this,
                "当前没有可消除的配对，请尝试洗牌！",
                "提示",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
