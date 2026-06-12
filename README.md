# Velib' Assistant

## English Version

### Description
Velib' Assistant is an Android application developed in Kotlin that helps users find Velib stations in Paris. The app displays real-time bike availability, allows users to favorite stations for offline access, and provides navigation to stations.

### Features
- **Stations List** - View all Velib stations with real-time bike and dock availability
- **Map View** - Interactive Google Maps with color-coded markers (green: ≥10 bikes, yellow: 3-9 bikes, red: <3 bikes)
- **Favorites** - Save stations to favorites for offline access (Room database)
- **Nearby Stations** - Find stations within a selectable radius (200m, 500m, 1km, 2km, or all)
- **Search** - Search stations by name
- **Navigation** - Get walking directions to any station via Google Maps
- **Offline Mode** - Favorites are accessible without internet connection

### Screenshots
![Stations List](screenshots/stations_list.png)
![Map View](screenshots/map_view.png)
![Station Details](screenshots/station_details.png)
![Favorites](screenshots/favorites.png)
![Nearby Stations](screenshots/nearby.png)

### Technologies Used
- Kotlin
- MVVM Architecture
- Room Database (offline storage)
- Retrofit (REST API calls)
- Google Maps SDK
- Coroutines & Flow
- SwipeRefreshLayout
- SearchView

### API Source
Data provided by Velib Métropole Open Data:
https://www.velib-metropole.fr/donnees-open-data-gbfs-du-service-velib-metropole

### Installation
1. Download the APK file from the repository
2. Enable "Install from unknown sources" on your Android device
3. Open the APK file and install
4. Grant location permission when prompted

### Minimum Requirements
- Android 7.0 (API 24) or higher
- Internet connection for real-time data
- GPS for nearby stations feature (optional)

### Developer
- GitHub: [liuyao0010-debug](https://github.com/liuyao0010-debug)

---

## Version Française

### Description
Velib' Assistant est une application Android développée en Kotlin qui aide les utilisateurs à trouver les stations Velib à Paris. L'application affiche la disponibilité en temps réel des vélos, permet de mettre des stations en favoris pour un accès hors ligne et fournit la navigation vers les stations.

### Fonctionnalités
- **Liste des stations** - Visualisez toutes les stations Velib avec disponibilité en temps réel
- **Vue carte** - Carte Google Maps interactive avec marqueurs colorés (vert: ≥10 vélos, jaune: 3-9 vélos, rouge: <3 vélos)
- **Favoris** - Sauvegardez les stations pour un accès hors ligne (base de données Room)
- **Stations à proximité** - Trouvez les stations dans un rayon sélectionnable (200m, 500m, 1km, 2km, ou Tous)
- **Recherche** - Recherchez une station par nom
- **Navigation** - Obtenez un itinéraire piéton vers n'importe quelle station via Google Maps
- **Mode hors ligne** - Les favoris sont accessibles sans connexion internet

### Captures d'écran
![Liste des stations](screenshots/stations_list.png)
![Vue carte](screenshots/map_view.png)
![Détails de la station](screenshots/station_details.png)
![Favoris](screenshots/favorites.png)
![Stations à proximité](screenshots/nearby.png)

### Technologies utilisées
- Kotlin
- Architecture MVVM
- Base de données Room (stockage hors ligne)
- Retrofit (appels API REST)
- SDK Google Maps
- Coroutines & Flow
- SwipeRefreshLayout
- SearchView

### Source des données
Données fournies par Velib Métropole Open Data:
https://www.velib-metropole.fr/donnees-open-data-gbfs-du-service-velib-metropole

### Installation
1. Téléchargez le fichier APK depuis le dépôt
2. Activez "Installer depuis des sources inconnues" sur votre appareil Android
3. Ouvrez le fichier APK et installez
4. Autorisez la permission de localisation

### Configuration minimale requise
- Android 7.0 (API 24) ou supérieur
- Connexion internet pour les données en temps réel
- GPS pour la fonction stations à proximité (optionnel)

### Développeur
- GitHub: [liuyao0010-debug](https://github.com/liuyao0010-debug)
