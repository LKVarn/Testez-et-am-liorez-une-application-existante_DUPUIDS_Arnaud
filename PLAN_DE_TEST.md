# Plan de test — application Etudiant

## 1. Objectif et périmètre

Valider progressivement les composants et services Angular, les règles métier et API Spring Boot, puis les parcours visibles dans le navigateur. Les entrées et les résultats attendus sont précisés pour chaque cas.

Les tests existants sont identifiés **Existant**. Les cas marqués **À compléter** sont des propositions pour couvrir les comportements qui ne sont pas vérifiés par les fichiers actuels.

### Priorités

- **P1 — simple / essentiel** : construction, affichage, appels nominaux, navigation et opérations principales.
- **P2 — fonctionnel** : règles métier, échanges entre couches et intégrations API.
- **P3 — complexe / robustesse** : erreurs, cas limites, autorisations et parcours complet avec services réels.

Exécuter les priorités dans cet ordre. Une ligne qui décrit plusieurs valeurs constitue plusieurs variantes du même scénario.

## 2. Environnement et exécution

- Backend : Java 21 et Maven, commandes depuis `Backend\` : `mvn test` (ou `mvn clean test`).
- Tests unitaires frontend : commandes depuis `Frontend\` : `npm test`.
- Cypress : démarrer le frontend sur le port configuré `4201` (`npm run start:e2e`), puis lancer `npm run e2e`.
- Les tests unitaires front utilisent Jest ; le backend utilise JUnit/Mockito et Spring MockMvc.
- Les tests Cypress interceptent les appels HTTP : ils vérifient les parcours du navigateur avec des réponses simulées, mais ne valident pas à eux seuls l’intégration réelle avec le backend.

## 3. Tests unitaires et composants — frontend

| Priorité | Cas / source | Entrées et action | Sortie attendue | État |
|---|---|---|---|---|
| P1 | Création de l’application — `Frontend/src/app/app.component.spec.ts` | Initialiser `AppComponent`. | Le composant est créé et son titre vaut `etudiant-frontend`. | Existant |
| P1 | Accueil — `Frontend/src/app/pages/home/home.component.spec.ts` | Initialiser et afficher `HomeComponent`. | Le composant s’affiche avec « Bienvenue », « Se connecter » et « Créer un compte ». | Existant |
| P1 | Dashboard — `Frontend/src/app/pages/dashboard/dashboard.component.spec.ts` | Initialiser et afficher `DashboardComponent`. | Le composant s’affiche avec « espace personnel » et l’accès à la liste des utilisateurs. | Existant |
| P1 | Service utilisateur — `Frontend/src/app/core/service/user.service.spec.ts` | Appeler `login({login: "test", password: "password"})`. | Requête `POST /api/login`, réponse lue en texte et valeur observable `jwt-token`. | Existant |
| P1 | Service étudiant — `Frontend/src/app/core/service/student.service.spec.ts` | Appeler `getStudents()` avec le token `test-token`. | `GET /api/students`, en-tête `Authorization: Bearer test-token` et tableau d’étudiants retourné. | Existant |
| P1 | Service étudiant — même fichier | Appeler `getStudentById("42")` avec le token. | `GET /api/students/42`, en-tête Bearer et étudiant correspondant retourné. | Existant |
| P1 | Service étudiant — même fichier | Appeler `createStudent` avec `{firstName: "Marie", lastName: "Martin", section: "6ème A"}`. | `POST /api/student`, corps JSON identique et en-tête Bearer. | Existant |
| P1 | Service étudiant — même fichier | Appeler `updateStudent("42", {firstName: "Paul", lastName: "Durand", section: "5ème B"})`. | `PUT /api/students/42`, corps identique et en-tête Bearer. | Existant |
| P1 | Service étudiant — même fichier | Appeler `deleteStudent(42)` avec le token. | `DELETE /api/students/42` et en-tête Bearer ; la requête est terminée sans erreur. | Existant |
| P1 | Inscription invalide — `Frontend/src/app/pages/register/register.component.spec.ts` | Soumettre le formulaire vide. | Formulaire invalide, indicateur `submitted` activé et service `register` non appelé. | Existant |
| P1 | Inscription valide — même fichier | Soumettre prénom `Jean`, nom `Dupont`, login `jean`, mot de passe `motdepasse`. | `UserService.register` est appelé avec ces quatre champs. | Existant |
| P1 | Inscription réussie — même fichier | Même formulaire, service répondant avec succès. | Navigation vers `/login`. | Existant |
| P1 | Réinitialisation inscription — même fichier | Remplir le formulaire et activer `submitted`, puis réinitialiser. | `submitted` repasse à `false` et les champs sont réinitialisés. | Existant |
| P2 | Erreurs d’inscription — même fichier | Réponses HTTP simulées `409`, `429`, `400`, `500` et `418`. | Messages adaptés pour login déjà utilisé, limitation de requêtes et erreurs ; message générique pour un statut non prévu. | Existant |
| P1 | Création étudiant invalide — `Frontend/src/app/pages/createStudent/createStudent.component.spec.ts` | Soumettre le formulaire vide. | Formulaire invalide, `submitted` activé et service de création non appelé. | Existant |
| P1 | Création étudiant valide — même fichier | Soumettre `{firstName: "Marie", lastName: "Martin", section: "6ème A"}`. | Service appelé avec ces trois champs puis navigation vers `/dashboard/userList` en cas de succès. | Existant |
| P1 | Réinitialisation création étudiant — même fichier | Remplir le formulaire, activer `submitted`, définir un message d’erreur puis réinitialiser. | `submitted` désactivé, message effacé et champs vidés. | Existant |
| P2 | Échec création étudiant — même fichier | Formulaire valide, service renvoyant `API error`. | Un message d’échec est affiché et aucune navigation de succès n’est attendue. | Existant |
| P2 | Validation détaillée des formulaires | Soumettre les formulaires avec champs requis manquants puis avec données valides. | Les contrôles requis refusent les données incomplètes ; les messages de validation attendus sont visibles. | À compléter : tester aussi les contraintes champ par champ dans les specs unitaires |

## 4. Tests unitaires et contrôleurs — backend

### 4.1 Mappers, services et sécurité

| Priorité | Cas / source | Entrées et action | Sortie attendue | État |
|---|---|---|---|---|
| P1 | Mapper étudiant — `Backend/src/test/java/com/openclassrooms/etudiant/mapper/StudentDtoMapperTest.java` | Mapper un DTO `Lucas`, `Martin`, `INFO`. | Entité non nulle avec les trois champs repris ; identifiant et dates de gestion non initialisés. | Existant |
| P2 | Mapper étudiant — même fichier | Mapper un DTO nul. | Résultat nul. | Existant |
| P1 | Mapper utilisateur — `Backend/src/test/java/com/openclassrooms/etudiant/mapper/UserDtoMapperTest.java` | Mapper un DTO avec login `alice` et mot de passe `secret`. | Entité avec ces valeurs ; identifiant et dates de gestion non initialisés. | Existant |
| P2 | Mapper utilisateur — même fichier | Mapper un DTO nul. | Résultat nul. | Existant |
| P1 | Création étudiant — `Backend/src/test/java/com/openclassrooms/etudiant/service/StudentServiceTest.java` | Créer un étudiant sans première visite. | Valeur de service `"200"` et sauvegarde de l’étudiant via le repository. | Existant |
| P1 | Création étudiant — même fichier | Exécuter le second cas du test avec la fixture étudiant initialisée sans date de première visite. | Valeur de service `"200"` et sauvegarde de l’étudiant. | Existant ; le nom du test suggère une date préexistante, mais la fixture et les assertions ne vérifient pas sa conservation |
| P1 | Liste étudiants — même fichier | Repository renvoie deux étudiants. | La liste renvoyée contient exactement les deux étudiants et `findAll` est appelé. | Existant |
| P1 | Détail étudiant — même fichier | Rechercher l’identifiant `1`, présent dans le repository. | L’étudiant correspondant est renvoyé. | Existant |
| P2 | Détail étudiant inconnu — même fichier | Rechercher l’identifiant `99`, absent du repository. | `IllegalArgumentException` avec le message `Student not found with id: 99`. | Existant |
| P1 | Mise à jour étudiant — même fichier | Identifiant `1` présent ; nouvelles valeurs `Emma`, `Dubois`, `MATHS`. | Les trois champs sont modifiés et l’étudiant est sauvegardé. | Existant |
| P2 | Mise à jour étudiant inconnu — même fichier | Identifiant `99` absent. | `IllegalArgumentException` avec le message attendu ; aucune sauvegarde. | Existant |
| P1 | Suppression étudiant — même fichier | Supprimer l’identifiant `1` présent. | Le repository recherche puis supprime l’étudiant. | Existant |
| P2 | Suppression étudiant inconnu — même fichier | Supprimer l’identifiant `99` absent. | `IllegalArgumentException` avec le message attendu ; aucune suppression. | Existant |
| P1 | Inscription utilisateur — `Backend/src/test/java/com/openclassrooms/etudiant/service/UserServiceTest.java` | Inscrire un utilisateur valide dont le login est libre. | Utilisateur sauvegardé dans le repository. | Existant |
| P2 | Inscription utilisateur invalide — même fichier | Inscrire `null`. | `IllegalArgumentException`. | Existant |
| P2 | Login déjà pris — même fichier | Inscrire un utilisateur dont le login existe déjà. | `IllegalArgumentException` ; aucune nouvelle inscription attendue. | Existant |
| P1 | Authentification — même fichier | Login existant et mot de passe conforme. | Génération d’un JWT et utilisation du compte correspondant. | Existant |
| P2 | Authentification invalide — même fichier | Login absent ou mot de passe incorrect. | `BadCredentialsException`. | Existant |
| P1 | Génération JWT — `Backend/src/test/java/com/openclassrooms/etudiant/service/JwtServiceTest.java` | `UserDetails` de sujet `alice@exemple.fr`, encodeur simulé. | Retour du jeton simulé ; algorithme HS256, émetteur `self`, sujet correct, date d’émission courante et expiration au moins un jour après. | Existant |
| P1 | Service JWT — même fichier | Construire le service avec un encodeur puis avec `null`. | Dans les deux cas, l’instance est construite. | Existant |
| P1 | Chargement utilisateur — `Backend/src/test/java/com/openclassrooms/etudiant/security/CustomUserDetailServiceTest.java` | Login `alice` présent. | `UserDetails` renvoyé avec login et mot de passe stocké ; recherche repository effectuée. | Existant |
| P2 | Chargement utilisateur inconnu — même fichier | Login `unknown` absent. | `UsernameNotFoundException` avec le message attendu. | Existant |
| P1 | Configuration sécurité — `Backend/src/test/java/com/openclassrooms/etudiant/security/SpringSecurityConfigTest.java` | Construire l’encodeur, encoder un mot de passe et comparer la valeur initiale. | Encodeur BCrypt ; mot de passe encodé différent du clair et vérification valide. | Existant |
| P1 | Configuration sécurité — même fichier | Construire le fournisseur d’authentification. | Fournisseur `DaoAuthenticationProvider` non nul. | Existant |
| P2 | Encodage/décodage JWT — même fichier | Créer un token HS256 avec le sujet `alice` et expiration dans une heure. | Token non vide et sujet `alice` après décodage. | Existant |
| P2 | Persistance mot de passe | Inscrire un utilisateur avec un mot de passe clair puis examiner les données sauvegardées. | Le mot de passe sauvegardé est encodé et ne correspond pas au texte clair. | À compléter : l’assertion de test actuelle simule l’encodeur avec la valeur claire |
| P2 | Conservation première visite | Créer un étudiant avec une date de première visite déjà définie. | La date existante reste inchangée et l’étudiant est sauvegardé. | À compléter : le test actuel ne fournit ni n’asserte cette date |

### 4.2 Contrôleurs

| Priorité | Cas / source | Entrées et action | Sortie attendue | État |
|---|---|---|---|---|
| P1 | API étudiant — `Backend/src/test/java/com/openclassrooms/etudiant/controller/StudentControllerTest.java` | Créer un DTO étudiant valide. | Réponse `201 Created`, mapping DTO→entité et appel du service de création. | Existant |
| P1 | API étudiant — même fichier | Demander la liste ; service renvoie un étudiant. | Réponse `200 OK` avec la liste retournée par le service. | Existant |
| P1 | API étudiant — même fichier | Demander le détail de l’identifiant `1`. | Réponse `200 OK` avec l’étudiant correspondant. | Existant |
| P1 | API étudiant — même fichier | Mettre à jour l’identifiant `1` avec `Lucas`, `Martin`, `INFO`. | Réponse `204 No Content` et appel du service avec l’identifiant et les champs fournis. | Existant |
| P1 | API étudiant — même fichier | Supprimer l’identifiant `1`. | Réponse `204 No Content` et appel du service de suppression. | Existant |
| P1 | API utilisateur — `Backend/src/test/java/com/openclassrooms/etudiant/controller/UserControllerTest.java` | Inscrire un DTO mappé en utilisateur. | Réponse `201 Created`, mapping réalisé et service appelé avec l’entité mappée. | Existant |
| P1 | API utilisateur — même fichier | Authentifier `alice` avec `secret`; le service retourne `jwt-token-exemple`. | Réponse `200 OK` dont le corps est le token ; service appelé avec login et mot de passe. | Existant |
| P2 | Validation API | Envoyer des DTO d’inscription et d’étudiant incomplets ou invalides. | Réponse de validation en erreur (à cadrer avec le contrat HTTP), aucune écriture en base. | À compléter |
| P2 | Gestion erreur API étudiant | Demander, mettre à jour ou supprimer un identifiant étudiant inconnu. | Réponse d’erreur cohérente avec le gestionnaire REST ; aucune mutation en base. | À compléter |

## 5. Tests d’intégration backend

| Priorité | Cas / source | Entrées et action | Sortie attendue | État |
|---|---|---|---|---|
| P2 | Persistance inscription — `Backend/src/test/java/com/openclassrooms/etudiant/controller/UserControllerIntegrationTest.java` | `POST /api/register` avec Jean Dupont, login `jean.dupont`, mot de passe `motdepasse`. | Réponse `201 Created` et utilisateur retrouvé par login dans le repository. | Existant |
| P2 | Login après inscription — même fichier | Inscrire `alice.martin`, puis `POST /api/login` avec son login et `secret123`. | Réponse `200 OK` et corps contenant un token non vide. | Existant |
| P2 | Création étudiant protégée — `Backend/src/test/java/com/openclassrooms/etudiant/controller/StudentControllerTestIntegration.java` (classe `StudentControllerIntegrationTest`) | Inscrire `admin.test`, se connecter, réutiliser le JWT pour `POST /api/student` avec `Marie`, `Curie`, section `A`. | La requête de création avec Bearer JWT répond `201 Created`. | Existant |
| P3 | CRUD API étudiant avec base réelle | JWT valide ; créer, lister, lire, mettre à jour puis supprimer un étudiant et relire la liste. | Statuts conformes au contrat (`201`, `200`, `204`) ; données cohérentes avant/après chaque opération et étudiant absent après suppression. | À compléter |
| P3 | Accès sans authentification | Appeler les routes étudiants sans token, puis avec un token invalide ou expiré. | Requête refusée avec le statut d’authentification défini par Spring Security ; aucune donnée modifiée. | À compléter |
| P3 | Inscription/login en erreurs réelles | Login dupliqué, champs invalides, identifiants erronés. | Statuts et corps d’erreur API stables ; aucune donnée partiellement écrite et aucun token en cas d’échec. | À compléter |

## 6. Tests bout en bout frontend — Cypress

Les scénarios existants sont dans `Frontend/Cypress/e2e/`. Les réponses API y sont simulées, sauf indication contraire.

| Priorité | Cas / source | Entrées et action | Sortie attendue | État |
|---|---|---|---|---|
| P1 | Accueil — `home.cy.ts` | Ouvrir `/`. | Titre de bienvenue et actions de connexion/inscription visibles. | Existant |
| P1 | Navigation depuis accueil — même fichier | Cliquer « Se connecter », puis « Créer un compte ». | Routes `/login` et `/register` ouvertes avec leurs écrans respectifs. | Existant |
| P1 | Formulaire inscription — `register.cy.ts` | Ouvrir `/register`, puis soumettre le formulaire vide. | Champs d’inscription visibles ; message de champ requis affiché. | Existant |
| P1 | Inscription réussie — même fichier | Saisir `Jean`, `Dupont`, `jean`, `motdepasse`; intercepter `POST /api/register` en succès. | Requête reçue et redirection vers `/login`. | Existant |
| P2 | Inscription login déjà pris — même fichier | Formulaire valide et réponse simulée `409`. | Message contenant `409` et « déjà utilisé ». | Existant |
| P1 | Annulation inscription — même fichier | Cliquer « Cancel ». | Retour à l’accueil. | Existant |
| P1 | Formulaire login — `login.cy.ts` | Ouvrir `/login`, puis soumettre vide. | Formulaire visible et message demandant de le remplir. | Existant |
| P1 | Connexion réussie — même fichier | Saisir `admin` / `password`; `POST /api/login` retourne `fake-jwt-token`. | Navigation vers `/dashboard` et espace personnel visible. | Existant |
| P1 | Dashboard — `dashboard.cy.ts` | Se connecter avec le login simulé. | Accès à l’action d’ouverture de la liste des utilisateurs. | Existant |
| P1 | Navigation vers liste — même fichier | Cliquer l’action après réponse simulée vide à `GET /api/students`. | URL `/dashboard/userList` et requête de liste effectuée. | Existant |
| P1 | Affichage liste — `userList.cy.ts` | `GET /api/students` retourne Camille Dupont et Lucas Martin. | Titre, bouton d’ajout, colonnes attendues, deux lignes, champs, dates formatées et actions visibles. | Existant |
| P1 | Navigation de la liste — même fichier | Cliquer Ajouter, Modifier, Détails puis Supprimer sur l’étudiant `1`. | Routes de création, modification et détails correctes ; suppression ouvre les détails avec `confirmDelete=true`. | Existant |
| P2 | Erreur de chargement liste — même fichier | `GET /api/students` retourne `500`. | Message d’erreur visible avec rôle `alert`. | Existant |
| P1 | Formulaire création étudiant — `createStudent.cy.ts` | Ouvrir le formulaire et soumettre vide. | Champs et bouton visibles ; message indiquant que le prénom est obligatoire. | Existant |
| P1 | Création étudiant — même fichier | Saisir Marie Martin, section `6ème A`; intercepter `POST /api/student`. | Corps envoyé avec ces trois propriétés et retour vers `/dashboard/userList`. | Existant |
| P1 | Formulaire modification — `modifyStudent.cy.ts` | `GET /api/students/42` retourne Marie Martin, `6ème A`. | Formulaire prérempli avec les données reçues. | Existant |
| P1 | Validation modification — même fichier | Effacer le prénom et confirmer. | Message « Le prénom est obligatoire » ; mise à jour non soumise. | Existant |
| P1 | Mise à jour — même fichier | Modifier la section en `5ème B` et confirmer. | `PUT /api/students/42` reçoit les trois champs attendus ; retour à la liste. | Existant |
| P1 | Annulation modification — même fichier | Cliquer « Retour à la liste ». | Retour à `/dashboard/userList` sans sauvegarder. | Existant |
| P2 | Erreur chargement modification — même fichier | `GET /api/students/99` retourne `500`. | Message « Impossible de charger ». | Existant |
| P1 | Détails étudiant — `studentDetails.cy.ts` | `GET /api/students/42` retourne Marie Martin, `6ème A`. | Nom, prénom, section et action Modifier visibles. | Existant |
| P1 | Retour liste depuis détails — même fichier | Cliquer « Retour à la liste des étudiants ». | Retour à `/dashboard/userList`. | Existant |
| P2 | Erreur chargement détails — même fichier | `GET /api/students/99` retourne `404`. | Message « Impossible de charger ». | Existant |
| P2 | Suppression confirmée — même fichier | Ouvrir les détails avec `confirmDelete=true`, puis confirmer ; `DELETE /api/students/42` réussit. | Requête DELETE effectuée et retour à la liste. | Existant |
| P3 | Parcours complet avec backend réel | Inscrire un nouvel utilisateur, se connecter, créer un étudiant, retrouver ses détails, le modifier et le supprimer. | Données persistées et reflétées à chaque écran ; token transmis aux routes protégées ; disparition après suppression. | À compléter : le parcours Cypress actuel simule les endpoints |
| P3 | Échec opérationnel en interface | Simuler échec login, création, modification et suppression, y compris token manquant/expiré. | Message d’erreur compréhensible, pas de fausse confirmation de succès, utilisateur conservé sur l’écran adapté. | À compléter |

## 7. Points d’attention et critères de validation

1. **Aligner les statuts HTTP des stubs Cypress avec l’API** : l’API renvoie `201` pour `POST /api/register` et `POST /api/student`, et `204` pour `PUT /api/students/{id}` et `DELETE /api/students/{id}`. Plusieurs interceptions actuelles simulent `200`. Ajuster les stubs ou préciser les scénarios où un statut différent est volontairement simulé.
2. **Différencier couverture UI et intégration réelle** : les tests Cypress actuels isolent l’interface des APIs grâce à `cy.intercept`; les tests MockMvc d’intégration couvrent uniquement l’inscription/login et la création étudiant protégée. Ne pas considérer les deux niveaux comme interchangeables.
3. **Vérifier le résultat final** : pour chaque test d’écriture, contrôler la réponse, les données persistées ou leur absence après suppression, et l’absence d’appel en cas de formulaire invalide.
4. **Critère d’acceptation** : tous les tests existants réussissent ; les tests ajoutés pour les cas marqués « À compléter » passent ; les scénarios couvrent les entrées nominales, invalides et les erreurs réseau/API pertinentes.

## 8. Inventaire des fichiers de tests pris en compte

- **Frontend — Jest :** `Frontend/src/app/app.component.spec.ts`, les specs des services `student.service` et `user.service`, et celles des composants `home`, `dashboard`, `register` et `createStudent`.
- **Frontend — Cypress :** `Frontend/Cypress/e2e/home.cy.ts`, `register.cy.ts`, `login.cy.ts`, `dashboard.cy.ts`, `userList.cy.ts`, `createStudent.cy.ts`, `modifyStudent.cy.ts` et `studentDetails.cy.ts`.
- **Backend — JUnit :** tests des contrôleurs étudiant/utilisateur, des mappers étudiant/utilisateur, des services étudiant/utilisateur/JWT et des classes de sécurité `CustomUserDetailService` et `SpringSecurityConfig`.
- **Backend — intégration :** `StudentControllerTestIntegration.java` et `UserControllerIntegrationTest.java`.
