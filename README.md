# Rick and Morty Locations — KMP App

Application Kotlin Multiplatform affichant les locations de l'univers Rick and Morty, à partir de la [Rick and Morty API](https://rickandmortyapi.com/documentation/#location-schema).

Plateformes ciblées : **Android** et **Desktop (JVM)**.

---

## Architecture

L'application suit les principes de la **Clean Architecture** avec une séparation nette en trois couches :

```
┌─────────────────────────────────────────┐
│              Presentation               │
│  (UiState · ViewModel · Composables)    │
└──────────────────┬──────────────────────┘
                   │ utilise les contrats Domain
┌──────────────────▼──────────────────────┐
│                 Domain                  │
│      (RMLocation · LocationRepository)  │
└──────────────────┬──────────────────────┘
                   │ implémenté par
┌──────────────────▼──────────────────────┐
│                  Data                   │
│  (LocationApi · LocationLocalCache      │
│   · LocationRepositoryImpl)             │
└─────────────────────────────────────────┘
                   ▲
             Koin DI injecte
             les dépendances
```

Le **Domain** ne connaît ni Compose, ni Ktor, ni Android. Il pose les contrats (`LocationRepository`) et les modèles métier (`RMLocation`).

---

## Structure des packages

```
composeApp/src/
├── commonMain/          Tout le code partagé
│   └── org/diiage/evald3avril/
│       ├── audio/           AudioManager (expect class)
│       ├── common/          Utilitaires partagés (tryOrNull)
│       ├── data/
│       │   ├── local/       LocationLocalCache (source locale)
│       │   ├── remote/      LocationApi, HttpClient, DTOs + mappings
│       │   └── repositories/LocationRepositoryImpl
│       ├── domain/location/ LocationRepository (interface) + RMLocation
│       └── presentation/
│           ├── locationdetail/  UiState · ViewModel · Screen
│           ├── locationlist/    UiState · ViewModel · Screen
│           └── navigation/      AppScreen (navigation par état)
│
├── androidMain/         Code spécifique Android
│   └── org/diiage/evald3avril/
│       ├── audio/           AudioManager.android.kt (MediaPlayer)
│       ├── extensions/      ContextExtensions.kt
│       └── ui/              MainActivity
│
└── jvmMain/             Code spécifique Desktop
    └── org/diiage/evald3avril/
        ├── audio/           AudioManager.jvm.kt (javax.sound.sampled)
        └── main.kt          Point d'entrée Desktop
```

---

## Couches détaillées

### Domain

- **`RMLocation`** : modèle métier (id, name, type, dimension, residents count, url, created).
- **`LocationRepository`** : contrat définissant `getLocations()`, `getLocation(id)`, `loadMore()`.

Le Domain est complètement indépendant des couches extérieures.

### Data

Deux sources de données :

| Source | Classe | Rôle |
|--------|--------|------|
| Distante | `LocationApi` (Ktor) | Appels HTTP vers l'API Rick and Morty |
| Locale | `LocationLocalCache` | Cache in-memory, indexé par id |

**Stratégie de fetch dans `LocationRepositoryImpl`** :
- Au premier chargement : appel distant → stockage en cache → émission via Flow.
- Pour `getLocation(id)` : lecture cache d'abord, appel distant en fallback.
- Pour `loadMore()` : appel de la page suivante → ajout au cache et au Flow.

### Presentation (UDF / MVI)

Chaque écran suit le modèle unidirectionnel :

```
Action utilisateur → ViewModel.onAction() → met à jour UiState → Composable re-render
```

| Composant | Rôle |
|-----------|------|
| `*UiState` | État de l'interface (sealed class : Loading / Success / Error) |
| `*Action` | Intentions de l'utilisateur |
| `*ViewModel` | Orchestre le flow, expose un `StateFlow<UiState>` |
| `*Screen` | Composable pur, ne contient aucune logique métier |

### Cross-Native

| Mécanisme | Détail |
|-----------|--------|
| `expect class AudioManager` | Joue un son à l'ouverture du détail d'une location |
| `actual class AudioManager` (Android) | Utilise `MediaPlayer` avec le son système |
| `actual class AudioManager` (Desktop) | Génère un bip via `javax.sound.sampled` |
| `expect val isDesktop` | Détermine la disposition de l'interface |
| `Context.createAudioManager()` | Extension Android pour instancier l'AudioManager |

---

## Écrans

### Android (navigation état)

```
LocationListScreen ──(sélection)──► LocationDetailScreen
                   ◄──(retour)─────
```

La navigation repose sur une `sealed class AppScreen` et un état Compose (`remember`). Pas de dépendance externe.

### Desktop (master-detail)

Un seul écran, deux panneaux côte à côte :

```
┌────────────────┬──────────────────────────┐
│  LocationList  │     LocationDetail        │
│   (40% larg.)  │       (60% larg.)         │
│                │  (vide si rien sélectionné│
└────────────────┴──────────────────────────┘
```

---

## Injection de dépendances (Koin)

| Module | Contenu |
|--------|---------|
| `remoteModule` | `HttpClient`, `LocationApi` |
| `localModule` | `LocationLocalCache` |
| `repositoriesModule` | `LocationRepositoryImpl` → `LocationRepository` |
| `presentationModule` | `LocationListViewModel`, `LocationDetailViewModel` |
| `audioModule` (platform) | `AudioManager` (Android ou Desktop) |

---

## Build et run

### Android

```shell
./gradlew :composeApp:assembleDebug
```

Ou lancer `MainActivity` depuis Android Studio.

### Desktop

```shell
./gradlew :composeApp:run
```

---

## Stack technique

| Technologie | Usage |
|-------------|-------|
| Kotlin Multiplatform 2.3 | Partage de code cross-platform |
| Compose Multiplatform 1.10 | UI déclarative Android + Desktop |
| Ktor 3.4 | Client HTTP (remote source) |
| Koin 4.2 | Injection de dépendances |
| Kotlinx Coroutines + Flow | Async et état réactif |
| androidx.lifecycle.ViewModel | Gestion du cycle de vie des ViewModels |

---

## Conventions de nommage

| Pattern | Signification |
|---------|---------------|
| `*Screen` | Composable de haut niveau représentant un écran |
| `*ViewModel` | État holder avec `viewModelScope` |
| `*UiState` | Sealed class représentant les états possibles d'un écran |
| `*Action` | Sealed class représentant les intentions utilisateur |
| `*Response` | DTO reçu de l'API |
| `*Repository` | Interface de contrat Domain |
| `*RepositoryImpl` | Implémentation Data |
| `*LocalCache` | Source de données locale in-memory |
