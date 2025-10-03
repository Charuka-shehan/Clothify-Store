package controller;

import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import model.Product;

public class ProductCardFormController {


    public ImageView imgView;
    public Label lblUnitPrice;
    public Label lblType;
    public Label lblCatogery;
    public Label lblSize;
    public Label lblId;
    public Spinner spinnerQty;


    public void setData(Product product) {
        lblId.setText(product.getId());
        lblCatogery.setText(product.getCatogery());
        lblType.setText(product.getChangeType());
        lblSize.setText(product.getSize());
        lblUnitPrice.setText(String.valueOf(product.getNewPrice()));
        imgView.setImage(new Image(product.getImageUrl(), 260, 150, false, true));



        spinnerQty.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, product.getQuantity(), 1)
        );
    }

    public void btnSellProduct(ActionEvent event) {
    }
}
