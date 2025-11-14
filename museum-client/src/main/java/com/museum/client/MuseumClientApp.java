package com.museum.client;

import com.museum.client.ai.HuggingFaceService;
import com.museum.client.config.AIConfig;
import com.museum.client.webcam.WebcamService;
import com.museum.client.database.ChatDatabase;
import com.museum.client.model.ChatSession;
import com.museum.client.model.ChatMessage;
import com.museum.client.ui.ChatSessionCell;
import com.museum.client.ui.IconManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;        // CORRECTION: Import ajouté
import javafx.scene.text.TextFlow;    // CORRECTION: Import ajouté
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;  // CORRECTION: Import ajouté

public class MuseumClientApp extends Application {
    
    // Services
    private HuggingFaceService huggingFaceService;
    private WebcamService webcamService;
    private ChatDatabase chatDatabase;
    
    // Interface principale
    private TabPane mainTabPane;
    private boolean isWebcamActive = false;
    
    // Reconnaissance d'art
    private ImageView artworkImageView;
    private ImageView webcamPreviewView;
    private TextArea recognitionResults;
    private Button loadImageBtn, captureBtn, analyzeBtn, startWebcamBtn, stopWebcamBtn;
    private Button saveResultBtn; // CHANGEMENT: exportResultBtn supprimé
    
    // Chat assistant
    private ListView<ChatSession> chatSessionsList;
    private VBox chatMessagesContainer;
    private ScrollPane chatScrollPane;
    private TextField chatInput;
    private Button sendBtn, newChatBtn, deleteChatBtn;
    private ChatSession currentChatSession;
    private CompletableFuture<String> currentChatRequest;
    
    @Override
    public void start(Stage primaryStage) {
        System.out.println("🎨 Démarrage du Museum AI Assistant...");
        
        // Initialisation des services
        this.huggingFaceService = new HuggingFaceService(AIConfig.API_KEY);
        this.webcamService = new WebcamService();
        this.chatDatabase = new ChatDatabase();
        
        // Tester la BDD
        if (chatDatabase.testConnection()) {
            System.out.println("✅ Base de données opérationnelle");
        } else {
            System.err.println("⚠️ Problème avec la base de données");
        }
        
        // Configuration de la fenêtre principale
        primaryStage.setTitle("Museum AI Assistant - Reconnaissance d'Art & Assistant IA");
        primaryStage.setWidth(1600);
        primaryStage.setHeight(1000);
        primaryStage.setMinWidth(1400);
        primaryStage.setMinHeight(800);
        primaryStage.setMaximized(false);
        
        // Créer l'interface
        Scene scene = createMainScene();
        primaryStage.setScene(scene);
        
        // Gestion fermeture
        primaryStage.setOnCloseRequest(event -> {
            cleanup();
        });
        
        primaryStage.show();
        System.out.println("✅ Interface Museum AI Assistant lancée !");
    }
    
