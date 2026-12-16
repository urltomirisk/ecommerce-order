package ecommerce.model;

public class Order {
    private int id;
    private String customerName;
    private String product;
    private double totalPrice;

    public Order() {
    }

    public Order(int id, String customerName, String product, double totalPrice) {
        this.id = id;
        this.customerName = customerName;
        this.product = product;
        this.totalPrice = totalPrice;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    @Override
    public String toString() {
        return "Order{id=" + id + ", customerName='" + customerName + "', product='" + product
                + "', totalPrice=" + totalPrice + "}";
    }
}