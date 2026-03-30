package projet.ui;

import java.awt.Color;
import java.awt.Font;

public class Theme {
    
    // Palette de couleurs (Inspiré Material Design / Modern)
    public static final Color PRIMARY = new Color(63, 81, 181); // Indigo
    public static final Color PRIMARY_DARK = new Color(48, 63, 159);
    public static final Color ACCENT = new Color(255, 64, 129); // Pink/Red Accent
    public static final Color BACKGROUND = new Color(245, 245, 245); // Light Gray
    public static final Color PANEL_BG = new Color(255, 255, 255); // White
    public static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    public static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    public static final Color SUCCESS = new Color(76, 175, 80); // Green
    public static final Color DANGER = new Color(244, 67, 54); // Red
    public static final Color WARNING = new Color(255, 152, 0); // Orange

    // Polices
    public static final Font FONT_TITLE = new Font("Verdana", Font.BOLD, 26);
    public static final Font FONT_REGULAR = new Font("Verdana", Font.PLAIN, 18);
    public static final Font FONT_BOLD = new Font("Verdana", Font.BOLD, 18);
    public static final Font FONT_SMALL = new Font("Verdana", Font.PLAIN, 14);

    public static void applyGlobalFonts() {
        javax.swing.UIManager.put("Label.font", FONT_BOLD);
        javax.swing.UIManager.put("TextField.font", FONT_REGULAR);
        javax.swing.UIManager.put("PasswordField.font", FONT_REGULAR);
        javax.swing.UIManager.put("TextArea.font", FONT_REGULAR);
        javax.swing.UIManager.put("ComboBox.font", FONT_REGULAR);
        javax.swing.UIManager.put("Button.font", FONT_BOLD);
        javax.swing.UIManager.put("Table.font", FONT_REGULAR);
        javax.swing.UIManager.put("TableHeader.font", FONT_BOLD);
        javax.swing.UIManager.put("TitledBorder.font", FONT_BOLD);
    }
}
