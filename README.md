
# Social Média 

## Introduction

 Ce projet simule un système d'interaction sociale où des agents partagent et mettent à jour leurs opinions sur divers sujets pour étudier cette polarisation. En utilisant des modèles dynamiques, les agents interagissent de manière aléatoire, influençant et modifiant leurs opinions. Ce système distribué permet d'analyser les mécanismes de polarisation et de comprendre comment les opinions évoluent au fil du temps en réponse à diverses interactions sociales.

## Utilisation

### Exécution du Serveur

Démarrez le serveur en utilisant la commande :

   ```sh
   java Server 
   ```


### Exécution d'un CF

   ```sh
   java CF <IP> <Port> <Frequency>
   ```

### Exécution d'un CT

   ```sh
    java CT <IP> <Port> <Frequency> <predicat>
   ```

### Execution d'un Influencer

   ```sh
   java Influencer <IP> <Port> <Frequency>
   ```

### Exécution du Polarimeter

   ```sh
   java Polarimeter <IP> <Port> --topic=<topic> --delay=<Frequency>
   ```
  
### Exécution d'un User

   ```sh
   java User <IP> <Port> <Frequency>
   ``` 
   
### Exécution d'un Proposer

   ```sh
   java Proposer --topic=<topic>
   ```
   
    


## Description des Classes


### CF

Un type spécifique d'`Agent` qui se concentre sur la recherche de consensus sur les sujets.

### CT

Un type d'`Agent` qui nécessite des preuves avant de mettre à jour ses opinions.

### ClientHandler

Gère les demandes des clients et les interactions avec l'`Agent`.

### Influencer

Représente un agent et effectue un broadcast à chaque action 

### LoggingSetup

Configure les paramètres de journalisation pour l'application.

### Pair

Une classe utilitaire qui contient une paire de valeurs, généralement utilisée pour stocker des informations sur les agents.

### Polarimeter

Mesure la polarisation des opinions parmi les agents sur un sujet spécifique.

### Proposer

Propose de nouveaux sujets ou opinions.

### Server

Démarre le serveur et gère les connexions entrantes des agents.

### ServerTask

Gère les requêtes TCP

### User

Agent qui représente un utilisateur et envoie son opinion à chaque action.

## Auteurs

Lamia BOUFALA
Lydia BAKIRI
Ghiles CHEKIR
Ghiles YAHIATENE


