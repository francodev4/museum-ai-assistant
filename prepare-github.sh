#!/bin/bash

echo "🚀 Préparation du projet Museum AI Assistant pour GitHub"
echo "======================================================="

# Couleurs pour les messages
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Fonction pour afficher les messages colorés
print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

# Vérifier si Git est installé
if ! command -v git &> /dev/null; then
    print_error "Git n'est pas installé. Veuillez l'installer d'abord."
    exit 1
fi

# Initialiser le repository Git si nécessaire
if [ ! -d ".git" ]; then
    echo "📦 Initialisation du repository Git..."
    git init
    print_success "Repository Git initialisé"
else
    print_success "Repository Git déjà existant"
fi

# Vérifier que .env existe
if [ ! -f ".env" ]; then
    print_warning "Fichier .env non trouvé"
    echo "📝 Création du fichier .env depuis .env.example..."
    cp .env.example .env
    print_warning "IMPORTANT: Éditez le fichier .env avec vos vraies clés API !"
    echo "   nano .env"
fi

# Vérifier que .gitignore existe
if [ ! -f ".gitignore" ]; then
    print_error "Fichier .gitignore manquant !"
    exit 1
else
    print_success "Fichier .gitignore présent"
fi

# Compiler le projet pour vérifier qu'il fonctionne
echo "🔨 Compilation du projet..."
if mvn clean compile -q; then
    print_success "Compilation réussie"
else
    print_error "Erreur de compilation. Corrigez les erreurs avant de continuer."
    exit 1
fi

# Ajouter les fichiers au staging
echo "📋 Ajout des fichiers au staging Git..."
git add .
git add .env.example
git add .gitignore
git add README.md
git add LICENSE

# Vérifier que .env n'est pas ajouté
if git ls-files --cached | grep -q "^\.env$"; then
    print_error "ATTENTION: Le fichier .env est dans le staging !"
    print_error "Cela exposerait vos clés API. Suppression du staging..."
    git reset .env
    print_success "Fichier .env retiré du staging"
fi

# Afficher le statut
echo "📊 Statut Git:"
git status --short

# Proposer de faire le commit initial
echo ""
echo "🤔 Voulez-vous faire le commit initial ? (y/N)"
read -r response
if [[ "$response" =~ ^[Yy]$ ]]; then
    echo "💾 Commit initial..."
    git commit -m "🎨 Initial commit: Museum AI Assistant

✨ Fonctionnalités:
- Interface JavaFX moderne avec design professionnel
- Reconnaissance d'art via IA (Gemini Pro Vision)
- Chat avec expert IA (DeepSeek)
- Capture webcam et analyse d'images
- Base de données SQLite pour l'historique
- Icônes SVG et palette de couleurs cohérente

🔧 Technologies:
- Java 17 + JavaFX 17
- Maven multi-modules
- OpenRouter API
- SQLite
- CSS moderne

🔒 Sécurité:
- Clés API dans .env (non commitées)
- Configuration via variables d'environnement"

    print_success "Commit initial créé"
    
    # Proposer d'ajouter le remote
    echo ""
    echo "🌐 Voulez-vous ajouter le remote GitHub ? (y/N)"
    read -r remote_response
    if [[ "$remote_response" =~ ^[Yy]$ ]]; then
        git remote add origin https://github.com/francodev4/museum-ai-assistant.git
        print_success "Remote GitHub ajouté"
        
        echo ""
        echo "📤 Voulez-vous pousser vers GitHub ? (y/N)"
        read -r push_response
        if [[ "$push_response" =~ ^[Yy]$ ]]; then
            git branch -M main
            git push -u origin main
            print_success "Code poussé vers GitHub !"
        fi
    fi
fi

echo ""
echo "🎉 Préparation terminée !"
echo ""
echo "📋 Prochaines étapes:"
echo "   1. Vérifiez que vos clés API sont dans .env"
echo "   2. Testez l'application: ./run-client.sh"
echo "   3. Visitez: https://github.com/francodev4/museum-ai-assistant"
echo ""
print_warning "N'oubliez jamais de commiter le fichier .env !"
echo ""
