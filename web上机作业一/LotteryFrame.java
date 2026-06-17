package com.moonshot.lottery;

import java.util.List;
import java.util.ArrayList;
import java.util.*;
import java.io.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LotteryFrame extends JFrame {
    private JTextField participantsFileField;
    private JTextField roundsField;
    private JTextField winnersPerRoundField;
    private JTextArea resultsTextArea;
    private JButton startButton;
    private JButton saveButton;
    private Lottery lottery;
    private List<Award> awards = new ArrayList<>();
    private JTextArea awardsTextArea;

    public LotteryFrame() {
        setTitle("抽奖程序");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        // 参与者文件
        participantsFileField = new JTextField(20);
        JButton browseButton = new JButton("浏览");
        browseButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                participantsFileField.setText(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });
        panel.add(new JLabel("参与者名单文件:"));
        panel.add(participantsFileField);
        panel.add(browseButton);

        // 抽奖设置
        panel.add(new JLabel("抽奖轮数:"));
        roundsField = new JTextField(5);
        panel.add(roundsField);

        panel.add(new JLabel("每轮中奖人数:"));
        winnersPerRoundField = new JTextField(5);
        panel.add(winnersPerRoundField);

        // 奖项设置
        panel.add(new JLabel("奖项设置:"));
        JTextField awardNameField = new JTextField(10);
        JTextField awardWinnersField = new JTextField(5);
        JButton addAwardButton = new JButton("添加奖项");
        addAwardButton.addActionListener(e -> addAward(awardNameField, awardWinnersField));
        panel.add(awardNameField);
        panel.add(awardWinnersField);
        panel.add(addAwardButton);

        awardsTextArea = new JTextArea(5, 30);
        awardsTextArea.setEditable(false);
        JScrollPane awardsScrollPane = new JScrollPane(awardsTextArea);
        panel.add(awardsScrollPane);

        // 开始按钮
        startButton = new JButton("开始抽奖");
        startButton.addActionListener(e -> startLottery());
        panel.add(startButton);

        // 保存按钮
        saveButton = new JButton("保存结果");
        saveButton.addActionListener(e -> saveResults());
        panel.add(saveButton);

        // 结果显示
        resultsTextArea = new JTextArea(10, 30);
        resultsTextArea.setEditable(false);
        JScrollPane resultsScrollPane = new JScrollPane(resultsTextArea);
        panel.add(resultsScrollPane);

        add(panel);
        setVisible(true);
    }

    private void addAward(JTextField awardNameField, JTextField awardWinnersField) {
        try {
            String name = awardNameField.getText();
            int winnersCount = Integer.parseInt(awardWinnersField.getText());
            if (winnersCount <= 0) {
                throw new IllegalArgumentException("中奖人数必须大于0");
            }
            awards.add(new Award(name, winnersCount));
            awardsTextArea.append(name + ": " + winnersCount + "\n");
            awardNameField.setText("");
            awardWinnersField.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "中奖人数必须是整数。", "输入错误", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "输入错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startLottery() {
        try {
            String participantsFile = participantsFileField.getText();
            List<Participant> participants = readParticipantsFromFile(participantsFile);
            lottery = new Lottery(participants);

            resultsTextArea.setText("");

            if (!awards.isEmpty()) {
                for (Award award : awards) {
                    List<Participant> winners = lottery.draw(award.getWinnersCount());
                    resultsTextArea.append(award.getName() + "中奖者:\n");
                    for (Participant winner : winners) {
                        resultsTextArea.append(winner.getName() + "\n");
                    }
                    resultsTextArea.append("\n");
                }
            } else {
                int rounds = Integer.parseInt(roundsField.getText());
                int winnersPerRound = Integer.parseInt(winnersPerRoundField.getText());
                if (rounds <= 0 || winnersPerRound <= 0) {
                    throw new IllegalArgumentException("轮数和每轮中奖人数必须大于0");
                }
                for (int i = 0; i < rounds; i++) {
                    List<Participant> winners = lottery.draw(winnersPerRound);
                    resultsTextArea.append("第" + (i + 1) + "轮中奖者:\n");
                    for (Participant winner : winners) {
                        resultsTextArea.append(winner.getName() + "\n");
                    }
                    resultsTextArea.append("\n");
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "输入的轮数或每轮中奖人数不是整数，请输入有效的整数。", "输入错误", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "输入错误", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "无法读取参与者名单文件: " + e.getMessage(), "文件错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveResults() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                    writer.write(resultsTextArea.getText());
                }
                JOptionPane.showMessageDialog(this, "结果已保存到文件: " + file.getAbsolutePath(), "保存成功", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "保存结果时发生错误: " + e.getMessage(), "保存错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private List<Participant> readParticipantsFromFile(String filePath) throws IOException {
        List<Participant> participants = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                participants.add(new Participant(line));
            }
        }
        return participants;
    }
}