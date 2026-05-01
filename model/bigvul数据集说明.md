# 代码漏洞检测数据集 - Big-Vul

## 数据集信息

### 来源
- **原始来源**: MSR 2020 Code Vulnerability Dataset
- **HuggingFace地址**: https://huggingface.co/datasets/bstee615/bigvul
- **GitHub原始仓库**: https://github.com/ZeoVan/MSR_20_Code_vulnerability_CSV_Dataset

### 数据规模
| 文件 | 大小 | 记录数 |
|------|------|--------|
| train-00000-of-00001.parquet | 169 MB | 150,908 |
| validation-00000-of-00001.parquet | 36 MB | 33,049 |
| test-00000-of-00001.parquet | 36 MB | 33,050 |

**总大小**: 约 242 MB (远低于 2GB 限制)

### 数据字段
| 字段名 | 说明 |
|--------|------|
| CVE ID | 漏洞编号 |
| CVE Page | 漏洞详情页链接 |
| CWE ID | 弱点分类编号 |
| codeLink | 代码链接 |
| commit_id | 提交ID |
| commit_message | 提交信息 |
| func_after | 修复后的函数代码 |
| func_before | 漏洞函数代码 |
| lang | 编程语言 (C/C++) |
| project | 项目名称 |
| vul | 标签 (1=有漏洞, 0=无漏洞) |

### 标签分布
- 训练集: 150,908 条
- 验证集: 33,049 条
- 测试集: 33,050 条
- 总计: 217,007 条

## 使用说明

### 成员B (核心模型指挥官) 任务

根据分工文档，成员B需要：
1. 重构GNN原型为标准PyTorch训练工程
2. 用本数据跑通训练，输出最佳模型权重
3. 遇到问题时报错给AI修复

### 数据预处理建议

1. **读取数据**:
   ```python
   import pandas as pd
   train_df = pd.read_parquet('data/bigvul_raw/train-00000-of-00001.parquet')
   ```

2. **Token 化**: 使用正则匹配将代码切分为 token 序列，映射到固定词汇表。详细见 `train_gnn.py` 中的 `tokenize_code()` 函数。

3. **数据划分**: 已预分为 train/validation/test，无需额外划分

## 文件结构

> ⚠️ 数据集文件由 HuggingFace datasets 工具管理，parquet 文件存储在 `data/bigvul_raw/` 目录下（由下载脚本控制路径）。

```
model/
├── app.py
├── train_gnn.py
├── requirements.txt
├── checkpoints/
│   ├── vuln_gcn_final.pt    # 已训练模型权重
│   └── metrics.json         # 训练指标
├── data/                    # 数据集文件（需下载）
│   └── bigvul_raw/
│       ├── train-00000-of-00001-c6410a8bb202ca06.parquet
│       ├── validation-00000-of-00001-d21ad392180d1f79.parquet
│       └── test-00000-of-00001-d20b0e7149fa6eeb.parquet
└── README.md
```

## 数据标签分布

| 数据集 | 总数 | 有漏洞(vul=1) | 无漏洞(vul=0) | 漏洞比例 |
|--------|------|---------------|---------------|----------|
| 训练集 | 150,908 | 8,714 | 142,194 | 5.8% |
| 验证集 | 33,049 | 1,155 | 31,894 | 3.5% |
| 测试集 | 33,050 | 1,026 | 32,024 | 3.1% |

## 主要CWE漏洞类型 (Top 5)

1. **CWE-119** - 缓冲区溢出 (21,293)
2. **CWE-20** - 输入验证错误 (16,392)
3. **CWE-399** - 资源管理错误 (11,769)
4. **CWE-264** - 权限控制问题 (9,894)
5. **CWE-416** - 使用后释放 (7,887)

## 配套文档

详细的数据与模型配合说明请参考: `数据与模型配合说明.md`

## 注意事项

1. 本数据集为原始 CSV 的 Parquet 格式，通过 token 化处理后用于 GNN 模型训练
2. 数据集包含 C/C++ 代码，适合用于漏洞检测模型训练
3. 每个函数都有对应的 vul 标签（0/1），可用于有监督二分类学习
4. 实际模型实现采用**链式 GCN**（非 AST 图结构），详细说明见 `数据与模型配合说明.md`