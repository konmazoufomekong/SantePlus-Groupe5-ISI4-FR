# SantéPlus

Application de rendez-vous médicaux, découpée en petits services (microservices).
Toutes les données sont fictives.

## 1. Les morceaux du projet

| Service | Dossier | Port | À quoi il sert |
|---|---|---|---|
| Eureka | discovery-service | 8761 | L'annuaire : les services s'y inscrivent |
| Passerelle | gateway-service | 8080 | La porte d'entrée : tout passe par elle |
| Patients | patients-service | 8081 | Les fiches des patients |
| Praticiens | praticiens-service | 8082 | Les médecins et leurs créneaux |
| Rendez-vous | rendezvous-service | 8083 | Réserver et annuler |
| Notifications | notification-service | 8084 | Courriel simulé et message sur le téléphone |
| Composite | composite-service | 8085 | Prépare le tableau de bord du patient |
| Interface web | frontend-santeplus | 4200 | Les écrans |

Trois outils tournent dans Docker : PostgreSQL (les bases de données), RabbitMQ (les messages)
et Redis (la limite du nombre de requêtes).

## 2. Ce qu'il faut installer

- JDK 17 et Maven
- Docker Desktop
- Node.js et Angular CLI
- Google Chrome
- Un projet Firebase

## 3. Démarrer

**Étape 1 : Docker.** Dans le dossier `santeplus` :

```powershell
docker compose up -d
```

**Étape 2 : les services Java.** Un terminal par service. Dans chaque terminal, on choisit
d'abord Java 17 (adapter le chemin à votre PC), puis on lance le service :

```powershell
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
cd discovery-service
mvn spring-boot:run
```

Ordre : discovery-service, patients-service, praticiens-service, rendezvous-service,
notification-service, composite-service, puis gateway-service en dernier.

**Étape 3 : l'interface web.**

```powershell
cd frontend-santeplus
npm install
ng serve
```

**Étape 4 : vérifier.** Attendre 30 secondes, puis ouvrir http://localhost:8761.
On doit voir les 6 services dans la liste.

Les écrans sont sur http://localhost:4200.
RabbitMQ est sur http://localhost:15672 (identifiant `guest`, mot de passe `guest`).

## 4. Les comptes de test

| Identifiant | Mot de passe | Qui | Patient |
|---|---|---|---|
| secretariat | secretariat123 | Secrétariat | tous |
| awa | awa123 | Patiente | numéro 1 |
| jean | jean123 | Patient | numéro 2 |

Données de départ : 2 patients (Awa Ndiaye, Jean Kamga), 2 praticiens (Dr Fotso, Dr Mballa)
et 3 créneaux (numéros 1, 2 et 3).

## 5. Recevoir les messages sur le téléphone (Firebase)

1. Dans `notification-service/src/main/resources/application.properties`, écrire le chemin
   de la clé Firebase du serveur :
   `fcm.cle-chemin=C:/chemin/vers/la-cle.json`
2. Dans le dossier `test-fcm` : `npx -y http-server -p 5500 -c-1`
3. Ouvrir http://localhost:5500 dans Chrome, cliquer sur **Obtenir mon jeton**,
   autoriser les notifications, puis copier le jeton affiché.
4. Ouvrir http://localhost:4200, se connecter avec `awa`, coller le jeton dans le bloc
   **Notifications sur mon téléphone** et cliquer sur **Enregistrer**.
5. Laisser l'onglet `localhost:5500` ouvert.

Sans jeton, tout fonctionne : seule la notification sur le téléphone est sautée.

## 6. Préparer les scénarios

Les commandes se tapent dans **Windows PowerShell** (écrire `curl.exe`, avec le `.exe`).

**a) Créer un petit dossier avec 4 fichiers de demande.** Chaque fichier contient une
demande de réservation :

```powershell
cd "C:\Users\hp\Documents\ING 4 ISI\2026_2027\Architecture de SI\santeplus"
mkdir scenarios
cd scenarios
Set-Content r1.json '{"patientId":1,"creneauId":1}'
Set-Content r2.json '{"patientId":2,"creneauId":1}'
Set-Content r3.json '{"patientId":1,"creneauId":3}'
Set-Content r4.json '{"patientId":1,"creneauId":2}'
```

| Fichier | Demande |
|---|---|
| r1.json | le patient 1 réserve le créneau 1 |
| r2.json | le patient 2 réserve le créneau 1 |
| r3.json | le patient 1 réserve le créneau 3 |
| r4.json | le patient 1 réserve le créneau 2 |

**b) Se connecter.** Ces lignes se connectent et gardent le « badge » de connexion dans une
variable. Le badge dure une heure (au bout d'une heure, on retape la ligne) :

```powershell
$awa = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/auth/login -ContentType "application/json" -Body '{"username":"awa","password":"awa123"}').token
$jean = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/auth/login -ContentType "application/json" -Body '{"username":"jean","password":"jean123"}').token
$secretariat = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/auth/login -ContentType "application/json" -Body '{"username":"secretariat","password":"secretariat123"}').token
```

**c) Pour rejouer un scénario depuis le début**, effacer les rendez-vous :

```powershell
docker exec santeplus-postgres psql -U postgres -d rdv_db -c "TRUNCATE rendez_vous;"
```

## 7. Scénario A : réserver, puis consulter

**1. Réserver le créneau 3 pour Awa :**

