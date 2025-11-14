package com.museum.client.webcam;

import com.github.sarxos.webcam.Webcam;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;

public class WebcamService {
    
    private Webcam webcam;
    private boolean isStreaming = false;
    private ImageView previewImageView;
    
    public WebcamService() {
        initializeWebcam();
    }
    
    private void initializeWebcam() {
        try {
            webcam = Webcam.getDefault();
            if (webcam != null) {
                // Choisir une résolution appropriée
                if (webcam.getViewSizes().length > 1) {
                    webcam.setViewSize(webcam.getViewSizes()[1]); // Résolution moyenne
                }
                System.out.println("✅ Webcam initialisée: " + webcam.getName());
            } else {
                System.err.println("❌ Aucune webcam détectée");
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur initialisation webcam: " + e.getMessage());
            webcam = null;
        }
    }
    
    public boolean isAvailable() {
        return webcam != null;
    }
    
    public void startPreview(ImageView imageView) {
        if (!isAvailable()) {
            System.err.println("❌ Webcam non disponible");
            return;
        }
        
        this.previewImageView = imageView;
        
        CompletableFuture.runAsync(() -> {
            try {
                if (!webcam.isOpen()) {
                    webcam.open();
                }
                isStreaming = true;
                
                System.out.println("📹 Démarrage du streaming webcam...");
                
                while (isStreaming && webcam.isOpen()) {
                    BufferedImage bufferedImage = webcam.getImage();
                    if (bufferedImage != null) {
                        Image fxImage = SwingFXUtils.toFXImage(bufferedImage, null);
                        
                        Platform.runLater(() -> {
                            if (previewImageView != null && isStreaming) {
                                previewImageView.setImage(fxImage);
                            }
                        });
                    }
                    
                    try {
                        Thread.sleep(100); // ~10 FPS pour éviter la surcharge
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                
            } catch (Exception e) {
                System.err.println("❌ Erreur streaming webcam: " + e.getMessage());
                Platform.runLater(() -> stopPreview());
            }
        });
        
        System.out.println("📹 Aperçu webcam démarré");
    }
    
    public void stopPreview() {
        isStreaming = false;
        if (webcam != null && webcam.isOpen()) {
            try {
                webcam.close();
                System.out.println("⏹️ Webcam fermée");
            } catch (Exception e) {
                System.err.println("❌ Erreur fermeture webcam: " + e.getMessage());
            }
        }
        
        if (previewImageView != null) {
            Platform.runLater(() -> previewImageView.setImage(null));
        }
        
        System.out.println("⏹️ Aperçu webcam arrêté");
    }
    
    public BufferedImage captureImage() {
        try {
            if (webcam != null && webcam.isOpen()) {
                BufferedImage image = webcam.getImage();
                System.out.println("🔍 DEBUG WebcamService.captureImage:");
                System.out.println("   - image capturée = " + (image != null ? "NON NULL" : "NULL"));
                if (image != null) {
                    System.out.println("   - dimensions = " + image.getWidth() + "x" + image.getHeight());
                }
                return image;
            } else {
                System.err.println("❌ Webcam non disponible pour capture");
                return null;
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur capture webcam: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    public Image captureImageFX() {
        if (!isAvailable()) {
            System.err.println("❌ Webcam non disponible");
            return null;
        }
        
        try {
            // S'assurer que la webcam est ouverte
            if (!webcam.isOpen()) {
                webcam.open();
            }
            
            BufferedImage bufferedImage = webcam.getImage();
            if (bufferedImage != null) {
                System.out.println("📸 Image JavaFX capturée");
                return SwingFXUtils.toFXImage(bufferedImage, null);
            } else {
                System.err.println("❌ BufferedImage webcam null");
                return null;
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur capture ImageFX: " + e.getMessage());
            return null;
        }
    }
    
    public void close() {
        stopPreview();
    }
}
