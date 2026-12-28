// Namnlappen på startsidan hänger i ett band och svänger som en pendel.
const lanyard = document.querySelector('.lanyard');
const badge = lanyard.querySelector('.badge');
const nameBox = badge.querySelector('.badge-name');
const label = badge.querySelector('.mine-label');
const calm = matchMedia('(prefers-reduced-motion: reduce)').matches;

let angle = calm ? 0 : 0.5;    // lutning i radianer
let speed = 0;
let drop = calm ? 0 : -520;    // hur långt upp (minus) eller ner lappen är från viloläget
let dropSpeed = 0;
let dragging = false;
let running = false;

function draw() {
    lanyard.style.transform = `translateY(${drop}px) rotate(${angle}rad)`;
}

// Ett steg i fysiken: en kraft drar mot mitten och lite broms gör att den lugnar sig
function step() {
    speed = (speed - Math.sin(angle) * 0.012) * 0.985;
    angle += speed;
    dropSpeed = (dropSpeed - drop * 0.02) * 0.86;
    drop += dropSpeed;
}

// Körs varje gång skärmen ritas om. Alltid 60 steg per sekund, så att det går lika fort på alla skärmar
let last = 0;
function frame(time) {
    let steps = Math.min(5, Math.round((time - last) / (1000 / 60)));
    if (steps > 0) last = time;
    while (steps-- > 0 && !dragging) step();
    draw();
    const still = Math.abs(angle) + Math.abs(speed) * 10 < 0.002 && Math.abs(drop) < 0.3;
    running = dragging || !still;
    if (running) requestAnimationFrame(frame);
}

function start() {
    if (!running && !calm) {
        running = true;
        requestAnimationFrame(frame);
    }
}

// Dra i lappen: vinkeln räknas ut från bandets fäste till musen
let pivot;
badge.addEventListener('pointerdown', event => {
    if (calm) return;
    const parent = lanyard.offsetParent.getBoundingClientRect();
    pivot = { x: parent.left + lanyard.offsetLeft + lanyard.offsetWidth / 2, y: parent.top + lanyard.offsetTop, grab: event.clientY };
    dragging = true;
    speed = 0;
    badge.setPointerCapture(event.pointerId);
    start();
});
badge.addEventListener('pointermove', event => {
    if (!dragging) {
        speed += Math.max(-0.02, Math.min(0.02, -event.movementX * 0.0015));  // en lätt knuff
        start();
        return;
    }
    const wanted = Math.atan2(pivot.x - event.clientX, Math.max(60, event.clientY - pivot.y));
    speed = (wanted - angle) * 0.5;
    angle = wanted;
    drop = Math.max(-20, Math.min(60, (event.clientY - pivot.grab) * 0.4));
});
['pointerup', 'pointercancel'].forEach(type => badge.addEventListener(type, () => dragging = false));

// Skriver ett namn med handstil genom att starta om CSS-animationen .write
function write(name, company) {
    nameBox.classList.remove('write');
    void nameBox.offsetWidth;
    nameBox.textContent = name;
    nameBox.classList.add('write');
    badge.classList.toggle('company', company);
    label.textContent = company ? 'vi heter' : 'jag heter';
}

// Besökare som inte är inloggade ser två exempel innan lappen frågar "…du?"
const examples = (nameBox.dataset.names || '').split(',').filter(Boolean);
if (examples.length && !calm) {
    const question = nameBox.textContent;
    write(examples[0], false);
    setTimeout(() => write(examples[1], true), 2200);
    setTimeout(() => write(question, false), 4400);
}
if (!calm) draw();
start();