```powershell
curl.exe -i -X POST http://localhost:8080/api/rendezvous -H "Authorization: Bearer $awa" -H "Content-Type: application/json" -d "@r3.json"
```

On doit voir `HTTP/1.1 201` (201 veut dire « créé ») et `"statut":"CONFIRME"`.

**2. Regarder le tableau de bord d'Awa :**

```powershell
curl.exe -s http://localhost:8080/api/dashboard/patients/1 -H "Authorization: Bearer $awa"
```

On doit voir la fiche d'Awa et son rendez-vous du 2026-12-15 à 09:30 avec le Dr Mballa.

**3. Vérifier la notification :**
- une notification Windows apparaît (l'onglet `localhost:5500` doit être ouvert en arrière-plan) ;
- dans le terminal de notification-service, on lit `COURRIEL simulé` puis `Notification FCM envoyée`.

## 8. Scénario B : conflit, puis annulation

**1. Deux demandes en même temps pour le créneau 1.**
Ouvrir **deux fenêtres PowerShell** (appelées F1 et F2). Dans chacune, taper les lignes
de préparation, **sans** la dernière commande :

Dans F1 :

```powershell
cd "C:\Users\hp\Documents\ING 4 ISI\2026_2027\Architecture de SI\santeplus\scenarios"
$awa = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/auth/login -ContentType "application/json" -Body '{"username":"awa","password":"awa123"}').token
```

Dans F2 :

```powershell
cd "C:\Users\hp\Documents\ING 4 ISI\2026_2027\Architecture de SI\santeplus\scenarios"
$jean = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/auth/login -ContentType "application/json" -Body '{"username":"jean","password":"jean123"}').token
```

Puis écrire (sans appuyer sur Entrée) la commande dans chaque fenêtre :

Dans F1 :

```powershell
curl.exe -i -X POST http://localhost:8080/api/rendezvous -H "Authorization: Bearer $awa" -H "Content-Type: application/json" -d "@r1.json"
```

Dans F2 :

```powershell
curl.exe -i -X POST http://localhost:8080/api/rendezvous -H "Authorization: Bearer $jean" -H "Content-Type: application/json" -d "@r2.json"
```

Appuyer sur **Entrée dans les deux fenêtres, presque en même temps.**

Résultat : une fenêtre affiche `HTTP/1.1 201`, l'autre affiche `HTTP/1.1 409` avec
`CRENEAU_DEJA_RESERVE` (409 veut dire « conflit »). Noter le `"id"` du rendez-vous qui a
réussi : on en a besoin à l'étape suivante.

C'est la base de données qui refuse la deuxième réservation, donc le résultat est
toujours le même, même avec plusieurs copies du service.

**2. Annuler le rendez-vous qui a réussi** (remplacer `NUMERO` par son id) :

```powershell
$secretariat = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/auth/login -ContentType "application/json" -Body '{"username":"secretariat","password":"secretariat123"}').token
curl.exe -i -X POST http://localhost:8080/api/rendezvous/NUMERO/annulation -H "Authorization: Bearer $secretariat"
```

On doit voir `HTTP/1.1 200` et `"statut":"ANNULE"`.

**3. Vérifier que le créneau est libre de nouveau.** Réserver le créneau 1 pour Jean :

```powershell
curl.exe -i -X POST http://localhost:8080/api/rendezvous -H "Authorization: Bearer $jean" -H "Content-Type: application/json" -d "@r2.json"
```

On doit voir `HTTP/1.1 201`.

## 9. Scénario C : arrêter Notifications

Avant de commencer : notification-service doit avoir été lancé au moins une fois
(c'est lui qui crée la file de messages).

**1.** Dans le terminal de notification-service, appuyer sur **Ctrl+C** pour l'arrêter.

**2. Réserver le créneau 2 pour Awa** (le service est arrêté, mais RabbitMQ marche) :

```powershell
curl.exe -i -X POST http://localhost:8080/api/rendezvous -H "Authorization: Bearer $awa" -H "Content-Type: application/json" -d "@r4.json"
```

On doit voir `HTTP/1.1 201` : la réservation réussit malgré la panne.

**3. Montrer le message qui attend.** Ouvrir http://localhost:15672, cliquer sur l'onglet
**Queues**. Sur la ligne `notifications.rdv`, la colonne **Ready** affiche `1`.

**4.** Relancer notification-service (`mvn spring-boot:run`). Il lit le message en attente :
on voit `COURRIEL simulé` et `Notification FCM envoyée` dans son terminal, la notification
arrive sur le téléphone de test, et la colonne **Ready** repasse à `0`.

## 10. Si ça ne marche pas

| Ce qu'on voit | Ce qu'il faut faire |
|---|---|
| `401` | Le badge a expiré : retaper les lignes de connexion |
| `409` au lieu de `201` | Le créneau est déjà pris : refaire la remise à zéro (partie 6c) |
| `503` | Un service est arrêté : regarder Eureka (http://localhost:8761) |
| Pas de notification Windows | Vérifier que le jeton est enregistré et que les notifications de Chrome sont autorisées dans Windows |

## 11. Limite connue

Si le service Rendez-vous plante juste après avoir enregistré un rendez-vous et avant
d'avoir envoyé le message, ce message est perdu. La solution complète (le motif « outbox »)
n'est pas faite dans ce TP.