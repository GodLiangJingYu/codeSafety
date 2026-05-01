const History = {
    currentPage: 0,

    init() {
        document.getElementById('refreshHistoryBtn').addEventListener('click', () => {
            this.load();
        });

        document.getElementById('filterStatus').addEventListener('change', () => {
            this.currentPage = 0;
            this.load();
        });
    },

    async load() {
        const filter = document.getElementById('filterStatus').value;
        const list = document.getElementById('historyList');
        list.innerHTML = '<p class="loading">加载中...</p>';

        try {
            const data = await api.getHistory(this.currentPage, 10);
            let items = data.content || [];

            if (filter) {
                items = items.filter(item => item.verdict === filter);
            }

            if (items.length === 0) {
                list.innerHTML = '<p class="loading">暂无记录</p>';
                document.getElementById('pagination').innerHTML = '';
                return;
            }

            list.innerHTML = items.map(item => `
                <div class="history-item" onclick="app.showDetail(${item.id})">
                    <div class="history-info">
                        <span class="history-icon">${Utils.getVerdictIcon(item.verdict)}</span>
                        <div>
                            <div class="history-name">${item.fileName || '未命名文件'}</div>
                            <div class="history-meta">
                                ${item.vulnerabilityType || '安全'} · ${Utils.formatTime(item.detectTime)}
                            </div>
                        </div>
                    </div>
                    <div class="history-actions">
                        <span class="verdict-badge ${item.verdict}">${Utils.getVerdictText(item.verdict)}</span>
                    </div>
                </div>
            `).join('');

            this.renderPagination(data);
        } catch (error) {
            console.error('Failed to load history:', error);
            list.innerHTML = '<p class="loading">加载失败</p>';
        }
    },

    renderPagination(data) {
        const pagination = document.getElementById('pagination');
        const { number, totalPages } = data;

        if (totalPages <= 1) {
            pagination.innerHTML = '';
            return;
        }

        let html = `
            <button class="page-btn" onclick="History.goToPage(${number - 1})" ${number === 0 ? 'disabled' : ''}>上一页</button>
        `;

        for (let i = 0; i < Math.min(totalPages, 5); i++) {
            const page = i;
            html += `<button class="page-btn ${page === number ? 'active' : ''}" onclick="History.goToPage(${page})">${page + 1}</button>`;
        }

        html += `<button class="page-btn" onclick="History.goToPage(${number + 1})" ${number >= totalPages - 1 ? 'disabled' : ''}>下一页</button>`;

        pagination.innerHTML = html;
    },

    goToPage(page) {
        this.currentPage = page;
        this.load();
    }
};
