(function () {
  var BASE = '/images/cabin/';
  var P = [
    ['Exterior','01-exterior/01_a-frame-dusk-lit.jpg','The A-Frame at Dusk','Warm light glowing through the glass as the forest settles in.'],
    ['Exterior','01-exterior/02_a-frame-facade-dusk.jpg','Glass Facade','Floor-to-peak windows that light up the whole cabin at night.'],
    ['Exterior','01-exterior/03_a-frame-daytime-trees.jpg','Hidden in the Trees','The cabin stands quietly among the pines and leaves.'],
    ['Exterior','01-exterior/04_a-frame-balcony-daytime.jpg','Balcony Level','The A-frame and its balcony, wrapped in greenery.'],
    ['Exterior','01-exterior/05_terrace-chairs-1.jpg','Front Terrace','Two camp chairs by the door for slow mornings.'],
    ['Exterior','01-exterior/06_terrace-chairs-2.jpg','Terrace and Trees','Sit outside and watch the weather roll in.'],
    ['Views','02-views/07_balcony-pine-view.jpg','Balcony View','Pine branches, green hills, and misty mountains beyond.'],
    ['Interior','03-living-kitchen-dining/08_entrance-welcome-mat.jpg','Welcome In','Leave your worries and shoes at the door.'],
    ['Interior','03-living-kitchen-dining/09_kitchen-wide.jpg','Kitchen and Dining','A compact kitchen with patterned tiles and hanging plants.'],
    ['Interior','03-living-kitchen-dining/10_a-frame-interior-loft-view.jpg','Under the A-Frame','High beams, the stairs, and the loft above the kitchen.'],
    ['Interior','03-living-kitchen-dining/11_sofa-lounge.jpg','Lounge Corner','A sofa bed and a soft chair for lazy afternoons.'],
    ['Interior','03-living-kitchen-dining/12_dining-table.jpg','Dining Nook','A wooden table and bench under the hanging garden.'],
    ['Bedroom','04-bedroom/13_loft-bedroom.jpg','Loft Bedroom','A quiet sleeping nook framed by the A-frame beams.'],
    ['Details','05-details/14_ceiling-plant-trellis-1.jpg','Hanging Garden','A wooden trellis of ferns and vines above the kitchen.'],
    ['Details','05-details/15_ceiling-plant-trellis-2.jpg','Trellis Close-Up','Greenery, pendant bulbs, and warm wood overhead.'],
    ['Details','05-details/16_sink-and-soap.jpg','Kitchen Sink','Black fixtures against a mix of patterned tiles.'],
    ['Details','05-details/17_mugs-and-snack-tray.jpg','Welcome Tray','Mugs, water, and snacks ready when you arrive.'],
    ['Details','06-solar/18_solar-panels.jpg','Solar Power','Rooftop panels that help power the cabin.']
  ];
  var grid = document.getElementById('galGrid'), filters = document.getElementById('galFilters');
  var lb = document.getElementById('galLb'), img = document.getElementById('galLbImg');
  if (!grid || !filters || !lb) return;
  var cur = 'All', idx = 0, cats = ['All'];
  P.forEach(function (p, i) {
    if (cats.indexOf(p[0]) < 0) cats.push(p[0]);
    var b = document.createElement('button');
    b.className = 'gal-card'; b.type = 'button'; b.setAttribute('data-cat', p[0]);
    b.innerHTML = '<div class="gal-shot"><img src="' + BASE + p[1] + '" alt="' + p[2] + '" loading="lazy"><span class="gal-badge">' + p[0] + '</span></div><div class="gal-info"><h2>' + p[2] + '</h2><p>' + p[3] + '</p></div>';
    b.addEventListener('click', function () { openLb(i); });
    grid.appendChild(b);
  });
  cats.forEach(function (c) {
    var b = document.createElement('button');
    b.type = 'button'; b.textContent = c; b.setAttribute('aria-pressed', String(c === 'All'));
    b.addEventListener('click', function () {
      cur = c;
      Array.prototype.forEach.call(filters.children, function (x) { x.setAttribute('aria-pressed', String(x === b)); });
      Array.prototype.forEach.call(grid.children, function (k) { k.hidden = !(c === 'All' || k.getAttribute('data-cat') === c); });
    });
    filters.appendChild(b);
  });
  function show(i) { idx = i; img.src = BASE + P[i][1]; img.alt = P[i][2]; document.getElementById('galLbTitle').textContent = P[i][2]; document.getElementById('galLbText').textContent = P[i][3]; }
  function list() { var o = []; P.forEach(function (p, i) { if (cur === 'All' || p[0] === cur) o.push(i); }); return o; }
  function openLb(i) { show(i); lb.classList.add('gal-open'); }
  function closeLb() { lb.classList.remove('gal-open'); }
  function step(d) { var l = list(); show(l[(l.indexOf(idx) + d + l.length) % l.length]); }
  document.getElementById('galClose').addEventListener('click', closeLb);
  document.getElementById('galPrev').addEventListener('click', function () { step(-1); });
  document.getElementById('galNext').addEventListener('click', function () { step(1); });
  lb.addEventListener('click', function (e) { if (e.target === lb) closeLb(); });
  document.addEventListener('keydown', function (e) {
    if (!lb.classList.contains('gal-open')) return;
    if (e.key === 'Escape') closeLb();
    if (e.key === 'ArrowLeft') step(-1);
    if (e.key === 'ArrowRight') step(1);
  });
})();