package tn.unishop.orchestrateur.client;

/** Reponse d'un service REST de UniShop : code HTTP et corps JSON. */
public record HttpResult(int status, String body) { }
