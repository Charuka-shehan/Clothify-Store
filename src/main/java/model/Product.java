package model;

import lombok.*;

import java.sql.Timestamp;
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Product {

    private int inveId;
    private String id;
    private String name;
    private String catogery;
    private String size;
    private String changeType;
    private int quantity;
    private double oldPrice;
    private double newPrice;
    private String imageUrl;
    private String supplierId;
    private String updatedBy;
    private Timestamp createdAt;


    public Product(int inveId, String id, String name, String catogery, String size, String changeType, int quantity, double newPrice, String imageUrl, String supplierId, String updatedBy, Timestamp createdAt) {
        this.inveId = inveId;
        this.id = id;
        this.name = name;
        this.catogery = catogery;
        this.size = size;
        this.changeType = changeType;
        this.quantity = quantity;
        this.newPrice = newPrice;
        this.imageUrl = imageUrl;
        this.supplierId = supplierId;
        this.updatedBy = updatedBy;
        this.createdAt = createdAt;

    }


}
