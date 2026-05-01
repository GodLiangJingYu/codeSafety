import argparse
import json
import os
import random
import re
from collections import Counter
from dataclasses import dataclass
from typing import Dict, List, Tuple

import pandas as pd
import torch
import torch.nn as nn
import torch.nn.functional as F
from sklearn.metrics import accuracy_score, f1_score, precision_score, recall_score, roc_auc_score
from torch.utils.data import DataLoader, Dataset
from tqdm import tqdm


TOKEN_PATTERN = re.compile(r"[A-Za-z_]\w*|\d+|==|!=|<=|>=|->|&&|\|\||[{}()\[\];,.\-+*/%<>=!&|^~?:]")


def set_seed(seed: int) -> None:
    random.seed(seed)
    torch.manual_seed(seed)
    if torch.cuda.is_available():
        torch.cuda.manual_seed_all(seed)


def tokenize_code(code: str) -> List[str]:
    if not isinstance(code, str):
        return []
    return TOKEN_PATTERN.findall(code)


def build_vocab(codes: List[str], max_vocab_size: int = 50000, min_freq: int = 2) -> Dict[str, int]:
    counter: Counter = Counter()
    for code in tqdm(codes, desc="构建词表"):
        counter.update(tokenize_code(code))

    vocab = {"<PAD>": 0, "<UNK>": 1}
    for token, freq in counter.most_common(max_vocab_size):
        if freq < min_freq:
            continue
        vocab[token] = len(vocab)
    return vocab


def tokens_to_ids(tokens: List[str], vocab: Dict[str, int], max_nodes: int) -> List[int]:
    unk_id = vocab["<UNK>"]
    ids = [vocab.get(t, unk_id) for t in tokens[:max_nodes]]
    if not ids:
        ids = [vocab["<PAD>"]]
    return ids


class BigVulGraphDataset(Dataset):
    def __init__(self, df: pd.DataFrame, vocab: Dict[str, int], max_nodes: int):
        self.codes = df["func_before"].fillna("").tolist()
        self.labels = df["vul"].astype(int).tolist()
        self.vocab = vocab
        self.max_nodes = max_nodes

    def __len__(self) -> int:
        return len(self.labels)

    def __getitem__(self, idx: int) -> Tuple[torch.Tensor, int]:
        code = self.codes[idx]
        label = self.labels[idx]
        token_ids = tokens_to_ids(tokenize_code(code), self.vocab, self.max_nodes)
        return torch.tensor(token_ids, dtype=torch.long), label


def collate_fn(batch):
    token_id_list, labels = map(list, zip(*batch))
    max_len = max(x.size(0) for x in token_id_list)
    padded = torch.zeros((len(token_id_list), max_len), dtype=torch.long)
    mask = torch.zeros((len(token_id_list), max_len), dtype=torch.float32)
    for i, seq in enumerate(token_id_list):
        seq_len = seq.size(0)
        padded[i, :seq_len] = seq
        mask[i, :seq_len] = 1.0
    return padded, mask, torch.tensor(labels, dtype=torch.float32)


class SimpleGCNLayer(nn.Module):
    def __init__(self, in_dim: int, out_dim: int):
        super().__init__()
        self.linear = nn.Linear(in_dim, out_dim)

    def forward(self, norm_adj: torch.Tensor, x: torch.Tensor) -> torch.Tensor:
        # norm_adj: [B, L, L], x: [B, L, D]
        agg = torch.bmm(norm_adj, x)
        return self.linear(agg)


