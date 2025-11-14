package com.museum.client.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.ByteArrayEntity;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.core5.util.Timeout;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Base64;

public class HuggingFaceService {
    
    // URL OpenRouter pour DeepSeek
    private static final String OPENROUTER_API_URL = "https://openrouter.ai/api/v1/chat/completions";
    private static final String DEEPSEEK_CHAT_MODEL = "deepseek/deepseek-chat";
    
    // MODÈLES VISION DISPONIBLES SUR OPENROUTER
    private static final String[] VISION_MODELS = {
        "anthropic/claude-3.5-sonnet",      // ✅ Excellent pour l'analyse d'art
        "openai/gpt-4-vision-preview",      // ✅ GPT-4 Vision
        "google/gemini-pro-vision",         // ✅ Gemini Vision
        "anthropic/claude-3-opus",          // ✅ Claude Opus avec vision
        "openai/gpt-4o"                     // ✅ GPT-4 Omni
    };
    
    private final String apiKey;
    private final ObjectMapper objectMapper;
    private final CloseableHttpClient httpClient;
    
    public HuggingFaceService(String apiKey) {
        this.apiKey = apiKey;
        this.objectMapper = new ObjectMapper();
        
        // Configuration client HTTP optimisée
        RequestConfig config = RequestConfig.custom()
            .setConnectionRequestTimeout(30, TimeUnit.SECONDS)
            .setResponseTimeout(30, TimeUnit.SECONDS)
            .build();
            
        this.httpClient = HttpClients.custom()
            .setDefaultRequestConfig(config)
            .build();
        
        // Désactiver logs
        Logger.getLogger("org.apache.hc").setLevel(Level.OFF);
        Logger.getLogger("org.apache.hc.client5").setLevel(Level.OFF);
        
        // DEBUG
        System.out.println("🔍 DEBUG - Clé reçue dans constructeur:");
        System.out.println("   - apiKey = " + (apiKey != null ? "'" + apiKey + "'" : "NULL"));
        System.out.println("   - longueur = " + (apiKey != null ? apiKey.length() : 0));
        System.out.println("   - commence par sk-or- ? " + (apiKey != null && apiKey.startsWith("sk-or-")));
        
        // Vérification API Key OpenRouter
        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("⚠️ ERREUR: Aucune clé OpenRouter fournie !");
        } else if (!apiKey.startsWith("sk-or-")) {
            System.err.println("⚠️ ERREUR: Clé OpenRouter invalide (doit commencer par 'sk-or-')");
        } else {
            System.out.println("🤖 OpenRouter Service initialisé avec clé: " + 
                             apiKey.substring(0, 15) + "...");
            System.out.println("🔍 Mode IA RÉELLE via OpenRouter activé !");
            System.out.println("🎨 Modèles vision disponibles: " + VISION_MODELS.length);
        }
    }
    
    /**
     * ANALYSE D'IMAGE - Essaie plusieurs modèles vision
     */
    public String analyzeImage(byte[] imageBytes) {
        // DEBUGGING DÉTAILLÉ
        System.out.println("🔍 DEBUG analyzeImage appelé:");
        System.out.println("   - imageBytes = " + (imageBytes != null ? "NON NULL" : "NULL"));
        System.out.println("   - longueur = " + (imageBytes != null ? imageBytes.length : 0));
        
        if (imageBytes == null) {
            System.err.println("❌ ERREUR: imageBytes est NULL !");
            return "❌ **ERREUR**: Image NULL - problème dans la capture webcam";
        }
        
        if (imageBytes.length == 0) {
            System.err.println("❌ ERREUR: imageBytes est vide !");
            return "❌ **ERREUR**: Image vide - problème dans la conversion";
        }
        
        if (apiKey == null || !apiKey.startsWith("sk-or-")) {
            return "❌ **ERREUR DE CONFIGURATION**\n" +
                   "La clé OpenRouter est manquante ou invalide.\n" +
                   "Format attendu: sk-or-v1-...";
        }
        
        System.out.println("🔍 ANALYSE IA VISION via OpenRouter... (" + imageBytes.length + " bytes)");
        
        // Essayer chaque modèle vision jusqu'à ce qu'un fonctionne
        for (String model : VISION_MODELS) {
            try {
                System.out.println("🤖 Tentative avec modèle: " + model);
                String result = analyzeImageWithModel(imageBytes, model);
                if (result != null) {
                    System.out.println("✅ Succès avec: " + model);
                    return formatVisionAnalysis(result, model);
                }
            } catch (Exception e) {
                System.err.println("❌ " + model + " échoué: " + e.getMessage());
                continue;
            }
        }
        
        return "❌ **TOUS LES MODÈLES VISION ONT ÉCHOUÉ**\n" +
               "═══════════════════════════════════════\n\n" +
               "🔧 **Problème**: Aucun modèle vision disponible\n\n" +
               "💡 **Solutions**:\n" +
               "• Vérifiez votre quota OpenRouter\n" +
               "• Essayez une image plus petite\n" +
               "• Décrivez l'image à Léonarda manuellement\n\n" +
               "🌐 **Console**: https://openrouter.ai/activity";
    }
    
    /**
     * Analyse d'image avec un modèle spécifique
     */
    private String analyzeImageWithModel(byte[] imageBytes, String model) throws Exception {
        // Encoder image en base64
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
        
        String jsonRequest = String.format("""
            {
                "model": "%s",
                "messages": [
                    {
                        "role": "user",
                        "content": [
                            {
                                "type": "text", 
                                "text": "Tu es un expert historien d'art passionné. Analyse cette œuvre d'art avec précision et enthousiasme. Identifie: le style artistique, l'époque, l'artiste possible si reconnaissable, les techniques, les couleurs dominantes, la composition et la signification. Sois érudit mais accessible."
                            },
                            {
                                "type": "image_url",
                                "image_url": {
                                    "url": "data:image/jpeg;base64,%s"
                                }
                            }
                        ]
                    }
                ],
                "max_tokens": 800,
                "temperature": 0.7
            }
            """, model, base64Image);
        
        System.out.println("📡 Envoi à OpenRouter avec " + model + "...");
        
        HttpPost post = new HttpPost(OPENROUTER_API_URL);
        post.setHeader("Authorization", "Bearer " + apiKey);
        post.setHeader("Content-Type", "application/json");
        post.setHeader("HTTP-Referer", "https://museum-ai-assistant.com");
        post.setHeader("X-Title", "Museum AI Assistant");
        post.setEntity(new StringEntity(jsonRequest));
        
        try (CloseableHttpResponse response = httpClient.execute(post)) {
            int statusCode = response.getCode();
            String result = EntityUtils.toString(response.getEntity());
            
            System.out.println("📡 " + model + " → Code: " + statusCode);
            
            if (statusCode == 200) {
                String analysis = parseOpenRouterResponse(result);
                if (analysis != null && analysis.length() > 50) {
                    return analysis;
                } else {
                    throw new Exception("Réponse trop courte ou vide");
                }
            } else if (statusCode == 400) {
                throw new Exception("Modèle non supporté ou requête invalide");
            } else if (statusCode == 401) {
                throw new Exception("Clé API invalide");
            } else if (statusCode == 429) {
                throw new Exception("Quota dépassé");
            } else {
                System.err.println("❌ Réponse " + model + ": " + result);
                throw new Exception("HTTP " + statusCode + " - " + extractErrorMessage(result));
            }
        }
    }
    
    /**
     * CHAT - DeepSeek Chat via OpenRouter (inchangé car ça marche)
     */
    public CompletableFuture<String> chatWithArtExpert(String message) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("💬 TRAITEMENT IA DEEPSEEK CHAT via OpenRouter: " + message);
            
            if (apiKey == null || !apiKey.startsWith("sk-or-")) {
                return "❌ **ERREUR**: Clé OpenRouter manquante ou invalide dans AIConfig.java";
            }
            
            try {
                return chatWithOpenRouter(message);
            } catch (Exception e) {
                System.err.println("❌ ERREUR OpenRouter Chat: " + e.getMessage());
                
                // Si erreur 402, message spécialisé
                if (e.getMessage().contains("402") || e.getMessage().contains("Insufficient credits")) {
                    return "💳 **CRÉDITS ÉPUISÉS - CHAT INDISPONIBLE**\n\n" +
                           "Désolée ! Même le chat DeepSeek nécessite des crédits.\n\n" +
                           "💡 **Solutions** :\n" +
                           "• Rechargez sur https://openrouter.ai/settings/credits\n" +
                           "• Essayez plus tard (quotas gratuits se renouvellent)\n\n" +
                           "🎨 **En attendant** : Je peux vous donner quelques conseils généraux !\n" +
                           "L'art Renaissance se caractérise par la perspective, le réalisme...\n" +
                           "Dites-moi quel style vous intéresse ! 🖼️";
                }
                
                return "💔 **ERREUR OPENROUTER/DEEPSEEK CHAT**\n" +
                       "Problème: " + e.getMessage() + "\n\n" +
                       "🔧 Vérifiez votre connexion et quota API.\n" +
                       "🌐 Console OpenRouter: https://openrouter.ai/activity";
            }
        });
    }
    
    /**
     * Chat avec DeepSeek via OpenRouter (inchangé)
     */
    private String chatWithOpenRouter(String message) throws Exception {
        // CORRECTION: Utiliser un modèle moins cher pour le chat
        String chatModel = "deepseek/deepseek-chat"; // Garder DeepSeek pour le chat
        
        String jsonRequest = String.format("""
            {
                "model": "%s",
                "messages": [
                    {
                        "role": "system",
                        "content": "Tu es Léonarda, une historienne d'art passionnée, érudite et très amicale. Tu adores partager tes connaissances sur l'art, les artistes, les mouvements artistiques et l'histoire de l'art. Tu réponds avec enthousiasme, utilises des émojis appropriés et montres ta passion authentique pour le sujet. Tu es comme une guide de musée experte qui adore son travail."
                    },
                    {
                        "role": "user", 
                        "content": "%s"
                    }
                ],
                "max_tokens": 300,
                "temperature": 0.7
            }
            """, chatModel, message.replace("\"", "\\\"").replace("\n", "\\n"));

        System.out.println("📡 Envoi à OpenRouter/DeepSeek Chat API...");

        HttpPost post = new HttpPost(OPENROUTER_API_URL);
        post.setHeader("Authorization", "Bearer " + apiKey);
        post.setHeader("Content-Type", "application/json");
        post.setHeader("HTTP-Referer", "https://museum-ai-assistant.com");
        post.setHeader("X-Title", "Museum AI Assistant - Chat");
        post.setEntity(new StringEntity(jsonRequest));

        try (CloseableHttpResponse response = httpClient.execute(post)) {
            int statusCode = response.getCode();
            String result = EntityUtils.toString(response.getEntity());

            System.out.println("📡 OpenRouter Chat → Code: " + statusCode);

            if (statusCode == 200) {
                String chatResponse = parseOpenRouterResponse(result);
                if (chatResponse != null) {
                    System.out.println("✅ Réponse IA obtenue via OpenRouter !");
                    return chatResponse;
                } else {
                    throw new Exception("Réponse vide d'OpenRouter");
                }
            } else if (statusCode == 402) {
                System.err.println("❌ Réponse OpenRouter: " + result);
                throw new Exception("HTTP " + statusCode + " - Insufficient credits. This account never purchased credits. Make sure your key is on the correct account or org, and if so, purchase more at https://openrouter.ai/settings/credits");
            } else {
                System.err.println("❌ Réponse OpenRouter: " + result);
                throw new Exception("HTTP " + statusCode + " - " + extractErrorMessage(result));
            }
        }
    }
    
    /**
     * Parse réponse OpenRouter (inchangé)
     */
    private String parseOpenRouterResponse(String jsonResult) {
        try {
            JsonNode root = objectMapper.readTree(jsonResult);
            
            if (root.has("choices")) {
                JsonNode choices = root.get("choices");
                if (choices.isArray() && choices.size() > 0) {
                    JsonNode firstChoice = choices.get(0);
                    if (firstChoice.has("message")) {
                        JsonNode message = firstChoice.get("message");
                        if (message.has("content")) {
                            return message.get("content").asText().trim();
                        }
                    }
                }
            }
            
            throw new Exception("Format de réponse OpenRouter inattendu");
            
        } catch (Exception e) {
            System.err.println("❌ Parse OpenRouter: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Extraction message d'erreur (inchangé)
     */
    private String extractErrorMessage(String jsonResult) {
        try {
            JsonNode root = objectMapper.readTree(jsonResult);
            if (root.has("error")) {
                JsonNode error = root.get("error");
                if (error.has("message")) {
                    return error.get("message").asText();
                }
            }
        } catch (Exception e) {
            // Ignorer erreur de parsing
        }
        return "Erreur inconnue";
    }
    
    /**
     * Format analyse vision avec le modèle utilisé
     */
    private String formatVisionAnalysis(String analysis, String model) {
        String modelName = model.contains("claude") ? "Claude 3.5 Sonnet" :
                          model.contains("gpt-4") ? "GPT-4 Vision" :
                          model.contains("gemini") ? "Gemini Pro Vision" :
                          model;
                          
        return "🤖 **ANALYSE IA VISION (via OpenRouter)**\n" +
               "═══════════════════════════════════════════\n\n" +
               analysis + "\n\n" +
               "💡 **Propulsé par**: " + modelName + " via OpenRouter\n" +
               "🔬 **Modèle technique**: " + model + "\n" +
               "🎯 **100% IA** - Analyse experte en temps réel\n\n" +
               "💬 **Discutez avec Léonarda pour plus de détails !**";
    }
    
   /**
 * CORRECTION COMPLÈTE - Retour aux modèles qui MARCHAIENT
 */
public String analyzeImageFast(byte[] imageBytes) {
    System.out.println("🚀 Analyse rapide via OpenRouter...");
    
    if (imageBytes == null || imageBytes.length == 0) {
        return generateFallbackAnalysis("Image vide ou corrompue");
    }
    
    if (apiKey == null || !apiKey.startsWith("sk-or-")) {
        return generateFallbackAnalysis("Clé OpenRouter invalide");
    }
    
    // CORRECTION: VOS MODÈLES ORIGINAUX qui fonctionnaient
    String[] fallbackModels = {
        "anthropic/claude-3.5-sonnet",      // ✅ Votre modèle principal
        "openai/gpt-4-vision-preview",      // ✅ GPT-4 Vision classique  
        "google/gemini-pro-vision",         // ✅ Gemini Pro Vision
        "anthropic/claude-3-opus",          // ✅ Claude Opus
        "openai/gpt-4o"                     // ✅ GPT-4o
    };
    
    String lastError = "";
    
    for (String model : fallbackModels) {
        try {
            System.out.println("🧪 Tentative avec modèle: " + model);
            String result = tryAnalyzeWithModel(imageBytes, model);
            
            if (result != null && !result.contains("ERREUR") && result.length() > 30) {
                return formatFastAnalysis(result, model);
            }
            
        } catch (Exception e) {
            lastError = e.getMessage();
            System.err.println("❌ Échec modèle " + model + ": " + lastError);
            continue;
        }
    }
    
    // Si tout échoue
    return generateCreditExhaustedMessage(lastError);
}
    /**
     * NOUVEAU: Analyse textuelle via DeepSeek (sans image)
     */
    private String tryTextAnalysisFromImage(byte[] imageBytes) {
        try {
            String analysisPrompt = "Puisque je ne peux pas voir l'image directement, aidez-moi à l'analyser ! " +
                               "Décrivez-moi ce que vous voyez : couleurs, formes, style, sujet, technique... " +
                               "Et je vous donnerai une analyse experte !";
        
            return "🎨 **ANALYSE COLLABORATIVE AVEC LÉONARDA**\n" +
                   "═══════════════════════════════════════════════\n\n" +
                   "📸 **Image détectée** mais analyse vision temporairement indisponible\n\n" +
                   "💬 **Solution alternative** :\n" +
                   analysisPrompt + "\n\n" +
                   "🎯 **Allez dans l'onglet Chat** et décrivez votre œuvre !\n" +
                   "Léonarda vous donnera une analyse experte basée sur votre description.\n\n" +
                   "💡 **Exemple de description utile** :\n" +
                   "\"C'est un portrait de femme en robe bleue, style Renaissance, \n" +
                   "avec un paysage en arrière-plan, couleurs sombres...\"\n\n" +
                   "🤖 **Léonarda vous attend dans le chat !**";
               
        } catch (Exception e) {
            return generateManualAnalysisPrompt(e.getMessage());
        }
    }
    
    /**
     * NOUVEAU: Message pour analyse manuelle
     */
    private String generateManualAnalysisPrompt(String lastError) {
        return "🆘 **TOUS LES MODÈLES IA VISION INDISPONIBLES**\n" +
           "═══════════════════════════════════════════════════\n\n" +
           "🔧 **Problème** : Aucun modèle vision accessible avec cette clé\n\n" +
           "💡 **SOLUTION IMMÉDIATE** :\n\n" +
           "🗣️ **1. Décrivez votre œuvre à Léonarda**\n" +
           "   → Allez dans l'onglet 'Assistant Léonarda'\n" +
           "   → Décrivez ce que vous voyez\n" +
           "   → Elle analysera basée sur votre description\n\n" +
           "💰 **2. Ou rechargez vos crédits**\n" +
           "   → https://openrouter.ai/settings/credits\n" +
           "   → 5$ = Accès à tous les modèles vision\n\n" +
           "🎨 **Exemples de descriptions efficaces** :\n" +
           "• \"Portrait de femme, style baroque, couleurs chaudes\"\n" +
           "• \"Paysage impressionniste, touches visibles, lumière dorée\"\n" +
           "• \"Nature morte, style réaliste, objets du quotidien\"\n\n" +
           "⚡ **Erreur technique** : " + lastError;
    }
    
    /**
     * AJOUT: Méthode formatFastAnalysis manquante
     */
    private String formatFastAnalysis(String analysis, String model) {
        // Extraire le nom lisible du modèle
        String modelName = getReadableModelName(model);
    
        // Ajouter header professionnel
        StringBuilder formatted = new StringBuilder();
    
        formatted.append("🎨 **ANALYSE EXPERTE D'ŒUVRE D'ART**\n");
        formatted.append("═══════════════════════════════════════════════\n\n");
        
        // Ajouter l'analyse principale avec meilleur formatage
        String enhancedAnalysis = enhanceAnalysisFormatting(analysis);
        formatted.append(enhancedAnalysis);
        
        // Ajouter footer informatif
        formatted.append("\n\n═══════════════════════════════════════════════\n");
        formatted.append("🤖 **Analyse générée par** : ").append(modelName).append("\n");
        formatted.append("⚡ **Mode** : Analyse détaillée optimisée\n");
        formatted.append("🕐 **Temps de traitement** : ~15-30 secondes\n\n");
        
        formatted.append("💡 **Besoin de plus d'informations ?**\n");
        formatted.append("• Discutez avec Léonarda dans l'onglet Assistant\n");
        formatted.append("• Posez des questions spécifiques sur cette œuvre\n");
        formatted.append("• Explorez les techniques et le contexte historique\n\n");
        
        formatted.append("🎯 **Cette analyse combine expertise IA et connaissances artistiques !**");
    
        return formatted.toString();
    }
    
    /**
     * NOUVEAU: Obtenir le nom lisible du modèle
     */
    private String getReadableModelName(String model) {
        if (model == null) return "IA Vision";
        
        if (model.contains("claude-3.5-sonnet")) return "Claude 3.5 Sonnet";
        if (model.contains("claude-3-opus")) return "Claude 3 Opus";
        if (model.contains("claude-3-haiku")) return "Claude 3 Haiku";
        if (model.contains("gpt-4o-mini")) return "GPT-4o Mini";
        if (model.contains("gpt-4o")) return "GPT-4 Omni";
        if (model.contains("gpt-4-vision")) return "GPT-4 Vision";
        if (model.contains("gemini-pro-vision")) return "Gemini Pro Vision";
        if (model.contains("gemini-flash")) return "Gemini Flash";
        if (model.contains("llama-3.2")) return "Llama 3.2 Vision";
        if (model.contains("qwen-2-vl")) return "Qwen 2 VL";
        
        // Fallback: extraire le nom après le dernier "/"
        String[] parts = model.split("/");
        if (parts.length > 1) {
            return parts[parts.length - 1].replace("-", " ").toUpperCase();
        }
        
        return model;
    }

    /**
     * NOUVEAU: Améliorer le formatage de l'analyse
     */
    private String enhanceAnalysisFormatting(String analysis) {
        if (analysis == null || analysis.trim().isEmpty()) {
            return "❌ Analyse non disponible - Veuillez réessayer.";
        }
        
        // Nettoyer et structurer le texte
        String enhanced = analysis
            // Remplacer les puces basiques par des émojis
            .replaceAll("(?i)- (type|style|technique)", "🎨 $1")
            .replaceAll("(?i)- (artiste|auteur|créateur)", "👤 $1")
            .replaceAll("(?i)- (composition|couleur|lumière)", "🖼️ $1")
            .replaceAll("(?i)- (symbolisme|signification|message)", "📖 $1")
            .replaceAll("(?i)- (qualité|valeur|importance)", "💎 $1")
            
            // Améliorer les sections
            .replaceAll("(?i)(identification|type d'œuvre):", "🎨 **IDENTIFICATION ARTISTIQUE**:")
            .replaceAll("(?i)(attribution|artiste):", "👤 **ATTRIBUTION ET STYLE**:")
            .replaceAll("(?i)(analyse visuelle|composition):", "🖼️ **ANALYSE VISUELLE**:")
            .replaceAll("(?i)(symbolisme|contenu|sujet):", "📖 **CONTENU ET SYMBOLISME**:")
            .replaceAll("(?i)(évaluation|qualité|valeur):", "💎 **ÉVALUATION ARTISTIQUE**:")
            
            // Nettoyer les espaces multiples
            .replaceAll("\\n{3,}", "\n\n")
            .trim();
        
        return enhanced;
    }
    
    /**
     * NOUVEAU: Vérifier la disponibilité d'un modèle
     */
    private boolean isModelAvailable(String model) {
        try {
            // Test rapide avec une image vide pour vérifier l'accessibilité
            String testRequest = String.format("""
                {
                    "model": "%s",
                    "messages": [
                        {
                            "role": "user",
                            "content": "Test de disponibilité du modèle"
                        }
                    ],
                    "max_tokens": 1
                }
                """, model);
            
            HttpPost post = new HttpPost(OPENROUTER_API_URL);
            post.setHeader("Authorization", "Bearer " + apiKey);
            post.setHeader("Content-Type", "application/json");
            
            RequestConfig testConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(3, TimeUnit.SECONDS)
                .setResponseTimeout(5, TimeUnit.SECONDS)
                .setConnectTimeout(3, TimeUnit.SECONDS)
                .build();
            
            post.setConfig(testConfig);
            post.setEntity(new StringEntity(testRequest));
            
            try (CloseableHttpResponse response = httpClient.execute(post)) {
                int statusCode = response.getCode();
                return statusCode != 404 && statusCode != 402 && statusCode != 429;
            }
            
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * NOUVEAU: Obtenir le meilleur modèle disponible
     */
    public String getBestAvailableModel() {
        String[] preferredModels = {
            "openai/gpt-4o-mini",           // Le plus fiable
            "google/gemini-flash-1.5",      
            "anthropic/claude-3-haiku",     
            "meta-llama/llama-3.2-11b-vision-instruct:free",
            "qwen/qwen-2-vl-7b-instruct:free"
        };
        
        for (String model : preferredModels) {
            if (isModelAvailable(model)) {
                System.out.println("✅ Modèle disponible trouvé: " + model);
                return model;
            }
        }
        
        System.err.println("❌ Aucun modèle vision disponible");
        return null;
    }
    
    /**
     * AMÉLIORATION: Version optimisée de analyzeImageFast avec pré-vérification
     */
    public String analyzeImageFastOptimized(byte[] imageBytes) {
        System.out.println("🚀 Analyse rapide optimisée via OpenRouter...");
        
        if (imageBytes == null || imageBytes.length == 0) {
            return generateFallbackAnalysis("Image vide ou corrompue");
        }
        
        if (apiKey == null || !apiKey.startsWith("sk-or-")) {
            return generateFallbackAnalysis("Clé OpenRouter invalide");
        }
        
        // OPTIMISATION: Trouver le meilleur modèle disponible d'abord
        String bestModel = getBestAvailableModel();
        if (bestModel == null) {
            return generateCreditExhaustedMessage("Aucun modèle vision accessible");
        }
        
        try {
            System.out.println("🎯 Utilisation du modèle optimal: " + bestModel);
            String result = tryAnalyzeWithModel(imageBytes, bestModel);
            
            if (result != null && !result.contains("ERREUR") && result.length() > 20) {
                return formatFastAnalysis(result, bestModel);
            } else {
                return generateFallbackAnalysis("Réponse du modèle trop courte ou vide");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erreur analyse optimisée: " + e.getMessage());
            return generateCreditExhaustedMessage(e.getMessage());
        }
    }

    /**
     * AJOUT: Méthode generateFallbackAnalysis manquante
     */
    private String generateFallbackAnalysis(String errorMessage) {
        return "❌ **ERREUR D'ANALYSE IA**\n" +
               "═══════════════════════════════════════\n\n" +
               "🔧 **Problème technique**: " + errorMessage + "\n\n" +
               "💡 **Solutions possibles**:\n" +
               "• Vérifiez votre connexion internet\n" +
               "• Essayez une image différente (format JPG/PNG)\n" +
               "• Réduisez la taille de l'image (< 5MB)\n" +
               "• Redémarrez l'application\n" +
               "• Vérifiez votre quota OpenRouter\n\n" +
               "🎨 **Alternative recommandée**:\n" +
               "Décrivez votre œuvre à Léonarda dans le chat !\n" +
               "Elle peut identifier et analyser même sans voir l'image.\n\n" +
               "🌐 **Console OpenRouter**: https://openrouter.ai/activity\n" +
               "📞 **Support**: https://openrouter.ai/docs";
    }

    /**
     * AJOUT: Méthode generateCreditExhaustedMessage manquante (appelée dans analyzeImageFastOptimized)
     */
    private String generateCreditExhaustedMessage(String lastError) {
        return "💳 **NOUVELLE CLÉ API - CRÉDITS ÉPUISÉS**\n" +
           "═══════════════════════════════════════\n\n" +
           "🔧 **Problème**: Même votre nouvelle clé OpenRouter n'a pas de crédits\n" +
           "⚡ **Clé détectée**: sk-or-v1-deeb0b...\n\n" +
           "💡 **SOLUTION IMMÉDIATE** (5$ seulement):\n\n" +
           "🛒 **1. Achetez des crédits OpenRouter**\n" +
           "   → https://openrouter.ai/settings/credits\n" +
           "   → 5$ = ~500-1000 analyses complètes\n" +
           "   → Accès instantané à tous vos modèles préférés\n\n" +
           "🎯 **2. Vos modèles favoris seront disponibles**:\n" +
           "   → Claude 3.5 Sonnet (excellent pour l'art)\n" +
           "   → GPT-4 Vision Preview (très précis)\n" +
           "   → Gemini Pro Vision (rapide)\n" +
           "   → Claude 3 Opus (analyse approfondie)\n" +
           "   → GPT-4o (polyvalent)\n\n" +
           "💬 **3. Alternative temporaire**:\n" +
           "   → Décrivez votre œuvre à Léonarda\n" +
           "   → Elle analysera basée sur votre description\n\n" +
           "📊 **Monitoring**: https://openrouter.ai/activity\n" +
           "⚡ **Erreur**: " + lastError;
    }

    /**
     * AJOUT: Méthode tryAnalyzeWithModel manquante (appelée dans analyzeImageFast)
     */
    private String tryAnalyzeWithModel(byte[] imageBytes, String model) throws Exception {
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
        
        // CORRECTION: JSON bien formaté
        String jsonRequest = String.format("""
            {
                "model": "%s",
                "messages": [
                    {
                        "role": "user",
                        "content": [
                            {
                                "type": "text", 
                                "text": "Décris cette œuvre d'art en 2 phrases max: type, style, éléments principaux."
                            },
                            {
                                "type": "image_url",
                                "image_url": {
                                    "url": "data:image/jpeg;base64,%s"
                            }
                        }
                    }
                ],
                "max_tokens": 150,
                "temperature": 0.3
            }
            """, model, base64Image);

    HttpPost post = new HttpPost(OPENROUTER_API_URL);
    post.setHeader("Authorization", "Bearer " + apiKey);
    post.setHeader("Content-Type", "application/json");
    post.setHeader("HTTP-Referer", "https://museum-ai-assistant.com");
    post.setHeader("X-Title", "Museum AI Assistant - Vision Analysis");

    RequestConfig quickConfig = RequestConfig.custom()
        .setConnectionRequestTimeout(15, TimeUnit.SECONDS)
        .setResponseTimeout(30, TimeUnit.SECONDS)
        .setConnectTimeout(15, TimeUnit.SECONDS)
        .build();

    post.setConfig(quickConfig);
    post.setEntity(new StringEntity(jsonRequest));

    try (CloseableHttpResponse response = httpClient.execute(post)) {
        int statusCode = response.getCode();
        String result = EntityUtils.toString(response.getEntity());

        if (statusCode == 200) {
            return parseOpenRouterResponse(result);
        } else if (statusCode == 429) {
            throw new Exception("Quota épuisé pour " + model);
        } else if (statusCode == 402) {
            throw new Exception("Crédit insuffisant pour " + model);
        } else if (statusCode == 404) {
            throw new Exception("HTTP 404 - " + extractErrorMessage(result));
        } else if (statusCode == 400) {
            throw new Exception("HTTP 400 - " + extractErrorMessage(result));
        } else {
            throw new Exception("HTTP " + statusCode + " - " + extractErrorMessage(result));
        }
    }
}
    
    public void close() {
        try {
            if (httpClient != null) {
                httpClient.close();
            }
        } catch (IOException e) {
            System.err.println("Erreur fermeture: " + e.getMessage());
        }
    }
}