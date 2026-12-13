/* Load after player.js in an exported page to exercise real browser controls. */
(function () {
  const $ = id => document.getElementById(id);
  function check(condition, message) { if (!condition) throw new Error(message); }
  try {
    check($("counter").textContent.startsWith("1 /"), "Initial graph not shown");
    $("next").click(); check($("seek").value === "2", "Step forward failed");
    $("back").click(); check($("seek").value === "1", "Step backward failed");
    $("seek").value = $("seek").max;
    $("seek").dispatchEvent(new Event("input"));
    check(/^(matched|winner|complete|evaluation-outcome|smt-values):/.test($("status").textContent), "Final state not reachable");
    if (["dependencies", "smt-problem"].includes(document.body.dataset.renderer)) {
      check(!$("dependency-tools").hidden, "Dependency inspection missing");
      const outcome = window.TRACE.events.find(e => e.type === "evaluation-outcome");
      if (outcome && !outcome.data.success) check(!$("diagnostic-outcome").hidden, "Failed diagnostic banner missing");
      $("focus-neighbours").checked = false; $("focus-neighbours").dispatchEvent(new Event("change"));
      $("focus-neighbours").checked = true; $("focus-neighbours").dispatchEvent(new Event("change"));
      $("focus-label").value = "UNKNOWN_SYNTHETIC_LABEL"; $("focus-label").dispatchEvent(new Event("change"));
      check($("dependency-info").textContent.includes("No recorded label"), "Unknown focus feedback missing");
      $("focus-label").value = window.TRACE.events[0].data.target; $("focus-label").dispatchEvent(new Event("change"));
      if (document.body.dataset.renderer === "smt-problem") {
        check($("detail2").textContent.includes("not a uniqueness proof"), "Model-value qualification missing");
        check($("dependency-info").textContent.includes("(="), "Asserted equations missing");
        $("seek").value = "1"; $("seek").dispatchEvent(new Event("input"));
        check(!$("dependency-info").textContent.includes("(="), "Future equations leaked into early playback");
      }
    }
    if (window.REPLAY_NAV) {
      check(!$("dashboard").hidden && $("dashboard").getAttribute("href") === "../index.html", "Dashboard navigation missing");
    }
    $("restart").click(); check($("seek").value === "0", "Restart failed");
    $("speed").value = "30"; $("play").click();
    check($("play").textContent === "Pause", "Play did not start");
    window.replayFrame(0); window.replayFrame(40);
    $("play").click();
    check($("play").textContent === "Play", "Pause did not stop");
    const paused = $("seek").value;
    check(Number(paused) > 0, "Playback did not advance");
    window.replayFrame(300);
    check($("seek").value === paused, "Paused playback advanced");
    $("seek").value = $("seek").max; $("seek").dispatchEvent(new Event("input"));
    $("fit").click();
    const canvas = $("scene");
    const withLabels = canvas.toDataURL();
    $("labels").checked = false; $("labels").dispatchEvent(new Event("change"));
    check(canvas.toDataURL() !== withLabels, "Label toggle did not redraw");
    $("labels").checked = true; $("labels").dispatchEvent(new Event("change"));
    const beforeZoom = canvas.toDataURL();
    canvas.dispatchEvent(new WheelEvent("wheel", { deltaY: -200, clientX: 400, clientY: 400, cancelable: true }));
    check(canvas.toDataURL() !== beforeZoom, "Zoom did not redraw");
    const beforePan = canvas.toDataURL();
    const capture = canvas.setPointerCapture;
    canvas.setPointerCapture = () => {};
    canvas.onpointerdown({ clientX: 100, clientY: 100, pointerId: 1 });
    canvas.onpointermove({ clientX: 140, clientY: 150 });
    canvas.onpointerup(); canvas.setPointerCapture = capture;
    check(canvas.toDataURL() !== beforePan, "Pan did not redraw");
    $("fit").click();
    document.body.dataset.smoke = "passed";
  } catch (error) { document.body.dataset.smoke = error.message; }
})();
