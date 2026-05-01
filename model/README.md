# 🧠 代码漏洞检测模型服务

本目录包含基于图神经网络（GCN）的代码漏洞检测模型，包括训练脚本、推理 API 服务和预训练权重。

---

## 📂 目录结构

```
model/
├── README.md                  # 当前位置（模型层说明）
├── app.py                     # 🔮 FastAPI 推理服务（启动模型 API）
├── train_gnn.py               # 🏋️ GCN 二分类训练脚本
├── requirements.txt           # Python 依赖
├── checkpoints/               # 模型权重与词表
│   ├── best_model.pth         # 最佳模型权重
│   ├── vocab.json             # 训练时构建的词表
│   └── metrics.json           # 测试集评估指标
├── docs/                      # 开发文档
│   └── GIT_GUIDE.md           # Git 工作流指南（与项目根 docs/ 下相同）
├── bigvul数据集说明.md         # Big-Vul 数据集详细说明
└── 数据与模型配合说明.md       # 数据处理与模型配合文档
```

---

## 🚀 快速启动

### 启动推理 API 服务

```bash
# 1. 创建虚拟环境（首次）
cd <项目根目录>
python -m venv .venv
.venv\Scripts\activate.bat       # Windows
# source .venv/bin/activate      # macOS/Linux

# 2. 安装依赖（首次）
pip install -r model/requirements.txt

# 3. 启动服务
cd model
python app.py
```

服务将在 `http://127.0.0.1:8000` 启动。

> **提示**：也可以使用项目根目录的 `scripts/start.bat` 一键启动，会自动配置虚拟环境并启动模型 API。

### API 接口

#### POST `/predict` — 漏洞预测

**请求体：**
```json
{
  "code": "void foo(char *input) { char buf[64]; strcpy(buf, input); }"
}
```

**响应：**
```json
{
  "is_vulnerable": true,
  "probability": 0.87
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `is_vulnerable` | bool | 是否检测到漏洞（阈值 0.5） |
| `probability` | float | 漏洞概率，范围 [0.0, 1.0] |

---

## 🏋️ 模型训练

### 训练命令

```bash
python train_gnn.py \
  --train_path <训练集路径> \
  --val_path <验证集路径> \
  --test_path <测试集路径> \
  --output_dir checkpoints \
  --batch_size 64 \
  --epochs 20 \
  --lr 1e-3
```

### 主要参数

| 参数 | 默认值 | 说明 |
|------|--------|------|
| `--batch_size` | 64 | 批量大小 |
| `--epochs` | 20 | 最大训练轮次 |
| `--lr` | 1e-3 | 学习率 |
| `--embed_dim` | 128 | 词嵌入维度 |
| `--hidden_dim` | 128 | GCN 隐藏层维度 |
| `--dropout` | 0.2 | Dropout 比率 |
| `--max_nodes` | 256 | 最大 token 节点数 |
| `--max_vocab_size` | 50000 | 最大词表大小 |
| `--patience` | 5 | 早停轮次 |

### 数据要求

训练脚本接受 Parquet 格式的数据文件，需包含以下字段：
- `func_before`：漏洞函数源码（字符串）
- `vul`：标签（0=安全，1=有漏洞）

数据来源为 Big-Vul 数据集，详见 [`bigvul数据集说明.md`](./bigvul数据集说明.md)。

---

## 🏗️ 模型架构

### GCN 二分类器（GCNBinaryClassifier）

模型采用简化的图卷积网络进行二分类漏洞检测：

```
输入代码 → 正则 Token 化 → 词嵌入 → 链式邻接矩阵 GCN → 全局平均池化 → 二分类
```

1. **Token 化**：使用正则表达式将源码拆分为 token 序列（标识符、运算符、数字等）
2. **词嵌入**：将 token ID 映射为 128 维向量
3. **链式 GCN**：构建 token 序列的链式邻接矩阵（相邻 token 连边），经过 2 层 GCN 卷积
4. **全局池化**：对节点特征取平均，得到图级表示
5. **分类**：线性层输出漏洞概率

**损失函数**：`BCEWithLogitsLoss`（带正样本权重，应对类别不平衡）

---

## 📊 模型性能

基于 Big-Vul 测试集的评估结果（`checkpoints/metrics.json`）：

| 指标 | 值 | 说明 |
|------|-----|------|
| Accuracy | 95.92% | 整体准确率 |
| Precision | 42.45% | 漏洞预测精确率 |
| Recall | 88.21% | 漏洞召回率 |
| F1 Score | 57.31% | 精确率与召回率的调和均值 |
| ROC-AUC | 95.36% | ROC 曲线下面积 |

> **说明**：模型在召回率上表现优秀（88.21%），能有效检出漏洞代码；精确率较低（42.45%）是因为漏洞样本仅占约 5.8%，存在较多误报。对于安全检测场景，高召回率优先的设计是合理的——宁可误报也不漏报。

---

## 🔗 与后端集成

Java 后端（Spring Boot）通过 `ApiDetectionServiceImpl` 调用本服务：

```
前端 → Spring Boot 后端 → HTTP POST http://127.0.0.1:8000/predict → 本服务
```

- 后端将用户提交的代码转发到 `/predict` 接口
- 根据返回的 `is_vulnerable` 和 `probability` 构造统一的 `DetectRes` 响应
- 若模型 API 不可用，后端会返回 error 状态提示

---

## 🔧 技术栈

| 组件 | 技术 |
|------|------|
| 深度学习框架 | PyTorch |
| 模型架构 | GCN（图卷积网络） |
| 推理服务 | FastAPI + Uvicorn |
| 数据处理 | Pandas, scikit-learn |
| 数据格式 | Parquet (PyArrow) |
