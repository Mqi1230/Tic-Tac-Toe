package vp_project;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.net.URL;
import javax.swing.border.LineBorder;

public class Menu implements ActionListener {
    JFrame f;

    public Menu() {
        f = new JFrame("Tic-Tac-Toe");
        JLabel lTitle = new JLabel("Tic-Tac-Toe", SwingConstants.CENTER);
        lTitle.setFont(new Font("Verdana", Font.BOLD, 20));

        // Play Button
        JPanel pPlay = new JPanel();
        JButton bPlay = new JButton("Play");
        bPlay.setBorder(btnBorder());
        bPlay.setActionCommand("play");
        bPlay.addActionListener(this);
        bPlay.setBackground(Color.WHITE);
        bPlay.setPreferredSize(new Dimension(200, 50));
        URL playIcon = getClass().getResource("/play.png");
        bPlay.setIcon(new ImageIcon(playIcon));
        pPlay.add(bPlay);

        // Setting Button
        JPanel pSetting = new JPanel();
        JButton bSetting = new JButton("Setting");
        bSetting.setBorder(btnBorder());
        bSetting.setActionCommand("setting");
        bSetting.addActionListener(this);
        bSetting.setBackground(Color.WHITE);
        bSetting.setPreferredSize(new Dimension(200, 50));
        URL settingIcon = getClass().getResource("/setting.png");
        bSetting.setIcon(new ImageIcon(settingIcon));
        pSetting.add(bSetting);

        // Buttons panel
        JPanel pButton = new JPanel(new GridLayout(3, 1, 10, 5));
        pButton.add(pPlay);
        pButton.add(pSetting);

        // Frame layout
        f.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.ipady = 50;
        f.add(lTitle, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.ipady = 10;
        f.add(pButton, gbc);

        f.setResizable(false);
        f.setSize(300, 400);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
    }

    public LineBorder btnBorder() {
        return new LineBorder(Color.GRAY);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if ("play".equals(e.getActionCommand())) {
            f.dispose();
            Setting setting = new Setting();
            boolean isSinglePlayer = setting.getGamemode() == 0;
            new Game(isSinglePlayer); // pass game mode
        } else if ("setting".equals(e.getActionCommand())) {
            new Setting("Menu"); // open settings
        }
    }

    public static void main(String[] args) {
        Game.playMusicOnce();
    	new Menu();
    }
}
