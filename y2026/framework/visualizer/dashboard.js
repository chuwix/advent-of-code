(function () {
  "use strict";
  const catalog = window.CATALOG, days = document.getElementById("days"), filter = document.getElementById("day-filter");
  document.getElementById("input-kind").textContent = catalog.kind;
  for (const day of catalog.days) {
    const option = document.createElement("option");
    option.value = day.day; option.textContent = `Day ${day.day}`; filter.append(option);
    const card = document.createElement("article"); card.className = "day-card"; card.dataset.day = day.day;
    const number = document.createElement("span"); number.className = "day-number"; number.textContent = `DAY ${String(day.day).padStart(2, "0")}`;
    const heading = document.createElement("h2"); heading.textContent = day.name;
    const description = document.createElement("p"); description.textContent = day.description;
    const links = document.createElement("nav"); links.setAttribute("aria-label", `Day ${day.day} parts`);
    for (const part of day.parts) {
      const link = document.createElement("a"); link.href = part.href;
      link.textContent = `Part ${part.part} →`; link.setAttribute("aria-label", `Day ${day.day}, part ${part.part}`); links.append(link);
    }
    card.append(number, heading, description, links); days.append(card);
  }
  filter.onchange = () => {
    for (const card of days.children) card.hidden = filter.value !== "all" && card.dataset.day !== filter.value;
  };
})();
