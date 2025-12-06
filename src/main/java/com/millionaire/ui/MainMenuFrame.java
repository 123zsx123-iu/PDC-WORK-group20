package com.millionaire.ui;

import com.millionaire.service.GameService;
import com.millionaire.model.Player;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Main Menu Frame
 * Demonstrates: Advanced Swing UI design, event handling
 */
public class MainMenuFrame extends JFrame {
    private final GameService gameService;
    
    // 跨平台字体支持
    private static Font getCompatibleFont(int style, int size) {
        String[] fontNames = {"Microsoft YaHei", "微软雅黑", "SimHei", "黑体", "Arial Unicode MS", "Dialog"};
        for (String fontName : fontNames) {
            Font font = new Font(fontName, style, size);
            if (font.getFamily().equals(fontName) || font.canDisplayUpTo("中文测试") == -1) {
                return font;
            }
        }
        return new Font(Font.DIALOG, style, size);
    }

    public MainMenuFrame() {
        this.gameService = new GameService();
        initComponents();
    }

    private void initComponents() {
        // 禁用系统 UI 样式，使用 Java 默认渲染
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // 忽略异常
        }
        
        setTitle("谁想成为百万富翁？");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setResizable(false);

        // Create main panel with gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                
                // 深蓝色渐变背景
                Color color1 = new Color(10, 25, 70);
                Color color2 = new Color(5, 10, 35);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                
                // 添加光晕效果
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                for (int i = 0; i < 3; i++) {
                    g2d.setColor(new Color(255, 215, 0));
                    g2d.fillOval(w/2 - 200 - i*50, -100 - i*50, 400 + i*100, 400 + i*100);
                }
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(60, 20, 40, 20));

        // 主标题
        JLabel titleLabel = new JLabel("谁想成为", SwingConstants.CENTER);
        titleLabel.setFont(getCompatibleFont(Font.BOLD, 48));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel2 = new JLabel("百万富翁？", SwingConstants.CENTER);
        titleLabel2.setFont(getCompatibleFont(Font.BOLD, 56));
        titleLabel2.setForeground(new Color(255, 215, 0));
        titleLabel2.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // 副标题
        JLabel subtitleLabel = new JLabel("WHO WANTS TO BE A MILLIONAIRE", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        subtitleLabel.setForeground(new Color(200, 200, 220));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        titlePanel.add(titleLabel2);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        titlePanel.add(subtitleLabel);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 120, 12, 120);

        JButton startButton = createStyledButton("🎮 开始新游戏");
        JButton highScoresButton = createStyledButton("🏆 高分榜");
        JButton exitButton = createStyledButton("🚪 退出游戏");

        startButton.addActionListener(e -> startNewGame());
        highScoresButton.addActionListener(e -> showHighScores());
        exitButton.addActionListener(e -> exitGame());

        buttonPanel.add(startButton, gbc);
        buttonPanel.add(highScoresButton, gbc);
        buttonPanel.add(exitButton, gbc);

        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        // 确保按钮使用Java渲染而不是系统UI
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFont(getCompatibleFont(Font.BOLD, 24));
        button.setPreferredSize(new Dimension(380, 70));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(true);
        button.setContentAreaFilled(true);
        
        // 明亮的金色背景，深色文字确保可读性
        button.setBackground(new Color(255, 215, 0));
        button.setForeground(new Color(10, 10, 40));  // 深蓝黑色文字
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(184, 134, 11), 4),
            BorderFactory.createEmptyBorder(15, 30, 15, 30)
        ));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(255, 235, 150));  // 更亮的黄色
                button.setForeground(new Color(0, 0, 30));  // 更深的文字
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 255, 255), 4),
                    BorderFactory.createEmptyBorder(15, 30, 15, 30)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(255, 215, 0));
                button.setForeground(new Color(10, 10, 40));
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(184, 134, 11), 4),
                    BorderFactory.createEmptyBorder(15, 30, 15, 30)
                ));
            }
        });
        
        return button;
    }

    private void startNewGame() {
        String playerName = JOptionPane.showInputDialog(
            this,
            "请输入您的姓名：",
            "玩家姓名",
            JOptionPane.QUESTION_MESSAGE
        );

        if (playerName != null && !playerName.trim().isEmpty()) {
            gameService.startNewGame(playerName.trim());
            GameFrame gameFrame = new GameFrame(gameService);
            gameFrame.setVisible(true);
            this.dispose();
        } else if (playerName != null) {
            JOptionPane.showMessageDialog(
                this,
                "请输入有效的姓名！",
                "无效姓名",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void showHighScores() {
        List<Player> topPlayers = gameService.getHighScores(10);
        
        StringBuilder message = new StringBuilder();
        message.append("<html><body style='width: 450px; font-family: Microsoft YaHei;'>");
        message.append("<h2 style='text-align: center; color: #FFD700; font-size: 20px;'>🏆 高分榜 🏆</h2>");
        message.append("<table style='width: 100%; border-collapse: collapse; margin-top: 10px;'>");
        message.append("<tr style='background-color: #2a3f5f; color: white;'>");
        message.append("<th style='padding: 8px; border: 1px solid #ddd;'>排名</th>");
        message.append("<th style='padding: 8px; border: 1px solid #ddd;'>玩家</th>");
        message.append("<th style='padding: 8px; border: 1px solid #ddd;'>奖金</th>");
        message.append("<th style='padding: 8px; border: 1px solid #ddd;'>题数</th>");
        message.append("</tr>");

        if (topPlayers.isEmpty()) {
            message.append("<tr><td colspan='4' style='text-align: center; padding: 15px; color: #666;'>暂无游戏记录</td></tr>");
        } else {
            for (int i = 0; i < topPlayers.size(); i++) {
                Player player = topPlayers.get(i);
                String bgColor = i % 2 == 0 ? "#ffffff" : "#f8f9fa";
                String rankIcon = i == 0 ? "🥇" : i == 1 ? "🥈" : i == 2 ? "🥉" : String.valueOf(i + 1);
                message.append(String.format(
                    "<tr style='background-color: %s;'><td style='padding: 8px; border: 1px solid #ddd; text-align: center; font-weight: bold;'>%s</td>" +
                    "<td style='padding: 8px; border: 1px solid #ddd;'>%s</td>" +
                    "<td style='padding: 8px; border: 1px solid #ddd; text-align: right; color: #d4af37; font-weight: bold;'>¥%,d</td>" +
                    "<td style='padding: 8px; border: 1px solid #ddd; text-align: center;'>%d</td></tr>",
                    bgColor, rankIcon, player.getName(), player.getScore(), player.getQuestionsAnswered()
                ));
            }
        }

        message.append("</table></body></html>");

        JOptionPane.showMessageDialog(
            this,
            message.toString(),
            "高分榜",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void exitGame() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "确定要退出游戏吗？",
            "退出游戏",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
