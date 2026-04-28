import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CRM_GUI {

    static final String DB_URL = "jdbc:mysql://localhost:3306/crm_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    static final String USER = "root";
    static final String PASS = "12345"; // change if needed

    JFrame frame;

    public CRM_GUI() {
        frame = new JFrame("CRM System");
        frame.setSize(900, 500);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Customers", customerPanel());
        tabs.add("Accounts", accountPanel());
        tabs.add("Transactions", transactionPanel());

        frame.add(tabs);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // ================= CUSTOMERS =================
    JPanel customerPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Phone"}, 0);

        JTable table = new JTable(model);

        JPanel btn = new JPanel();
        JButton load = new JButton("Load");
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        btn.add(load); btn.add(add); btn.add(update); btn.add(delete);

        // LOAD
        load.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS);
                 Statement s = c.createStatement()) {

                ResultSet rs = s.executeQuery("SELECT * FROM customers");

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone")
                    });
                }

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // ADD
        add.addActionListener(e -> {
            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO customers(name, email, phone) VALUES (?, ?, ?)");

                ps.setString(1, JOptionPane.showInputDialog("Name"));
                ps.setString(2, JOptionPane.showInputDialog("Email"));
                ps.setString(3, JOptionPane.showInputDialog("Phone"));

                ps.executeUpdate();

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // UPDATE
        update.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) return;

            int id = (int) model.getValueAt(r, 0);

            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

                PreparedStatement ps = c.prepareStatement(
                        "UPDATE customers SET phone=? WHERE customer_id=?");

                ps.setString(1, JOptionPane.showInputDialog("New Phone"));
                ps.setInt(2, id);

                ps.executeUpdate();

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // DELETE
        delete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) return;

            int id = (int) model.getValueAt(r, 0);

            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM customers WHERE customer_id=?");

                ps.setInt(1, id);
                ps.executeUpdate();

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btn, BorderLayout.SOUTH);

        return panel;
    }

    // ================= ACCOUNTS =================
    JPanel accountPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Account No", "Type", "Balance", "Customer ID"}, 0);

        JTable table = new JTable(model);

        JPanel btn = new JPanel();
        JButton load = new JButton("Load");
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        btn.add(load); btn.add(add); btn.add(update); btn.add(delete);

        load.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS);
                 Statement s = c.createStatement()) {

                ResultSet rs = s.executeQuery("SELECT * FROM accounts");

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("account_id"),
                        rs.getString("account_number"),
                        rs.getString("account_type"),
                        rs.getDouble("balance"),
                        rs.getInt("customer_id")
                    });
                }

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        add.addActionListener(e -> {
            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO accounts(account_number, account_type, balance, customer_id) VALUES (?, ?, ?, ?)");

                ps.setString(1, JOptionPane.showInputDialog("Account Number"));
                ps.setString(2, JOptionPane.showInputDialog("Type"));
                ps.setDouble(3, Double.parseDouble(JOptionPane.showInputDialog("Balance")));
                ps.setInt(4, Integer.parseInt(JOptionPane.showInputDialog("Customer ID")));

                ps.executeUpdate();

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        update.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) return;

            int id = (int) model.getValueAt(r, 0);

            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

                PreparedStatement ps = c.prepareStatement(
                        "UPDATE accounts SET balance=? WHERE account_id=?");

                ps.setDouble(1, Double.parseDouble(JOptionPane.showInputDialog("New Balance")));
                ps.setInt(2, id);

                ps.executeUpdate();

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        delete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) return;

            int id = (int) model.getValueAt(r, 0);

            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM accounts WHERE account_id=?");

                ps.setInt(1, id);
                ps.executeUpdate();

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btn, BorderLayout.SOUTH);

        return panel;
    }

    // ================= TRANSACTIONS =================
    JPanel transactionPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Account ID", "Type", "Amount"}, 0);

        JTable table = new JTable(model);

        JPanel btn = new JPanel();
        JButton load = new JButton("Load");
        JButton add = new JButton("Add");
        JButton delete = new JButton("Delete");

        btn.add(load); btn.add(add); btn.add(delete);

        load.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS);
                 Statement s = c.createStatement()) {

                ResultSet rs = s.executeQuery("SELECT * FROM transactions");

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("transaction_id"),
                        rs.getInt("account_id"),
                        rs.getString("transaction_type"),
                        rs.getDouble("amount")
                    });
                }

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        add.addActionListener(e -> {
            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO transactions(account_id, transaction_type, amount) VALUES (?, ?, ?)");

                ps.setInt(1, Integer.parseInt(JOptionPane.showInputDialog("Account ID")));
                ps.setString(2, JOptionPane.showInputDialog("Type (Deposit/Withdrawal)"));
                ps.setDouble(3, Double.parseDouble(JOptionPane.showInputDialog("Amount")));

                ps.executeUpdate();

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        delete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) return;

            int id = (int) model.getValueAt(r, 0);

            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM transactions WHERE transaction_id=?");

                ps.setInt(1, id);
                ps.executeUpdate();

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btn, BorderLayout.SOUTH);

        return panel;
    }

    public static void main(String[] args) {
        new CRM_GUI();
    }
}