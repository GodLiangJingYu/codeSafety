import json
import os
import torch
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
import uvicorn
from train_gnn import GCNBinaryClassifier, tokenize_code, tokens_to_ids

app = FastAPI(title="Vulnerability Detection API", version="1.0.0")

class PredictRequest(BaseModel):
    code: str

class PredictResponse(BaseModel):
    is_vulnerable: bool
    probability: float

# Global variables
model = None
vocab = None
max_nodes = 256
device = torch.device("cuda" if torch.cuda.is_available() else "cpu")

@app.on_event("startup")
def load_model():
    global model, vocab, max_nodes
    
    ckpt_path = os.path.join(os.path.dirname(__file__), "checkpoints", "best_model.pth")
    vocab_path = os.path.join(os.path.dirname(__file__), "checkpoints", "vocab.json")
    
    if not os.path.exists(ckpt_path) or not os.path.exists(vocab_path):
        raise RuntimeError("Model checkpoints or vocab not found!")
        
    with open(vocab_path, "r", encoding="utf-8") as f:
        vocab = json.load(f)
        
    ckpt = torch.load(ckpt_path, map_location=device, weights_only=False)
    
    max_nodes = ckpt.get("max_nodes", 256)
    embed_dim = ckpt.get("embed_dim", 128)
    hidden_dim = ckpt.get("hidden_dim", 128)
    dropout = ckpt.get("dropout", 0.2)
    vocab_size = ckpt.get("vocab_size", len(vocab))
    
    model = GCNBinaryClassifier(
        vocab_size=vocab_size,
        embed_dim=embed_dim,
        hidden_dim=hidden_dim,
        dropout=dropout,
        max_nodes=max_nodes
    )
    
    model.load_state_dict(ckpt["model_state_dict"])
    model.to(device)
    model.eval()
    print("Model loaded successfully.")


@app.get("/health")
def health():
    model_loaded = model is not None and vocab is not None
    return {
        "status": "loaded" if model_loaded else "not_loaded",
        "model": "gnn-vuln-detector",
        "version": "1.0.0",
        "device": str(device)
    }

@app.post("/predict", response_model=PredictResponse)
def predict(req: PredictRequest):
    if not req.code.strip():
        return PredictResponse(is_vulnerable=False, probability=0.0)
        
    tokens = tokenize_code(req.code)
    token_ids = tokens_to_ids(tokens, vocab, max_nodes)
    
    # Prepare tensors for batch size 1
    seq_len = len(token_ids)
    if seq_len == 0:
        return PredictResponse(is_vulnerable=False, probability=0.0)
        
    padded = torch.zeros((1, seq_len), dtype=torch.long)
    mask = torch.zeros((1, seq_len), dtype=torch.float32)
    
    padded[0, :seq_len] = torch.tensor(token_ids, dtype=torch.long)
    mask[0, :seq_len] = 1.0
    
    padded = padded.to(device)
    mask = mask.to(device)
    
    with torch.no_grad():
        logits = model(padded, mask)
        prob = torch.sigmoid(logits).item()
        
    is_vuln = prob >= 0.5
    return PredictResponse(is_vulnerable=is_vuln, probability=prob)

if __name__ == "__main__":
    uvicorn.run(app, host="127.0.0.1", port=8000)
