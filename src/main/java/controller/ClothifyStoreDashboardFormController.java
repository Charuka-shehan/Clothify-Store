package controller;

import db.DBConnection;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.OrderItem;
import model.Product;
import util.AutogenerateId;
import util.Session;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.scene.text.Font;


public class ClothifyStoreDashboardFormController implements Initializable {

    public Label lblUserWelcome;
    public ComboBox combPrSupplierId;
    public ComboBox combPrCategory;
    public ComboBox combPrSize;
    public TextField txtPrQtv;
    public TextField txtPrNewPrice;
    public TextField txtPrOldPrice;
    public TextField txtPrName;
    public TextField txtPrId;
    public Button btnImport;
    public ImageView imageView;
    public ComboBox combEmpSection;
    public ComboBox combEmpPosition;
    public PasswordField txtEmpPassword;
    public TextField txtEmpEmail;
    public TextField txtEmpUserName;
    public TextField txtEmpId;
    public TextField txtSupId;
    public TextField txtsupUserName;
    public TextField txtSupCompany;
    public TextField txtSupEmail;
    public AnchorPane ancherEmployeeRegister;
    public AnchorPane ancherSupplierRegister;
    public AnchorPane anchrInventory;
    public AnchorPane anchrDashboard;
    public GridPane grdpnGridpane;
    public AnchorPane ancherMenu;
    public Label lblGrandTotalPrice;
    public ComboBox cmbProductId;
    public TableView<OrderItem> tblView;
    public TableColumn<OrderItem, Number> colOrderItemNo;
    public TableColumn<OrderItem, String> colProductId;
    public TableColumn<OrderItem, String> colProductName;
    public TableColumn<OrderItem, Spinner<Integer>> colProductQty;
    public TableColumn<OrderItem, Double> colUnitPrice;
    public TableColumn<OrderItem, Double> colUnitTotalPrice;
    public AnchorPane anchrPlaceOrder;
    public TableView<Product> tblInventory;
    public TableColumn<Product, Integer> colInveId;
    public TableColumn<Product, String> colInveProductId;
    public TableColumn<Product, String> colInveProductName;
    public TableColumn<Product, String> colInveProductCatogery;
    public TableColumn<Product, String> colInveProductSize;
    public TableColumn<Product, String> colInveProductChangeType;
    public TableColumn<Product, Integer> colInveProductQtv;
    public TableColumn<Product, Double> colInveProductOldPrice;
    public TableColumn<Product, Double> colInveProductNewPrice;
    public TableColumn<Product, String> colInveProductSupplierId;
    public TableColumn<Product, String> colInveProductUpdatedBy;
    public TableColumn<Product, Timestamp> colInveProductCreatedAt;


    Connection connection = DBConnection.getInstance().getConnection();
    private final ObservableList<String> supplierList = FXCollections.observableArrayList();
    private String imagePath;

    private final ObservableList<OrderItem> orderList = FXCollections.observableArrayList();
    private final ObservableList<String> productIdList = FXCollections.observableArrayList();

    private final ObservableList<Product> inventoryList = FXCollections.observableArrayList();

    public void genEmployeeId() {
        String empUserId = AutogenerateId.autoGenerateUserId(connection, "EMPLOYEE");
        txtEmpId.setText(empUserId);
    }
    public String genSupplierId(){
        String supId = AutogenerateId.autoGenerateSupplierId(connection);
        txtSupId.setText(supId);
        return supId;
    }
    public void genOrderId(){
        String ordId = AutogenerateId.autoGenerateOrderId(connection);

    }

    public void genProductId() {
        String prId = AutogenerateId.autoGenerateProductId(connection);
        txtPrId.setText(prId);
    }

    public int generateNextInventoryId() throws SQLException {
        String sql = "SELECT MAX(inve_id) FROM inventory";
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        int nextId = 1;
        if (rs.next()) {
            nextId = rs.getInt(1) + 1;
        }
        return nextId;
    }



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        anchrDashboard.setVisible(true);