    /**
     * Création de la scène principale avec design professionnel
     */
    private Scene createMainScene() {
        // TabPane principal avec style moderne
        mainTabPane = new TabPane();
        mainTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        // Onglet 1: Reconnaissance d'art
        Tab recognitionTab = createRecognitionTab();
        recognitionTab.setText("🎨 Reconnaissance d'Art");
        
        // Onglet 2: Assistant IA
        Tab chatTab = createChatTab();
        chatTab.setText("🤖 Assistant Léonarda");
        
        mainTabPane.getTabs().addAll(recognitionTab, chatTab);
        
        // Conteneur principal
        VBox root = new VBox(mainTabPane);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        VBox.setVgrow(mainTabPane, Priority.ALWAYS);
        
        Scene scene = new Scene(root);
        
        // Charger le CSS externe professionnel avec gestion d'erreur
        try {
            String cssPath = getClass().getResource("/styles/museum-app-simple.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
            System.out.println("✅ CSS chargé: " + cssPath);
        } catch (Exception e) {
            System.err.println("⚠️ CSS non trouvé, utilisation des styles par défaut");
            // Fallback avec styles inline basiques
            root.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        }
        
        root.getStyleClass().add("main-container");
        
        return scene;
    }
    
    /**
     * Onglet 1: Reconnaissance d'art - SUPPRESSION EXPORT PDF
     */
    private Tab createRecognitionTab() {
        Tab tab = new Tab();
        
        // Layout principal horizontal
        HBox mainLayout = new HBox(20);
        mainLayout.setPadding(new Insets(20));
        mainLayout.getStyleClass().add("panel-primary");
        HBox.setHgrow(mainLayout, Priority.ALWAYS);
        
        // PANNEAU GAUCHE - Contrôles avec webcam séparée
        VBox leftPanel = new VBox(15);
        leftPanel.setMinWidth(500);
        leftPanel.setPrefWidth(500);
        leftPanel.setMaxWidth(600);
        leftPanel.getStyleClass().add("panel-secondary");
        
        // Titre avec icône professionnelle
        HBox titleBox = new HBox(10);
        titleBox.getChildren().addAll(
            IconManager.getArtworkIcon(24),
            new Label("Analyse d'Œuvres d'Art")
        );
        titleBox.setAlignment(Pos.CENTER_LEFT);
        Label titleLabel = (Label) titleBox.getChildren().get(1);
        titleLabel.getStyleClass().add("title-primary");
        
        // Zone d'affichage de l'image analysée
        HBox imageLabelBox = new HBox(8);
        imageLabelBox.getChildren().addAll(
            IconManager.getCameraIcon(18),
            new Label("Image à Analyser")
        );
        imageLabelBox.setAlignment(Pos.CENTER_LEFT);
        Label imageLabel = (Label) imageLabelBox.getChildren().get(1);
        imageLabel.getStyleClass().add("label-section");
        
        artworkImageView = new ImageView();
        artworkImageView.setFitWidth(450);
        artworkImageView.setFitHeight(300);
        artworkImageView.setPreserveRatio(true);
        artworkImageView.getStyleClass().add("image-preview");
        
        // Placeholder si pas d'image
        if (artworkImageView.getImage() == null) {
            artworkImageView.getStyleClass().add("image-placeholder");
        }
        
        // Panneau de contrôles avec icônes
        GridPane controlsGrid = new GridPane();
        controlsGrid.setHgap(10);
        controlsGrid.setVgap(10);
        controlsGrid.setAlignment(Pos.CENTER);
        
        // Boutons avec icônes professionnelles
        loadImageBtn = createModernButton("Charger Image", "btn-primary", IconManager.getFolderIcon(16));
        loadImageBtn.setOnAction(e -> loadImageFromFile());
        analyzeBtn = createModernButton("Analyser avec IA", "btn-secondary", IconManager.getSearchIcon(16));
        analyzeBtn.setOnAction(e -> analyzeArtwork());
        
        controlsGrid.add(loadImageBtn, 0, 0);
        controlsGrid.add(analyzeBtn, 1, 0);
        
        // Section webcam séparée en dessous
        HBox webcamLabelBox = new HBox(8);
        webcamLabelBox.getChildren().addAll(
            IconManager.getCameraIcon(18),
            new Label("Capture Webcam")
        );
        webcamLabelBox.setAlignment(Pos.CENTER_LEFT);
        Label webcamLabel = (Label) webcamLabelBox.getChildren().get(1);
        webcamLabel.getStyleClass().add("label-section");
        
        // Prévisualisation webcam
        webcamPreviewView = new ImageView();
        webcamPreviewView.setFitWidth(300);
        webcamPreviewView.setFitHeight(200);
        webcamPreviewView.setPreserveRatio(true);
        webcamPreviewView.getStyleClass().add("webcam-container");
        
        // Contrôles webcam
        HBox webcamControls = new HBox(10);
        webcamControls.setAlignment(Pos.CENTER);
        
        startWebcamBtn = createModernButton("Démarrer", "btn-success", IconManager.getPlayIcon(14));
        startWebcamBtn.setOnAction(e -> startWebcam());
        captureBtn = createModernButton("Capturer", "btn-warning", IconManager.getCaptureIcon(14));
        captureBtn.setOnAction(e -> captureFromWebcam());
        stopWebcamBtn = createModernButton("Arrêter", "btn-danger", IconManager.getStopIcon(14));
        stopWebcamBtn.setOnAction(e -> stopWebcam());
        
        webcamControls.getChildren().addAll(startWebcamBtn, captureBtn, stopWebcamBtn);
        
        leftPanel.getChildren().addAll(
            titleBox, 
            imageLabelBox, artworkImageView, 
            controlsGrid,
            new Separator(),
            webcamLabelBox, webcamPreviewView, webcamControls
        );
        
        // PANNEAU DROIT - Résultats et actions
        VBox rightPanel = new VBox(15);
        rightPanel.setMinWidth(600);
        rightPanel.setPrefWidth(800);
        rightPanel.getStyleClass().add("panel-primary");
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        
        // Titre résultats
        HBox resultsTitleBox = new HBox(10);
        resultsTitleBox.getChildren().addAll(
            IconManager.getRobotIcon(20),
            new Label("Analyse de l'Expert IA")
        );
        resultsTitleBox.setAlignment(Pos.CENTER_LEFT);
        Label resultsTitle = (Label) resultsTitleBox.getChildren().get(1);
        resultsTitle.getStyleClass().add("title-secondary");
        
        // Zone de texte des résultats
        recognitionResults = new TextArea();
        recognitionResults.setPrefRowCount(25);
        recognitionResults.setWrapText(true);
        recognitionResults.setEditable(false);
        recognitionResults.getStyleClass().add("text-area");
        recognitionResults.setText("🎨 Bienvenue dans l'analyse d'art IA !\n\nÉtapes :\n1. Chargez une image ou utilisez la webcam\n2. Capturez l'image (elle apparaîtra dans la zone d'analyse)\n3. Cliquez sur 'Analyser avec IA'\n\nLéonarda analysera le style, l'époque, l'artiste et bien plus !");
        VBox.setVgrow(recognitionResults, Priority.ALWAYS);
        
        // CHANGEMENT: Boutons d'action réduits - SUPPRESSION EXPORT PDF
        HBox actionButtons = new HBox(15);
        actionButtons.setAlignment(Pos.CENTER);
        
        saveResultBtn = createIconButton("💾 Sauvegarder", "#27ae60", this::saveAnalysisResult);
        
        // SUPPRESSION COMPLÈTE: exportResultBtn supprimé
        actionButtons.getChildren().add(saveResultBtn); // CHANGEMENT: Seul le bouton sauvegarde reste
        
        rightPanel.getChildren().addAll(resultsTitleBox, recognitionResults, actionButtons);
        
        mainLayout.getChildren().addAll(leftPanel, rightPanel);
        
        tab.setContent(mainLayout);
        return tab;
    }
    
    /**
     * Onglet 2: Assistant IA - Historique complet et design amélioré
     */
    private Tab createChatTab() {
        Tab tab = new Tab();
        
        // Layout principal horizontal
        HBox mainChatLayout = new HBox(15);
        mainChatLayout.setPadding(new Insets(20));
        mainChatLayout.getStyleClass().add("panel-primary");
        HBox.setHgrow(mainChatLayout, Priority.ALWAYS);
        
        // PANNEAU GAUCHE - Liste des conversations
        VBox chatSidebar = new VBox(10);
        chatSidebar.setMinWidth(350);
        chatSidebar.setPrefWidth(400);
        chatSidebar.setMaxWidth(500);
        chatSidebar.getStyleClass().add("panel-sidebar");
        
        // Titre sidebar
        HBox sidebarTitleBox = new HBox(8);
        sidebarTitleBox.getChildren().addAll(
            IconManager.getChatIcon(18),
            new Label("Conversations")
        );
        sidebarTitleBox.setAlignment(Pos.CENTER_LEFT);
        Label sidebarTitle = (Label) sidebarTitleBox.getChildren().get(1);
        sidebarTitle.getStyleClass().add("label-section");
        
        // Boutons de gestion
        HBox chatControls = new HBox(5);
        newChatBtn = createModernButton("Nouveau", "btn-success", IconManager.getAddIcon(14));
        newChatBtn.setOnAction(e -> createNewChat());
        deleteChatBtn = createModernButton("Supprimer", "btn-danger", IconManager.getDeleteIcon(14));
        deleteChatBtn.setOnAction(e -> deleteCurrentChat());
        chatControls.getChildren().addAll(newChatBtn, deleteChatBtn);
        
        // Liste des sessions de chat
        chatSessionsList = new ListView<>();
        chatSessionsList.setPrefHeight(600);
        chatSessionsList.getStyleClass().add("list-view");
        chatSessionsList.setCellFactory(listView -> new ChatSessionCell());
        chatSessionsList.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null && newSelection != currentChatSession) {
                    cancelCurrentChatRequest();
                    loadChatSession(newSelection);
                }
            }
        );
        VBox.setVgrow(chatSessionsList, Priority.ALWAYS);
        
        chatSidebar.getChildren().addAll(sidebarTitleBox, chatControls, chatSessionsList);
        
        // PANNEAU DROIT - Zone de chat
        VBox chatMainArea = new VBox(10);
        chatMainArea.setMinWidth(800);
        chatMainArea.setPrefWidth(1000);
        chatMainArea.getStyleClass().add("panel-primary");
        HBox.setHgrow(chatMainArea, Priority.ALWAYS);
        
        // Titre de la conversation actuelle
        HBox chatTitleBox = new HBox(10);
        chatTitleBox.getChildren().addAll(
            IconManager.getRobotIcon(20),
            new Label("Chat avec Léonarda - Historienne d'Art IA")
        );
        chatTitleBox.setAlignment(Pos.CENTER_LEFT);
        Label chatTitle = (Label) chatTitleBox.getChildren().get(1);
        chatTitle.getStyleClass().add("title-secondary");
        
        // Zone des messages avec scroll
        chatMessagesContainer = new VBox(10);
        chatMessagesContainer.setPadding(new Insets(15));
        chatMessagesContainer.getStyleClass().add("chat-container");
        
        chatScrollPane = new ScrollPane(chatMessagesContainer);
        chatScrollPane.setPrefHeight(650);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        // Style géré par CSS
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);
        
        // Zone de saisie
        HBox inputArea = new HBox(10);
        inputArea.setAlignment(Pos.CENTER);
        
        chatInput = new TextField();
        chatInput.setPromptText("Posez une question sur l'art, les artistes, les mouvements artistiques...");
        chatInput.setPrefHeight(45);
        chatInput.getStyleClass().add("text-field");
        chatInput.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 0 15;");
        chatInput.setOnAction(e -> sendChatMessage());
        
        sendBtn = createModernButton("Envoyer", "btn-primary", IconManager.getSendIcon(14));
        sendBtn.setOnAction(e -> sendChatMessage());
        
        inputArea.getChildren().addAll(chatInput, sendBtn);
        HBox.setHgrow(chatInput, Priority.ALWAYS);
        
        chatMainArea.getChildren().addAll(chatTitleBox, chatScrollPane, inputArea);
        
        mainChatLayout.getChildren().addAll(chatSidebar, chatMainArea);
        
        // Initialiser avec message de bienvenue
        initializeChatInterface();
        
        tab.setContent(mainChatLayout);
        return tab;
    }
    
    /**
     * Création de boutons modernes avec icônes SVG
     */
    private Button createModernButton(String text, String styleClass, javafx.scene.Node icon) {
        Button button = new Button(text);
        button.setGraphic(icon);
        button.getStyleClass().addAll("btn", styleClass);
        return button;
    }
    
    /**
     * Création de boutons avec icônes et style moderne (legacy)
     */
    private Button createIconButton(String text, String color, Runnable action) {
        Button button = new Button(text);
        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 8;" +
            "-fx-border-radius: 8;" +
            "-fx-padding: 10 15;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);" +
            "-fx-cursor: hand;"
        );
        
        // Effets hover
        button.setOnMouseEntered(e -> 
            button.setStyle(button.getStyle() + "-fx-opacity: 0.8; -fx-scale-x: 1.05; -fx-scale-y: 1.05;")
        );
        button.setOnMouseExited(e -> 
            button.setStyle(button.getStyle().replace("-fx-opacity: 0.8; -fx-scale-x: 1.05; -fx-scale-y: 1.05;", ""))
        );
        
        if (action != null) {
            button.setOnAction(e -> action.run());
        }
        
        return button;
    }
    
    // ====================================
    // MÉTHODES DE CAPTURE INCHANGÉES
    // ====================================
    
    /**
     * Démarrer la webcam
     */
    private void startWebcam() {
        if (isWebcamActive) {
            showAlert("Webcam", "📹 La webcam est déjà active !");
            return;
        }
        
        try {
            webcamService.startPreview(webcamPreviewView);
            isWebcamActive = true;
            recognitionResults.clear();
            recognitionResults.appendText("📹 Webcam démarrée avec succès !\n");
            recognitionResults.appendText("Positionnez votre œuvre d'art devant la caméra et cliquez sur 'Capturer'.\n\n");
        } catch (Exception e) {
            showAlert("Erreur Webcam", "❌ Impossible de démarrer la webcam: " + e.getMessage());
        }
    }
    
    /**
     * Capturer depuis webcam
     */
    private void captureFromWebcam() {
        if (!isWebcamActive) {
            showAlert("Capture", "⚠️ Veuillez d'abord démarrer la webcam");
            return;
        }
        
        Image capturedImage = webcamService.captureImageFX();
        if (capturedImage != null) {
            artworkImageView.setImage(capturedImage);
            recognitionResults.clear();
            recognitionResults.appendText("📸 Image capturée avec succès !\n");
            recognitionResults.appendText("L'image est maintenant prête pour l'analyse IA.\n");
            recognitionResults.appendText("Cliquez sur 'Analyser avec IA' pour obtenir une analyse experte.\n\n");
            
            System.out.println("📸 Image capturée et transférée vers zone d'analyse");
        } else {
            showAlert("Capture", "❌ Échec de la capture d'image");
        }
    }
    
    /**
     * Arrêter la webcam
     */
    private void stopWebcam() {
        if (!isWebcamActive) {
            showAlert("Webcam", "⚠️ La webcam n'est pas active !");
            return;
        }
        
        webcamService.stopPreview();
        isWebcamActive = false;
        
        // Effacer la prévisualisation
        webcamPreviewView.setImage(null);
        
        recognitionResults.appendText("⏹️ Webcam arrêtée\n");
        recognitionResults.appendText("Vous pouvez toujours analyser l'image capturée.\n\n");
    }
    
    // ====================================
    // SYSTÈME DE CHAT INCHANGÉ
    // ====================================
    
    /**
     * Annuler la requête de chat en cours
     */
    private void cancelCurrentChatRequest() {
        if (currentChatRequest != null && !currentChatRequest.isDone()) {
            currentChatRequest.cancel(true);
            System.out.println("🔄 Requête chat annulée lors du changement de session");
        }
        currentChatRequest = null;
    }
    
    /**
     * Envoyer un message de chat
     */
    private void sendChatMessage() {
        String message = chatInput.getText().trim();
        if (message.isEmpty()) return;
        
        // Annuler toute requête en cours
        cancelCurrentChatRequest();
        
        ChatSession sessionForThisMessage = currentChatSession;
        
        // Ajouter le message utilisateur
        addChatBubble(message, true);
        chatInput.clear();
        
        // Scroll forcé immédiatement après ajout message utilisateur
        Platform.runLater(() -> {
            chatScrollPane.setVvalue(1.0);
            chatScrollPane.applyCss();
            chatScrollPane.layout();
        });
        
        // Sauvegarder en base
        if (sessionForThisMessage != null) {
            chatDatabase.saveChatMessage(sessionForThisMessage.getId(), message, true);
        }
        
        // Afficher indicateur de frappe
        VBox typingIndicator = createTypingIndicator();
        chatMessagesContainer.getChildren().add(typingIndicator);
        
        // Scroll forcé après indicateur de frappe
        Platform.runLater(() -> {
            chatScrollPane.setVvalue(1.0);
            chatScrollPane.applyCss();
            chatScrollPane.layout();
        });
        
        // Envoyer à l'IA
        currentChatRequest = huggingFaceService.chatWithArtExpert(message);
        currentChatRequest.thenAccept(response -> {
            Platform.runLater(() -> {
                // Vérifier que nous sommes toujours dans la même session
                if (sessionForThisMessage == currentChatSession) {
                    // Supprimer indicateur de frappe
                    chatMessagesContainer.getChildren().remove(typingIndicator);
                    
                    // Nettoyer la réponse des astérisques
                    String cleanResponse = cleanMarkdownText(response);
                    
                    // Ajouter réponse assistant
                    addChatBubble(cleanResponse, false);
                    
                    // Sauvegarder en base
                    chatDatabase.saveChatMessage(sessionForThisMessage.getId(), cleanResponse, false);
                    
                    // Triple scroll forcé pour assurer la position
                    Platform.runLater(() -> {
                        chatScrollPane.setVvalue(1.0);
                        chatScrollPane.applyCss();
                        chatScrollPane.layout();
                        
                        // Deuxième tentative après un délai
                        Platform.runLater(() -> {
                            chatScrollPane.setVvalue(1.0);
                        });
                    });
                } else {
                    System.out.println("🔄 Réponse ignorée - session changée");
                }
                currentChatRequest = null;
            });
        }).exceptionally(throwable -> {
            Platform.runLater(() -> {
                if (sessionForThisMessage == currentChatSession) {
                    chatMessagesContainer.getChildren().remove(typingIndicator);
                    addChatBubble("Désolée, j'ai rencontré un problème technique. Pouvez-vous réessayer ?", false);
                    
                    // Scroll même en cas d'erreur
                    Platform.runLater(() -> {
                        chatScrollPane.setVvalue(1.0);
                    });
                }
                currentChatRequest = null;
            });
            return null;
        });
    }
    
    /**
     * Scroll automatique vers le bas
     */
    private void scrollToBottom() {
        Platform.runLater(() -> {
            // Méthode 1: Scroll standard
            chatScrollPane.setVvalue(1.0);
            
            // Méthode 2: Forcer le layout avant scroll
            chatScrollPane.applyCss();
            chatScrollPane.layout();
            chatScrollPane.setVvalue(1.0);
            
            // Méthode 3: Délai supplémentaire pour assurer le scroll
            Platform.runLater(() -> {
                chatScrollPane.setVvalue(1.0);
                
                // Méthode 4: Scroll vers la fin du contenu
                if (chatMessagesContainer.getChildren().size() > 0) {
                    var lastChild = chatMessagesContainer.getChildren().get(chatMessagesContainer.getChildren().size() - 1);
                    lastChild.requestFocus();
                    chatScrollPane.setVvalue(1.0);
                }
            });
        });
    }
    
    /**
 * Ajouter une bulle de chat avec alignement correct - VERSION DÉFINITIVE
 */
