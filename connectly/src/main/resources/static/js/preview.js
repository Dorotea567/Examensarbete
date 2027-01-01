// Visar namnlappen medan man redigerar: varje [data-show="fält"] följer fältet med samma namn.
const form = document.querySelector('.profile-form');
const fields = [...form.querySelectorAll('input:not([type=hidden]), textarea')];
const meter = document.querySelector('.meter span');
const meterText = document.querySelector('.meter-text');

function refresh() {
    document.querySelectorAll('[data-show]').forEach(target => {
        const value = form.elements[target.dataset.show].value.trim();
        if (target.tagName === 'IMG') {
            const ok = value.startsWith('https://');
            if (ok && target.src !== value) target.src = value;
            if (!ok) target.hidden = true;
            return;
        }
        const text = value || target.dataset.empty;
        if (target.textContent !== text) {
            target.textContent = text;
            target.classList.remove('pop');
            void target.offsetWidth;
            target.classList.add('pop');
        }
    });
    // Första bokstaven syns i cirkeln tills det finns en profilbild
    document.querySelectorAll('[data-first]').forEach(target =>
        target.textContent = form.elements[target.dataset.first].value.trim().charAt(0));
    const filled = fields.filter(field => field.value.trim()).length;
    const percent = Math.round(filled / fields.length * 100);
    meter.style.width = `${percent}%`;
    meterText.textContent = percent === 100 ? 'Allt är ifyllt. Snyggt!' : `${percent} % ifyllt`;
}

// Bilden visas först när den har laddats, så att en trasig länk inte syns
document.querySelectorAll('img[data-show]').forEach(photo => {
    photo.addEventListener('load', () => photo.hidden = false);
    photo.addEventListener('error', () => photo.hidden = true);
});

form.addEventListener('input', refresh);
refresh();
