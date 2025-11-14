package com.museum.client.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class AIConfig {
    private static final String ENV_FILE = ".env";
    private static final Properties envProperties = new Properties();
    
    // Clé OpenRouter chargée depuis .env ou variable d'environnement
    public static final String API_KEY;
    
    static {
        // Charger les variables d'environnement depuis .env
        loadEnvironmentVariables();
        
        // Récupérer la clé API (priorité: variable système > fichier .env)
        String apiKey = System.getenv("OPENROUTER_API_KEY");
        if (apiKey == null || apiKey.trim().isEmpty()) {
            apiKey = envProperties.getProperty("OPENROUTER_API_KEY");
        }
        
        API_KEY = apiKey;
        
        // DEBUG : Méthode pour vérifier la clé
        if (API_KEY != null && !API_KEY.trim().isEmpty()) {
            System.out.println("🔑 OpenRouter/DeepSeek clé chargée: " + 
                              API_KEY.substring(0, Math.min(15, API_KEY.length())) + "...");
        } else {
            System.err.println("⚠️ ATTENTION: Clé API OpenRouter non trouvée!");
            System.err.println("   Créez un fichier .env avec OPENROUTER_API_KEY=votre_clé");
        }
    }
    
    /**
     * Charge les variables d'environnement depuis le fichier .env
     */
    private static void loadEnvironmentVariables() {
        try {
            Path envPath = Paths.get(ENV_FILE);
            if (Files.exists(envPath)) {
                Files.lines(envPath)
                    .filter(line -> !line.trim().isEmpty() && !line.trim().startsWith("#"))
                    .forEach(line -> {
                        String[] parts = line.split("=", 2);
                        if (parts.length == 2) {
                            envProperties.setProperty(parts[0].trim(), parts[1].trim());
                        }
                    });
                System.out.println("✅ Fichier .env chargé avec succès");
            } else {
                System.out.println("ℹ️ Fichier .env non trouvé, utilisation des variables système");
            }
        } catch (IOException e) {
            System.err.println("⚠️ Erreur lors du chargement du fichier .env: " + e.getMessage());
        }
    }
    
    /**
     * Récupère une propriété de configuration
     */
    public static String getProperty(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            value = envProperties.getProperty(key, defaultValue);
        }
        return value;
    }
}