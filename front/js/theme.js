const THEME_KEY = 'vdp_theme';

function initTheme() {
    // Check localStorage or system preference
    const savedTheme = localStorage.getItem(THEME_KEY);
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
    
    if (savedTheme === 'dark' || (!savedTheme && prefersDark)) {
        document.body.classList.add('dark-mode');
    } else {
        document.body.classList.remove('dark-mode');
    }
    
    updateToggleButton();
}

function toggleTheme() {
    const isDark = document.body.classList.toggle('dark-mode');
    localStorage.setItem(THEME_KEY, isDark ? 'dark' : 'light');
    updateToggleButton();
}

function updateToggleButton() {
    const btn = document.getElementById('theme-toggle');
    if (!btn) return;
    
    const isDark = document.body.classList.contains('dark-mode');
    // We can update the icon or text inside the button
    btn.innerHTML = isDark ? '<span class="nav-icon">☀️</span><span>浅色模式</span>' : '<span class="nav-icon">🌙</span><span>深色模式</span>';
}

// Initialize on load
document.addEventListener('DOMContentLoaded', () => {
    initTheme();
    
    const btn = document.getElementById('theme-toggle');
    if (btn) {
        btn.addEventListener('click', (e) => {
            e.preventDefault(); // In case it's an a tag
            toggleTheme();
        });
    }
});
