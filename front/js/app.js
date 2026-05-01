class App {
    constructor() {
        this.currentPage = 'dashboard';
        this.init();
    }

    init() {
        this.bindEvents();
        this.loadSystemStatus();
        Dashboard.load();
        Detect.init();
        History.init();
    }

    bindEvents() {
        document.querySelectorAll('.nav-item').forEach(item => {
            item.addEventListener('click', (e) => {
                e.preventDefault();
                const page = item.dataset.page;
                this.navigateTo(page);
            });
        });

        document.querySelectorAll('.tab-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                const tab = btn.dataset.tab;
                this.switchTab(tab);
            });
        });

        document.getElementById('backToHistory').addEventListener('click', () => {
            this.navigateTo('history');
        });
    }

    navigateTo(page) {
        document.querySelectorAll('.nav-item').forEach(item => {
            item.classList.toggle('active', item.dataset.page === page);
        });

        document.querySelectorAll('.page').forEach(p => {
            p.classList.toggle('active', p.id === `page-${page}`);
        });

        this.currentPage = page;

        switch (page) {
            case 'dashboard':
                Dashboard.load();
                break;
            case 'history':
                History.load();
                break;
        }
    }

    switchTab(tab) {
        document.querySelectorAll('.tab-btn').forEach(btn => {
            btn.classList.toggle('active', btn.dataset.tab === tab);
        });

        document.querySelectorAll('.tab-content').forEach(content => {
            content.classList.toggle('active', content.id === `tab-${tab}`);
        });
    }

    async loadSystemStatus() {
        try {
            const status = await api.getHealth();
            const statusDot = document.querySelector('.status-dot');
            statusDot.classList.add('online');
        } catch (error) {
            console.error('Health check failed:', error);
            document.querySelector('.status-dot').classList.add('offline');
        }

        try {
            const modelInfo = await api.getModelStatus();
            document.getElementById('modelInfo').textContent = `${modelInfo.model} (${modelInfo.mode})`;
        } catch (error) {
            document.getElementById('modelInfo').textContent = '模型加载中...';
        }
    }

    async showDetail(id) {
        this.navigateTo('detail');

        const content = document.getElementById('detailContent');
        content.innerHTML = '<p class="loading">加载中...</p>';

        try {
            const item = await api.getHistoryDetail(id);

            content.innerHTML = `
                <div class="detail-section">
                    <h3>基本信息</h3>
                    <div class="detail-row">
                        <span class="detail-label">文件名</span>
                        <span class="detail-value">${item.fileName || '未命名'}</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">检测结果</span>
                        <span class="verdict-badge ${item.verdict}">${Utils.getVerdictText(item.verdict)}</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">置信度</span>
                        <span class="detail-value">${(item.confidence * 100).toFixed(0)}%</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">检测时间</span>
                        <span class="detail-value">${Utils.formatTime(item.detectTime)}</span>
                    </div>
                </div>
                ${item.vulnerabilityType ? `
                    <div class="detail-section">
                        <h3>漏洞信息</h3>
                        <div class="detail-row">
                            <span class="detail-label">漏洞类型</span>
                            <span class="detail-value">${item.vulnerabilityType}</span>
                        </div>
                        <div class="detail-row">
                            <span class="detail-label">证据</span>
                            <span class="detail-value">${item.evidence || '-'}</span>
                        </div>
                        <div class="detail-row">
                            <span class="detail-label">说明</span>
                            <span class="detail-value">${item.explanation || '-'}</span>
                        </div>
                    </div>
                ` : ''}
                <div class="detail-section">
                    <h3>代码内容</h3>
                    <pre class="code-block">${Utils.escapeHtml(item.fileContent || '')}</pre>
                </div>
            `;
        } catch (error) {
            content.innerHTML = '<p class="loading">加载失败</p>';
            Utils.showToast('加载详情失败', 'error');
        }
    }
}

const app = new App();
