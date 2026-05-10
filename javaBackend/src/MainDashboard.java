import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class MainDashboard extends JFrame {

    CardLayout cardLayout;
    JPanel mainPanel;

    private void loadCategories(DefaultTableModel model) {
        model.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM categories");

            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("category_id"),
                        rs.getString("name")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadProducts(DefaultTableModel model) {
        model.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {
            String sql = """
                        SELECT p.product_id, p.name, p.price, p.stock,
                               c.name AS category_name, p.image_path
                        FROM products p
                        LEFT JOIN categories c ON p.category_id = c.category_id
                    """;

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("stock"),
                        rs.getString("category_name"),
                        rs.getString("image_path")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openProductForm(Integer productId, DefaultTableModel model) {

        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();

        JComboBox<String> categoryBox = new JComboBox<>();
        Map<String, Integer> categoryMap = new HashMap<>();

        // Load categories
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM categories");
            while (rs.next()) {
                String name = rs.getString("name");
                int id = rs.getInt("category_id");
                categoryBox.addItem(name);
                categoryMap.put(name, id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        JLabel imageLabel = new JLabel("No file chosen");
        JButton chooseImage = new JButton("Choose Image");
        final String[] imagePath = { null };
        final String[] existingImagePath = { null }; // IMPORTANT

        chooseImage.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();
                imageLabel.setText(file.getName());
                imagePath[0] = file.getAbsolutePath();
            }
        });

        // ---------------- LOAD EXISTING DATA ----------------
        if (productId != null) {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "SELECT * FROM products WHERE product_id=?");
                ps.setInt(1, productId);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    nameField.setText(rs.getString("name"));
                    priceField.setText(String.valueOf(rs.getDouble("price")));
                    stockField.setText(String.valueOf(rs.getInt("stock")));

                    existingImagePath[0] = rs.getString("image_path");
                    imageLabel.setText(existingImagePath[0] != null ? existingImagePath[0] : "No file");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Stock:"));
        panel.add(stockField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryBox);
        panel.add(chooseImage);
        panel.add(imageLabel);

        int result = JOptionPane.showConfirmDialog(null, panel,
                productId == null ? "Add Product" : "Edit Product",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {

            try (Connection con = DBConnection.getConnection()) {

                String selectedCategory = (String) categoryBox.getSelectedItem();
                int categoryId = categoryMap.get(selectedCategory);

                String relativePath = null;

                // ---------------- IMAGE HANDLING ----------------
                try {
                    if (imagePath[0] != null) {
                        File source = new File(imagePath[0]);

                        String destFolder = "C:\\Users\\Admin\\apache-tomcat-10.1.54-windows-x64\\apache-tomcat-10.1.54\\webapps\\ecommerce\\images\\";
                        new File(destFolder).mkdirs();

                        String fileName = System.currentTimeMillis() + "_" + source.getName(); // avoid duplicates
                        File dest = new File(destFolder + fileName);

                        // copy if different
                        if (!source.getAbsolutePath().equalsIgnoreCase(dest.getAbsolutePath())) {
                            Files.copy(source.toPath(), dest.toPath(),
                                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                        }

                        relativePath = "images/" + fileName;
                    } else {
                        // KEEP OLD IMAGE if editing
                        relativePath = existingImagePath[0];
                    }

                    System.out.println("Saving image path: " + relativePath);

                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Image error: " + e.getMessage());
                }

                // ---------------- DB OPERATIONS ----------------
                if (productId == null) {
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO products(name, price, stock, category_id, image_path) VALUES (?, ?, ?, ?, ?)");
                    ps.setString(1, nameField.getText());
                    ps.setDouble(2, Double.parseDouble(priceField.getText()));
                    ps.setInt(3, Integer.parseInt(stockField.getText()));
                    ps.setInt(4, categoryId);
                    ps.setString(5, relativePath);
                    ps.executeUpdate();

                } else {
                    PreparedStatement ps = con.prepareStatement(
                            "UPDATE products SET name=?, price=?, stock=?, category_id=?, image_path=? WHERE product_id=?");
                    ps.setString(1, nameField.getText());
                    ps.setDouble(2, Double.parseDouble(priceField.getText()));
                    ps.setInt(3, Integer.parseInt(stockField.getText()));
                    ps.setInt(4, categoryId);
                    ps.setString(5, relativePath);
                    ps.setInt(6, productId);
                    ps.executeUpdate();
                }

                loadProducts(model);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public MainDashboard() {
        setTitle("E-Commerce Admin Panel");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(2, 1));
        sidebar.setPreferredSize(new Dimension(150, 0));

        JButton btnCategories = new JButton("Categories");
        JButton btnProducts = new JButton("Products");

        sidebar.add(btnCategories);
        sidebar.add(btnProducts);

        // Main Panel (CardLayout)
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Add pages
        mainPanel.add(createCategoryPanel(), "CATEGORIES");
        mainPanel.add(createProductPanel(), "PRODUCTS");

        // Button actions
        btnCategories.addActionListener(e -> cardLayout.show(mainPanel, "CATEGORIES"));
        btnProducts.addActionListener(e -> cardLayout.show(mainPanel, "PRODUCTS"));

        // Layout
        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // ---------------- CATEGORY PANEL ----------------
    private JPanel createCategoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] cols = { "ID", "Name" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        loadCategories(model);

        // Buttons
        JPanel topPanel = new JPanel();
        JButton add = new JButton("Add");
        JButton edit = new JButton("Edit");
        JButton delete = new JButton("Delete");

        topPanel.add(add);
        topPanel.add(edit);
        topPanel.add(delete);

        // ---------------- ADD ----------------
        add.addActionListener(e -> {
            String name = JOptionPane.showInputDialog("Enter category name:");
            if (name != null && !name.isEmpty()) {
                try (Connection con = DBConnection.getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO categories(name) VALUES (?)");
                    ps.setString(1, name);
                    ps.executeUpdate();
                    loadCategories(model);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        // ---------------- EDIT ----------------
        edit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Select a row first");
                return;
            }

            int id = (int) model.getValueAt(row, 0);
            String currentName = (String) model.getValueAt(row, 1);

            String newName = JOptionPane.showInputDialog("Edit name:", currentName);

            if (newName != null && !newName.isEmpty()) {
                try (Connection con = DBConnection.getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                            "UPDATE categories SET name=? WHERE category_id=?");
                    ps.setString(1, newName);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                    loadCategories(model);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        // ---------------- DELETE ----------------
        delete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Select a row first");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            int confirm = JOptionPane.showConfirmDialog(null, "Delete this category?");
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection con = DBConnection.getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                            "DELETE FROM categories WHERE category_id=?");
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    loadCategories(model);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // ---------------- PRODUCT PANEL ----------------
    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] cols = { "ID", "Name", "Price", "Stock", "Category", "Image" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        loadProducts(model);

        JPanel topPanel = new JPanel();
        JButton add = new JButton("Add");
        JButton edit = new JButton("Edit");
        JButton delete = new JButton("Delete");

        topPanel.add(add);
        topPanel.add(edit);
        topPanel.add(delete);

        // ADD
        add.addActionListener(e -> openProductForm(null, model));

        // EDIT
        edit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Select a row");
                return;
            }
            int id = (int) model.getValueAt(row, 0);
            openProductForm(id, model);
        });

        // DELETE
        delete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1)
                return;

            int id = (int) model.getValueAt(row, 0);

            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM products WHERE product_id=?");
                ps.setInt(1, id);
                ps.executeUpdate();
                loadProducts(model);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    public static void main(String[] args) {
        new MainDashboard();
    }
}