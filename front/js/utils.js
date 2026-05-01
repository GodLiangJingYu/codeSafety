const Utils = {
    getVerdictIcon(verdict) {
        switch (verdict) {
            case 'vulnerable': return '⚠️';
            case 'safe': return '✅';
            default: return '❓';
        }
    },

    getVerdictText(verdict) {
        switch (verdict) {
            case 'vulnerable': return '存在漏洞';
            case 'safe': return '安全';
            default: return '未知';
        }
    },

    formatTime(timeStr) {
        if (!timeStr) return '-';
        const date = new Date(timeStr);
        return date.toLocaleString('zh-CN');
    },

    escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    },

    showToast(message, type = 'info') {
        const container = document.getElementById('toastContainer');
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        toast.innerHTML = `
            <span>${type === 'success' ? '✅' : type === 'error' ? '❌' : 'ℹ️'}</span>
            <span>${message}</span>
        `;
        container.appendChild(toast);

        setTimeout(() => {
            toast.style.animation = 'fadeOut 0.3s ease';
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    }
};
