// Bildspelet på startsidan, som ett inlägg med flera bilder på Instagram.
const track = document.querySelector('.slide-track');
const slides = [...track.children];
const dots = document.querySelector('.slide-dots');
const count = document.querySelector('.slide-count');
const caption = document.querySelector('.slide-caption');
const prev = document.querySelector('.slide-prev');
const next = document.querySelector('.slide-next');
let current = -1;

// En prick per bild, så att antalet alltid stämmer
slides.forEach(() => dots.append(document.createElement('i')));

function goTo(index) {
    const calm = matchMedia('(prefers-reduced-motion: reduce)').matches;
    track.scrollTo({ left: index * track.clientWidth, behavior: calm ? 'auto' : 'smooth' });
}

// Räknar ut vilken bild som syns och uppdaterar prickar, räknare, text och pilar
function update() {
    const index = Math.round(track.scrollLeft / track.clientWidth);
    if (index === current) return;
    current = index;
    [...dots.children].forEach((dot, i) => dot.classList.toggle('on', i === index));
    count.textContent = `${index + 1}/${slides.length}`;
    caption.textContent = slides[index].querySelector('figcaption').textContent;
    prev.hidden = index === 0;
    next.hidden = index === slides.length - 1;
}

prev.addEventListener('click', () => goTo(current - 1));
next.addEventListener('click', () => goTo(current + 1));
track.addEventListener('scroll', update);
update();
