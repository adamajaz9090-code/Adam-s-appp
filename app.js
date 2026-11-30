const WORKOUTS = [
  { id: "w1", title: "Chest Power & Sculpt", muscle: "Chest", level: "Intermediate", mode: "Gym", mins: 35, cals: 290, summary: "Barbell Bench, Incline Dumbbell Press, Push-Ups" },
  { id: "w2", title: "Home Push Foundation", muscle: "Chest & Shoulders", level: "Beginner", mode: "Home", mins: 22, cals: 185, summary: "Push-Ups, Pike Push-Up, Diamond Push-Ups, Plank" },
  { id: "w3", title: "Back V-Taper Strength", muscle: "Back", level: "Intermediate", mode: "Gym", mins: 38, cals: 310, summary: "Pull-Ups, Barbell Row, Single-Arm Dumbbell Row" },
  { id: "w4", title: "Iron Lower Body", muscle: "Legs", level: "Advanced", mode: "Gym", mins: 45, cals: 410, summary: "Barbell Back Squat, Romanian Deadlift, Goblet Squat" },
  { id: "w5", title: "Core Stability & Shred", muscle: "Abs & Core", level: "Intermediate", mode: "Home", mins: 18, cals: 140, summary: "Forearm Plank, Bicycle Crunches, Leg Raises" },
  { id: "w6", title: "Full-Body Athletic Ignite", muscle: "Full Body", level: "Advanced", mode: "Gym", mins: 32, cals: 365, summary: "Dumbbell Thrusters, Kettlebell Swings, Burpees" }
];

const FOODS = [
  { name: "Grilled Chicken Breast (150g)", cals: 248, p: 46, c: 0, f: 5 },
  { name: "0% Greek Yogurt (200g)", cals: 118, p: 20, c: 7, f: 0 },
  { name: "Wild Atlantic Salmon (150g)", cals: 312, p: 34, c: 0, f: 19 },
  { name: "Rolled Oats & Berries", cals: 300, p: 9, c: 57, f: 4 },
  { name: "Whey Isolate Shake", cals: 120, p: 27, c: 2, f: 1 }
];

const state = JSON.parse(localStorage.getItem("fitpro_web_state") || "null") || {
  theme: "dark",
  steps: 0,
  caloriesBurned: 0,
  activeMinutes: 0,
  caloriesIntake: 0,
  protein: 0,
  carbs: 0,
  fat: 0,
  waterMl: 0,
  weightKg: 74.5,
  history: []
};

let filterLevel = "ALL";
let filterMode = "ALL";
let activeWorkout = null;
let workoutSeconds = 0;
let restSeconds = 0;
let tickerId = null;

function saveState() {
  localStorage.setItem("fitpro_web_state", JSON.stringify(state));
}

function applyTheme() {
  document.documentElement.setAttribute("data-theme", state.theme);
}

function formatTimer(sec) {
  const m = String(Math.floor(sec / 60)).padStart(2, "0");
  const s = String(sec % 60).padStart(2, "0");
  return `${m}:${s}`;
}

function renderStats() {
  document.getElementById("calBurnedVal").textContent = state.caloriesBurned;
  document.getElementById("activeMinsVal").textContent = `${state.activeMinutes}m`;
  document.getElementById("stepsVal").textContent = state.steps.toLocaleString();
  const weeklyDone = state.history.length;
  document.getElementById("weeklySummaryText").textContent = `${weeklyDone} of 4 workouts completed this week`;
  document.getElementById("weeklyProgressFill").style.width = `${Math.min(100, (weeklyDone / 4) * 100)}%`;

  document.getElementById("calsTotalVal").textContent = state.caloriesIntake;
  document.getElementById("proVal").textContent = `${state.protein}g`;
  document.getElementById("carbVal").textContent = `${state.carbs}g`;
  document.getElementById("fatVal").textContent = `${state.fat}g`;
  document.getElementById("waterVal").textContent = state.waterMl;
  document.getElementById("currentWeightVal").textContent = `${state.weightKg} kg`;

  const historyList = document.getElementById("historyList");
  historyList.innerHTML = state.history.length === 0
    ? '<p class="muted">No completed workouts yet.</p>'
    : state.history.map((item) => `
        <div class="metric-box">
          <strong>${item.title}</strong>
          <span class="muted">${item.mins} min • ${item.cals} kcal • ${item.date}</span>
        </div>
      `).join("");
}

