// Namnlappen i 3D på profilsidorna: lutar mot musen, blänker och går att vända.
const motion = !matchMedia('(prefers-reduced-motion: reduce)').matches;

document.querySelectorAll('.badge-3d').forEach(card => {
    if (motion) {
        card.addEventListener('pointermove', event => {
            const box = card.getBoundingClientRect();
            const x = (event.clientX - box.left) / box.width;    // 0 = vänsterkanten, 1 = högerkanten
            const y = (event.clientY - box.top) / box.height;
            card.classList.add('live');
            card.style.setProperty('--ry', `${(x - 0.5) * 34}deg`);
            card.style.setProperty('--rx', `${(0.5 - y) * 26}deg`);
            card.style.setProperty('--mx', `${x * 100}%`);
            card.style.setProperty('--my', `${y * 100}%`);
        });
        card.addEventListener('pointerleave', () => {
            card.classList.remove('live');
            card.style.setProperty('--ry', '0deg');
            card.style.setProperty('--rx', '0deg');
        });
    }
    const button = card.querySelector('.flip-button');
    if (!button) return;
    const flip = () => button.setAttribute('aria-pressed', card.classList.toggle('flipped'));
    button.addEventListener('click', flip);
    card.querySelector('.badge-flip').addEventListener('click', flip);
});

function confetti() {
    const colors = ['#d3237a', '#ff8cc6', '#35509a', '#b9a5ff', '#ffffff'];
    for (let i = 0; i < 90; i++) {
        const bit = document.createElement('i');
        bit.className = 'confetti';
        bit.style.left = `${Math.random() * 100}vw`;
        bit.style.background = colors[i % colors.length];
        bit.style.setProperty('--t', `${1.8 + Math.random() * 1.8}s`);
        bit.style.setProperty('--d', `${Math.random() * 0.5}s`);
        bit.style.setProperty('--x', `${Math.random() * 240 - 120}px`);
        bit.style.setProperty('--r', `${Math.random() * 900}deg`);
        bit.addEventListener('animationend', () => bit.remove());
        document.body.append(bit);
    }
}

// Formuläret lämnar en lapp i sessionStorage. Finns den när profilen visas så är profilen nyss sparad.
// Kommer formuläret tillbaka med fel tas lappen bort, för då sparades inget.
if (document.querySelector('.profile-form')) sessionStorage.removeItem('saved');
document.querySelector('.profile-form')?.addEventListener('submit', () => sessionStorage.setItem('saved', 'yes'));
if (!document.querySelector('.profile-form') && sessionStorage.getItem('saved')) {
    sessionStorage.removeItem('saved');
    if (motion) confetti();
}
