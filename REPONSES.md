# Réponses personnelles de FOWA — API hébergée

**Étudiante : FOWA NJAMI MICHELLE ROSEE (ITT3-IR)**

Les résultats HTTP ci-dessous ont été relevés auprès de l’API hébergée le 9 décembre 2026. La réponse de `/api/modele` contient une date d’entraînement fournie par le serveur ; elle peut différer des métriques locales du dépôt.

## Partie A — Exploration des routes

| Méthode | URL | Corps envoyé (JSON) | Code HTTP reçu | Réponse (JSON) |
|---|---|---|---:|---|
| GET | `/api/sante` | Aucun | 200 | `{"statut":"ok"}` |
| GET | `/api/modele` | Aucun | 200 | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| POST | `/api/analyser` | `{"texte":"WINNER!! Call now to claim your prize 09061701461"}` | 200 | `{"spam":true,"label":"spam","probabilite_spam":0.9999}` |
| POST | `/api/analyser` | `{"texte":"   "}` | 422 | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

Dans le projet Android, les trois appels sont déclarés dans `SpamApi.java`. La réponse de `/api/analyser` est mappée sur `AnalysisResponse.java`. Le corps vide/espaces est rejeté par l’API avec HTTP 422 ; la méthode Retrofit `onResponse` reçoit les réponses HTTP d’erreur comme les réponses HTTP réussies.

### URL de base Retrofit

L’URL de base actuelle est `https://spamguard.sikapal.org/` et se termine par `/`, comme l’exige Retrofit. Sans cette barre oblique finale, `Retrofit.Builder.baseUrl(...)` lève une `IllegalArgumentException` lors de la construction du client ; la requête n’est donc pas envoyée et aucun callback `onResponse`/`onFailure` de cette requête n’est appelé.

## Partie D — Comprendre les erreurs réseau

| Situation | Méthode / résultat relevé | Explication |
|---|---|---|
| Téléphone en mode avion | `onFailure`, observé sur le Redmi. Logcat : `UnknownHostException: Unable to resolve host "spamguard.sikapal.org": No address associated with hostname` | Sans réseau, Android ne peut pas résoudre le nom du serveur ; aucune réponse HTTP n’est reçue. |
| Nom de domaine mal orthographié | Pour une URL HTTPS vers un domaine inexistant, le résultat attendu est `onFailure` avec un échec DNS (généralement `UnknownHostException`). Ce cas n’a pas été capturé séparément sur le Redmi ; le message exact dépend du domaine et du système. | Le nom ne se résout pas en adresse IP ; le serveur n’envoie donc aucun code HTTP. |
| URL `http://` au lieu de `https://` | `curl.exe` sur le PC a reçu `HTTP/1.1 308 Permanent Redirect` et `Location: https://spamguard.sikapal.org/api/sante`. Ce test n’établit pas le callback Android ; le cas Android reste à vérifier sur l’appareil. | Caddy redirige HTTP vers HTTPS. L’application cible Android 35 et ne déclare pas d’exception au trafic en clair ; Android peut donc bloquer la requête avant que cette redirection soit reçue. |
| Chemin HTTPS erroné `/api/sant` | Test HTTP direct : `HTTP 404 Not Found`, corps `{"detail":"Not Found"}`. Si l’appel est fait par Retrofit, le callback est `onResponse`, puisqu’une réponse HTTP est reçue. | Le serveur est joignable, mais le chemin demandé n’existe pas. |
| Texte composé uniquement d’espaces envoyé à `/api/analyser` | Test HTTP direct : `HTTP 422 Unprocessable Entity`, corps `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}`. Si l’appel est fait par Retrofit, le callback est `onResponse`. | L’API retire les espaces en début/fin, puis rejette le texte devenu vide pendant la validation. |

Le test de disponibilité, l’analyse de l’exemple et le test en mode avion ont été réalisés sur le Redmi 15C. En ligne, `/api/sante` a renvoyé `{"statut":"ok"}`, l’exemple a été classé spam et l’application a affiché 599 ms lors de cet essai. En mode avion, la pastille est passée au rouge et Logcat a enregistré l’exception indiquée dans le tableau. La durée de 599 ms est une mesure de cet essai, pas une valeur garantie.

Captures prises sur le téléphone :

- `captures/redmi15c-serveur-en-ligne.png`
- `captures/redmi15c-resultat-arnaque.png`
- `captures/redmi15c-mode-avion-hors-ligne.png`

## Questions de compréhension

1. **Pourquoi le passage à l’API hébergée ne demande-t-il pas de modifier les modèles, le ViewModel ou l’écran ?**

   Parce que l’API hébergée conserve les mêmes routes et le même format JSON que l’API locale. Retrofit transforme donc les réponses en objets Java identiques ; c’est l’URL de base qui change.

2. **Pourquoi `10.0.2.2` fonctionne-t-elle dans l’émulateur, mais pas sur le téléphone ?**

   `10.0.2.2` est une adresse spéciale utilisée par l’émulateur Android pour joindre la machine hôte. Sur un téléphone physique, elle ne désigne pas le PC ; il faudrait une adresse accessible sur le réseau local, ou utiliser l’API hébergée.

3. **Quelle est la différence entre `onFailure` et une réponse HTTP 404 ou 422 dans `onResponse` ?**

   `onFailure` signifie qu’aucune réponse HTTP exploitable n’a été reçue, par exemple à cause d’une panne réseau, d’un échec DNS ou d’un problème TLS. Avec 404 ou 422, la communication a abouti et le serveur a renvoyé une réponse HTTP ; Retrofit appelle alors `onResponse`, même si le code indique une erreur.

4. **Pourquoi `network_security_config.xml` n’est-il plus nécessaire ?**

   L’application appelle maintenant le serveur en HTTPS et ne nécessite plus d’exception pour autoriser le trafic HTTP en clair vers le serveur local. La permission `INTERNET` reste nécessaire.
