// Profilsidan: visa ett arbete i stort och dela länken till profilen.
const big = document.querySelector('.big-work');

document.querySelectorAll('.work').forEach(work => work.addEventListener('click', () => {
    const image = work.querySelector('img');
    big.querySelector('img').src = image.src;
    big.querySelector('img').alt = image.alt;
    big.showModal();
}));
big.addEventListener('click', () => big.close());

// Mobilen öppnar sin egen delningsmeny. På datorn kopieras länken i stället.
const share = document.querySelector('.share');
share.addEventListener('click', async () => {
    const url = new URL(share.dataset.path, location.href).href;
    const label = share.lastChild;
    try {
        if (navigator.share && matchMedia('(pointer: coarse)').matches) {
            await navigator.share({ url });
            return;
        }
        await navigator.clipboard.writeText(url);
        label.textContent = 'Kopierad!';
    } catch (error) {
        if (error.name !== 'AbortError') label.textContent = 'Gick inte';
    }
    setTimeout(() => label.textContent = 'Dela', 2000);
});
