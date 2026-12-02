(function () {
    'use strict';

    var status = document.querySelector('.confirmation-status');
    if (!status) {
        return;
    }

    var ref = status.getAttribute('data-ref');
    var current = status.getAttribute('data-status');
    if (!ref || current !== 'PENDING') {
        return;
    }

    var attempts = 0;
    var maxAttempts = 75;

    function poll() {
        attempts += 1;
        if (attempts > maxAttempts) {
            return;
        }
        fetch('/api/bookings/' + encodeURIComponent(ref) + '/status', {
            headers: { 'Accept': 'application/json' },
            credentials: 'same-origin'
        }).then(function (response) {
            if (!response.ok) {
                throw new Error('status failed');
            }
            return response.json();
        }).then(function (data) {
            if (data.status && data.status !== 'PENDING') {
                window.location.reload();
                return;
            }
            window.setTimeout(poll, 4000);
        }).catch(function () {
            window.setTimeout(poll, 8000);
        });
    }

    window.setTimeout(poll, 3000);
})();
