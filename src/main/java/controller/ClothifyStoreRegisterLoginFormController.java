package controller;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXPasswordField;
import com.jfoenix.controls.JFXTextField;
import db.DBConnection;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import util.AutogenerateId;
import util.Session;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

public class ClothifyStoreRegisterLoginFormController implements Initializable {


    public JFXButton btnRegister;
    public JFXPasswordField txtPassword;
    public JFXTextField txtUserName;
    public AnchorPane anchrpnSlideForm;
    public JFXPasswordField txtConfirmPassword;
    public Button btnSlideRegister;
    public Button btnSlideBack;
    public Label lblDoesNotMatched1;
    public Label lblDoesNotMatched2;
    public Label lblId;
    public JFXTextField txtUserEmail;
    public JFXPasswordField txtPssword1;
    public JFXTextField txtUserName1;
    public AnchorPane root;

    Connection connection = DBConnection.getInstance().getConnection();

    public void genUserId(){
        String generateUserId = AutogenerateId.autoGenerateUserId(connection,"OWNER");
        lblId.setText(generateUserId);
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        genUserId();
    }


    public void slider(ActionEvent event){
        TranslateTransition slider = new TranslateTransition();
        slider.setNode(anchrpnSlideForm);
        slider.setDuration(Duration.seconds(0.5));

        boolean toRight = event.getSource() == btnSlideRegister;
        slider.setToX(toRight ? 300 : 0);

        slider.setOnFinished(e -> {
            btnSlideRegister.setVisible(!toRight);
            btnSlideBack.setVisible(toRight);
        });

        slider.play();
    }

    public void btnSlideOnAction(ActionEvent event) {

        slider(event);
    }

    public void register(ActionEvent event) {

        String id = lblId.getText();
        String userName = txtUserName.getText();
        String email = txtUserEmail.getText();
        String password = txtPassword.getText();
        String confirmPassword = txtConfirmPassword.getText();


        if (id.trim().isEmpty() || userName.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty() || confirmPassword.trim().isEmpty()){
            txtUserName.requestFocus();
            txtUserName.clear();
            txtUserEmail.clear();
            txtPassword.clear();
            txtConfirmPassword.clear();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Please Enter Your Details.....");
            alert.showAndWait();
            return;
        }

        boolean matched = password.equals(confirmPassword);

        String removeClass = matched ? "border-color" : "textfield";
        String addClass = matched ? "textfield" : "border-color";

        txtPassword.getStyleClass().removeAll(removeClass);
        txtConfirmPassword.getStyleClass().removeAll(removeClass);
        txtPassword.getStyleClass().add(addClass);
        txtConfirmPassword.getStyleClass().add(addClass);

        lblDoesNotMatched1.setVisible(!matched);
        lblDoesNotMatched2.setVisible(!matched);


        if (!matched) {
            txtPassword.requestFocus();
            txtPassword.clear();
            txtConfirmPassword.clear();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Does Not Matched Password.....");
            alert.showAndWait();

        } else if (matched) {
            if (exists(userName, email)) {
                txtUserName.requestFocus();
                txtUserName.clear();
                txtUserEmail.clear();
                txtPassword.clear();
                txtConfirmPassword.clear();
                Alert alert = new Alert(Alert.AlertType.ERROR, "Username or Email already exists!");
                alert.showAndWait();
                return;

            }

            try {
                PreparedStatement preparedStatement = connection.prepareStatement(" INSERT INTO users (id, username, email, password, role) VALUES (?, ?, ?, ?,?)");
                preparedStatement.setObject(1,id);
                preparedStatement.setObject(2,userName);
                preparedStatement.setObject(3,email);
                preparedStatement.setObject(4,password);
                preparedStatement.setObject(5,"OWNER");

                int i = preparedStatement.executeUpdate();
                if (i != 0){
                    txtUserName.requestFocus();
                    txtUserName.clear();
                    txtUserEmail.clear();
                    txtPassword.clear();
                    txtConfirmPassword.clear();
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Success.....");
                    alert.showAndWait();
                    slider(event);
                }else {
                    txtUserName.requestFocus();
                    txtUserName.clear();
                    txtUserEmail.clear();
                    txtPassword.clear();
                    txtConfirmPassword.clear();
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Something went wrong.....");
                    alert.showAndWait();
                }

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

        }

    }

    private boolean exists(String userName, String email) {

        try {
            PreparedStatement ps = connection.prepareStatement("SELECT 1 FROM users WHERE username = ? OR email = ?");
            ps.setString(1, userName);
            ps.setString(2, email);
            ResultSet rs = ps.executeQuery();
            return rs.next(); // if true -> already exists
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void btnRegisterOnAction(ActionEvent event) {
        register(event);
        genUserId();

    }

    public void txtConfirmPasswordOnAction(ActionEvent event) {
        register(event);
        genUserId();

    }

    public void login(){
        String userName = txtUserName1.getText();
        String password = txtPssword1.getText();

        if (userName.trim().isEmpty()||password.trim().isEmpty()){
            Alert alert = new Alert(Alert.AlertType.ERROR, "please Enter Your User name and Password");
            alert.showAndWait();
            return;
        }

        try {
            PreparedStatement preparedStatement = connection.prepareStatement("select * from users where username = ? and password = ?");
            preparedStatement.setObject(1,userName);
            preparedStatement.setObject(2,password);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()){

                String currentUserId = resultSet.getString(1);
                String currentUserName = resultSet.getString(2);
                String currentUserRole = resultSet.getString(6);

                Session.setSession(currentUserId ,currentUserName ,currentUserRole);

                String loginDateTime = LocalDateTime.now().toString();

                PreparedStatement prst = connection.prepareStatement("insert into user_log(user_id,login_time) values (?,?)");
                prst.setString(1,currentUserId);
                prst.setString(2,loginDateTime);
                prst.executeUpdate();

                Stage stage = (Stage)root.getScene().getWindow();
                Scene scene = new Scene(FXMLLoader.load(this.getClass().getResource("/view/clothifystore_dashboard_form.fxml")));
                scene.getStylesheets().add(getClass().getResource("/css/clothifystore_register_login_styles.css").toExternalForm());
                stage.setScene(scene);
                stage.setTitle("Owner DashBoard");
            }else {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid User name or Password...");
                alert.showAndWait();
                txtUserName1.clear();
                txtPssword1.clear();
                txtUserName1.requestFocus();
            }

        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void btnLoginOnAction(ActionEvent event) {
        login();
    }

}


