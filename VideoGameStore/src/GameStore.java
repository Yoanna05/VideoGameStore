import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class GameStore {

    JScrollPane scrollPane;
    JTable table;

    String connectionUrl = "jdbc:sqlserver://localhost;"
            + "instanceName=SQLEXPRESS;"
            + "databaseName=GameStore;"
            + "encrypt=true;"
            + "trustServerCertificate=true;"
            + "integratedSecurity=true;"
            + "authenticationScheme=NativeAuthentication;";

    public JMenuBar createMenuBar() {
        JMenuBar menuBar;
        JMenu menu;
        JMenuItem menuItem;

        menuBar = new JMenuBar();

        // Създаване на първото меню
        menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        menuItem = new JMenuItem("Exit", KeyEvent.VK_X);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        // Създаване на второто меню
        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);

        menuItem = new JMenuItem("Add game", KeyEvent.VK_N);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Edit game", KeyEvent.VK_E);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editRow();
            }
        });
        menu.add(menuItem);
        menuItem = new JMenuItem("Delete game", KeyEvent.VK_D);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Refresh table", KeyEvent.VK_R);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        return menuBar;
    }

    public Container createContentPane() {
        // Създаване на панела със съдържанието
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        // Създаване на таблица
        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(800, 300));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        scrollPane = new JScrollPane(table);

        // Добавяне на таблицата към панела
        contentPane.add(scrollPane, BorderLayout.CENTER);

        JLabel titleLabel = new JLabel("Video Game Store", JLabel.CENTER);
        contentPane.add(titleLabel, BorderLayout.NORTH);

        JLabel authorLabel = new JLabel(
                "Изготвил: Йоанна Нинова | Факултетен №: 24180070",
                JLabel.CENTER);
        contentPane.add(authorLabel, BorderLayout.SOUTH);

        return contentPane;
    }

    private TableModel selectData() {
        try (
                Connection conn = DriverManager.getConnection(connectionUrl);
                Statement stmt = conn.createStatement();) {
            // Извличане на данните от базата
            String strSelect = "SELECT * FROM Games ORDER BY id";
            ResultSet rset = stmt.executeQuery(strSelect);

            // Имена на колоните
            Vector<String> columnNames = new Vector<>();
            columnNames.add("ID");
            columnNames.add("Title");
            columnNames.add("Genre");
            columnNames.add("Platform");
            columnNames.add("Price");
            columnNames.add("Qty");

            // Колекция за данните
            Vector<Vector<String>> data = new Vector<>();

            while (rset.next()) {
                int id = rset.getInt("id");
                String title = rset.getString("title");
                String genre = rset.getString("genre");
                String platform = rset.getString("platform");
                double price = rset.getDouble("price");
                int qty = rset.getInt("qty");

                // Създаване на текущия ред
                Vector<String> currentRow = new Vector<>();
                currentRow.add(id + "");
                currentRow.add(title);
                currentRow.add(genre);
                currentRow.add(platform);
                currentRow.add(price + "");
                currentRow.add(qty + "");

                data.add(currentRow);
            }

            return new DefaultTableModel(data, columnNames) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }

        return new DefaultTableModel();
    }

    private void refreshTable() {
        table.setModel(selectData());
    }

    private void createNew() {
        // Създаване на прозореца
        JFrame frame = new JFrame("Add game");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel contentPane = new JPanel(new FlowLayout());

        contentPane.add(new JLabel("ID"));
        JTextField tfId = new JTextField(3);
        contentPane.add(tfId);

        contentPane.add(new JLabel("Title"));
        JTextField tfTitle = new JTextField(20);
        contentPane.add(tfTitle);

        contentPane.add(new JLabel("Genre"));
        JTextField tfGenre = new JTextField(10);
        contentPane.add(tfGenre);

        contentPane.add(new JLabel("Platform"));
        JTextField tfPlatform = new JTextField(10);
        contentPane.add(tfPlatform);

        contentPane.add(new JLabel("Price"));
        JTextField tfPrice = new JTextField(6);
        contentPane.add(tfPrice);

        contentPane.add(new JLabel("Qty"));
        JTextField tfQty = new JTextField(3);
        contentPane.add(tfQty);

        Button bInsert = new Button("Add game");

        bInsert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    if (insertData(
                            Integer.parseInt(tfId.getText()),
                            tfTitle.getText(),
                            tfGenre.getText(),
                            tfPlatform.getText(),
                            Float.parseFloat(tfPrice.getText()),
                            Integer.parseInt(tfQty.getText()))) {

                        refreshTable();
                        frame.dispose();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, ex.toString());
                }
            }
        });

        contentPane.add(bInsert);
        frame.add(contentPane);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private boolean insertData(int id, String title, String genre,
            String platform, float price, int qty) {
        try (
                Connection conn = DriverManager.getConnection(connectionUrl);) {
            // Вмъкване на запис
            String sqlInsert = "INSERT INTO Games (id, title, genre, platform, price, qty)"
                    + " VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement pstmt = conn.prepareStatement(sqlInsert);

            pstmt.setInt(1, id);
            pstmt.setString(2, title);
            pstmt.setString(3, genre);
            pstmt.setString(4, platform);
            pstmt.setFloat(5, price);
            pstmt.setInt(6, qty);

            pstmt.executeUpdate();
            pstmt.close();

            return true;

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }

        return false;
    }

    private void editRow() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(scrollPane, "Select a game first!");
            return;
        }

        int id = Integer.parseInt(table.getValueAt(row, 0).toString());

        JFrame frame = new JFrame("Edit game");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel contentPane = new JPanel(new FlowLayout());

        contentPane.add(new JLabel("ID"));
        JTextField tfId = new JTextField(id + "", 3);
        tfId.setEditable(false);
        contentPane.add(tfId);

        contentPane.add(new JLabel("Title"));
        JTextField tfTitle = new JTextField(table.getValueAt(row, 1).toString(), 20);
        contentPane.add(tfTitle);

        contentPane.add(new JLabel("Genre"));
        JTextField tfGenre = new JTextField(table.getValueAt(row, 2).toString(), 10);
        contentPane.add(tfGenre);

        contentPane.add(new JLabel("Platform"));
        JTextField tfPlatform = new JTextField(table.getValueAt(row, 3).toString(), 10);
        contentPane.add(tfPlatform);

        contentPane.add(new JLabel("Price"));
        JTextField tfPrice = new JTextField(table.getValueAt(row, 4).toString(), 6);
        contentPane.add(tfPrice);

        contentPane.add(new JLabel("Qty"));
        JTextField tfQty = new JTextField(table.getValueAt(row, 5).toString(), 3);
        contentPane.add(tfQty);

        Button bUpdate = new Button("Save changes");

        bUpdate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    if (updateData(
                            id,
                            tfTitle.getText(),
                            tfGenre.getText(),
                            tfPlatform.getText(),
                            Float.parseFloat(tfPrice.getText()),
                            Integer.parseInt(tfQty.getText()))) {

                        refreshTable();
                        frame.dispose();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, ex.toString());
                }
            }
        });

        contentPane.add(bUpdate);
        frame.add(contentPane);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private boolean updateData(int id, String title, String genre,
            String platform, float price, int qty) {

        try (
                Connection conn = DriverManager.getConnection(connectionUrl);) {

            String sqlUpdate = "UPDATE Games SET title = ?, genre = ?, "
                    + "platform = ?, price = ?, qty = ? WHERE id = ?";

            PreparedStatement pstmt = conn.prepareStatement(sqlUpdate);

            pstmt.setString(1, title);
            pstmt.setString(2, genre);
            pstmt.setString(3, platform);
            pstmt.setFloat(4, price);
            pstmt.setInt(5, qty);
            pstmt.setInt(6, id);

            int countUpdated = pstmt.executeUpdate();
            pstmt.close();

            return countUpdated > 0;

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
            return false;
        }
    }

    private void deleteRow() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(scrollPane, "Select a game first!");
            return;
        }

        int id = Integer.parseInt(table.getValueAt(row, 0).toString());

        int answer = JOptionPane.showConfirmDialog(
                scrollPane,
                "Are you sure you want to delete this game?",
                "Delete game",
                JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try (
                Connection conn = DriverManager.getConnection(connectionUrl);) {
            // Изтриване на запис
            String sqlDelete = "DELETE FROM Games WHERE id = ?";

            PreparedStatement pstmt = conn.prepareStatement(sqlDelete);
            pstmt.setInt(1, id);

            pstmt.executeUpdate();
            pstmt.close();

            refreshTable();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
    }

    private static void createAndShowGUI() {
        // Създаване на прозореца и настройване на него.
        JFrame frame = new JFrame("Video Game Store");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Създаване и настройване на съдържанието на прозореца.
        GameStore demo = new GameStore();
        frame.setJMenuBar(demo.createMenuBar());
        frame.setContentPane(demo.createContentPane());

        // Показване на прозореца.
        frame.pack();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        // Планиране на задача за нишката за разпределение на събития:
        // създаване и показване на графичния интерфейс на това приложение.
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShowGUI();
            }
        });
    }
}