private void addChatBubble(String message, boolean isUser) {
    HBox messageContainer = new HBox();
    messageContainer.setPadding(new Insets(8, 15, 8, 15));
    messageContainer.setMaxWidth(Region.USE_PREF_SIZE);
    messageContainer.setPrefWidth(Region.USE_COMPUTED_SIZE);
    
    VBox bubble = new VBox(4);
    bubble.setPadding(new Insets(12, 16, 12, 16));
    bubble.setMaxWidth(450); // Largeur maximum pour les bulles
    bubble.setMinWidth(80);  // Largeur minimum
    
    // CORRECTION: Utiliser TextFlow pour un word-wrap parfait
    TextFlow messageFlow = new TextFlow();
    messageFlow.setMaxWidth(418); // 450 - 32 (padding)
    messageFlow.setPrefWidth(Region.USE_COMPUTED_SIZE);
    messageFlow.setStyle("-fx-line-spacing: 2px;");
    
    Text messageText = new Text(message);
    messageText.setStyle("-fx-font-size: 14px; -fx-font-family: 'Segoe UI', system;");
    messageText.wrappingWidthProperty().set(418);
    
    messageFlow.getChildren().add(messageText);
    
    // Timestamp
    Label timeLabel = new Label(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
    timeLabel.setStyle("-fx-font-size: 11px; -fx-opacity: 0.7; -fx-font-weight: normal;");
    
    bubble.getChildren().addAll(messageFlow, timeLabel);
    
    if (isUser) {
        // MESSAGES UTILISATEUR À DROITE (BLEU)
        messageText.setStyle(messageText.getStyle() + "-fx-fill: white;");
        timeLabel.setStyle(timeLabel.getStyle() + "-fx-text-fill: rgba(255,255,255,0.8);");
        
        bubble.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #3498db, #2980b9);" +
            "-fx-background-radius: 20 20 6 20;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 6, 0, 0, 2);" +
            "-fx-border-radius: 20 20 6 20;"
        );
        
        // Alignement à droite avec marge à gauche
        messageContainer.setAlignment(Pos.CENTER_RIGHT);
        HBox.setMargin(bubble, new Insets(0, 0, 0, 100)); // Marge gauche pour pousser à droite
        
        messageContainer.getChildren().add(bubble);
        
    } else {
        // MESSAGES ASSISTANT À GAUCHE (GRIS) AVEC AVATAR
        messageText.setStyle(messageText.getStyle() + "-fx-fill: #2c3e50;");
        timeLabel.setStyle(timeLabel.getStyle() + "-fx-text-fill: rgba(44,62,80,0.6);");
        
        // Avatar de l'assistant
        VBox avatarContainer = new VBox();
        avatarContainer.setAlignment(Pos.TOP_CENTER);
        
        Label avatarLabel = new Label("🤖");
        avatarLabel.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-padding: 8;" +
            "-fx-background-color: #f8f9fa;" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: #e9ecef;" +
            "-fx-border-radius: 20;" +
            "-fx-border-width: 1;"
        );
        
        Label assistantName = new Label("Léonarda");
        assistantName.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-text-fill: #7f8c8d;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 2 0 0 0;"
        );
        
        avatarContainer.getChildren().addAll(avatarLabel, assistantName);
        
        bubble.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #ffffff, #f8f9fa);" +
            "-fx-background-radius: 20 20 20 6;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 6, 0, 0, 2);" +
            "-fx-border-color: #e9ecef;" +
            "-fx-border-radius: 20 20 20 6;" +
            "-fx-border-width: 1;"
        );
        
        // Alignement à gauche avec marge à droite
        messageContainer.setAlignment(Pos.CENTER_LEFT);
        HBox.setMargin(bubble, new Insets(0, 100, 0, 10)); // Marge droite pour limiter la largeur
        
        messageContainer.getChildren().addAll(avatarContainer, bubble);
        HBox.setMargin(avatarContainer, new Insets(0, 8, 0, 0)); // Espace entre avatar et bulle
    }
    
    // Ajouter au conteneur principal
    chatMessagesContainer.getChildren().add(messageContainer);
    
    // Auto-scroll amélioré
    Platform.runLater(() -> {
        chatScrollPane.setVvalue(1.0);
        chatScrollPane.applyCss();
        chatScrollPane.layout();
        
        // Double vérification pour s'assurer du scroll
        Platform.runLater(() -> {
            chatScrollPane.setVvalue(1.0);
        });
    });
}
    
    /**
     * Initialiser l'interface de chat
     */
    private void initializeChatInterface() {
        // Charger les sessions existantes
        loadChatSessions();
        
        // Message de bienvenue
        if (currentChatSession == null) {
            createNewChat();
        }
    }
    
    /**
     * Charger toutes les sessions de chat
     */
    private void loadChatSessions() {
        List<ChatSession> sessions = chatDatabase.getAllChatSessions();
        chatSessionsList.getItems().clear();
        chatSessionsList.getItems().addAll(sessions);
        
        if (!sessions.isEmpty()) {
            chatSessionsList.getSelectionModel().selectFirst();
            currentChatSession = sessions.get(0);
        }
    }
    
    /**
     * Créer une nouvelle conversation
     */
    private void createNewChat() {
        // Annuler requête en cours
        cancelCurrentChatRequest();
        
        String sessionName = "Chat " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
        ChatSession newSession = chatDatabase.createChatSession(sessionName);
        
        if (newSession != null) {
            chatSessionsList.getItems().add(0, newSession);
            chatSessionsList.getSelectionModel().selectFirst();
            currentChatSession = newSession;
            
            // Effacer les messages et ajouter message de bienvenue
            chatMessagesContainer.getChildren().clear();
            addWelcomeMessage();
        }
    }
    
    /**
     * Supprimer la conversation courante
     */
    private void deleteCurrentChat() {
        if (currentChatSession == null) return;
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Supprimer conversation");
        confirm.setHeaderText("Êtes-vous sûr ?");
        confirm.setContentText("Cette action supprimera définitivement la conversation et tous ses messages.");
        
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            // Annuler requête en cours
            cancelCurrentChatRequest();
            
            chatDatabase.deleteChatSession(currentChatSession.getId());
            chatSessionsList.getItems().remove(currentChatSession);
            
            if (chatSessionsList.getItems().isEmpty()) {
                createNewChat();
            } else {
                chatSessionsList.getSelectionModel().selectFirst();
            }
        }
    }
    
    /**
     * Charger une session de chat
     */
    private void loadChatSession(ChatSession session) {
        // Annuler requête en cours
        cancelCurrentChatRequest();
        
        currentChatSession = session;
        chatMessagesContainer.getChildren().clear();
        
        List<ChatMessage> messages = chatDatabase.getChatMessages(session.getId());
        
        if (messages.isEmpty()) {
            addWelcomeMessage();
        } else {
            for (ChatMessage message : messages) {
                addChatBubble(message.getContent(), message.isFromUser());
            }
        }
        
        // Scroll vers le bas après chargement
        Platform.runLater(() -> {
            chatScrollPane.applyCss();
            chatScrollPane.layout();
            
            Platform.runLater(() -> {
                chatScrollPane.setVvalue(1.0);
                
                // Triple vérification pour assurer le scroll
                Platform.runLater(() -> {
                    chatScrollPane.setVvalue(1.0);
                });
            });
        });
    }
    
    /**
     * Message de bienvenue
     */
    private void addWelcomeMessage() {
        String welcomeText = "Bonjour ! 😊 Je suis Léonarda, votre historienne d'art passionnée !\n\n" +
                           "Je suis là pour vous aider à explorer le merveilleux monde de l'art. " +
                           "Posez-moi des questions sur :\n\n" +
                           "🎨 Les artistes célèbres\n" +
                           "🏛️ Les mouvements artistiques\n" +
                           "🖼️ L'analyse d'œuvres\n" +
                           "📚 L'histoire de l'art\n" +
                           "🎭 Les techniques artistiques\n\n" +
                           "Que souhaitez-vous découvrir aujourd'hui ?";
        
        addChatBubble(welcomeText, false);
    }
    
    /**
     * Configuration de la zone de chat avec style moderne
     */
    private void setupChatArea() {
        // Configuration du conteneur de messages
        chatMessagesContainer.setSpacing(8);
        chatMessagesContainer.setPadding(new Insets(15));
        chatMessagesContainer.setStyle("-fx-background-color: #f8f9fa;"); // Fond gris clair
        
        // Configuration du ScrollPane
        chatScrollPane.setContent(chatMessagesContainer);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        chatScrollPane.setStyle(
            "-fx-background-color: #f8f9fa;" +
            "-fx-border-color: transparent;" +
            "-fx-focus-color: transparent;" +
            "-fx-faint-focus-color: transparent;"
        );
        
        // Message de bienvenue initial avec le bon alignement
        Platform.runLater(() -> {
            String welcomeMessage = "Bonjour ! 😊 Je suis Léonarda, votre historienne d'art passionnée !\n\n" +
                                   "Je suis là pour vous aider à explorer le merveilleux monde de l'art. Posez-moi des questions sur :\n\n" +
                                   "🎨 Les artistes célèbres\n" +
                                   "🏛️ Les mouvements artistiques\n" +
                                   "🖼️ L'analyse d'œuvres\n" +
                                   "📚 L'histoire de l'art\n" +
                                   "🎭 Les techniques artistiques\n\n" +
                                   "Que souhaitez-vous découvrir aujourd'hui ?";
            
            addChatBubble(welcomeMessage, false); // false = message de l'assistant (à gauche)
        });
    }
    
    /**
     * Créer indicateur de frappe
     */
    private VBox createTypingIndicator() {
        VBox indicator = new VBox();
        HBox container = new HBox();
        container.setPadding(new Insets(5, 0, 5, 0));
        container.setAlignment(Pos.CENTER_LEFT);
        
        Label avatarLabel = new Label("🤖");
        avatarLabel.setStyle("-fx-font-size: 20px; -fx-padding: 0 10 0 0;");
        
        VBox bubble = new VBox();
        bubble.setPadding(new Insets(12, 16, 12, 16));
        bubble.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 18;");
        
        Label typingLabel = new Label("Léonarda écrit...");
        typingLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
        
        bubble.getChildren().add(typingLabel);
        container.getChildren().addAll(avatarLabel, bubble);
        indicator.getChildren().add(container);
        
        return indicator;
    }
    
    /**
     * Nettoyer le texte Markdown (supprimer les astérisques)
     */
    private String cleanMarkdownText(String text) {
        if (text == null) return "";
        
        return text
            .replaceAll("\\*\\*([^*]+)\\*\\*", "$1")  // **texte** → texte
            .replaceAll("\\*([^*]+)\\*", "$1")        // *texte* → texte  
            .replaceAll("__([^_]+)__", "$1")          // __texte__ → texte
            .replaceAll("_([^_]+)_", "$1");           // _texte_ → texte
    }
    
    // ====================================
    // LOGIQUE DES BOUTONS DE RECONNAISSANCE - SUPPRESSION EXPORT PDF
    // ====================================
    
    /**
     * Charger image depuis fichier
     */
    private void loadImageFromFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image d'œuvre d'art");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
            new FileChooser.ExtensionFilter("Tous les fichiers", "*.*")
        );
        
        File selectedFile = fileChooser.showOpenDialog(mainTabPane.getScene().getWindow());
        if (selectedFile != null) {
            try {
                Image image = new Image(selectedFile.toURI().toString());
                artworkImageView.setImage(image);
                recognitionResults.clear();
                recognitionResults.appendText("📁 Image chargée: " + selectedFile.getName() + "\n");
                recognitionResults.appendText("Cliquez sur 'Analyser avec IA' pour obtenir une analyse experte !\n\n");
            } catch (Exception e) {
                showAlert("Erreur", "❌ Impossible de charger l'image: " + e.getMessage());
            }
        }
    }
    
    /**
 * Analyser l'œuvre d'art - CORRECTION setDisable()
 */
