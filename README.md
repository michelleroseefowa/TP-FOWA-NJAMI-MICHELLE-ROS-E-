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

1. Une seule ligne Java concernant l'URL de base a changé, car les contrats HTTP, les classes JSON, le ViewModel et les écrans restent identiques quand les modèles répondent au même format JSON.
2. `10.0.2.2` représente l'hôte depuis un émulateur Android, mais pas depuis un vrai téléphone qui ne voit pas l'ordinateur comme cette adresse.
3. `onFailure` signifie qu'aucune réponse HTTP complète n'a été reçue : réseau, DNS ou problème de transport. `onResponse` signifie que le serveur a répondu, notamment avec HTTP 404 ou 422.
4. `network_security_config.xml` n'est plus nécessaire pour cette application car toutes les communications applicatives passent désormais par HTTPS.

### Vérification réelle sur téléphone

L'application a été installée et testée sur un Xiaomi Redmi 15C. La vérification HTTPS a affiché « Serveur en ligne », l'exemple d'arnaque a été classé spam avec une confiance affichée de 100 % et une durée de 599 ms. Après activation du mode avion, la pastille est devenue rouge et Logcat a rapporté une `UnknownHostException`. Les captures se trouvent dans `captures/`.