function renderWorkouts() {
  const q = document.getElementById("workoutSearchInput").value.trim().toLowerCase();
  const list = document.getElementById("workoutList");
  const filtered = WORKOUTS.filter((w) => {
    const matchQ = !q || w.title.toLowerCase().includes(q) || w.muscle.toLowerCase().includes(q);
    const matchL = filterLevel === "ALL" || w.level === filterLevel;
    const matchM = filterMode === "ALL" || w.mode === filterMode;
    return matchQ && matchL && matchM;
  });

  list.innerHTML = filtered.map((w) => `
    <div class="card">
      <div class="row-between">
        <div>
          <span class="pill">${w.muscle} • ${w.level} • ${w.mode}</span>
          <h3>${w.title}</h3>
          <p class="muted">${w.summary}</p>
        </div>
        <button class="primary-btn compact" data-start-id="${w.id}" type="button">Start</button>
      </div>
    </div>
  `).join("");

  list.querySelectorAll("[data-start-id]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const found = WORKOUTS.find((item) => item.id === btn.dataset.startId);
      if (found) startWorkout(found);
    });
  });
}

function renderFoods() {
  const container = document.getElementById("foodList");
  container.innerHTML = FOODS.map((f, idx) => `
    <div class="metric-box row-between">
      <div>
        <strong>${f.name}</strong>
        <span class="muted">${f.cals} kcal • P ${f.p}g / C ${f.c}g / F ${f.f}g</span>
      </div>
      <button class="secondary-btn" data-food-idx="${idx}" type="button">+ Log</button>
    </div>
  `).join("");

  container.querySelectorAll("[data-food-idx]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const f = FOODS[Number(btn.dataset.foodIdx)];
      state.caloriesIntake += f.cals;
      state.protein += f.p;
      state.carbs += f.c;
      state.fat += f.f;
      saveState();
      renderStats();
    });
  });
}

function switchTab(tabName) {
  document.querySelectorAll(".tab-panel").forEach((p) => p.classList.remove("active"));
  document.querySelectorAll(".nav-btn").forEach((b) => b.classList.remove("active"));
  document.getElementById(`panel-${tabName}`).classList.add("active");
  document.querySelector(`.nav-btn[data-tab="${tabName}"]`).classList.add("active");
}

function startWorkout(workout) {
  activeWorkout = workout;
  workoutSeconds = 0;
  restSeconds = 0;
  document.getElementById("playerTitle").textContent = workout.title;
  document.getElementById("playerExerciseName").textContent = workout.summary;
  document.getElementById("activePlayerCard").classList.remove("hidden");
  switchTab("workouts");

  if (tickerId) clearInterval(tickerId);
  tickerId = setInterval(() => {
    workoutSeconds++;
    document.getElementById("workoutTimerDisplay").textContent = formatTimer(workoutSeconds);
    if (restSeconds > 0) {
      restSeconds--;
      document.getElementById("restTimerDisplay").textContent = restSeconds > 0 ? `${restSeconds}s` : "Ready";
    }
  }, 1000);
}

function appendCoachReply(promptText) {
  const feed = document.getElementById("chatFeed");
  const userDiv = document.createElement("div");
  userDiv.className = "chat-bubble user";
  userDiv.textContent = promptText;
  feed.appendChild(userDiv);

  const lower = promptText.toLowerCase();
  let reply = "[Sample Offline Coach] Prioritize compound lifts first, rest 60-90s between sets, and aim for 2,500ml water daily.";
  if (lower.includes("squat")) {
    reply = "[Sample Offline Coach] Barbell Squat Cue: Brace 360° around your core, sit hips back and down to parallel, keep knees tracking over toes, and drive evenly through mid-foot.";
  } else if (lower.includes("recovery") || lower.includes("rest")) {
    reply = "[Sample Offline Coach] Take an active recovery day with 8,000 easy steps, hip mobility, and full protein intake if soreness exceeds 6/10.";
  } else if (lower.includes("recommend")) {
    reply = `[Sample Offline Coach] Try ${WORKOUTS[0].title} (${WORKOUTS[0].mins} min) today followed by 10 minutes of core stability.`;
  }

  const botDiv = document.createElement("div");
  botDiv.className = "chat-bubble bot";
  botDiv.textContent = reply;
  feed.appendChild(botDiv);
  feed.scrollTop = feed.scrollHeight;
}

