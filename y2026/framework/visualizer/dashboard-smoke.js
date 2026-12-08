(function () {
  try {
    const check = (condition, message) => { if (!condition) throw new Error(message); };
    const cards = [...document.querySelectorAll('.day-card')];
    check(cards.length === 2, 'Expected two registered days');
    const links = [...document.querySelectorAll('.day-card a')];
    check(links.length === 4, 'Expected both parts of each day');
    for (const day of CATALOG.days) for (const part of day.parts) {
      check(links.some(a => a.getAttribute('href') === part.href), 'Missing replay link');
    }
    const filter = document.getElementById('day-filter');
    for (const day of CATALOG.days) {
      filter.value = String(day.day); filter.dispatchEvent(new Event('change'));
      check(cards.filter(c => !c.hidden).length === 1, 'Day filter failed');
      check(cards.find(c => !c.hidden).dataset.day === String(day.day), 'Wrong day visible');
    }
    filter.value = 'all'; filter.dispatchEvent(new Event('change'));
    check(cards.every(c => !c.hidden), 'All days filter failed');
    document.body.dataset.smoke = 'passed';
  } catch (error) { document.body.dataset.smoke = error.message; }
})();
