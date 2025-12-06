package com.millionaire.ui;

import com.millionaire.model.Question;
import com.millionaire.service.GameService;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Game Frame - 游戏主界面
 */
public class GameFrame extends JFrame {
    private final GameService gameService;
    private JLabel questionLabel;
    private JLabel questionNumberLabel;
    private JLabel currentPrizeLabel;
    private JButton[] answerButtons;
    private JButton fiftyFiftyButton;
    private JButton phoneButton;
    private JButton audienceButton;
    private JButton walkAwayButton;
    private JTextArea prizeLadderArea;
    
    // 跨平台字体支持
    private static Font getCompatibleFont(int style, int size) {
        // 尝试字体列表：优先使用中文字体
        String[] fontNames = {"Microsoft YaHei", "微软雅黑", "SimHei", "黑体", "Arial Unicode MS", "Dialog"};
        for (String fontName : fontNames) {
            Font font = new Font(fontName, style, size);
            if (font.getFamily().equals(fontName) || font.canDisplayUpTo("中文测试") == -1) {
                return font;
            }
        }
        // 如果都不可用，使用系统默认字体
        return new Font(Font.DIALOG, style, size);
    }

    public GameFrame(GameService gameService) {
        this.gameService = gameService;
        initComponents();
        gameService.getNextQuestion(); // Load first question
        displayCurrentQuestion();
    }

    private void initComponents() {
        // 禁用系统 UI 样式，使用 Java 默认渲染
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // 忽略异常，使用默认样式
        }
        