document.addEventListener("DOMContentLoaded", () => {
  applyTheme();
  renderStats();
  renderWorkouts();
  renderFoods();

  document.getElementById("themeToggleBtn").addEventListener("click", () => {
    state.theme = state.theme === "dark" ? "light" : "dark";
    saveState();
    applyTheme();
  });

  document.querySelectorAll(".nav-btn").forEach((btn) => {
    btn.addEventListener("click", () => switchTab(btn.dataset.tab));
  });

  document.getElementById("quickStartBtn").addEventListener("click", () => startWorkout(WORKOUTS[0]));

  document.querySelectorAll("[data-add-steps]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const add = Number(btn.dataset.addSteps);
      state.steps += add;
      state.caloriesBurned += Math.round(add * 0.04);
      saveState();
      renderStats();
    });
  });

  document.getElementById("workoutSearchInput").addEventListener("input", renderWorkouts);

  document.querySelectorAll("#levelChips .chip").forEach((chip) => {
    chip.addEventListener("click", () => {
      document.querySelectorAll("#levelChips .chip").forEach((c) => c.classList.remove("active"));
      chip.classList.add("active");
      filterLevel = chip.dataset.level;
      renderWorkouts();
    });
  });

  document.querySelectorAll("#modeChips .chip").forEach((chip) => {
    chip.addEventListener("click", () => {
      document.querySelectorAll("#modeChips .chip").forEach((c) => c.classList.remove("active"));
      chip.classList.add("active");
      filterMode = chip.dataset.mode;
      renderWorkouts();
    });
  });

  document.getElementById("startRestBtn").addEventListener("click", () => {
    restSeconds = 60;
    document.getElementById("restTimerDisplay").textContent = "60s";
  });

  document.getElementById("skipRestBtn").addEventListener("click", () => {
    restSeconds = 0;
    document.getElementById("restTimerDisplay").textContent = "Ready";
  });

  document.getElementById("completeWorkoutBtn").addEventListener("click", () => {
    if (!activeWorkout) return;
    clearInterval(tickerId);
    const mins = Math.max(1, Math.round(workoutSeconds / 60));
    const cals = Math.max(45, Math.round(mins * 9));
    state.activeMinutes += mins;
    state.caloriesBurned += cals;
    state.history.unshift({
      title: activeWorkout.title,
      mins,
      cals,
      date: new Date().toLocaleDateString()
    });
    activeWorkout = null;
    document.getElementById("activePlayerCard").classList.add("hidden");
    saveState();
    renderStats();
  });

  document.getElementById("cancelWorkoutBtn").addEventListener("click", () => {
    clearInterval(tickerId);
    activeWorkout = null;
    document.getElementById("activePlayerCard").classList.add("hidden");
  });

  document.getElementById("coachForm").addEventListener("submit", (e) => {
    e.preventDefault();
    const input = document.getElementById("coachInput");
    if (!input.value.trim()) return;
    appendCoachReply(input.value.trim());
    input.value = "";
  });

  document.querySelectorAll(".quick-prompt").forEach((chip) => {
    chip.addEventListener("click", () => appendCoachReply(chip.textContent));
  });

  document.querySelectorAll("[data-water]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.waterMl += Number(btn.dataset.water);
      saveState();
      renderStats();
    });
  });

  document.getElementById("weightForm").addEventListener("submit", (e) => {
    e.preventDefault();
    const val = parseFloat(document.getElementById("weightInput").value);
    if (!Number.isNaN(val) && val > 0) {
      state.weightKg = val;
      saveState();
      renderStats();
      document.getElementById("weightInput").value = "";
    }
  });
});
