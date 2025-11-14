package com.museum.common.util;

import java.util.Base64;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import java.io.IOException;

/**
 * Utilitaires pour le traitement d'images
 */
public class ImageUtils {
    
    /**
     * Convertit une BufferedImage en Base64
     */
    public static String imageToBase64(BufferedImage image, String format) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, format, baos);
            byte[] imageBytes = baos.toByteArray();
            return Base64.getEncoder().encodeToString(imageBytes);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la conversion image vers Base64", e);
        }
    }
    
    /**
     * Convertit un Base64 en BufferedImage
     */
    public static BufferedImage base64ToImage(String base64) {
        try {
            byte[] imageBytes = Base64.getDecoder().decode(base64);
            ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes);
            return ImageIO.read(bais);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la conversion Base64 vers image", e);
        }
    }
    
    /**
     * Redimensionne une image en conservant les proportions
     */
    public static BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();
        
        // Calculer les nouvelles dimensions en conservant les proportions
        double widthRatio = (double) targetWidth / originalWidth;
        double heightRatio = (double) targetHeight / originalHeight;
        double ratio = Math.min(widthRatio, heightRatio);
        
        int newWidth = (int) (originalWidth * ratio);
        int newHeight = (int) (originalHeight * ratio);
        
        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2d = resizedImage.createGraphics();
        g2d.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, 
                            java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g2d.dispose();
        
        return resizedImage;
    }
    
    /**
     * Valide le format d'image
     */
    public static boolean isValidImageFormat(String format) {
        return format != null && 
               (format.equalsIgnoreCase("jpg") || 
                format.equalsIgnoreCase("jpeg") || 
                format.equalsIgnoreCase("png") || 
                format.equalsIgnoreCase("bmp"));
    }
}