(function () {
  try {
    const check = (condition, message) => { if (!condition) throw new Error(message); };
    const cards = [...document.querySelectorAll('.day-card')];
    check(cards.length === CATALOG.days.length, 'Missing registered days');
    const links = [...document.querySelectorAll('.day-card a')];
    check(links.length === CATALOG.days.flatMap(day => day.parts).filter(part => part.inputs.length).length, 'Missing available parts');
    for (const day of CATALOG.days) for (const part of day.parts) {
      const select = document.querySelector(`select[aria-label="Day ${day.day}, part ${part.part} input"]`);
      const link = document.querySelector(`a[aria-label="Day ${day.day}, part ${part.part}"]`);
      if (!part.inputs.length) { check(!select && !link, 'Unavailable input must not link to a replay'); continue; }
      check(select.options.length === part.inputs.length, 'Missing input choice');
      for (const input of part.inputs) {
        select.value = input.href; select.dispatchEvent(new Event('change'));
        check(link.getAttribute('href') === input.href, 'Input selection did not update replay');
      }
      select.selectedIndex = 0; select.dispatchEvent(new Event('change'));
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
