package vp_project;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import javax.swing.border.LineBorder;
import java.net.URL;
import java.sql.*;

public class Setting implements WindowListener, ActionListener{
	private int gamemode;
	private int board;
	private boolean timer;
	private boolean info;
	private boolean counter;
	String dbClass = "com.mysql.cj.jdbc.Driver";
	String url = "jdbc:mysql://localhost:3306/tictactoedb";
	String user = "root";
	String password = "";
	String createDB = "CREATE DATABASE IF NOT EXISTS tictactoedb";
	String createTable = "create table if not exists configuration (\r\n"
			+ "    id int primary key AUTO_INCREMENT,\r\n"
			+ "    setting varchar(50),\r\n"
			+ "    val int);";
	String selectConfig = "SELECT * FROM configuration";
	String deleteTableRecord = "DELETE FROM configuration";
	String initializeTable = "INSERT INTO configuration (setting,val) values"
			+ "('gamemode', 0),"
			+ "('board', 0),"
			+ "('timer', 1),"
			+ "('info', 1),"
			+ "('counter', 1)";
	String updateTable = "UPDATE configuration set val = ? where setting = ?";
	//GUI elements
	JComboBox<String> cbGamemode;
	JComboBox<String> cbBoard;
	JToggleButton tbTimer;
	JToggleButton tbBoardInfo;
	JToggleButton tbPlayerCounter;
	JScrollPane scrollPane;
	JFrame f;
	
	Setting(String source) {
		setUpVariable();
		if (source.equals("Menu")) {
			createInterface();
		}
	}
	
