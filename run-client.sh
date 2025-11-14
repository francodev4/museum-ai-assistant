#!/bin/bash

echo "🎨 Lancement du Museum AI Assistant..."

# Aller dans le répertoire du projet
cd "$(dirname "$0")"

# Compiler le projet
echo "📦 Compilation..."
mvn clean compile -q

if [ $? -ne 0 ]; then
    echo "❌ Erreur de compilation"
    exit 1
fi

# Lancer l'application avec JavaFX
echo "🚀 Lancement de l'application..."

# Récupérer le classpath
CLASSPATH=$(cat museum-client/classpath.txt):museum-common/target/classes:museum-client/target/classes

# Lancer avec JavaFX en utilisant les modules système
java -cp "$CLASSPATH" \
     --module-path /usr/share/openjfx/lib \
     --add-modules javafx.controls,javafx.fxml,javafx.swing \
     com.museum.client.MuseumClientApp

echo "✅ Application fermée"
