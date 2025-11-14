# 🎨 Museum AI Assistant

> **Assistant IA intelligent pour l'analyse et la discussion d'œuvres d'art**

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.java.net/projects/jdk/17/)
[![JavaFX](https://img.shields.io/badge/JavaFX-17-blue.svg)](https://openjfx.io/)
[![Maven](https://img.shields.io/badge/Maven-3.8+-red.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

## 📋 Table des Matières

- [🎯 Aperçu](#-aperçu)
- [✨ Fonctionnalités](#-fonctionnalités)
- [🏗️ Architecture](#️-architecture)
- [🚀 Installation](#-installation)
- [⚙️ Configuration](#️-configuration)
- [💻 Utilisation](#-utilisation)
- [🎨 Design](#-design)
- [🔧 Technologies](#-technologies)
- [📁 Structure du Projet](#-structure-du-projet)
- [🤝 Contribution](#-contribution)
- [📄 License](#-license)

## 🎯 Aperçu

**Museum AI Assistant** est une application JavaFX moderne qui combine intelligence artificielle et expertise artistique pour offrir une expérience immersive d'analyse d'œuvres d'art. L'application utilise des modèles IA avancés pour reconnaître, analyser et discuter d'art avec les utilisateurs.

### 🎪 Démonstration

![Museum AI Assistant Interface](docs/images/interface-preview.png)

*Interface moderne avec design professionnel et icônes SVG*

## ✨ Fonctionnalités

### 🔍 **Reconnaissance d'Art**
- **Analyse par webcam** : Capturez des œuvres d'art en temps réel
- **Upload d'images** : Analysez vos propres photos d'œuvres
- **IA Vision avancée** : Reconnaissance automatique avec modèles Gemini Pro Vision
- **Informations détaillées** : Style, époque, artiste, contexte historique

### 🤖 **Assistant IA Conversationnel**
- **Chat avec Léonarda** : Experte IA spécialisée en histoire de l'art
- **Conversations contextuelles** : Discussions approfondies sur l'art
- **Historique persistant** : Toutes vos conversations sauvegardées
- **Expertise multi-domaines** : Peinture, sculpture, architecture, mouvements artistiques

### 🎨 **Interface Moderne**
- **Design professionnel** : Interface élégante avec palette cohérente
- **Icônes SVG** : Graphismes vectoriels haute qualité
- **Responsive** : Adaptation à différentes tailles d'écran
- **Animations fluides** : Transitions et effets visuels subtils

### 💾 **Persistance des Données**
- **Base SQLite** : Stockage local des conversations
- **Sessions multiples** : Gestion de plusieurs conversations
- **Sauvegarde automatique** : Aucune perte de données

## 🏗️ Architecture

```
Museum AI Assistant
├── 🏛️ museum-common/     # Modèles partagés
├── 🖥️ museum-client/     # Interface JavaFX
├── 🌐 museum-server/     # Serveur (futur)
└── 📚 docs/             # Documentation
```

### 🔄 **Architecture Client-Serveur**
- **Client JavaFX** : Interface utilisateur riche
- **Modèles communs** : Structures de données partagées
- **Serveur NIO** : Communication asynchrone (en développement)
- **APIs externes** : Intégration OpenRouter/DeepSeek

## 🚀 Installation

### 📋 **Prérequis**

- **Java 17+** ([OpenJDK](https://openjdk.java.net/projects/jdk/17/) recommandé)
- **Maven 3.8+** ([Installation](https://maven.apache.org/install.html))
- **JavaFX 17+** (installé automatiquement via Maven)
- **Webcam** (optionnelle, pour la capture d'images)

### 🔧 **Installation Rapide**

1. **Cloner le repository**
   ```bash
   git clone https://github.com/francodev4/museum-ai-assistant.git
   cd museum-ai-assistant
   ```

2. **Configuration des clés API**
   ```bash
   # Copier le fichier de configuration exemple
   cp .env.example .env
   
   # Éditer avec vos clés API
   nano .env
   ```

3. **Compilation et lancement**
   ```bash
   # Compilation du projet
   mvn clean compile
   
   # Lancement de l'application
   ./run-client.sh
   # ou
   mvn -pl museum-client javafx:run
   ```

## ⚙️ Configuration

### 🔑 **Variables d'Environnement**

Créez un fichier `.env` à la racine du projet :

```env
# OpenRouter API Configuration
OPENROUTER_API_KEY=your_openrouter_api_key_here

# Base de données
DATABASE_NAME=museum_chat.db

# Configuration de l'application
APP_NAME=Museum AI Assistant
APP_VERSION=1.0.0

# Modèles IA
DEFAULT_VISION_MODEL=google/gemini-pro-vision
DEFAULT_CHAT_MODEL=deepseek/deepseek-chat
```

### 🔐 **Obtenir une Clé OpenRouter**

1. Visitez [OpenRouter.ai](https://openrouter.ai/keys)
2. Créez un compte gratuit
3. Générez une clé API
4. Ajoutez la clé dans votre fichier `.env`

## 💻 Utilisation

### 🎨 **Analyse d'Œuvres d'Art**

1. **Lancez l'application**
2. **Onglet "Reconnaissance d'Art"**
3. **Choisissez votre méthode** :
   - 📷 **Webcam** : Cliquez "Démarrer" → "Capturer"
   - 📁 **Fichier** : Cliquez "Charger Image"
4. **Analysez** : Cliquez "Analyser avec IA"
5. **Découvrez** : Lisez l'analyse détaillée de Léonarda

### 💬 **Chat avec l'Expert IA**

1. **Onglet "Assistant Léonarda"**
2. **Nouvelle conversation** : Cliquez "Nouveau"
3. **Posez vos questions** sur l'art, les artistes, les mouvements
4. **Explorez** l'historique de vos conversations

### 📱 **Fonctionnalités Avancées**

- **Sauvegarde** : Exportez vos analyses (bouton "Sauvegarder")
- **Sessions** : Gérez plusieurs conversations simultanées
- **Recherche** : Retrouvez vos discussions précédentes

## 🎨 Design

### 🎨 **Système de Design**

- **Palette** : Bleus professionnels (#2C3E50, #3498DB)
- **Typographie** : Segoe UI, Roboto, Helvetica Neue
- **Icônes** : Material Design SVG
- **Espacement** : Grille harmonieuse 8px
- **Ombres** : Effets subtils pour la profondeur

### 🌙 **Thèmes**
- ✅ **Thème Clair** (par défaut)
- 🔄 **Thème Sombre** (en développement)

## 🔧 Technologies

### 🏗️ **Stack Technique**

| Composant | Technologie | Version |
|-----------|-------------|---------|
| **Language** | Java | 17+ |
| **UI Framework** | JavaFX | 17 |
| **Build Tool** | Maven | 3.8+ |
| **Database** | SQLite | 3.43+ |
| **AI Services** | OpenRouter API | Latest |
| **HTTP Client** | Apache HttpClient | 5.x |
| **Webcam** | Sarxos Webcam | 0.3.12 |

### 🤖 **Modèles IA Utilisés**

- **Vision** : Google Gemini Pro Vision
- **Chat** : DeepSeek Chat
- **Fallback** : GPT-4 Vision, Claude 3

## 📁 Structure du Projet

```
museum-ai-assistant/
├── 📄 README.md
├── 📄 .gitignore
├── 📄 .env.example
├── 📄 pom.xml
├── 🏛️ museum-common/
│   └── src/main/java/com/museum/common/
│       └── model/
│           ├── Artwork.java
│           ├── ChatMessage.java
│           ├── ChatSession.java
│           └── RecognitionResult.java
├── 🖥️ museum-client/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/museum/client/
│       │   ├── MuseumClientApp.java
│       │   ├── ai/HuggingFaceService.java
│       │   ├── config/AIConfig.java
│       │   ├── database/ChatDatabase.java
│       │   ├── model/
│       │   ├── ui/
│       │   │   ├── ChatSessionCell.java
│       │   │   └── IconManager.java
│       │   └── webcam/WebcamService.java
│       └── resources/
│           ├── styles/
│           │   ├── museum-app.css
│           │   └── museum-app-simple.css
│           └── logback.xml
├── 🌐 museum-server/
│   ├── pom.xml
│   └── src/main/java/com/museum/server/
│       └── MuseumServer.java
├── 📚 docs/
│   ├── DESIGN_IMPROVEMENTS.md
│   └── images/
└── 🔧 scripts/
    └── run-client.sh
```

## 🤝 Contribution

### 🚀 **Comment Contribuer**

1. **Fork** le projet
2. **Créez** une branche feature (`git checkout -b feature/amazing-feature`)
3. **Committez** vos changements (`git commit -m 'Add amazing feature'`)
4. **Push** vers la branche (`git push origin feature/amazing-feature`)
5. **Ouvrez** une Pull Request

### 📋 **Guidelines**

- **Code Style** : Suivez les conventions Java
- **Tests** : Ajoutez des tests pour les nouvelles fonctionnalités
- **Documentation** : Documentez vos changements
- **Commits** : Messages clairs et descriptifs

### 🐛 **Signaler des Bugs**

Utilisez les [GitHub Issues](https://github.com/francodev4/museum-ai-assistant/issues) avec :
- Description détaillée
- Étapes de reproduction
- Environnement (OS, Java version)
- Screenshots si applicable

## 🔮 Roadmap

### 🎯 **Version 1.1** (Q1 2025)
- [ ] Mode sombre
- [ ] Export PDF amélioré
- [ ] Support multi-langues
- [ ] Raccourcis clavier

### 🎯 **Version 1.2** (Q2 2025)
- [ ] Serveur REST complet
- [ ] API publique
- [ ] Plugin système
- [ ] Base de données cloud

### 🎯 **Version 2.0** (Q3 2025)
- [ ] Application web
- [ ] Mobile app
- [ ] Réalité augmentée
- [ ] Communauté d'utilisateurs

## 📊 Statistiques

- **Lignes de code** : ~3,000
- **Classes Java** : 15+
- **Modèles IA** : 5
- **Formats supportés** : JPG, PNG, GIF, BMP
- **Langues** : Français, Anglais

## 🙏 Remerciements

- **OpenRouter** pour l'accès aux modèles IA
- **DeepSeek** pour l'expertise en art
- **JavaFX Community** pour le framework UI
- **Material Design** pour les icônes
- **Sarxos** pour la librairie webcam

## 📄 License

Ce projet est sous licence **MIT**. Voir le fichier [LICENSE](LICENSE) pour plus de détails.

---

<div align="center">

**Développé avec ❤️ par [Franco](https://github.com/francodev4)**

[🌟 Star ce projet](https://github.com/francodev4/museum-ai-assistant) • [🐛 Signaler un bug](https://github.com/francodev4/museum-ai-assistant/issues) • [💡 Suggérer une fonctionnalité](https://github.com/francodev4/museum-ai-assistant/issues)

</div>
