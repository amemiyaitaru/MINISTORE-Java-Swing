package Utils;

import java.awt.Image;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

public class VietQRGenerator {

    // --- CONFIGURATION ---
    // Change "MB" to your desired Bank ID (e.g., "VCB", "TCB", "ACB", "VPB", "TPB")
    // If you want to use MoMo, you usually transfer TO a bank account.
    // BUT if the API supports it, you can try "MOMO".
    // Standard Banks:
    // Vietcombank: "VCB"
    // Techcombank: "TCB"
    // MBBank: "MB"
    // TPBank: "TPB"
    private static final String BANK_ID = "MOMO"; // Try "MOMO" or replace with a real Bank ID like "VCB"

    // Replace with your actual MoMo phone number or Bank Account Number
    private static final String ACCOUNT_NO = "0795688747";

    private static final String TEMPLATE = "compact";

    public static ImageIcon generateQR(double amount, String content) {
        try {
            long amountInt = (long) amount;

            // Handle spaces in the content string for URL safety
            String encodedContent = content.replace(" ", "%20");

            // Construct the URL
            String apiUrl = String.format(
                    "https://img.vietqr.io/image/%s-%s-%s.png?amount=%d&addInfo=%s",
                    BANK_ID, ACCOUNT_NO, TEMPLATE, amountInt, encodedContent
            );

            // Load Image
            URL url = new URL(apiUrl);
            Image image = ImageIO.read(url);
            if (image != null) {
                // Resize to fit the JLabel in SalesGUI
                Image scaledImage = image.getScaledInstance(250, 250, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImage);
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Could not generate QR Code: " + e.getMessage());
        }
        return null;
    }
}