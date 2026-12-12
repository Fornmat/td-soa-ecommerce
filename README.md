# td-soa-ecommerce

Architecture microservices e-commerce

Microservices :
- client-service : gère les clients.
- order-service : crée les commandes, vérifie l'existence du client et la disponibilité du stock
- inventory-service : gestion des produits et du stock), consultation des commandes en attente d'approvisionnement
- discovery : service de découverte
- configuration : service de configuration

Bases de données : une base/repository dédiée par microservice et utilisation d’un ORM