class GCNBinaryClassifier(nn.Module):
    def __init__(self, vocab_size: int, embed_dim: int, hidden_dim: int, dropout: float, max_nodes: int):
        super().__init__()
        self.embedding = nn.Embedding(vocab_size, embed_dim, padding_idx=0)
        self.conv1 = SimpleGCNLayer(embed_dim, hidden_dim)
        self.conv2 = SimpleGCNLayer(hidden_dim, hidden_dim)
        self.dropout = nn.Dropout(dropout)
        self.classifier = nn.Linear(hidden_dim, 1)
        self.max_nodes = max_nodes

    @staticmethod
    def _build_chain_adj(length: int, device: torch.device) -> torch.Tensor:
        adj = torch.eye(length, device=device)
        if length > 1:
            idx = torch.arange(length - 1, device=device)
            adj[idx, idx + 1] = 1.0
            adj[idx + 1, idx] = 1.0
        return adj

    def _build_norm_adj(self, mask: torch.Tensor) -> torch.Tensor:
        # mask: [B, L]
        bsz, length = mask.size()
        base_adj = self._build_chain_adj(length, mask.device).unsqueeze(0).repeat(bsz, 1, 1)
        node_mask = mask.unsqueeze(1) * mask.unsqueeze(2)  # [B, L, L]
        adj = base_adj * node_mask
        deg = adj.sum(dim=-1) + 1e-8
        deg_inv_sqrt = torch.pow(deg, -0.5)
        norm_adj = deg_inv_sqrt.unsqueeze(-1) * adj * deg_inv_sqrt.unsqueeze(-2)
        return norm_adj

    def forward(self, token_ids: torch.Tensor, mask: torch.Tensor) -> torch.Tensor:
        x = self.embedding(token_ids)  # [B, L, D]
        norm_adj = self._build_norm_adj(mask)
        x = F.relu(self.conv1(norm_adj, x))
        x = self.dropout(x)
        x = F.relu(self.conv2(norm_adj, x))
        x = self.dropout(x)

        masked_x = x * mask.unsqueeze(-1)
        denom = mask.sum(dim=1, keepdim=True).clamp(min=1.0)
        hg = masked_x.sum(dim=1) / denom
        logits = self.classifier(hg).squeeze(-1)
        return logits


@dataclass
class Metrics:
    loss: float
    acc: float
    precision: float
    recall: float
    f1: float
    roc_auc: float


def compute_metrics(labels: torch.Tensor, probs: torch.Tensor, loss: float) -> Metrics:
    y_true = labels.cpu().numpy().astype(int)
    y_prob = probs.cpu().numpy()
    y_pred = (y_prob >= 0.5).astype(int)
    acc = accuracy_score(y_true, y_pred)
    precision = precision_score(y_true, y_pred, zero_division=0)
    recall = recall_score(y_true, y_pred, zero_division=0)
    f1 = f1_score(y_true, y_pred, zero_division=0)
    if len(set(y_true.tolist())) > 1:
        roc_auc = roc_auc_score(y_true, y_prob)
    else:
        roc_auc = 0.0
    return Metrics(loss, acc, precision, recall, f1, roc_auc)


def run_epoch(
    model: nn.Module,
    loader: DataLoader,
    device: torch.device,
    criterion: nn.Module,
    optimizer: torch.optim.Optimizer = None,
) -> Metrics:
    train_mode = optimizer is not None
    model.train() if train_mode else model.eval()

    total_loss = 0.0
    all_probs: List[torch.Tensor] = []
    all_labels: List[torch.Tensor] = []

    for token_ids, mask, labels in tqdm(loader, desc="训练中" if train_mode else "评估中", leave=False):
        token_ids = token_ids.to(device)
        mask = mask.to(device)
        labels = labels.to(device)
        logits = model(token_ids, mask)
        loss = criterion(logits, labels)

        if train_mode:
            optimizer.zero_grad()
            loss.backward()
            optimizer.step()

        total_loss += loss.item() * labels.size(0)
        probs = torch.sigmoid(logits)
        all_probs.append(probs.detach())
        all_labels.append(labels.detach())

    all_probs_tensor = torch.cat(all_probs, dim=0)
    all_labels_tensor = torch.cat(all_labels, dim=0)
    avg_loss = total_loss / len(loader.dataset)
    return compute_metrics(all_labels_tensor, all_probs_tensor, avg_loss)


def load_split(path: str) -> pd.DataFrame:
    if not os.path.exists(path):
        raise FileNotFoundError(f"未找到数据文件: {path}")
    df = pd.read_parquet(path)
    required = {"func_before", "vul"}
    missing = required - set(df.columns)
    if missing:
        raise ValueError(f"{path} 缺失必要字段: {missing}")
    return df


