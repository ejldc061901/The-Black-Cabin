(function () {
    'use strict';

    var dialog = document.getElementById('lightbox');
    if (!dialog || typeof dialog.showModal !== 'function') {
        return;
    }

    var cards = Array.prototype.slice.call(document.querySelectorAll('[data-lightbox]'));
    var image = document.getElementById('lightbox-image');
    var title = document.getElementById('lightbox-title');
    var current = 0;

    function show(index) {
        if (!cards.length) {
            return;
        }
        current = (index + cards.length) % cards.length;
        var card = cards[current];
        image.src = card.getAttribute('data-src');
        image.alt = card.getAttribute('data-title') || '';
        title.textContent = card.getAttribute('data-title') || 'Photo';
    }

    cards.forEach(function (card, index) {
        card.addEventListener('click', function () {
            show(index);
            dialog.showModal();
        });
    });

    document.getElementById('lightbox-close').addEventListener('click', function () {
        dialog.close();
    });
    document.getElementById('lightbox-prev').addEventListener('click', function () {
        show(current - 1);
    });
    document.getElementById('lightbox-next').addEventListener('click', function () {
        show(current + 1);
    });

    dialog.addEventListener('click', function (event) {
        if (event.target === dialog) {
            dialog.close();
        }
    });
    dialog.addEventListener('keydown', function (event) {
        if (event.key === 'ArrowLeft') {
            show(current - 1);
        } else if (event.key === 'ArrowRight') {
            show(current + 1);
        }
    });
})();
