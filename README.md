# Arise

> "You have been chosen, Hunter."

Solo Leveling, but the dungeon is your gym and the System is brutally honest about your push-up count.

Arise turns your real stats — height, weight, age, goals — into an RPG character sheet (STR, VIT, AGI, END, INT) and hands you daily quests to grind them up. Built natively for Android with Kotlin + Jetpack Compose. No ads, no subscriptions, no cloud — just you, the System, and a leaderboard of one.

---

## How it actually works

You start at **E-rank**. Weak, unranked, same as Jin-Woo on day one. The System calculates your starting stats from real data (BMI, activity level, age), then generates daily quests scaled to your goals — push-ups, runs, hydration, calorie discipline.

- **Complete quests → XP → level up.** Quests lock once checked — no farming.
- **Level up → 1 skill point.** Spend it raising whichever stat you want.
- **10-day streak → 5 bonus skill points.** Consistency pays.
- **Miss a full day → penalty.** All stats -1. The System doesn't do mercy.
- **Cross a stat threshold → rank up.** E → D → C → B → A → S.

It's not a checklist with a coat of paint. It's a System.

---

## Features

- 🗡️ **Hunter Registration** — onboarding that calculates your real starting stats
- ⚔️ **Daily Quest Log** — regenerates every day, scales as you grow stronger
- 📈 **Leveling & Ranks** — XP, levels, and live rank-up notifications
- 🔮 **Skill Point Allocation** — tap a point, confirm, watch your stats glow, invest
- 🔥 **Streaks** — consecutive full-completion days, with milestone bonuses
- ⚠️ **Penalties** — skip a day, lose stats, get yelled at by a red popup
- 🔔 **Smart Notifications** — only nudges you if quests are actually incomplete
- 🌌 **The Aesthetic** — dark purple/cyan theme, Orbitron font, Shadow Monarch splash, rotating quote-art loading screen

---

## Tech Stack

Kotlin · Jetpack Compose (Material 3) · MVVM · Room (local persistence) · WorkManager (notifications)

```
com.example.arise
├── model/          # User, Stats, Quest, Rank
├── logic/          # StatCalculator, QuestGenerator, LevelingSystem
├── data/           # Room entities, DAO, database
├── viewmodel/      # MainViewModel — the brain
├── notifications/  # Daily reminder scheduling
└── ui/             # Every screen, themed and glowing
```

Everything runs and stores 100% on-device. No backend, no API keys, no account.

---

## Setup

1. Clone it
2. Open in Android Studio
3. Sync Gradle
4. Run (Android 7.0 / API 24+)

---

## Roadmap

- [ ] AI-generated quests (Gemini)
- [ ] Health Connect — real step/sleep/workout data
- [ ] Activity calendar dashboard
- [ ] More glow, obviously

---

Inspired by *Solo Leveling* (나 혼자만 레벨업) by Chugong. Fan project, not affiliated with the original IP.

The System is watching. Don't disappoint it.
