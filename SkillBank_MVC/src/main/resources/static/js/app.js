// Vanilla JavaScript only. Spring MVC / Thymeleaf performs server-side rendering.
document.querySelectorAll('.demo-btn').forEach(button => button.addEventListener('click', () => {
    document.getElementById('email').value = button.dataset.email;
    document.getElementById('password').value = button.dataset.password;
    document.getElementById('email').focus();
}));
const menuToggle = document.getElementById('menuToggle');
const sidebar = document.getElementById('sidebar');
const overlay = document.getElementById('mobileOverlay');
if (menuToggle && sidebar && overlay) {
    const setOpen = open => { sidebar.classList.toggle('open', open); overlay.classList.toggle('open', open); menuToggle.setAttribute('aria-expanded', String(open)); };
    menuToggle.addEventListener('click', () => setOpen(!sidebar.classList.contains('open')));
    overlay.addEventListener('click', () => setOpen(false));
    document.addEventListener('keydown', event => { if (event.key === 'Escape') setOpen(false); });
}
const summary = document.getElementById('creditSummary'), duration = document.getElementById('duration');
if (summary && duration) {
    const update = () => {
        const balance = Number(summary.dataset.balance), minutes = Number(duration.value);
        document.getElementById('reserved').textContent = minutes;
        document.getElementById('remaining').textContent = balance - minutes;
        document.getElementById('creditWarning').classList.toggle('d-none', balance >= minutes);
        document.getElementById('bookSubmit').disabled = balance < minutes;
    };
    duration.addEventListener('change', update);
    update();
}
const chat = document.querySelector('.chat-list');
if (chat) chat.scrollTop = chat.scrollHeight;