private void analyzeArtwork() {
    if (artworkImageView.getImage() == null) {
        showAlert("Erreur", "⚠️ Veuillez d'abord sélectionner ou capturer une image !");
        return;
    }
    
    recognitionResults.clear();
    
    // AMÉLIORATION: Message d'attente détaillé
    recognitionResults.appendText("🔍 **ANALYSE APPROFONDIE EN COURS**\n");
    recognitionResults.appendText("════════════════════════════════════\n\n");
    recognitionResults.appendText("🤖 **IA Expert Activé** : Analyse multi-critères en cours...\n\n");
    recognitionResults.appendText("📊 **Étapes d'analyse** :\n");
    recognitionResults.appendText("• Identification du type d'œuvre et technique\n");
    recognitionResults.appendText("• Attribution stylistique et période\n");
    recognitionResults.appendText("• Analyse visuelle détaillée\n");
    recognitionResults.appendText("• Étude du contenu et symbolisme\n");
    recognitionResults.appendText("• Évaluation artistique experte\n\n");
    recognitionResults.appendText("⏱️ **Temps estimé** : 15-30 secondes pour une analyse complète\n");
    recognitionResults.appendText("💡 **Patience** : L'IA analyse avec le niveau d'un expert en art !\n\n");
    
    analyzeBtn.setDisable(true);
    analyzeBtn.setText("⏳ Analyse experte...");
    
    CompletableFuture.runAsync(() -> {
        try {
            // CORRECTION: Utiliser directement l'image originale pour de meilleurs résultats
            byte[] imageBytes = convertImageToBytes(artworkImageView.getImage());
            
            if (imageBytes != null && imageBytes.length > 0) {
                // CHOIX: Analyse rapide OU complète selon la préférence
                String analysis;
                
                // Pour test rapide (décommentez une ligne):
                analysis = huggingFaceService.analyzeImageFast(imageBytes);  // Rapide ~10s
                // analysis = huggingFaceService.analyzeImage(imageBytes);      // Complet ~30s
                
                Platform.runLater(() -> {
                    // Nettoyer les astérisques
                    String cleanAnalysis = cleanMarkdownText(analysis);
                    recognitionResults.setText(cleanAnalysis);
                    
                    // CORRECTION: setDisable(false) au lieu de setDisabled(false)
                    analyzeBtn.setDisable(false);
                    analyzeBtn.setText("🔍 Analyser avec IA");
                });
            } else {
                Platform.runLater(() -> {
                    recognitionResults.setText("❌ **ERREUR DE CONVERSION D'IMAGE**\n\n" +
                                             "🔧 **Cause possible**:\n" +
                                             "• Image corrompue\n" +
                                             "• Format non supporté\n" +
                                             "• Problème de mémoire\n\n" +
                                             "💡 **Solutions**:\n" +
                                             "• Redémarrez l'application\n" +
                                             "• Essayez une autre image\n" +
                                             "• Vérifiez la webcam");
                    
                    // CORRECTION: setDisable(false) au lieu de setDisabled(false)
                    analyzeBtn.setDisable(false);
                    analyzeBtn.setText("🔍 Analyser avec IA");
                });
            }
                
        } catch (Exception e) {
            Platform.runLater(() -> {
                recognitionResults.setText("❌ **ERREUR ANALYSE**: " + e.getMessage() + 
                                         "\n\nConsultez la console pour plus de détails.");
                
                // CORRECTION: setDisable(false) au lieu de setDisabled(false)
                analyzeBtn.setDisable(false);
                analyzeBtn.setText("🔍 Analyser avec IA");
            });
        }
    });
}
    
    /**
     * Sauvegarder le résultat d'analyse - INCHANGÉ
     */
    private void saveAnalysisResult() {
        String result = recognitionResults.getText();
        if (result.isEmpty() || result.contains("Bienvenue")) {
            showAlert("Sauvegarde", "⚠️ Aucune analyse à sauvegarder !");
            return;
        }
        
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sauvegarder l'analyse");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers texte", "*.txt"));
        fileChooser.setInitialFileName("analyse_art_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm")) + ".txt");
        
        File file = fileChooser.showSaveDialog(mainTabPane.getScene().getWindow());
        if (file != null) {
            try {
                java.nio.file.Files.write(file.toPath(), result.getBytes());
                showAlert("Sauvegarde", "✅ Analyse sauvegardée avec succès !");
            } catch (IOException e) {
                showAlert("Erreur", "❌ Erreur lors de la sauvegarde: " + e.getMessage());
            }
        }
    }
    
    // SUPPRESSION COMPLÈTE: exportToPDF() supprimée entièrement
    
    // ====================================
    // UTILITAIRES INCHANGÉS
    // ====================================
    
    /**
     * Convertit une Image JavaFX en bytes
     */
    private byte[] convertImageToBytes(Image fxImage) {
        if (fxImage == null) return null;
        
        try {
            BufferedImage bufferedImage = SwingFXUtils.fromFXImage(fxImage, null);
            if (bufferedImage != null) {
                return convertBufferedImageToBytes(bufferedImage);
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur conversion: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Convertit BufferedImage en bytes
     */
    private byte[] convertBufferedImageToBytes(BufferedImage bufferedImage) {
        if (bufferedImage == null) return null;
        
        String[] formats = {"jpg", "png"};
        
        for (String format : formats) {
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                BufferedImage imageToWrite = bufferedImage;
                
                if ("jpg".equals(format) && bufferedImage.getType() != BufferedImage.TYPE_INT_RGB) {
                    imageToWrite = new BufferedImage(
                        bufferedImage.getWidth(), 
                        bufferedImage.getHeight(), 
                        BufferedImage.TYPE_INT_RGB
                    );
                    java.awt.Graphics2D g2d = imageToWrite.createGraphics();
                    g2d.setColor(java.awt.Color.WHITE);
                    g2d.fillRect(0, 0, imageToWrite.getWidth(), imageToWrite.getHeight());
                    g2d.drawImage(bufferedImage, 0, 0, null);
                    g2d.dispose();
                }
                
                boolean success = ImageIO.write(imageToWrite, format, baos);
                if (success) {
                    return baos.toByteArray();
                }
            } catch (IOException e) {
                System.err.println("❌ Erreur format " + format + ": " + e.getMessage());
            }
        }
        
        return null;
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void cleanup() {
        try {
            // Annuler requête en cours
            cancelCurrentChatRequest();
            
            if (webcamService != null) {
                webcamService.close();
            }
            if (huggingFaceService != null) {
                huggingFaceService.close();
            }
            if (chatDatabase != null) {
                chatDatabase.close();
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du nettoyage: " + e.getMessage());
        }
    }
    
    /**
 * CSS moderne pour chat - AMÉLIORATION COMPLÈTE
 */
private String getModernCSS() {
    return """
        .tab-pane {
            -fx-tab-min-width: 150px;
            -fx-tab-max-width: 200px;
        }
        
        .tab-pane .tab-header-area .tab-header-background {
            -fx-background-color: #34495e;
        }
        
        .tab-pane .tab {
            -fx-background-color: #34495e;
            -fx-text-base-color: white;
            -fx-font-weight: bold;
            -fx-font-size: 14px;
        }
        
        .tab-pane .tab:selected {
            -fx-background-color: #2c3e50;
        }
        
        .text-area {
            -fx-font-family: 'Segoe UI', 'System', sans-serif;
            -fx-font-size: 14px;
        }
        
        .text-area .content {
            -fx-background-color: #ffffff;
        }
        
        .list-cell {
            -fx-background-color: transparent;
            -fx-border-color: transparent;
            -fx-padding: 8;
            -fx-font-size: 13px;
        }
        
        .list-cell:selected {
            -fx-background-color: #3498db;
            -fx-text-fill: white;
            -fx-background-radius: 5;
        }
        
        .list-cell:hover {
            -fx-background-color: #ecf0f1;
            -fx-background-radius: 5;
        }
        
        .scroll-pane {
            -fx-background-color: #f8f9fa;
            -fx-border-color: transparent;
        }
        
        .scroll-pane .viewport {
            -fx-background-color: #f8f9fa;
        }
        
        .scroll-pane .scroll-bar:vertical {
            -fx-background-color: #ecf0f1;
            -fx-background-radius: 5;
            -fx-pref-width: 8;
        }
        
        .scroll-pane .scroll-bar:vertical .thumb {
            -fx-background-color: #bdc3c7;
            -fx-background-radius: 5;
        }
        
        .scroll-pane .scroll-bar:vertical .track {
            -fx-background-color: transparent;
        }
        
        .text-field {
            -fx-font-size: 14px;
            -fx-padding: 12;
            -fx-background-radius: 25;
            -fx-border-radius: 25;
            -fx-border-color: #e9ecef;
            -fx-border-width: 1;
            -fx-background-color: white;
        }
        
        .text-field:focused {
            -fx-border-color: #3498db;
            -fx-border-width: 2;
            -fx-effect: dropshadow(gaussian, rgba(52, 152, 219, 0.3), 8, 0, 0, 0);
        }
        
        .button {
            -fx-background-radius: 20;
            -fx-border-radius: 20;
            -fx-font-weight: bold;
        }
        
        .button:hover {
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 6, 0, 0, 2);
        }
        
        /* NOUVEAU: Styles spécifiques pour les bulles de chat */
        .chat-container {
            -fx-background-color: #f8f9fa;
            -fx-padding: 10;
        }
        
        .text-flow {
            -fx-line-spacing: 2px;
            -fx-text-alignment: left;
        }
        
        .text {
            -fx-font-smoothing-type: lcd;
        }
        """;
}
    
    public static void main(String[] args) {
        launch(args);
    }
}