# Restaurant Manager — Supabase Edition

Application Android Java/XML de gestion de restaurant avec interface améliorée, assistant intelligent, synchronisation Supabase REST et GPS sans carte.

## Améliorations réalisées

- Migration de la couche SQLite vers `DatabaseHelper` compatible Supabase REST.
- Cache mémoire intégré : l'application reste utilisable même si les clés Supabase ne sont pas encore renseignées.
- Ajout d'un écran GPS sans Google Maps intégré : enregistrement latitude, longitude, précision et lien Google Maps copiable.
- UI/UX améliorée : navigation plus claire, cartes modernes, messages plus explicites, écran GPS dédié, centre de gestion enrichi.
- Chatbot RestoBot amélioré : réponses contextuelles sur service, priorité, commandes, tables, réservations, paiements, clients, employés, statistiques, menu et GPS.
- Dashboard renforcé : score opérationnel, ticket moyen, CA, commandes ouvertes, encaissements, occupation estimée et action recommandée.

## Compte de test

- Email : `admin@restaurant.com`
- Mot de passe : `admin123`

## Modules

- Authentification
- Dashboard
- Menu / plats
- Tables
- Commandes
- Réservations
- Clients
- Employés
- Paiements
- Statistiques
- GPS Restaurant sans carte
- Assistant RestoBot
- Paramètres

## Configuration Supabase

1. Créez un projet Supabase.
2. Exécutez le fichier `SUPABASE_SCHEMA.sql` dans Supabase SQL Editor.
3. Copiez `local.properties.example` vers `local.properties` à la racine du projet.
4. Renseignez dans `local.properties` :
   - `SUPABASE_URL`
   - `SUPABASE_ANON_KEY`
5. Lancez l'application dans Android Studio.

Important : l'URL et la clé Supabase ne sont plus écrites directement dans le code Java. Elles sont lues par Gradle depuis `local.properties`, qui est ignoré par Git.

Sans ces clés, le projet fonctionne avec les données de démonstration en cache mémoire. Avec les clés, les créations/modifications/suppressions sont envoyées à Supabase.

## Ouvrir le projet

1. Dézippez le fichier.
2. Ouvrez le dossier `RestaurantManager` dans Android Studio.
3. Laissez Gradle synchroniser.
4. Lancez l'application sur un émulateur ou un téléphone Android.

## Technologies

- Java
- XML
- Supabase REST
- AndroidX
- Material Components
- RecyclerView
- CardView
- GPS Android `LocationManager`
- compileSdk 35

## Intégration FastAPI locale

Le dossier `backend/` contient une API FastAPI locale avec :

- `GET /health` : vérification du serveur local.
- `POST /chat` : réponses locales pour le chatbot.

Au lancement depuis Android Studio, la tâche Gradle `startFastApiSilent` démarre automatiquement le serveur :

- Windows : `backend/start_fastapi_hidden.vbs` lance Uvicorn sans fenêtre CMD visible.
- macOS/Linux : `backend/start_fastapi_silent.sh` lance Uvicorn en arrière-plan.

Avant le premier lancement, installez les dépendances Python une seule fois :

```bash
cd backend
python -m pip install -r requirements.txt
```

L'application Android utilise `FASTAPI_BASE_URL`, par défaut `http://10.0.2.2:8000` pour l'émulateur Android. Sur téléphone physique, remplacez cette valeur dans `local.properties` par l'adresse IP locale du PC, par exemple :

```properties
FASTAPI_BASE_URL=http://192.168.1.10:8000
```

## Caméra & micro

La section `Plus > Caméra & Micro` ajoute :

- capture photo via caméra Android ;
- capture vidéo via caméra Android ;
- dictée vocale via reconnaissance Android ;
- permissions demandées proprement avec `CAMERA` et `RECORD_AUDIO`.
