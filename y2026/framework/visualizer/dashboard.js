(function () {
  "use strict";
  const catalog = window.CATALOG, days = document.getElementById("days"), filter = document.getElementById("day-filter");
  document.getElementById("input-kind").textContent = catalog.kind;
  if (catalog.live) document.getElementById("dashboard-hint").textContent = "Choose an input and Run to record it. Existing recordings are reused for this server session; Run again refreshes them. Stop the IDE task to shut down.";
  for (const day of catalog.days) {
    const option = document.createElement("option");
    option.value = day.day; option.textContent = `Day ${day.day}`; filter.append(option);
    const card = document.createElement("article"); card.className = "day-card"; card.dataset.day = day.day;
    const number = document.createElement("span"); number.className = "day-number"; number.textContent = `DAY ${String(day.day).padStart(2, "0")}`;
    const heading = document.createElement("h2"); heading.textContent = day.name;
    const description = document.createElement("p"); description.textContent = day.description;
    const links = document.createElement("nav"); links.setAttribute("aria-label", `Day ${day.day} parts`);
    for (const part of day.parts) {
      if (!part.inputs.length) {
        const unavailable = document.createElement("p"); unavailable.className = "hint";
        unavailable.textContent = `Part ${part.part}: no inputs for this filter.`;
        links.append(unavailable); continue;
      }
      const group = document.createElement("div"); group.className = "part-input";
      const label = document.createElement("label"); label.textContent = `Part ${part.part} input`;
      const select = document.createElement("select"); select.setAttribute("aria-label", `Day ${day.day}, part ${part.part} input`);
      for (const input of part.inputs) {
        const option = document.createElement("option"); option.value = input.href; option.textContent = input.name; select.append(option);
      }
      const link = document.createElement("a");
      link.href = select.value;
      select.onchange = () => { link.href = select.value; };
      link.textContent = `Part ${part.part} →`; link.setAttribute("aria-label", `Day ${day.day}, part ${part.part}`);
      label.append(select); group.append(label, link); links.append(group);
      if (catalog.live) {
        link.textContent = "Run";
        const refresh = document.createElement("button"); refresh.textContent = "Run again";
        const status = document.createElement("p"); status.className = "hint"; status.setAttribute("role", "status");
        async function run(force) {
          const selected = select.value.split('/')[0];
          link.setAttribute("aria-disabled", "true"); refresh.disabled = true; select.disabled = true;
          status.textContent = "Recording selected input…";
          try {
            const response = await fetch(`/api/run/${selected}${force ? '?refresh=true' : ''}`, {
              method: "POST", headers: { "X-Visualization-Token": catalog.token },
            });
            if (!response.ok) throw new Error(await response.text());
            const result = await response.json();
            status.textContent = result.cached ? "Opening cached recording…" : "Recording complete.";
            window.location.href = result.href;
          } catch (error) { status.textContent = `${error.message} Is the IDE dashboard task still running?`; }
          finally { link.removeAttribute("aria-disabled"); refresh.disabled = false; select.disabled = false; }
        }
        link.onclick = event => { event.preventDefault(); if (!select.disabled) return run(false); };
        refresh.onclick = () => run(true);
        group.append(refresh, status);
      }
    }
    card.append(number, heading, description, links); days.append(card);
  }
  filter.onchange = () => {
    for (const card of days.children) card.hidden = filter.value !== "all" && card.dataset.day !== filter.value;
  };
})();