        setTitle("谁想成为百万富翁？");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with gradient background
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
            }
        };
        mainPanel.setLayout(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Left panel - Prize Ladder
        JPanel leftPanel = createPrizeLadderPanel();
        leftPanel.setPreferredSize(new Dimension(280, 0));

        // Center panel - Question and Answers
        JPanel centerPanel = createQuestionPanel();

        // Right panel - Lifelines
        JPanel rightPanel = createLifelinesPanel();
        rightPanel.setPreferredSize(new Dimension(200, 0));

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(rightPanel, BorderLayout.EAST);

        setContentPane(mainPanel);
    }

    private JPanel createPrizeLadderPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout(0, 10));

        JLabel titleLabel = new JLabel("💰 奖金阶梯", SwingConstants.CENTER);
        titleLabel.setFont(getCompatibleFont(Font.BOLD, 18));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        prizeLadderArea = new JTextArea();
        prizeLadderArea.setEditable(false);
        prizeLadderArea.setFont(new Font("Consolas", Font.BOLD, 14));
        prizeLadderArea.setBackground(new Color(20, 30, 60, 200));
        prizeLadderArea.setForeground(Color.WHITE);
        prizeLadderArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 215, 0), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JScrollPane scrollPane = new JScrollPane(prizeLadderArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createQuestionPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout(10, 10));

        // Top info panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        questionNumberLabel = new JLabel();
        questionNumberLabel.setFont(getCompatibleFont(Font.BOLD, 18));
        questionNumberLabel.setForeground(new Color(220, 220, 255));
        questionNumberLabel.setHorizontalAlignment(SwingConstants.LEFT);

        currentPrizeLabel = new JLabel();
        currentPrizeLabel.setFont(getCompatibleFont(Font.BOLD, 18));
        currentPrizeLabel.setForeground(new Color(255, 215, 0));
        currentPrizeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        topPanel.add(questionNumberLabel, BorderLayout.WEST);
        topPanel.add(currentPrizeLabel, BorderLayout.EAST);

        // Question panel
        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setBackground(new Color(30, 40, 80, 230));
        questionPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 215, 0), 3),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        questionLabel = new JLabel();
        questionLabel.setFont(getCompatibleFont(Font.BOLD, 22));
        questionLabel.setForeground(Color.WHITE);
        questionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        questionLabel.setVerticalAlignment(SwingConstants.CENTER);

        questionPanel.add(questionLabel, BorderLayout.CENTER);

        // Answers panel
        JPanel answersPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        answersPanel.setOpaque(false);
        answersPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        answerButtons = new JButton[4];
        String[] labels = {"A", "B", "C", "D"};
        
        for (int i = 0; i < 4; i++) {
            final int index = i;
            answerButtons[i] = new JButton();
            // 确保按钮使用Java渲染而不是系统UI
            answerButtons[i].setUI(new javax.swing.plaf.basic.BasicButtonUI());
            answerButtons[i].setFont(getCompatibleFont(Font.BOLD, 18));
            answerButtons[i].setBackground(new Color(50, 60, 120));
            answerButtons[i].setForeground(Color.WHITE);
            answerButtons[i].setFocusPainted(false);
            answerButtons[i].setOpaque(true);
            answerButtons[i].setBorderPainted(true);
            answerButtons[i].setContentAreaFilled(true);
            answerButtons[i].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 120, 180), 3),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            answerButtons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            answerButtons[i].addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    if (answerButtons[index].isEnabled()) {
                        answerButtons[index].setBackground(new Color(70, 90, 160));
                        answerButtons[index].setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(255, 215, 0), 3),
                            BorderFactory.createEmptyBorder(15, 15, 15, 15)
                        ));
                    }
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    if (answerButtons[index].isEnabled()) {
                        answerButtons[index].setBackground(new Color(50, 60, 120));
                        answerButtons[index].setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(100, 120, 180), 3),
                            BorderFactory.createEmptyBorder(15, 15, 15, 15)
                        ));
                    }
                }
            });
            
            answerButtons[i].addActionListener(e -> handleAnswer(index));
            answersPanel.add(answerButtons[i]);
        }

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(questionPanel, BorderLayout.CENTER);
        panel.add(answersPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createLifelinesPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("求助选项", SwingConstants.CENTER);
        titleLabel.setFont(getCompatibleFont(Font.BOLD, 16));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        fiftyFiftyButton = createLifelineButton("🎯 50:50");
        phoneButton = createLifelineButton("📞 电话求助");
        audienceButton = createLifelineButton("👥 观众求助");
        walkAwayButton = createLifelineButton("💼 带走奖金");

        fiftyFiftyButton.addActionListener(e -> useFiftyFifty());
        phoneButton.addActionListener(e -> usePhoneFriend());
        audienceButton.addActionListener(e -> useAskAudience());
        walkAwayButton.addActionListener(e -> walkAway());

        panel.add(titleLabel);
        panel.add(fiftyFiftyButton);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(phoneButton);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(audienceButton);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(walkAwayButton);

        return panel;
    }

    private JButton createLifelineButton(String text) {
        JButton button = new JButton(text);
        // 确保按钮使用Java渲染
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFont(getCompatibleFont(Font.BOLD, 13));
        button.setPreferredSize(new Dimension(150, 60));
        button.setMaximumSize(new Dimension(150, 60));
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBackground(new Color(40, 120, 40));
        button.setOpaque(true);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 180, 60), 3),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(new Color(60, 160, 60));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(new Color(40, 120, 40));
                }
            }
        });
        
        return button;
    }

    private void displayCurrentQuestion() {
        Question question = gameService.getCurrentQuestion();
        int questionNumber = gameService.getCurrentQuestionNumber();
        int currentPrize = gameService.getCurrentPrize();
        List<Integer> prizes = gameService.getPrizeStructure();
        int potentialWinnings = questionNumber > 0 && questionNumber <= prizes.size() ? prizes.get(questionNumber - 1) : 0;

        questionNumberLabel.setText(String.format("第 %d 题 / 共 15 题", questionNumber));
        currentPrizeLabel.setText(String.format("当前奖金: ¥%,d | 挑战奖金: ¥%,d", currentPrize, potentialWinnings));

        questionLabel.setText("<html><center>" + question.getQuestionText() + "</center></html>");

        String[] answers = {
            question.getOptionA(),
            question.getOptionB(),
            question.getOptionC(),
            question.getOptionD()
        };
        String[] labels = {"A", "B", "C", "D"};

        for (int i = 0; i < 4; i++) {
            answerButtons[i].setText("<html><b>" + labels[i] + ":</b> " + answers[i] + "</html>");
            answerButtons[i].setEnabled(true);
            answerButtons[i].setBackground(new Color(50, 60, 120));
            answerButtons[i].setForeground(Color.WHITE);
            // 重置边框到默认状态，修复上一题的绿色边框残留问题
            answerButtons[i].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 120, 180), 3),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
        }

        updatePrizeLadder();
        updateLifelineButtons();
    }

    private void updatePrizeLadder() {
        int[] prizes = {1000000, 500000, 250000, 125000, 64000, 32000, 16000, 8000, 4000, 2000, 1000, 500, 300, 200, 100};
        int currentQuestion = gameService.getCurrentQuestionNumber();
        
        StringBuilder ladder = new StringBuilder();
        for (int i = 0; i < 15; i++) {
            int questionNum = 15 - i;
            String safeHarbor = (questionNum == 10 || questionNum == 5) ? " 🛡️" : "";
            
            if (questionNum == currentQuestion) {
                ladder.append(String.format("➤ %2d. ¥%,7d%s\n", questionNum, prizes[i], safeHarbor));
            } else if (questionNum < currentQuestion) {
                ladder.append(String.format("  %2d. ¥%,7d%s\n", questionNum, prizes[i], safeHarbor));
            } else {
                ladder.append(String.format("  %2d. ¥%,7d%s\n", questionNum, prizes[i], safeHarbor));
            }
        }
        
        prizeLadderArea.setText(ladder.toString());
    }

    private void updateLifelineButtons() {
        fiftyFiftyButton.setEnabled(gameService.isFiftyFiftyAvailable());
        phoneButton.setEnabled(gameService.isPhoneAFriendAvailable());
        audienceButton.setEnabled(gameService.isAskTheAudienceAvailable());
        // "带走奖金"按钮始终保持可用
        walkAwayButton.setEnabled(true);
        
        if (!fiftyFiftyButton.isEnabled()) {
            fiftyFiftyButton.setBackground(new Color(80, 80, 80));
            fiftyFiftyButton.setText("🎯 50:50(已使用)");
        }
        if (!phoneButton.isEnabled()) {
            phoneButton.setBackground(new Color(80, 80, 80));
            phoneButton.setText("📞 电话求助(已使用)");
        }
        if (!audienceButton.isEnabled()) {
            audienceButton.setBackground(new Color(80, 80, 80));
            audienceButton.setText("👥 观众求助(已使用)");
        }
    }

    private void handleAnswer(int answerIndex) {
        disableAllButtons();

        char[] choices = {'A', 'B', 'C', 'D'};
        boolean isCorrect = gameService.checkAnswer(choices[answerIndex]);

        // Highlight the selected answer
        if (isCorrect) {
            answerButtons[answerIndex].setBackground(new Color(0, 180, 0));
            answerButtons[answerIndex].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 255, 0), 4),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
        } else {
            answerButtons[answerIndex].setBackground(new Color(200, 0, 0));
            answerButtons[answerIndex].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 0, 0), 4),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            
            // Show correct answer
            char correctAnswer = gameService.getCurrentQuestion().getCorrectAnswer();
            int correctIndex = correctAnswer - 'A';
            answerButtons[correctIndex].setBackground(new Color(0, 180, 0));
            answerButtons[correctIndex].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 255, 0), 4),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
        }

        // Wait and proceed
        Timer timer = new Timer(2500, e -> {
            if (isCorrect) {
                if (!gameService.isGameFinished()) {
                    gameService.getNextQuestion();
                    displayCurrentQuestion();
                } else {
                    gameOver(true);
                }
            } else {
                gameOver(false);
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void useFiftyFifty() {
        char[] removedOptions = gameService.useFiftyFifty();
        
        if (removedOptions != null) {
            for (char option : removedOptions) {
                int index = option - 'A';
                answerButtons[index].setEnabled(false);
                answerButtons[index].setBackground(new Color(40, 40, 60));
                answerButtons[index].setForeground(new Color(100, 100, 120));
            }
            
            updateLifelineButtons();
            
            JOptionPane.showMessageDialog(
                this,
                "已移除两个错误选项！",
                "50:50 求助",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void usePhoneFriend() {
        GameService.LifelineResult result = gameService.usePhoneAFriend();
        
        if (result != null) {
            JOptionPane.showMessageDialog(
                this,
                String.format("电话求助：朋友认为答案是 %c (信心度：%d%%)", 
                    result.getSuggestedAnswer(), result.getConfidence()),
                "📞 电话求助",
                JOptionPane.INFORMATION_MESSAGE
            );
            
            updateLifelineButtons();
        }
    }

    private void useAskAudience() {
        Map<Character, Integer> results = gameService.useAskTheAudience();
        
        if (results != null) {
            StringBuilder message = new StringBuilder("<html><body style='font-family: Microsoft YaHei;'>");
            message.append("<h3>👥 观众投票结果：</h3>");
            message.append("<table style='border-collapse: collapse; margin-top: 10px;'>");
            
            for (Map.Entry<Character, Integer> entry : results.entrySet()) {
                int percentage = entry.getValue();
                String bar = "█".repeat(percentage / 2);
                message.append(String.format(
                    "<tr><td style='padding: 5px; font-weight: bold;'>%c:</td><td style='padding: 5px;'>%s %d%%</td></tr>",
                    entry.getKey(), bar, percentage
                ));
            }
            
            message.append("</table></body></html>");
            
            JOptionPane.showMessageDialog(
                this,
                message.toString(),
                "观众求助",
                JOptionPane.INFORMATION_MESSAGE
            );
            
            updateLifelineButtons();
        }
    }

    private void walkAway() {
        // 获取已经赢得的奖金（上一题的奖金）
        int wonPrize = gameService.getWonPrize();
        
        int choice = JOptionPane.showConfirmDialog(
            this,
            String.format("您确定要带走 ¥%,d 奖金离开吗？", wonPrize),
            "带走奖金",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            gameService.walkAway();
            gameOver(false);
        }
    }

    private void gameOver(boolean won) {
        // 使用 getCurrentScore() 获取实际赢得的奖金
        int finalScore = gameService.getCurrentScore();
        int questionsAnswered = gameService.getCurrentQuestionNumber() - (won ? 0 : 1);
        
        // 保存游戏记录到数据库
        gameService.saveGameResult();
        
        String title = won ? "🎉 恭喜您！" : "游戏结束";
        String message;
        
        if (won) {
            message = String.format(
                "<html><body style='text-align: center; font-family: Microsoft YaHei;'>" +
                "<h2 style='color: #FFD700;'>🏆 您是百万富翁！🏆</h2>" +
                "<p style='font-size: 16px;'>恭喜您赢得了 <b style='color: #d4af37;'>¥%,d</b>！</p>" +
                "<p>您成功回答了全部 <b>%d</b> 道题目！</p>" +
                "</body></html>",
                finalScore, questionsAnswered
            );
        } else {
            message = String.format(
                "<html><body style='text-align: center; font-family: Microsoft YaHei;'>" +
                "<h2>游戏结束</h2>" +
                "<p style='font-size: 16px;'>您获得了 <b style='color: #d4af37;'>¥%,d</b></p>" +
                "<p>您回答了 <b>%d</b> 道题目</p>" +
                "<p style='font-size: 12px; color: #666;'>感谢您的参与！</p>" +
                "</body></html>",
                finalScore, questionsAnswered
            );
        }
        
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
        
        returnToMainMenu();
    }

    private void returnToMainMenu() {
        MainMenuFrame mainMenu = new MainMenuFrame();
        mainMenu.setVisible(true);
        this.dispose();
    }

    private void disableAllButtons() {
        for (JButton button : answerButtons) {
            button.setEnabled(false);
        }
        fiftyFiftyButton.setEnabled(false);
        phoneButton.setEnabled(false);
        audienceButton.setEnabled(false);
        walkAwayButton.setEnabled(false);
    }
}