	// NEW CONSTRUCTOR
	Setting() {
	    setUpVariable();  // just read from DB; do NOT show interface
	}

	
	public void createInterface() {
		f = new JFrame("Setting");
		
		// Title
		JLabel lSetting = new JLabel("Settings");
		lSetting.setFont(new Font("Arial", Font.BOLD, 24));
	    lSetting.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
		
		// Setting panel
		JPanel pSetting = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(1, 0, 1, 0);
	    gbc.gridx = 0;
	    gbc.gridy = 0;
		
		// General panel
	    JLabel lGeneral = new JLabel("General");
	    lGeneral.setFont(new Font("Arial", Font.PLAIN, 14));
	    JPanel pGeneral = new JPanel(new BorderLayout());
	    pGeneral.setPreferredSize(new Dimension(450,50));
	    pGeneral.add(lGeneral, BorderLayout.WEST);
	    
	    // Gamemode panel
		JPanel pGamemode = new JPanel(new GridBagLayout());
		pGamemode.setBorder(BorderFactory.createLineBorder(new Color(220,220,220), 1, true));
		pGamemode.setBackground(new Color(250, 250, 250));
		pGamemode.setPreferredSize(new Dimension(450,50));
		
		JLabel lGamemode = new JLabel("Gamemode");
		lGamemode.setFont(new Font("Arial", Font.PLAIN, 16));
	    lGamemode.setIcon(new ImageIcon(getClass().getResource("/console.png")));
		
		String s[] = {"SinglePlayer", "MultiPlayer"};
		cbGamemode = new JComboBox<>(s);
		cbGamemode.setPreferredSize(new Dimension(100,30));
		cbGamemode.setSelectedIndex(gamemode);
		
		GridBagConstraints left = new GridBagConstraints();
		left.anchor = GridBagConstraints.WEST;
		left.weightx = 3;
		left.insets = new Insets(5,5,5,5);
		GridBagConstraints right = new GridBagConstraints();
		right.anchor = GridBagConstraints.EAST;
		right.weightx = 1;
		right.insets = new Insets(5,5,5,5);
		
		pGamemode.add(lGamemode, left);
		pGamemode.add(cbGamemode, right);
		
		// Board panel
		JPanel pBoard = new JPanel(new GridBagLayout());
		pBoard.setBorder(BorderFactory.createLineBorder(new Color(220,220,220), 1, true));
		pBoard.setBackground(new Color(250, 250, 250));
		pBoard.setPreferredSize(new Dimension(450,50));
		
		JLabel lBoard = new JLabel("Board");
		lBoard.setFont(new Font("Arial", Font.PLAIN, 16));
		lBoard.setIcon(new ImageIcon(getClass().getResource("/tic-tac-toe.png")));
		
		s = new String[]{"Default(3x3)", "4x4", "5x5", "6x6"};
		cbBoard = new JComboBox<>(s);
		cbBoard.setPreferredSize(new Dimension(100,30));
		cbBoard.setSelectedIndex(board);
		
		pBoard.add(lBoard, left);
		pBoard.add(cbBoard, right);
		
		// Match info panel
		JLabel lMatch = new JLabel("Match Info");
		lMatch.setFont(new Font("Arial", Font.PLAIN, 14));
	    JPanel pMatch = new JPanel(new BorderLayout());
	    pMatch.setPreferredSize(new Dimension(450,50));
	    pMatch.add(lMatch, BorderLayout.WEST);
	    
	    // Match Timer panel
	 	JPanel pTimer = new JPanel(new GridBagLayout());
	 	pTimer.setBorder(BorderFactory.createLineBorder(new Color(220,220,220), 1, true));
	 	pTimer.setBackground(new Color(250, 250, 250));
	 	pTimer.setPreferredSize(new Dimension(450,50));
	 	
	 	pSetting.add(lSetting, gbc);
        gbc.gridy++;
        pSetting.add(pGeneral, gbc);
        gbc.gridy++;
        pSetting.add(pGamemode, gbc);
        gbc.gridy++;
        pSetting.add(pBoard, gbc);
	 	
        
	 	
	 	JPanel pTimerLeft = new JPanel();
	 	pTimerLeft.setBackground(null);
	 	JLabel timerIcon = new JLabel();
	 	timerIcon.setIcon(new ImageIcon(getClass().getResource("/clock.png")));
	 	JLabel lTimer = new JLabel("Match Timer");
	 	lTimer.setFont(new Font("Arial", Font.PLAIN, 16));
		JLabel lTimerDesc = new JLabel("Keep track of how long the match takes");
		lTimerDesc.setFont(new Font("Arial", Font.PLAIN, 14));
		lTimerDesc.setForeground(Color.GRAY);
		JPanel plTimer = new JPanel(new GridLayout(2,1));
		plTimer.setBackground(null);
		plTimer.add(lTimer);
		plTimer.add(lTimerDesc);
		pTimerLeft.add(timerIcon);
		pTimerLeft.add(plTimer);
	 	
	 	tbTimer = new JToggleButton();
	 	tbTimer.setFocusPainted(false);
	 	tbTimer.setBorderPainted(false);
	 	tbTimer.setContentAreaFilled(false);
	 	tbTimer.setUI(new ToggleSwitchUI());
	 	tbTimer.setSelected(timer);
	 	JLabel ltbTimer = new JLabel("On");
	 	JPanel ptbTimer = new JPanel();
	 	ptbTimer.add(tbTimer);
	 	ptbTimer.add(ltbTimer);
	 	ptbTimer.setBackground(null);
	 	
	 	pTimer.add(pTimerLeft, left);
	 	pTimer.add(ptbTimer, right);
	 	
	 	// Board Info panel
	 	JPanel pBoardInfo = new JPanel(new GridBagLayout());
	 	pBoardInfo.setBorder(BorderFactory.createLineBorder(new Color(220,220,220), 1, true));
	 	pBoardInfo.setBackground(new Color(250, 250, 250));
	 	pBoardInfo.setPreferredSize(new Dimension(450,50));
	 	
	 	JPanel pBoardInfoLeft = new JPanel();
	 	pBoardInfoLeft.setBackground(null);
	 	JLabel boardIcon = new JLabel();
	 	boardIcon.setIcon(new ImageIcon(getClass().getResource("/copy-file.png")));
	 	JLabel lBoardInfo = new JLabel("Board Info");
	 	lBoardInfo.setFont(new Font("Arial", Font.PLAIN, 16));
		JLabel lBoardInfoDesc = new JLabel("Displays number of spots token");
		lBoardInfoDesc.setFont(new Font("Arial", Font.PLAIN, 14));
		lBoardInfoDesc.setForeground(Color.GRAY);
		JPanel plBoardInfo = new JPanel(new GridLayout(2,1));
		plBoardInfo.setBackground(null);
		plBoardInfo.add(lBoardInfo);
		plBoardInfo.add(lBoardInfoDesc);
		pBoardInfoLeft.add(boardIcon);
		pBoardInfoLeft.add(plBoardInfo);
	 	
	 	tbBoardInfo = new JToggleButton();
	 	tbBoardInfo.setFocusPainted(false);
	 	tbBoardInfo.setBorderPainted(false);
	 	tbBoardInfo.setContentAreaFilled(false);
	 	tbBoardInfo.setUI(new ToggleSwitchUI());
	 	tbBoardInfo.setSelected(info);
	 	JLabel ltbBoardInfo = new JLabel("On");
	 	JPanel ptbBoardInfo = new JPanel();
	 	ptbBoardInfo.add(tbBoardInfo);
	 	ptbBoardInfo.add(ltbBoardInfo);
	 	ptbBoardInfo.setBackground(null);
	 	
	 	pBoardInfo.add(pBoardInfoLeft, left);
	 	pBoardInfo.add(ptbBoardInfo, right);
	 	
	 	// Player Counter panel
	 	JPanel pPlayerCounter = new JPanel(new GridBagLayout());
	 	pPlayerCounter.setBorder(BorderFactory.createLineBorder(new Color(220,220,220), 1, true));
	 	pPlayerCounter.setBackground(new Color(250, 250, 250));
	 	pPlayerCounter.setPreferredSize(new Dimension(450,50));
	 	
	 	JPanel pPlayerCounterLeft = new JPanel();
	 	pPlayerCounterLeft.setBackground(null);
	 	JLabel playerIcon = new JLabel();
	 	playerIcon.setIcon(new ImageIcon(getClass().getResource("/people.png")));
	 	JLabel lPlayerCounter = new JLabel("Player Counter");
	 	lPlayerCounter.setFont(new Font("Arial", Font.PLAIN, 16));
		JLabel lPlayerCounterDesc = new JLabel("Human or bot win count");
		lPlayerCounterDesc.setFont(new Font("Arial", Font.PLAIN, 14));
		lPlayerCounterDesc.setForeground(Color.GRAY);
		JPanel plPlayerCounter = new JPanel(new GridLayout(2,1));
		plPlayerCounter.setBackground(null);
		plPlayerCounter.add(lPlayerCounter);
		plPlayerCounter.add(lPlayerCounterDesc);
		pPlayerCounterLeft.add(playerIcon);
		pPlayerCounterLeft.add(plPlayerCounter);
	 	
	 	tbPlayerCounter = new JToggleButton();
	 	tbPlayerCounter.setFocusPainted(false);
	 	tbPlayerCounter.setBorderPainted(false);
	 	tbPlayerCounter.setContentAreaFilled(false);
	 	tbPlayerCounter.setUI(new ToggleSwitchUI());
	 	tbPlayerCounter.setSelected(counter);
	 	JLabel ltbPlayerCounter = new JLabel("On");
	 	JPanel ptbPlayerCounter = new JPanel();
	 	ptbPlayerCounter.add(tbPlayerCounter);
	 	ptbPlayerCounter.add(ltbPlayerCounter);
	 	ptbPlayerCounter.setBackground(null);
	 	
	 	pPlayerCounter.add(pPlayerCounterLeft, left);
	 	pPlayerCounter.add(ptbPlayerCounter, right);
	 	
	 	// Reset panel
	 	JButton btnReset = new JButton("Reset to default");
	 	btnReset.setIcon(new ImageIcon(getClass().getResource("/repeat.png")));
	 	btnReset.setBackground(new Color(250, 250, 250));
	 	btnReset.setActionCommand("reset");
	 	btnReset.addActionListener(this);
	 	JPanel pReset = new JPanel(new BorderLayout());
	 	pReset.setPreferredSize(new Dimension(200,30));
	 	pReset.add(btnReset, BorderLayout.CENTER);
	 	
		// add all setting panels
		pSetting.add(lSetting, gbc);
		gbc.gridy++;
		pSetting.add(pGeneral, gbc);
		gbc.gridy++;
		pSetting.add(pGamemode, gbc);
		gbc.gridy++;
		pSetting.add(pBoard, gbc);
		gbc.gridy++;
		pSetting.add(pMatch, gbc);
		gbc.gridy++;
		pSetting.add(pTimer, gbc);
		gbc.gridy++;
		pSetting.add(pBoardInfo, gbc);
		gbc.gridy++;
		pSetting.add(pPlayerCounter, gbc);
		gbc.insets = new Insets(30,100,30,100);
		gbc.gridy++;
		pSetting.add(pReset, gbc);
		
		scrollPane = new JScrollPane(pSetting);
		scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		scrollPane.setBorder(null);
		f.add(scrollPane);
		f.setVisible(true);
		f.setSize(500,500);
		f.setLocationRelativeTo(null);
		f.addWindowListener(this);
		
		
		
	}

