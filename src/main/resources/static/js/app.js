(function () {
    'use strict';

    window.setTimeout(function () {
        var notices = document.querySelectorAll('.notice-ok');
        Array.prototype.forEach.call(notices, function (notice) {
            notice.style.transition = 'opacity .4s ease';
            notice.style.opacity = '0';
            window.setTimeout(function () {
                if (notice.parentNode) {
                    notice.parentNode.removeChild(notice);
                }
            }, 400);
        });
    }, 8000);

    Array.prototype.forEach.call(document.querySelectorAll('form'), function (form) {
        form.addEventListener('submit', function () {
            var button = form.querySelector('button[type="submit"]');
            if (button) {
                window.setTimeout(function () {
                    button.disabled = true;
                }, 0);
            }
        });
    });
})();
