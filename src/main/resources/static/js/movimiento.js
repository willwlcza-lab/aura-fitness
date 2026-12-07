// Las tarjetas permanecen visibles si JavaScript o las animaciones están desactivados.
if ('IntersectionObserver' in window && !matchMedia('(prefers-reduced-motion: reduce)').matches) {
    const entrada = new IntersectionObserver(entries => {
        entries.filter(entry => entry.isIntersecting).forEach((entry, index) => {
            entry.target.style.setProperty('--demora', Math.min(index, 3) * 45 + 'ms');
            entry.target.classList.add('en-vista');
            entrada.unobserve(entry.target);
        });
    }, {threshold: 0.08});
    document.querySelectorAll('.card, .table-responsive, .section-title, .access-image, details').forEach(element => entrada.observe(element));
}
