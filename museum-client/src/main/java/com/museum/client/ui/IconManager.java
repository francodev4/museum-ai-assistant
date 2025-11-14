package com.museum.client.ui;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * Gestionnaire d'icônes professionnelles pour l'application Museum AI Assistant
 */
public class IconManager {
    
    // Couleurs des icônes
    private static final Color PRIMARY_COLOR = Color.web("#2C3E50");
    private static final Color ACCENT_COLOR = Color.web("#3498DB");
    private static final Color SUCCESS_COLOR = Color.web("#27AE60");
    private static final Color WARNING_COLOR = Color.web("#F39C12");
    private static final Color DANGER_COLOR = Color.web("#E74C3C");
    
    // Icônes SVG (Material Design Icons)
    private static final String ARTWORK_ICON = "M12,2A10,10 0 0,0 2,12A10,10 0 0,0 12,22A10,10 0 0,0 22,12A10,10 0 0,0 12,2M12,4A8,8 0 0,1 20,12A8,8 0 0,1 12,20A8,8 0 0,1 4,12A8,8 0 0,1 12,4M12,6A6,6 0 0,0 6,12A6,6 0 0,0 12,18A6,6 0 0,0 18,12A6,6 0 0,0 12,6M12,8A4,4 0 0,1 16,12A4,4 0 0,1 12,16A4,4 0 0,1 8,12A4,4 0 0,1 12,8Z";
    private static final String CAMERA_ICON = "M4,4H7L9,2H15L17,4H20A2,2 0 0,1 22,6V18A2,2 0 0,1 20,20H4A2,2 0 0,1 2,18V6A2,2 0 0,1 4,4M12,7A5,5 0 0,0 7,12A5,5 0 0,0 12,17A5,5 0 0,0 17,12A5,5 0 0,0 12,7M12,9A3,3 0 0,1 15,12A3,3 0 0,1 12,15A3,3 0 0,1 9,12A3,3 0 0,1 12,9Z";
    private static final String FOLDER_ICON = "M10,4H4C2.89,4 2,4.89 2,6V18A2,2 0 0,0 4,20H20A2,2 0 0,0 22,18V8C22,6.89 21.1,6 20,6H12L10,4Z";
    private static final String SEARCH_ICON = "M9.5,3A6.5,6.5 0 0,1 16,9.5C16,11.11 15.41,12.59 14.44,13.73L14.71,14H15.5L20.5,19L19,20.5L14,15.5V14.71L13.73,14.44C12.59,15.41 11.11,16 9.5,16A6.5,6.5 0 0,1 3,9.5A6.5,6.5 0 0,1 9.5,3M9.5,5C7,5 5,7 5,9.5C5,12 7,14 9.5,14C12,14 14,12 14,9.5C14,7 12,5 9.5,5Z";
    private static final String CHAT_ICON = "M12,3C17.5,3 22,6.58 22,11C22,15.42 17.5,19 12,19C10.76,19 9.57,18.82 8.47,18.5C5.55,21 2,21 2,21C4.33,18.67 4.7,17.1 4.75,16.5C3.05,15.07 2,13.13 2,11C2,6.58 6.5,3 12,3Z";
    private static final String ROBOT_ICON = "M12,2A2,2 0 0,1 14,4C14,4.74 13.6,5.39 13,5.73V7H14A7,7 0 0,1 21,14H22A1,1 0 0,1 23,15V18A1,1 0 0,1 22,19H21A7,7 0 0,1 14,26H10A7,7 0 0,1 3,19H2A1,1 0 0,1 1,18V15A1,1 0 0,1 2,14H3A7,7 0 0,1 10,7H11V5.73C10.4,5.39 10,4.74 10,4A2,2 0 0,1 12,2M12,4A0.5,0.5 0 0,0 11.5,4.5A0.5,0.5 0 0,0 12,5A0.5,0.5 0 0,0 12.5,4.5A0.5,0.5 0 0,0 12,4M10,9A5,5 0 0,0 5,14V17A5,5 0 0,0 10,22H14A5,5 0 0,0 19,17V14A5,5 0 0,0 14,9H10M8.5,11A1.5,1.5 0 0,1 10,12.5A1.5,1.5 0 0,1 8.5,14A1.5,1.5 0 0,1 7,12.5A1.5,1.5 0 0,1 8.5,11M15.5,11A1.5,1.5 0 0,1 17,12.5A1.5,1.5 0 0,1 15.5,14A1.5,1.5 0 0,1 14,12.5A1.5,1.5 0 0,1 15.5,11M8,15H16V16H8V15Z";
    private static final String SAVE_ICON = "M15,9H5V5H15M12,19A3,3 0 0,1 9,16A3,3 0 0,1 12,13A3,3 0 0,1 15,16A3,3 0 0,1 12,19M17,3H5C3.89,3 3,3.9 3,5V19A2,2 0 0,0 5,21H19A2,2 0 0,0 21,19V7L17,3Z";
    private static final String SEND_ICON = "M2,21L23,12L2,3V10L17,12L2,14V21Z";
    private static final String ADD_ICON = "M19,13H13V19H11V13H5V11H11V5H13V11H19V13Z";
    private static final String DELETE_ICON = "M19,4H15.5L14.5,3H9.5L8.5,4H5V6H19M6,19A2,2 0 0,0 8,21H16A2,2 0 0,0 18,19V7H6V19Z";
    private static final String PLAY_ICON = "M8,5.14V19.14L19,12.14L8,5.14Z";
    private static final String STOP_ICON = "M18,18H6V6H18V18Z";
    private static final String CAPTURE_ICON = "M13,3A9,9 0 0,0 4,12H1L4.89,15.89L4.96,15.82L9,12H6A7,7 0 0,1 13,5A7,7 0 0,1 20,12A7,7 0 0,1 13,19C11.07,19 9.32,18.21 8.06,16.94L6.64,18.36C8.27,20 10.5,21 13,21A9,9 0 0,0 22,12A9,9 0 0,0 13,3Z";
    