        lblUserWelcome.setText("Welcome back, " + Session.getCurrentUsername());

        genEmployeeId();
        genSupplierId();
        genProductId();

        combPrCategory.getItems().addAll("LADIES", "GENTS", "KIDS");
        combPrSize.getItems().addAll("XR,S,M,L", "XL,2XL,3XL,4XL,5XL","FREESIZE");
        loadSuppliers();

        combEmpPosition.getItems().addAll("CASHIER", "SECTION_WORKER");
        combEmpSection.getItems().addAll("LADIES", "GENTS", "KIDS", "CASHIER");

        txtEmpPassword.setDisable(true);

        combEmpPosition.setOnAction(event -> {
            if ("SECTION_WORKER".equals(combEmpPosition.getValue())) {
                txtEmpPassword.setDisable(true);
            } else {
                txtEmpPassword.setDisable(false);
            }
        });

        loadProducts();

        loadProductId();

        setupTable();

        loadInventoryTable();
        setupTableSelection();
    }


    public void btnSupplierRegisterOnAction(ActionEvent event) {
        anchrDashboard.setVisible(false);
        anchrInventory.setVisible(false);
        ancherEmployeeRegister.setVisible(false);
        ancherSupplierRegister.setVisible(true);
        ancherMenu.setVisible(false);
        anchrPlaceOrder.setVisible(false);

    }

    public void btnEmployeeRegisterOnAction(ActionEvent event) {
        anchrDashboard.setVisible(false);
        anchrInventory.setVisible(false);
        ancherEmployeeRegister.setVisible(true);
        ancherSupplierRegister.setVisible(false);
        ancherMenu.setVisible(false);
        anchrPlaceOrder.setVisible(false);
    }

    public void btnDashboardOnAction(ActionEvent event) {
        anchrDashboard.setVisible(true);
        anchrInventory.setVisible(false);
        ancherEmployeeRegister.setVisible(false);
        ancherSupplierRegister.setVisible(false);
        ancherMenu.setVisible(false);
        anchrPlaceOrder.setVisible(false);
    }

    public void btnInventoryOnAction(ActionEvent event) {
        anchrDashboard.setVisible(false);
        anchrInventory.setVisible(true);
        ancherEmployeeRegister.setVisible(false);
        ancherSupplierRegister.setVisible(false);
        ancherMenu.setVisible(false);
        anchrPlaceOrder.setVisible(false);
    }


    public void btnMenuOnAction(ActionEvent event) {
        ancherMenu.setVisible(true);
        anchrDashboard.setVisible(false);
        anchrInventory.setVisible(false);
        ancherEmployeeRegister.setVisible(false);
        ancherSupplierRegister.setVisible(false);
        anchrPlaceOrder.setVisible(false);
    }

    public void btnPlaceOrderOnAction(ActionEvent event) {
        ancherMenu.setVisible(false);
        anchrDashboard.setVisible(false);
        anchrInventory.setVisible(false);
        ancherEmployeeRegister.setVisible(false);
        ancherSupplierRegister.setVisible(false);
        anchrPlaceOrder.setVisible(true);
    }



    private void loadSuppliers() {
        try {

            Connection conn = DBConnection.getInstance().getConnection();
            String sql = "SELECT id FROM suppliers";
            ResultSet rs = conn.createStatement().executeQuery(sql);

            supplierList.clear();

            while (rs.next()) {
                supplierList.add(rs.getString("id"));
            }
            combPrSupplierId.setItems(supplierList);
            combPrSupplierId.setVisibleRowCount(5);
            enableSupplierSearch();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void enableSupplierSearch() {
        combPrSupplierId.setEditable(true);

        FilteredList<String> filteredItems = new FilteredList<>(supplierList, p -> true);

        combPrSupplierId.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            final TextField editor = combPrSupplierId.getEditor();
            final String selected = (String) combPrSupplierId.getSelectionModel().getSelectedItem();

            if (selected == null || !selected.equals(editor.getText())) {
                filteredItems.setPredicate(item -> {
                    if (newVal == null || newVal.isEmpty()) {
                        return true;
                    }
                    return item.toLowerCase().contains(newVal.toLowerCase());
                });

                combPrSupplierId.setItems(FXCollections.observableArrayList(filteredItems));
                combPrSupplierId.show();
            }
        });

    }

    private void loadInventoryTable() {
        inventoryList.clear();
        try {
            String sql = "SELECT * FROM (" +
                    "SELECT *, ROW_NUMBER() OVER (PARTITION BY id ORDER BY created_at DESC) AS rn " +
                    "FROM inventory" +
                    ") t WHERE rn = 1";
            ResultSet rs = connection.createStatement().executeQuery(sql);

            while (rs.next()) {

                String formattedDate = rs.getTimestamp("created_at").toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                Product product = new Product(
                        rs.getInt("inve_id"),
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("size"),
                        rs.getString("change_type"),
                        rs.getInt("quantity"),
                        rs.getDouble("old_price"),
                        rs.getDouble("new_price"),
                        rs.getString("image_url"),
                        rs.getString("supplier_id"),
                        rs.getString("updated_by"),
                        rs.getTimestamp("created_at")
                );
                inventoryList.add(product);
            }

            tblInventory.setItems(inventoryList);

            colInveId.setCellValueFactory(new PropertyValueFactory<>("inveId"));
            colInveProductId.setCellValueFactory(new PropertyValueFactory<>("id"));
            colInveProductName.setCellValueFactory(new PropertyValueFactory<>("name"));
            colInveProductCatogery.setCellValueFactory(new PropertyValueFactory<>("catogery"));
            colInveProductSize.setCellValueFactory(new PropertyValueFactory<>("size"));
            colInveProductChangeType.setCellValueFactory(new PropertyValueFactory<>("changeType"));
            colInveProductQtv.setCellValueFactory(new PropertyValueFactory<>("quantity"));
            colInveProductOldPrice.setCellValueFactory(new PropertyValueFactory<>("oldPrice"));
            colInveProductNewPrice.setCellValueFactory(new PropertyValueFactory<>("newPrice"));
            colInveProductSupplierId.setCellValueFactory(new PropertyValueFactory<>("supplierId"));
            colInveProductUpdatedBy.setCellValueFactory(new PropertyValueFactory<>("updatedBy"));
            colInveProductCreatedAt.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setupTableSelection() {
        tblInventory.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                Product selected = newSelection;
                txtPrId.setText(selected.getId());
                txtPrName.setText(selected.getName());
                combPrCategory.setValue(selected.getCatogery());
                combPrSize.setValue(selected.getSize());
                txtPrQtv.setText(String.valueOf(selected.getQuantity()));
                txtPrOldPrice.setText(String.valueOf(selected.getOldPrice()));
                txtPrNewPrice.setText(String.valueOf(selected.getNewPrice()));
                combPrSupplierId.setValue(selected.getSupplierId());

                if (selected.getImageUrl() != null) {
                    imagePath = selected.getImageUrl();
                    imageView.setImage(new Image(selected.getImageUrl()));
                }
            }
        });
    }




    public void btnPrDeleteOnaction(ActionEvent actionEvent) {

        String productId = txtPrId.getText();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to DELETE this product permanently?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    PreparedStatement ps = connection.prepareStatement("DELETE FROM inventory WHERE id = ?");
                    ps.setString(1, productId);
                    int result = ps.executeUpdate();

                    if (result > 0) {
                        showAlert("Product Deleted Successfully!");
                        clearFields();
                        genProductId();
                        loadProducts();
                        loadProductId();
                        loadInventoryTable();
                    } else {
                        showAlert("No product found with ID: " + productId);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Delete Error: " + e.getMessage());
                }
            }
        });
    }

    public void btnPrClearOnaction(ActionEvent event) {
        clearFields();

    }

    public void btnPrReturnOnaction(ActionEvent event)  {
        try {

//            String imgToSave = imagePath;
//
//            if (imgToSave == null || imgToSave.isEmpty()) {
//                String sqlSelectImg = "SELECT image_url FROM inventory WHERE id = ?";
//                PreparedStatement psSelect = connection.prepareStatement(sqlSelectImg);
//                psSelect.setString(1, txtPrId.getText());
//                ResultSet rs = psSelect.executeQuery();
//                if (rs.next()) {
//                    imgToSave = rs.getString("image_url");
//                    Image image = new Image(imgToSave);
//
//                    imageView.setImage(image);
//                    imageView.setFitWidth(260);
//                    imageView.setFitHeight(150);
//                    imageView.setPreserveRatio(false);
//                    imageView.setSmooth(true);
//                    imageView.setCache(true);
//                }
//            }

            String sql = "UPDATE inventory SET " +
                    "name = ?, category = ?, size = ?, change_type = 'RETURN', quantity = ?, " +
                    "old_price = ?, new_price = ?, image_url = ?, supplier_id = ?, updated_by = ?, created_at = NOW() " +
                    "WHERE id = ?";

            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, txtPrName.getText());
            ps.setString(2, (String) combPrCategory.getValue());
            ps.setString(3, (String) combPrSize.getValue());
            ps.setInt(4, Integer.parseInt(txtPrQtv.getText()));
            ps.setDouble(5, Double.parseDouble(txtPrOldPrice.getText()));
            ps.setDouble(6, Double.parseDouble(txtPrNewPrice.getText()));
            ps.setString(7, imagePath);
            ps.setString(8, (String) combPrSupplierId.getValue());
            ps.setString(9, Session.getCurrentUserId());
            ps.setString(10, txtPrId.getText()); // product id

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated > 0) {
                showAlert("Product Updated Successfully!");
            } else {
                showAlert("No product found with ID: " + txtPrId.getText());
            }

            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Update Error: " + e.getMessage());
        }

        genProductId();
        loadProducts();
        loadProductId();
        loadInventoryTable();
    }



    public void btnPrUpdateOnAction(ActionEvent event)  {
        try {
//            String imgToSave = imagePath;
//
//            if (imgToSave == null || imgToSave.isEmpty()) {
//                String sqlSelectImg = "SELECT image_url FROM inventory WHERE id = ?";
//                PreparedStatement psSelect = connection.prepareStatement(sqlSelectImg);
//                psSelect.setString(1, txtPrId.getText());
//                ResultSet rs = psSelect.executeQuery();
//                if (rs.next()) {
//                    imgToSave = rs.getString("image_url");
//                    Image image = new Image(imgToSave);
//
//                    imageView.setImage(image);
//                    imageView.setFitWidth(260);
//                    imageView.setFitHeight(150);
//                    imageView.setPreserveRatio(false);
//                    imageView.setSmooth(true);
//                    imageView.setCache(true);
//                }
//            }

            String sql = "UPDATE inventory SET " +
                    "name = ?, category = ?, size = ?, change_type = 'UPDATE', quantity = ?, " +
                    "old_price = ?, new_price = ?, image_url = ?, supplier_id = ?, updated_by = ?, created_at = NOW() " +
                    "WHERE id = ?";

            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, txtPrName.getText());
            ps.setString(2, (String) combPrCategory.getValue());
            ps.setString(3, (String) combPrSize.getValue());
            ps.setInt(4, Integer.parseInt(txtPrQtv.getText()));
            ps.setDouble(5, Double.parseDouble(txtPrOldPrice.getText()));
            ps.setDouble(6, Double.parseDouble(txtPrNewPrice.getText()));
            ps.setString(7, imagePath);
            ps.setString(8, (String) combPrSupplierId.getValue());
            ps.setString(9, Session.getCurrentUserId());
            ps.setString(10, txtPrId.getText());


            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated > 0) {
                showAlert("Product Updated Successfully!");
            } else {
                showAlert("No product found with ID: " + txtPrId.getText());
            }

            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Update Error: " + e.getMessage());
        }

        genProductId();
        loadProducts();
        loadProductId();
        loadInventoryTable();
    }

    public void btnPrAddOnAction(ActionEvent event) throws SQLException {

        int nextId = generateNextInventoryId();

        try {
            String sql = "INSERT INTO inventory (inve_id, id, name, category, size, change_type, quantity, old_price, new_price, image_url, supplier_id, updated_by) " +
                    "VALUES (?,?, ?, ?, ?, 'ADD', ?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1,nextId);
            ps.setString(2, txtPrId.getText());
            ps.setString(3, txtPrName.getText());
            ps.setString(4, (String) combPrCategory.getValue());
            ps.setString(5, (String) combPrSize.getValue());
            ps.setInt(6, Integer.parseInt(txtPrQtv.getText()));  // returned qty
            ps.setDouble(7, Double.parseDouble(txtPrOldPrice.getText()));
            ps.setDouble(8, Double.parseDouble(txtPrNewPrice.getText()));
            ps.setString(9, imagePath);
            ps.setString(10, (String) combPrSupplierId.getValue());
            ps.setString(11, Session.getCurrentUserId());

            ps.executeUpdate();
            showAlert("Product Added Successfully!");
            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error: " + e.getMessage());
        }
        genProductId();
        loadProducts();
        loadProductId();
        loadInventoryTable();
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.show();
    }

    private void clearFields() {
        txtPrId.clear();
        txtPrName.clear();
        txtPrQtv.clear();
        txtPrOldPrice.clear();
        txtPrNewPrice.clear();
        combPrCategory.getSelectionModel().clearSelection();
        combPrSize.getSelectionModel().clearSelection();
        imageView.setImage(null);
        imagePath = null;
    }



    public void btnImportOnAction(ActionEvent event) throws SQLException {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Product Image");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Img Files", "*.jpg", "*.png", "*.jpeg"));

        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            imagePath = file.toURI().toString();
            Image image = new Image(imagePath);

            imageView.setImage(image);
            imageView.setFitWidth(260);
            imageView.setFitHeight(150);
            imageView.setPreserveRatio(false);
            imageView.setSmooth(true);
            imageView.setCache(true);

        }


    }

    public void btnEmpAddOnAction(ActionEvent event) throws SQLException {


        String id = txtEmpId.getText();
        String name = txtEmpUserName.getText();
        String email = txtEmpEmail.getText();
        String password = txtEmpPassword.getText();
        String position = combEmpPosition.getValue().toString();
        String section = combEmpSection.getValue().toString();

        if (name.isEmpty() || email.isEmpty() || position == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Fill all required fields.");
            alert.showAndWait();
            return;
        }


            if ("CASHIER".equals(position)) {
                if (password.isEmpty()) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Password is required for CASHIER.");
                    alert.showAndWait();
                    return;
                }

                PreparedStatement preparedStatement = connection.prepareStatement(" INSERT INTO users (id, username, email, password, role ,position ,section ,registered_by) VALUES (?, ?, ?, ?,?,?,?,?)");
                preparedStatement.setObject(1, id);
                preparedStatement.setObject(2, name);
                preparedStatement.setObject(3, email);
                if ("CASHIER".equals(position)) {
                    preparedStatement.setObject(4, password);
                } else {
                    preparedStatement.setObject(4, "SECTION WORKER USE NOT PASSWORD");
                }
                preparedStatement.setObject(5, "EMPLOYEE");
                preparedStatement.setObject(6, position);
                preparedStatement.setObject(7, section);
                preparedStatement.setObject(8, Session.getCurrentUserId());


                int i = preparedStatement.executeUpdate();
                if (i != 0) {
                    txtEmpUserName.requestFocus();
                    txtEmpId.clear();
                    txtEmpUserName.clear();
                    txtEmpEmail.clear();
                    txtEmpPassword.clear();
                    combEmpPosition.getSelectionModel().clearSelection();
                    combEmpSection.getSelectionModel().clearSelection();
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Success.....");
                    alert.showAndWait();

                } else {
                    txtEmpUserName.requestFocus();
                    txtEmpId.clear();
                    txtEmpUserName.clear();
                    txtEmpEmail.clear();
                    txtEmpPassword.clear();
                    combEmpPosition.getSelectionModel().clearSelection();
                    combEmpSection.getSelectionModel().clearSelection();


                    Alert alert = new Alert(Alert.AlertType.ERROR, "Something went wrong.....");
                    alert.showAndWait();
                }

            }

        genEmployeeId();

    }

    public void btnSupAddOnAction(ActionEvent event) {

        String id = txtSupId.getText();
        String userName = txtsupUserName.getText();
        String company = txtSupCompany.getText();
        String email = txtSupEmail.getText();


        try {
            PreparedStatement preparedStatement = connection.prepareStatement("insert into suppliers(id,name,email,company,register_by) values(?,?,?,?,?)");
            preparedStatement.setObject(1,id);
            preparedStatement.setObject(2,userName);
            preparedStatement.setObject(3,email);
            preparedStatement.setObject(4,company);
            preparedStatement.setObject(5,Session.getCurrentUserId());

            int i = preparedStatement.executeUpdate();
            if (i != 0) {
                txtsupUserName.requestFocus();
                txtSupId.clear();
                txtsupUserName.clear();
                txtSupEmail.clear();
                txtSupCompany.clear();

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Success.....");
                alert.showAndWait();

            } else {
                txtsupUserName.requestFocus();
                txtSupId.clear();
                txtsupUserName.clear();
                txtSupEmail.clear();
                txtSupCompany.clear();

                Alert alert = new Alert(Alert.AlertType.ERROR, "Something went wrong.....");
                alert.showAndWait();
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        genSupplierId();
        loadSuppliers();

    }



private void loadProducts() {
    try {

        ResultSet rs = connection.createStatement().executeQuery("SELECT * FROM inventory WHERE change_type IN ('ADD' ,'UPDATE' ,'RETURN' )");
        ArrayList<Product> products = new ArrayList<>();

        while (rs.next()) {
            Product product = new Product(
                    rs.getInt("inve_id"),
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getString("size"),
                    rs.getString("change_type"),
                    rs.getInt("quantity"),
                    rs.getDouble("new_price"),
                    rs.getString("image_url"),
                    rs.getString("supplier_id"),
                    rs.getString("updated_by"),
                    rs.getTimestamp("created_at")
            );
            products.add(product);
        }

        grdpnGridpane.getRowConstraints().clear();
        grdpnGridpane.getColumnConstraints().clear();


        int column = 0;
        int row = 0;

        for (int i = 0; i < products.size(); i++) {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Product_card_form.fxml"));
            AnchorPane card = loader.load();
            ProductCardFormController controller = loader.getController();
            controller.setData(products.get(i));

            grdpnGridpane.add(card, column++, row);
            GridPane.setMargin(card, new Insets(10));

            if (column == 3) {
                column = 0;
                row++;
            }

        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}



    private void loadProductId() {
        try {

            Connection conn = DBConnection.getInstance().getConnection();
            String sql = "SELECT id FROM Inventory";
            ResultSet rs = conn.createStatement().executeQuery(sql);

            productIdList.clear();

            while (rs.next()) {
                productIdList.add(rs.getString("id"));
            }
            cmbProductId.setItems(productIdList);

            cmbProductId.setVisibleRowCount(5);

            enableProductSearch();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void enableProductSearch() {
        cmbProductId.setEditable(true);

        FilteredList<String> filteredItems = new FilteredList<>(productIdList, p -> true);

        cmbProductId.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            final TextField editor = cmbProductId.getEditor();
            final String selected = (String) cmbProductId.getSelectionModel().getSelectedItem();

            if (selected == null || !selected.equals(editor.getText())) {
                filteredItems.setPredicate(item -> {
                    if (newVal == null || newVal.isEmpty()) {
                        return true;
                    }
                    return item.toLowerCase().contains(newVal.toLowerCase());
                });

                cmbProductId.setItems(FXCollections.observableArrayList(filteredItems));
                cmbProductId.show();
            }
        });

    }

    private void setupTable() {
        colOrderItemNo.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(tblView.getItems().indexOf(cellData.getValue()) + 1)
        );
        colProductId.setCellValueFactory(new PropertyValueFactory<>("productId"));
        colProductName.setCellValueFactory(new PropertyValueFactory<>("productName"));

        colProductQty.setCellFactory(column -> new TableCell<>() {
            private final Spinner<Integer> spinner = new Spinner<>();

            @Override
            protected void updateItem(Spinner<Integer> item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    OrderItem orderItem = getTableView().getItems().get(getIndex());
                    int maxQty = orderItem.getAvailableQty();

                    SpinnerValueFactory<Integer> valueFactory =
                            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, maxQty, orderItem.getQuantity());
                    spinner.setValueFactory(valueFactory);
                    spinner.setEditable(true);

                    spinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                        if (oldVal == null || newVal == null) return;

                        int diff = newVal - oldVal;

                        // Update inventory qty based on diff
                        for (Product p : inventoryList) {
                            if (p.getId().equals(orderItem.getProductId())) {
                                p.setQuantity(p.getQuantity() - diff);
                                break;
                            }
                        }
                        tblInventory.refresh();

                        // Update order qty and totals
                        orderItem.setQuantity(newVal);
                        tblView.refresh();
                        updateGrandTotal();
                    });

                    setGraphic(spinner);
                }
            }
        });

        colUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colUnitTotalPrice.setCellValueFactory(new PropertyValueFactory<>("unitTotalPrice"));

        tblView.setItems(orderList);
    }





    public void btnAddProductOnAction(ActionEvent event) {

        String id = cmbProductId.getValue().toString();
        if (id == null) return;

        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT name, quantity, new_price FROM inventory WHERE id = ?");
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String name = rs.getString("name");
                int stockQty = rs.getInt("quantity");
                double price = rs.getDouble("new_price");

                if (stockQty <= 0) {
                    showAlert("Not enough stock available!");
                    return;
                }

                // Reduce stock in inventory table
                for (Product p : inventoryList) {
                    if (p.getId().equals(id)) {
                        p.setQuantity(p.getQuantity() - 1);
                        break;
                    }
                }
                tblInventory.refresh();

                // Add to order list
                OrderItem item = new OrderItem(id, name, stockQty, 1, price);
                orderList.add(item);
                updateGrandTotal();
                tblView.refresh();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateGrandTotal() {
        double total = 0;
        for (OrderItem item : orderList) {
            total += item.getUnitTotalPrice();
        }
        lblGrandTotalPrice.setText("Grand Total Price : RS  " + String.format("%.2f", total));
    }


    public void btnRemoveProductOnAction(ActionEvent event) {
        OrderItem selected = tblView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // Return stock to inventory
            for (Product p : inventoryList) {
                if (p.getId().equals(selected.getProductId())) {
                    p.setQuantity(p.getQuantity() + selected.getQuantity());
                    break;
                }
            }
            tblInventory.refresh();

            // Remove from order list
            orderList.remove(selected);
            updateGrandTotal();
        }
    }


    public void btnChechOutOnAction(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Checkout_form.fxml"));
            AnchorPane pane = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(pane));
            stage.setTitle("Checkout");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void btnClearTableOnAction(ActionEvent event) {
        orderList.clear();
        updateGrandTotal();
    }



}