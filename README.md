#MEMBRES DU GROUPE
AWALOU SADOU ITT3-RC
FOWA NJAMI MICHELLE ROSEE ITT3-IR
# SpamGuard

Détecteur de SMS frauduleux réalisé dans le cadre du TP de développement des
services et applications mobiles. Le modèle TF-IDF est entraîné sur le jeu
SMS Spam Collection, puis exposé par une API FastAPI.

## Structure du dépôt

```text
SpamGuard/
├── ml/
│   ├── data/SMSSpamCollection
│   ├── modele/                 # Généré par train.py
│   └── train.py
├── api/
│   └── main.py
├── android/                    # Projet Android Studio
├── requirements.txt
├── .gitignore
└── README.md
```

## Environnement requis

Le projet utilise **exclusivement Python 3.13**.

Sous Windows, depuis la racine du dépôt :

```powershell
py -3.13 -m venv .venv
.\.venv\Scripts\Activate.ps1
python --version
python -m pip install -r requirements.txt
```

La commande `python --version` doit afficher Python 3.13.x. Pour installer
les dépendances de test, exécuter `python -m pip install -r requirements-dev.txt`.

## Données et entraînement

Le fichier `ml/data/SMSSpamCollection` est le jeu de données public SMS Spam
Collection (5 574 messages anglais étiquetés `ham` ou `spam`). Il est distribué
par UCI sous licence CC BY 4.0 :

> Almeida, T. & Hidalgo, J. (2011). SMS Spam Collection [Dataset]. UCI Machine
> Learning Repository. https://doi.org/10.24432/C5CC84

Réentraîner et évaluer les deux pipelines (TF-IDF + Naive Bayes, TF-IDF +
régression logistique) sur la même séparation stratifiée 80/20 :

```powershell
python ml/train.py
```

Le script affiche les rapports de classification et matrices de confusion des
deux modèles, retient celui dont le F1 `spam` est le plus élevé, puis écrit
`ml/modele/spam_model.joblib` et `ml/modele/metrics.json`. Le jeu de test n'est
pas utilisé pendant l'entraînement.

Résultats enregistrés dans le dépôt après entraînement :

| Classifieur | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---:|---:|---:|---:|
| Naive Bayes | 98,74 % | 99,27 % | 91,28 % | 95,10 % |
| Régression logistique | 98,30 % | 93,92 % | 93,29 % | 93,60 % |

### Questions de cours

1. Un classifieur qui répond toujours `ham` atteint environ 86,6 % d'exactitude
   (4 827 messages `ham` sur 5 574), mais ne détecte aucun spam : son rappel
   `spam` et son F1 `spam` sont nuls. L'exactitude seule masque donc l'effet du
   déséquilibre des classes.
2. Pour un filtre anti-arnaque, un faux négatif laisse passer une arnaque. Le
   rappel `spam` est donc prioritaire, tout en surveillant la précision `spam`
   pour éviter de signaler à tort des messages légitimes.

## API

Le modèle doit être entraîné avant le démarrage du serveur. Depuis la racine :

```powershell
python -m uvicorn api.main:app --reload --host 0.0.0.0 --port 8000
```

Documentation interactive : <http://localhost:8000/docs>

| Méthode | URL | Résultat |
|---|---|---|
| GET | `/api/sante` | `{"statut":"ok"}` |
| GET | `/api/modele` | Métriques enregistrées dans `metrics.json` |
| POST | `/api/analyser` | Prédiction pour `{"texte":"..."}` (1 à 1 000 caractères) |

Une entrée absente, vide ou dépassant 1 000 caractères retourne HTTP 422 avec
un message explicite. La réponse d'analyse contient `spam`, `label` et
`probabilite_spam`.

## Tests

Après l'installation des dépendances de test et l'entraînement du modèle :

```powershell
python -m unittest discover -s tests -v
```

## Limites

Le corpus d'entraînement contient des SMS anglais. Les résultats peuvent donc
être moins fiables pour des messages en français.

## Android — Historique

L'écran `HistoriqueActivity` affiche les 50 dernières analyses, enregistrées
localement avec `HistoriqueStore`. Après une réponse de l'API, l'application
peut ajouter une entrée avec
`HistoriqueStore.ajouter(context, texte, reponse.spam, reponse.probabilite_spam)`.
Les messages sont conservés dans les préférences privées de l'application.

## Partie finale — API hébergée

L'application appelle désormais `https://spamguard.sikapal.org/` avec Retrofit et Gson.
Elle ne dépend plus d'un serveur lancé sur le PC ni de l'adresse locale `10.0.2.2`.
L'écran affiche une pastille vérifiant `/api/sante` à chaque `onResume()` et au clic.
Les erreurs réseau contiennent le type d'exception, son message et sont enregistrées dans Logcat.

### Questions de compréhension

**Réponses personnelles de FOWA NJAMI MICHELLE ROSEE (ITT3-IR).**

Les tableaux d'essais de l'API, les réponses aux questions de cours des différentes parties et les limites observées sont détaillés dans [REPONSES.md](REPONSES.md).

1. **Pourquoi le passage à l'API hébergée ne demande-t-il pas de modifier les modèles, le ViewModel ou l'écran ?**
   Les modèles Java décrivent le format JSON et les contrats des routes ; ils ne dépendent pas de l'adresse de l'ordinateur qui héberge l'API. Comme le serveur hébergé conserve les mêmes routes et le même format JSON, la configuration de l'URL de base Retrofit suffit pour déplacer les appels existants. L'appel de santé `/api/sante` est une fonctionnalité nouvelle, ajoutée séparément dans le Repository et le ViewModel.
2. **Pourquoi `10.0.2.2` fonctionne-t-elle dans l'émulateur, mais pas sur un vrai téléphone ?**
   `10.0.2.2` est une adresse spéciale fournie par l'émulateur Android pour joindre la machine hôte. Un téléphone physique n'utilise pas ce routage spécial : pour joindre un serveur local, il lui faut l'adresse IP du PC sur le même réseau ; l'API hébergée permet d'éviter cette dépendance au PC.
3. **Quelle est la différence entre `onFailure` et une réponse HTTP 404 ou 422 dans `onResponse` ?**
   `onFailure` indique qu'aucune réponse HTTP n'a été reçue, par exemple à cause d'un problème réseau, DNS ou TLS. Les codes 404 et 422 sont au contraire des réponses HTTP du serveur : Retrofit appelle `onResponse`, mais `response.isSuccessful()` vaut `false`.
4. **Pourquoi `network_security_config.xml` n'est-il plus nécessaire ?**
   L'application utilise HTTPS pour joindre le serveur et n'a plus besoin d'une exception autorisant le trafic HTTP en clair vers l'adresse locale. La permission `INTERNET` reste requise dans le manifeste.

### Vérification réelle sur téléphone

L'application a été installée et testée sur un Xiaomi Redmi 15C. La vérification HTTPS a affiché « Serveur en ligne », l'exemple d'arnaque a été classé spam avec une confiance affichée de 100 % et une durée de 599 ms. Après activation du mode avion, la pastille est devenue rouge et Logcat a rapporté une `UnknownHostException`. Les captures se trouvent dans `captures/`.

### État des captures demandées

Les captures Redmi disponibles documentent l'analyse d'une arnaque, l'état en ligne et le mode avion hors ligne. Les trois captures demandées pour la Partie 1 — résultat d'un message normal, écran de l'historique et écran des métriques du modèle — ne figurent pas encore dans le dépôt et doivent être prises sur l'appareil avant de prétendre que le livrable visuel initial est complet.
