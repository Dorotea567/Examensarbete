// Bildspelet på startsidan: pilarna flyttar ett steg och går runt vid slutet.
const track = document.querySelector('.slide-track');

function move(step) {
    const count = track.children.length;
    const current = Math.round(track.scrollLeft / track.clientWidth);
    const next = (current + step + count) % count;
    const calm = matchMedia('(prefers-reduced-motion: reduce)').matches;
    track.scrollTo({ left: next * track.clientWidth, behavior: calm ? 'auto' : 'smooth' });
}

document.querySelectorAll('[data-step]').forEach(button =>
    button.addEventListener('click', () => move(Number(button.dataset.step))));
