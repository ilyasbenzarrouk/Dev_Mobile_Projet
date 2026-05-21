from datetime import datetime
from typing import Optional
from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI(title="RestaurantManager Local API", version="1.0.0")

class ChatRequest(BaseModel):
    message: str
    role: Optional[str] = "manager"

RULES = {
    "commande": "Pour gérer une commande : ouvrez Commandes, ajoutez les plats, vérifiez la table, puis validez et encaissez après service.",
    "table": "Pour gérer les tables : ouvrez Tables, vérifiez la disponibilité, puis passez le statut en disponible, occupée ou réservée selon le service.",
    "paiement": "Pour un paiement : ouvrez la commande, contrôlez le total, choisissez la méthode de paiement et validez l'encaissement.",
    "reservation": "Pour une réservation : ouvrez Réservations, ajoutez le client, la date, l'heure, le nombre de personnes et la table.",
    "menu": "Pour le menu : gérez les plats, prix, catégories et disponibilité depuis la section Menu.",
    "gps": "Pour le GPS : ouvrez Plus > GPS Restaurant, autorisez la localisation puis enregistrez la position.",
    "camera": "La caméra sert à capturer une photo ou une vidéo via l'application système, après autorisation explicite.",
    "micro": "Le micro sert à dicter une question ou une note via reconnaissance vocale, après autorisation explicite."
}

@app.get("/health")
def health():
    return {"status": "ok", "service": "RestaurantManager FastAPI", "time": datetime.utcnow().isoformat()}

@app.post("/chat")
def chat(req: ChatRequest):
    text = (req.message or "").lower()
    hits = [answer for key, answer in RULES.items() if key in text]
    if hits:
        return {"answer": "\n".join(hits), "source": "local-rules"}
    return {
        "answer": "Je peux aider sur les commandes, tables, réservations, paiements, menu, GPS, caméra, micro, clients, employés et statistiques. Posez une question plus précise sur l'application.",
        "source": "fallback"
    }
