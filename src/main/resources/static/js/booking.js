(function () {
    'use strict';

    var checkIn = document.getElementById('checkIn');
    var checkOut = document.getElementById('checkOut');
    var guests = document.getElementById('guests');
    var list = document.getElementById('quote-list');
    var availability = document.getElementById('availability');
    var submitTotal = document.getElementById('submit-total');

    if (!checkIn || !checkOut || !list) {
        return;
    }

    var baseRate = parseFloat(list.getAttribute('data-base-rate') || '0');
    var money = new Intl.NumberFormat('en-PH', {
        style: 'currency',
        currency: 'PHP',
        maximumFractionDigits: 0
    });

    function setText(id, value) {
        var el = document.getElementById(id);
        if (el) {
            el.textContent = value;
        }
    }

    function nextDay(iso) {
        var parts = iso.split('-');
        var date = new Date(Date.UTC(+parts[0], +parts[1] - 1, +parts[2]));
        date.setUTCDate(date.getUTCDate() + 1);
        return date.toISOString().slice(0, 10);
    }

    function setAvailability(ok, text) {
        if (!availability) {
            return;
        }
        availability.classList.toggle('ok', ok);
        availability.classList.toggle('bad', !ok);
        availability.textContent = text;
    }

    function refresh() {
        if (!checkIn.value || !checkOut.value) {
            return;
        }
        if (checkOut.value <= checkIn.value) {
            setAvailability(false, 'Check-out must be after check-in.');
            return;
        }
        var params = new URLSearchParams({
            checkIn: checkIn.value,
            checkOut: checkOut.value,
            guests: guests ? guests.value : '1'
        });
        fetch('/quote?' + params.toString(), {
            headers: { 'Accept': 'application/json' },
            credentials: 'same-origin'
        }).then(function (response) {
            if (!response.ok) {
                throw new Error('quote failed');
            }
            return response.json();
        }).then(function (quote) {
            setText('q-rate-label', money.format(baseRate) + ' x ' + quote.nights + ' night(s)');
            setText('q-subtotal', money.format(quote.subtotal));
            setText('q-cleaning', money.format(quote.cleaning));
            setText('q-service', money.format(quote.service));
            setText('q-total', money.format(quote.total));
            if (submitTotal) {
                submitTotal.textContent = 'Reserve - ' + money.format(quote.total);
            }
            if (quote.available) {
                setAvailability(true, 'Available for ' + quote.nights + ' night(s)');
            } else {
                setAvailability(false, quote.reason || 'Some nights are taken.');
            }
        }).catch(function () {
            setAvailability(false, 'Could not check availability. Please try again.');
        });
    }

    checkIn.addEventListener('change', function () {
        checkOut.min = nextDay(checkIn.value);
        if (!checkOut.value || checkOut.value <= checkIn.value) {
            checkOut.value = nextDay(checkIn.value);
        }
        refresh();
    });
    checkOut.addEventListener('change', refresh);
    if (guests) {
        guests.addEventListener('change', refresh);
    }
})();
