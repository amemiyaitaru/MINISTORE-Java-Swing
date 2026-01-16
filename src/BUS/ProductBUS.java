package BUS;

import DAO.ProductDAO;
import DTO.ProductsDTO;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class ProductBUS {

    private ArrayList<ProductsDTO> listProduct;
    private ProductDAO productDAO = ProductDAO.getInstance();

    public ProductBUS() {
        readData();
    }

    public void readData() {
        if (listProduct == null) {
            listProduct = new ArrayList<>();
        }
        listProduct = productDAO.selectAll();
    }

    public String addProduct(ProductsDTO newProductCandidate) {
        for (ProductsDTO existingProduct : listProduct) {
            if (existingProduct.getBarcode().equals(newProductCandidate.getBarcode())) {
                return "Error: Barcode already exists!";
            }
        }
        if (productDAO.insert(newProductCandidate) > 0) {
            readData();
            return "SUCCESS";
        }
        return "Database Error: Could not add product.";
    }

    public String updateProduct(ProductsDTO updatedVersion) {
        if (productDAO.update(updatedVersion) > 0) {
            for (int i = 0; i < listProduct.size(); i++) {
                if (listProduct.get(i).getProduct_id() == updatedVersion.getProduct_id()) {
                    listProduct.set(i, updatedVersion);
                    break;
                }
            }
            return "SUCCESS";
        }
        return "Update Failed";
    }

    public String deleteProduct(int productId) {
        if (productDAO.delete(productId) > 0) {
            listProduct.removeIf(p -> p.getProduct_id() == productId);
            return "SUCCESS";
        }
        return "Delete Failed";
    }

    public ProductsDTO getProductByBarcode(String barcode) {
        for (ProductsDTO p : listProduct) {
            if (p.getBarcode().equals(barcode)) {
                return p;
            }
        }
        return productDAO.selectByBarcode(barcode);
    }

    public ProductsDTO getProductById(int id) {
        for (ProductsDTO p : listProduct) {
            if (p.getProduct_id() == id) {
                return p;
            }
        }
        return null;
    }

    public ArrayList<ProductsDTO> searchProduct(String keyword) {
        if (listProduct == null) readData();
        if (keyword == null || keyword.trim().isEmpty()) return listProduct;

        String lowerKey = keyword.toLowerCase();
        return listProduct.stream()
                .filter(p -> p.getName().toLowerCase().contains(lowerKey))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<ProductsDTO> getList() {
        if (listProduct == null) readData();
        return listProduct;
    }
}