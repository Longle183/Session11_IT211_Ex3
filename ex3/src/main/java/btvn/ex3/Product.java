package btvn.ex3;

public class Product {

    private String id;
    private int stock;
    private double price;

    public Product(String id, int stock, double price) {
        this.id = id;
        this.stock = stock;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public int getStock() {
        return stock;
    }

    public double getPrice() {
        return price;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}