def main():
    parser = argparse.ArgumentParser(description="Big-Vul 二分类 GNN 训练脚本")
    parser.add_argument("--train_path", type=str, required=True)
    parser.add_argument("--val_path", type=str, required=True)
    parser.add_argument("--test_path", type=str, required=True)
    parser.add_argument("--output_dir", type=str, default="checkpoints")
    parser.add_argument("--batch_size", type=int, default=64)
    parser.add_argument("--epochs", type=int, default=20)
    parser.add_argument("--lr", type=float, default=1e-3)
    parser.add_argument("--weight_decay", type=float, default=1e-5)
    parser.add_argument("--embed_dim", type=int, default=128)
    parser.add_argument("--hidden_dim", type=int, default=128)
    parser.add_argument("--dropout", type=float, default=0.2)
    parser.add_argument("--max_nodes", type=int, default=256)
    parser.add_argument("--max_vocab_size", type=int, default=50000)
    parser.add_argument("--min_freq", type=int, default=2)
    parser.add_argument("--patience", type=int, default=5)
    parser.add_argument("--seed", type=int, default=42)
    args = parser.parse_args()

    os.makedirs(args.output_dir, exist_ok=True)
    set_seed(args.seed)
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    print(f"使用设备: {device}")

    print("读取数据...")
    train_df = load_split(args.train_path)
    val_df = load_split(args.val_path)
    test_df = load_split(args.test_path)

    print("构建词表...")
    vocab = build_vocab(
        train_df["func_before"].fillna("").tolist(),
        max_vocab_size=args.max_vocab_size,
        min_freq=args.min_freq,
    )
    with open(os.path.join(args.output_dir, "vocab.json"), "w", encoding="utf-8") as f:
        json.dump(vocab, f, ensure_ascii=False)

    train_ds = BigVulGraphDataset(train_df, vocab, args.max_nodes)
    val_ds = BigVulGraphDataset(val_df, vocab, args.max_nodes)
    test_ds = BigVulGraphDataset(test_df, vocab, args.max_nodes)

    train_loader = DataLoader(train_ds, batch_size=args.batch_size, shuffle=True, collate_fn=collate_fn)
    val_loader = DataLoader(val_ds, batch_size=args.batch_size, shuffle=False, collate_fn=collate_fn)
    test_loader = DataLoader(test_ds, batch_size=args.batch_size, shuffle=False, collate_fn=collate_fn)

    model = GCNBinaryClassifier(
        vocab_size=len(vocab),
        embed_dim=args.embed_dim,
        hidden_dim=args.hidden_dim,
        dropout=args.dropout,
        max_nodes=args.max_nodes,
    ).to(device)

    pos = train_df["vul"].sum()
    neg = len(train_df) - pos
    pos_weight = torch.tensor([neg / max(pos, 1)], device=device, dtype=torch.float32)
    criterion = nn.BCEWithLogitsLoss(pos_weight=pos_weight)
    optimizer = torch.optim.AdamW(model.parameters(), lr=args.lr, weight_decay=args.weight_decay)

    best_f1 = -1.0
    bad_epochs = 0
    best_ckpt_path = os.path.join(args.output_dir, "best_model.pth")

    print("开始训练...")
    for epoch in range(1, args.epochs + 1):
        train_m = run_epoch(model, train_loader, device, criterion, optimizer)
        val_m = run_epoch(model, val_loader, device, criterion, optimizer=None)
        print(
            f"Epoch {epoch:03d} | "
            f"train_loss={train_m.loss:.4f} val_loss={val_m.loss:.4f} "
            f"val_f1={val_m.f1:.4f} val_recall={val_m.recall:.4f} val_auc={val_m.roc_auc:.4f}"
        )

        if val_m.f1 > best_f1:
            best_f1 = val_m.f1
            bad_epochs = 0
            torch.save(
                {
                    "model_state_dict": model.state_dict(),
                    "vocab_size": len(vocab),
                    "embed_dim": args.embed_dim,
                    "hidden_dim": args.hidden_dim,
                    "dropout": args.dropout,
                    "max_nodes": args.max_nodes,
                    "best_val_f1": best_f1,
                },
                best_ckpt_path,
            )
            print(f"保存最佳模型: {best_ckpt_path}")
        else:
            bad_epochs += 1
            if bad_epochs >= args.patience:
                print(f"触发早停: 连续 {args.patience} 轮无提升")
                break

    ckpt = torch.load(best_ckpt_path, map_location=device)
    model.load_state_dict(ckpt["model_state_dict"])
    test_m = run_epoch(model, test_loader, device, criterion, optimizer=None)
    final_metrics = {
        "test_loss": test_m.loss,
        "test_acc": test_m.acc,
        "test_precision": test_m.precision,
        "test_recall": test_m.recall,
        "test_f1": test_m.f1,
        "test_roc_auc": test_m.roc_auc,
        "best_val_f1": best_f1,
    }
    with open(os.path.join(args.output_dir, "metrics.json"), "w", encoding="utf-8") as f:
        json.dump(final_metrics, f, ensure_ascii=False, indent=2)
    print("测试结果:", json.dumps(final_metrics, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
