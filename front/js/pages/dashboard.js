const Dashboard = {
    async load() {
        try {
            const historyData = await api.getHistory(0, 100);
            
            // 处理不同的返回格式
            let items = [];
            if (historyData && typeof historyData === 'object') {
                if (Array.isArray(historyData)) {
                    items = historyData;
                } else if (historyData.content && Array.isArray(historyData.content)) {
                    items = historyData.content;
                } else if (historyData.data && Array.isArray(historyData.data)) {
                    items = historyData.data;
                }
            }

            let vulnerable = 0, safe = 0, unknown = 0;
            let totalConfidence = 0;
            const vulnTypes = {};

            items.forEach(item => {
                const verdict = item.verdict || item.status || 'unknown';
                if (verdict === 'vulnerable') {
                    vulnerable++;
                    if (item.vulnerabilityType) {
                        vulnTypes[item.vulnerabilityType] = (vulnTypes[item.vulnerabilityType] || 0) + 1;
                    }
                } else if (verdict === 'safe') {
                    safe++;
                } else {
                    unknown++;
                }
                if (item.confidence) {
                    totalConfidence += item.confidence;
                }
            });

            const total = items.length || 1;
            document.getElementById('totalFiles').textContent = items.length;
            document.getElementById('vulnerableFiles').textContent = vulnerable;
            document.getElementById('safeFiles').textContent = safe;
            document.getElementById('avgConfidence').textContent = items.length > 0
                ? `${(totalConfidence / items.length * 100).toFixed(0)}%`
                : '0%';

            this.renderPieChart(vulnerable, safe, unknown);
            this.renderVulnTypes(vulnTypes);
            this.renderRecentList(items.slice(0, 5));
        } catch (error) {
            console.error('Failed to load dashboard:', error);
            // 显示默认数据而不是错误
            document.getElementById('totalFiles').textContent = '0';
            document.getElementById('vulnerableFiles').textContent = '0';
            document.getElementById('safeFiles').textContent = '0';
            document.getElementById('avgConfidence').textContent = '0%';
            this.renderPieChart(0, 0, 0);
            this.renderVulnTypes({});
            this.renderRecentList([]);
            Utils.showToast('暂无检测数据', 'info');
        }
    },

    renderPieChart(vulnerable, safe, unknown) {
        const total = vulnerable + safe + unknown || 1;
        const vulnPct = (vulnerable / total) * 360;
        const safePct = (safe / total) * 360;

        const pieChart = document.getElementById('pieChart');
        pieChart.style.background = `conic-gradient(
            #ef4444 0deg ${vulnPct}deg,
            #10b981 ${vulnPct}deg ${vulnPct + safePct}deg,
            #3b82f6 ${vulnPct + safePct}deg 360deg
        )`;
    },

    renderVulnTypes(vulnTypes) {
        const legend = document.getElementById('chartLegend');
        const colors = {
            'SQL Injection': '#ef4444',
            'XSS': '#f59e0b',
            'Command Injection': '#8b5cf6',
            'default': '#64748b'
        };

        legend.innerHTML = Object.entries(vulnTypes)
            .sort((a, b) => b[1] - a[1])
            .slice(0, 5)
            .map(([type, count]) => `
                <div class="legend-item">
                    <div class="legend-color" style="background: ${colors[type] || colors.default}"></div>
                    <span>${type}: ${count}</span>
                </div>
            `).join('') || '<span class="text-secondary">暂无数据</span>';
    },

    renderRecentList(items) {
        const list = document.getElementById('recentList');

        if (items.length === 0) {
            list.innerHTML = '<p class="loading">暂无检测记录</p>';
            return;
        }

        list.innerHTML = items.map(item => `
            <div class="recent-item" onclick="app.showDetail(${item.id})">
                <div class="recent-info">
                    <span class="recent-icon">${Utils.getVerdictIcon(item.verdict)}</span>
                    <div>
                        <div class="recent-name">${item.fileName || '未命名文件'}</div>
                        <div class="recent-time">${Utils.formatTime(item.detectTime)}</div>
                    </div>
                </div>
                <span class="verdict-badge ${item.verdict}">${Utils.getVerdictText(item.verdict)}</span>
            </div>
        `).join('');
    }
};