	public Connection connectDB() {
		try {
			Class.forName(dbClass);
			Connection c = DriverManager.getConnection(url, user, password);
			return c;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	// set up global variable
	public void setUpVariable() {
		try {
			Connection c = connectDB();
			Statement stmt = c.createStatement();
			
			//setup global variable
			ResultSet rs = stmt.executeQuery(selectConfig);
			if (rs==null) {
				initialize(c);
			}
			if (rs.next()) {
				setGamemode(rs.getInt("val"));
				rs.next();
				setBoard(rs.getInt("val"));
				rs.next();
				setTimer(rs.getInt("val")!=0);
				rs.next();
				setInfo(rs.getInt("val")!=0);
				rs.next();
				setCounter(rs.getInt("val")!=0);
			}
			c.close();
		}catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void initialize(Connection c) {
		try {
			Statement stmt = c.createStatement();
			stmt.execute(createDB);
			System.out.println("database created");
			stmt = c.createStatement();
			stmt.execute(createTable);
			System.out.println("table created");
			ResultSet rs = stmt.executeQuery(selectConfig);
			if (rs == null) {
				resetSetting();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void resetSetting () {
		try {
			Class.forName(dbClass);
			Connection c = DriverManager.getConnection(url, user, password);
			Statement stmt = c.createStatement();
			stmt.execute(deleteTableRecord);
			stmt = c.createStatement();
			stmt.execute(initializeTable);
			setUpVariable();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void updateInterface() {
		cbGamemode.setSelectedIndex(gamemode);
		cbBoard.setSelectedIndex(board);
		tbTimer.setSelected(timer);
		tbBoardInfo.setSelected(info);
		tbPlayerCounter.setSelected(counter);
		scrollPane.revalidate();
		scrollPane.repaint();
		f.getContentPane().removeAll();
		f.getContentPane().add(scrollPane);
		f.revalidate();
		f.repaint();
	}
	
	public void updateDB() {
		try {
			Connection c = connectDB();
			PreparedStatement stmt = c.prepareStatement(updateTable);
			stmt.setInt(1, cbGamemode.getSelectedIndex());
			stmt.setString(2, "gamemode");
			stmt.executeUpdate();
			
			stmt = c.prepareStatement(updateTable);
			stmt.setInt(1, cbBoard.getSelectedIndex());
			stmt.setString(2, "board");
			stmt.executeUpdate();
			
			stmt = c.prepareStatement(updateTable);
			stmt.setInt(1, tbTimer.isSelected() ? 1:0);
			stmt.setString(2, "timer");
			stmt.executeUpdate();
			
			stmt = c.prepareStatement(updateTable);
			stmt.setInt(1, tbBoardInfo.isSelected() ? 1:0);
			stmt.setString(2, "info");
			stmt.executeUpdate();
			
			stmt = c.prepareStatement(updateTable);
			stmt.setInt(1, tbPlayerCounter.isSelected() ? 1:0);
			stmt.setString(2, "counter");
			stmt.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	
	@Override
	public void windowOpened(WindowEvent e) {
		// TODO Auto-generated method stub
	}

	@Override
	public void windowClosing(WindowEvent e) {
		updateDB();
		new Menu();
	}

	@Override
	public void windowClosed(WindowEvent e) {
	}

	@Override
	public void windowIconified(WindowEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void windowDeiconified(WindowEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void windowActivated(WindowEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void windowDeactivated(WindowEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals("reset")) {
			resetSetting();
			updateInterface();
		}
		
	}

	public int getGamemode() {
		return gamemode;
	}

	public void setGamemode(int gamemode) {
		this.gamemode = gamemode;
	}

	public boolean isTimer() {
		return timer;
	}

	public void setTimer(boolean timer) {
		this.timer = timer;
	}

	public int getBoard() {
		return board;
	}

	public void setBoard(int board) {
		this.board = board;
	}

	public boolean isCounter() {
		return counter;
	}

	public void setCounter(boolean counter) {
		this.counter = counter;
	}

	public boolean isInfo() {
		return info;
	}

	public void setInfo(boolean info) {
		this.info = info;
	}
}

class ToggleSwitchUI extends javax.swing.plaf.basic.BasicToggleButtonUI {
    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        Graphics2D g2 = (Graphics2D) g.create();

        int width = b.getWidth();
        int height = b.getHeight();

        // Anti-aliasing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Background
        if (b.isSelected()) {
            g2.setColor(new Color(38, 132, 140)); // Teal color for "On"
        } else {
            g2.setColor(Color.LIGHT_GRAY); // Gray for "Off"
        }

        g2.fillRoundRect(0, 0, width, height, height, height);

        // Circle knob
        int knobSize = height - 4;
        int x = b.isSelected() ? width - knobSize - 2 : 2;
        g2.setColor(Color.WHITE);
        g2.fillOval(x, 2, knobSize, knobSize);

        g2.dispose();
    }
   
    @Override
    public Dimension getPreferredSize(JComponent c) {
        return new Dimension(60, 30);
    }
}