    /**
     * Crée une icône SVG avec la couleur spécifiée
     */
    public static Node createIcon(String svgPath, Color color, double size) {
        SVGPath icon = new SVGPath();
        icon.setContent(svgPath);
        icon.setFill(color);
        icon.setScaleX(size / 24.0); // Les icônes sont conçues pour 24x24
        icon.setScaleY(size / 24.0);
        return icon;
    }
    
    /**
     * Crée une icône avec la couleur primaire
     */
    public static Node createIcon(String svgPath, double size) {
        return createIcon(svgPath, PRIMARY_COLOR, size);
    }
    
    // Méthodes spécifiques pour chaque icône
    
    public static Node getArtworkIcon(double size) {
        return createIcon(ARTWORK_ICON, ACCENT_COLOR, size);
    }
    
    public static Node getCameraIcon(double size) {
        return createIcon(CAMERA_ICON, PRIMARY_COLOR, size);
    }
    
    public static Node getFolderIcon(double size) {
        return createIcon(FOLDER_ICON, ACCENT_COLOR, size);
    }
    
    public static Node getSearchIcon(double size) {
        return createIcon(SEARCH_ICON, Color.web("#9B59B6"), size);
    }
    
    public static Node getChatIcon(double size) {
        return createIcon(CHAT_ICON, ACCENT_COLOR, size);
    }
    
    public static Node getRobotIcon(double size) {
        return createIcon(ROBOT_ICON, ACCENT_COLOR, size);
    }
    
    public static Node getSaveIcon(double size) {
        return createIcon(SAVE_ICON, SUCCESS_COLOR, size);
    }
    
    public static Node getSendIcon(double size) {
        return createIcon(SEND_ICON, ACCENT_COLOR, size);
    }
    
    public static Node getAddIcon(double size) {
        return createIcon(ADD_ICON, SUCCESS_COLOR, size);
    }
    
    public static Node getDeleteIcon(double size) {
        return createIcon(DELETE_ICON, DANGER_COLOR, size);
    }
    
    public static Node getPlayIcon(double size) {
        return createIcon(PLAY_ICON, SUCCESS_COLOR, size);
    }
    
    public static Node getStopIcon(double size) {
        return createIcon(STOP_ICON, DANGER_COLOR, size);
    }
    
    public static Node getCaptureIcon(double size) {
        return createIcon(CAPTURE_ICON, WARNING_COLOR, size);
    }
    
    /**
     * Crée un texte d'icône Unicode (fallback pour certaines icônes)
     */
    public static Text createUnicodeIcon(String unicode, Color color, double size) {
        Text icon = new Text(unicode);
        icon.setFill(color);
        icon.setFont(Font.font("Segoe UI Symbol", size));
        return icon;
    }
    
    // Icônes Unicode de fallback
    public static Text getUnicodeArtIcon(double size) {
        return createUnicodeIcon("🎨", ACCENT_COLOR, size);
    }
    
    public static Text getUnicodeCameraIcon(double size) {
        return createUnicodeIcon("📷", PRIMARY_COLOR, size);
    }
    
    public static Text getUnicodeRobotIcon(double size) {
        return createUnicodeIcon("🤖", ACCENT_COLOR, size);
    }
}
