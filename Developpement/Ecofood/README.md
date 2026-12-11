# EcoFood — Base commune sans interface graphique

Structure et classes Java originales (modèle, DAO, services, contrôleurs métier, exceptions, utilitaires). Java 21 et Maven; dépendances JavaFX conservées pour la future interface. Aucun écran, FXML, CSS, ni image d'interface. Les packages vides sont conservés par .gitkeep. Les copies du dossier model hors src ont été retirées.

Ouvrir Ecofood/pom.xml dans IntelliJ. Compiler avec mvnw.cmd clean compile (Windows), ou ./mvnw clean compile (Linux/macOS). TestModele et TestServices permettent des essais console. DataStore contient des données fictives de démonstration en mémoire, pas une base de données réelle. Configurer la classe principale du plugin JavaFX quand l'équipe ajoutera l'interface.
