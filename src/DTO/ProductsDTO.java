package DTO;

public class ProductsDTO {
    // ------Attributes------
    private int product_id;
    private String barcode;
    private String name;
    private int  quantity;
    private double price;
    private String img_path;
    private int is_deleted;

    // ------Constructors------
    // Empty
    public ProductsDTO(){

    }

    // Full
    public ProductsDTO(int product_id, String barcode, String name, int quantity, double price, String img_path, int is_deleted) {
        this.product_id = product_id;
        this.barcode = barcode;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.img_path = img_path;
        this.is_deleted = is_deleted;
    }


    //  Getters and Setters
        public int getProduct_id() {
            return product_id;
        }

        public void setProduct_id(int product_id) {
            this.product_id = product_id;
        }

        public String getBarcode() {
            return barcode;
        }

        public void setBarcode(String barcode) {
            this.barcode = barcode;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public String getImg_path() {
            return img_path;
        }

        public void setImg_path(String img_path) {
            this.img_path = img_path;
        }

        public int getIs_deleted() {
            return is_deleted;
        }

        public void setIs_deleted(int is_deleted) {
            this.is_deleted = is_deleted;
        }
    }

