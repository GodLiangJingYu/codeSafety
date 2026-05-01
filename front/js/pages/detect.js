const Detect = {
    selectedFile: null,

    init() {
        this.bindEvents();
    },

    bindEvents() {
        const uploadZone = document.getElementById('uploadZone');
        const fileInput = document.getElementById('fileInput');

        uploadZone.addEventListener('click', () => fileInput.click());
        uploadZone.addEventListener('dragover', (e) => {
            e.preventDefault();
            uploadZone.classList.add('dragover');
        });
        uploadZone.addEventListener('dragleave', () => {
            uploadZone.classList.remove('dragover');
        });
        uploadZone.addEventListener('drop', (e) => {
            e.preventDefault();
            uploadZone.classList.remove('dragover');
            const files = e.dataTransfer.files;
            if (files.length > 0) {
                this.handleFileSelect(files[0]);
            }
        });

        fileInput.addEventListener('change', (e) => {
            if (e.target.files.length > 0) {
                this.handleFileSelect(e.target.files[0]);
            }
        });

        document.getElementById('clearFile').addEventListener('click', () => {
            this.clearSelectedFile();
        });

        document.getElementById('detectFileBtn').addEventListener('click', () => {
            this.detectFile();
        });

        document.getElementById('detectTextBtn').addEventListener('click', () => {
            this.detectText();
        });
    },

    handleFileSelect(file) {
        if (file.size > 10 * 1024 * 1024) {
            Utils.showToast('文件大小不能超过 10MB', 'error');
            return;
        }

        this.selectedFile = file;
        document.getElementById('uploadZone').style.display = 'none';
        document.getElementById('fileInfo').style.display = 'flex';
        document.getElementById('selectedFileName').textContent = file.name;
        document.getElementById('detectFileBtn').disabled = false;
    },

    clearSelectedFile() {
        this.selectedFile = null;
        document.getElementById('fileInput').value = '';
        document.getElementById('uploadZone').style.display = 'block';
        document.getElementById('fileInfo').style.display = 'none';
        document.getElementById('detectFileBtn').disabled = true;
    },

    async detectFile() {
        if (!this.selectedFile) return;

        const btn = document.getElementById('detectFileBtn');
        btn.disabled = true;
        btn.innerHTML = '<span>检测中...</span>';

        try {
            const formData = new FormData();
            formData.append('file', this.selectedFile);

            const result = await api.detectFile(formData);
            this.showResult(result);
            Utils.showToast('检测完成', 'success');
        } catch (error) {
            Utils.showToast(error.message || '检测失败', 'error');
        } finally {
            btn.disabled = false;
            btn.innerHTML = '<span>开始检测</span>';
        }
    },

    async detectText() {
        const code = document.getElementById('codeInput').value.trim();

        if (!code) {
            Utils.showToast('请输入代码', 'error');
            return;
        }

        const btn = document.getElementById('detectTextBtn');
        btn.disabled = true;
        btn.innerHTML = '<span>检测中...</span>';

        try {
            const fileName = document.getElementById('fileNameInput').value.trim();
            const language = document.getElementById('languageSelect').value;

            const result = await api.detectCode(code, fileName, language);
            this.showResult(result);
            Utils.showToast('检测完成', 'success');
        } catch (error) {
            Utils.showToast(error.message || '检测失败', 'error');
        } finally {
            btn.disabled = false;
            btn.innerHTML = '<span>开始检测</span>';
        }
    },

    showResult(result) {
        const section = document.getElementById('resultSection');
        const card = document.getElementById('resultCard');

        const isVulnerable = result.verdict === 'vulnerable';

        card.className = `result-card ${isVulnerable ? 'vulnerable' : 'safe'}`;
        card.innerHTML = `
            <div class="result-header">
                <span class="result-icon">${Utils.getVerdictIcon(result.verdict)}</span>
                <span class="result-title">${isVulnerable ? '发现漏洞' : '代码安全'}</span>
                <span class="result-badge ${result.verdict}">${Utils.getVerdictText(result.verdict)}</span>
            </div>
            <div class="result-confidence">
                <span>置信度</span>
                <div class="confidence-bar">
                    <div class="confidence-fill" style="width: ${(result.confidence * 100).toFixed(0)}%"></div>
                </div>
                <span class="confidence-value">${(result.confidence * 100).toFixed(0)}%</span>
            </div>
            ${isVulnerable ? `
                <div class="result-detail">
                    <div class="detail-row">
                        <span class="detail-label">漏洞类型</span>
                        <span class="detail-value">${result.vulnerabilityType || '-'}</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">证据</span>
                        <span class="detail-value code">${result.evidence || '-'}</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">说明</span>
                        <span class="detail-value">${result.explanation || '-'}</span>
                    </div>
                </div>
            ` : `
                <p>未检测到已知漏洞模式。</p>
            `}
        `;

        section.style.display = 'block';
        section.scrollIntoView({ behavior: 'smooth' });
    }
};
