 Réponses
noms de l'eleve: NANFACK TETIO CLAUDE

## Situations provoquées

| N° | Situation provoquée | Méthode appelée | Message ou exception obtenue | Explication |
| ---: | --- | --- | --- | --- |
| 1 | Téléphone en mode avion | `onFailure` | `No address associated with hostname` | Le téléphone n’a pas accès à Internet et ne peut donc pas joindre le serveur. |
| 2 | Faute de frappe dans le nom de domaine | `onFailure` | `No address associated with hostname` | Le nom de domaine indiqué n’existe pas ou ne peut pas être résolu par les serveurs DNS. |
| 3 | URL en `http://` au lieu de `https://` | `onFailure` | `UnknownServiceException` | L’application tente d’accéder au serveur backend via une connexion non sécurisée. |
| 4 | Chemin erroné dans `ApiService` (`api/sant`) | `onResponse` | `404 Not Found` | La route demandée n’existe pas sur le serveur backend. |
| 5 | Texte composé uniquement d’espaces, envoyé sans vérification côté application | `onResponse` | `Le texte doit contenir entre 1 et 1000 caractères` | Même si la vérification côté client est désactivée, le serveur backend valide encore le texte avant de l’envoyer au modèle. |

## Questions de compréhension

### 1. Pourquoi une seule ligne Java a-t-elle changé lors du passage de l’API locale à l’API hébergée ?

Une seule ligne a changé parce que les modèles de données, le `ViewModel` et les écrans communiquent avec l’API à travers la même interface. Seule l’adresse de base du serveur a été remplacée. Le reste du code n’avait donc pas besoin d’être modifié.

### 2. Pourquoi `10.0.2.2` fonctionnait-elle dans l’émulateur, mais pas sur un vrai téléphone ?

Dans l’émulateur Android, `10.0.2.2` est une adresse spéciale qui permet d’atteindre l’ordinateur hôte. Sur un vrai téléphone, cette adresse n’existe pas. Il faut utiliser l’adresse IP locale de l’ordinateur, connecter le téléphone et l’ordinateur au même réseau Wi-Fi, lancer le serveur avec `--host 0.0.0.0` et autoriser la connexion dans le pare-feu.

### 3. Quelle est la différence entre un appel qui arrive dans `onFailure` et une réponse 404 ou 422 qui arrive dans `onResponse` ?

Un appel qui arrive dans `onFailure` correspond à un problème de communication. Cela peut être une absence de réseau, un serveur éteint, un délai d’attente dépassé, une erreur DNS ou un problème de certificat.

Une réponse 404 ou 422 qui arrive dans `onResponse` signifie que le serveur a bien été contacté, mais qu’il a retourné une erreur HTTP. Le code 404 indique une mauvaise route, tandis que le code 422 indique un corps de requête invalide. Une erreur serveur peut aussi être signalée par le code 500.

### 4. Pourquoi le fichier `network_security_config.xml` n’est-il plus nécessaire ?

Ce fichier servait à autoriser ou à configurer les connexions HTTP non sécurisées. L’API hébergée utilise maintenant HTTPS. La connexion étant chiffrée, ce fichier n’est plus nécessaire.

### 4. Bonus
 ## Bonus

### Mesure du temps de réponse

La capture personnelle montre le verdict, mais l'écran ne montre pas de durée
de réponse en millisecondes; ce bonus n'est donc pas déclaré comme réalisé.
Pour l'implémenter proprement, enregistrer l'heure juste avant l'appel réseau,
puis calculer la différence à la réception de `onResponse` ou `onFailure` et
l'afficher sous le résultat. Pour comparer Wi-Fi et 4G, répéter les mêmes
analyses dans chaque réseau et noter les durées; une seule mesure ne suffit
pas à conclure.

### Bascule API hébergée / serveur local

Le menu de configuration actuel permet de saisir une URL et de rétablir le
préréglage **Serveur hébergé**. Cela permet de changer de base URL sans
recompiler. Pour un téléphone physique en réseau local, l'URL locale doit
utiliser l'adresse IP du PC et non `10.0.2.2`. La capture personnelle fournie
ne documente pas un essai du serveur local depuis le téléphone.

## Captures personnelles — TECNO KG5j

Les captures sont enregistrées dans `captures/api-hebergee/`.

### Serveur en ligne et analyse d'un message d'arnaque

Le téléphone était connecté au réseau mobile (indicateur 4G visible). La
pastille est verte et le résultat affiche **Arnaque probable**.

[TECNO LG6j — serveur en ligne et analyse classée comme arnaque](captures/api_hebergee/serveur_en_ligne_analyse_spam.png)

### Serveur hors ligne en mode avion

Après activation du mode avion, la pastille est rouge et affiche
**Serveur hors ligne**.

[TECNO LG6j—serveur hors ligne en mode avion](captures/api-hebergee/serveur_hors_ligne_mode-avion.png)

La capture disponible prouve le test en réseau mobile et le test hors ligne.
Je ne joins pas de capture Wi-Fi : aucun résultat de test Wi-Fi personnel
n'est consigné dans ces éléments.
