package BUS;

import DAO.DiscountDAO;
import DTO.DiscountDTO;
import java.util.ArrayList;
import java.sql.Date;

public class DiscountBUS {
    private ArrayList<DiscountDTO> listDiscount;
    private DiscountDAO discountDAO = DiscountDAO.getInstance();

    public DiscountBUS() {
        readData();
    }

    public void readData() {
        if (listDiscount == null) listDiscount = new ArrayList<>();
        listDiscount = discountDAO.selectAll();
    }

    public String addDiscount(DiscountDTO d) {
        for (DiscountDTO existing : listDiscount) {
            if (existing.getCode().equalsIgnoreCase(d.getCode())) {
                return "Error: Discount Code already exists!";
            }
        }
        if (discountDAO.insert(d) > 0) {
            readData();
            return "SUCCESS";
        }
        return "Database Error";
    }

    public String updateDiscount(DiscountDTO d) {
        if (discountDAO.update(d) > 0) {
            for (int i = 0; i < listDiscount.size(); i++) {
                if (listDiscount.get(i).getDiscountId() == d.getDiscountId()) {
                    listDiscount.set(i, d);
                    break;
                }
            }
            return "SUCCESS";
        }
        return "Update Failed";
    }

    public String deleteDiscount(int id) {
        if (discountDAO.delete(id) > 0) {
            listDiscount.removeIf(d -> d.getDiscountId() == id);
            return "SUCCESS";
        }
        return "Delete Failed";
    }

    public DiscountDTO getValidDiscount(String code) {
        Date today = new Date(System.currentTimeMillis());

        for (DiscountDTO d : listDiscount) {
            if (d.getCode().equalsIgnoreCase(code)) {
                if (today.after(d.getStartDate()) && today.before(d.getEndDate())) {
                    return d;
                } else if (today.toString().equals(d.getStartDate().toString()) || today.toString().equals(d.getEndDate().toString())) {
                    return d;
                }
                return null;
            }
        }
        return null;
    }

    public ArrayList<DiscountDTO> getList() {
        if (listDiscount == null) readData();
        return listDiscount;
    }
}