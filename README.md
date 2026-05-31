# CircleUp 🇧🇩

A premium, localized party-game mobile platform designed for Bangladeshi gatherings, friend circles, and hostel addas. Built from the ground up using **Android Jetpack Compose**, adhering strictly to feature-first **Clean Architecture** patterns.

---

## ✨ Features

- **Immersive Neon Gradients & Theme**: A sleek, dark vertical ambient gradient UI with custom glowing card grids.
- **Mockup-Accurate Configuration Screen**: Overhauled match setup featuring flag controls, help info overlays, and a 2x2 grid dashboard (steppers for players count, steppers for game duration, and categories section).
- **Tap-to-Toggle 3D Flippable Cards**: suspenseful role-reveal cards that perform a 3D perspective rotation on tap to show words, and automatically advance to the next player once tapped back face-down.
- **Localized Bangladeshi Word Packs**: Offline-capable pools featuring daily regional humor:
  - *Food*: Fuchka vs Chotpoti, Biryani vs Tehari, Shami Kabab vs Tikka Kabab.
  - *Places*: Cox's Bazar vs Kuakata, Lalbagh Fort vs Ahsan Manzil, Sajek vs Bandarban.
  - *Daily Culture*: Lungi vs Gamcha, Rickshaw vs CNG, Tong er Cha vs Matir Bhanda.
  - *Pop Culture*: Shakib Al Hasan vs Tamim Iqbal, Hero Alom vs Zayed Khan.
- **Persistent Custom Words**: Form inside the section bottom sheet that lets you type and persist your own secret word pairs directly to Android's local SharedPreferences.
- **Minutes-Based Ticking Clock**: Ticking match timer formatted as `"MM:SS"` with scale-pulsing neon warning borders when the countdown gets below 10 seconds.
- **Firebase Remote Config Integrated**: Setup for maintenance blocking panels and minimum version update alerts, built with a secure offline developer-mode fallback in case configuration files are not present.

---

## 🛠️ Architecture & Tech Stack

CircleUp utilizes a feature-first **Clean Architecture** layout to keep code modular, testable, and robust.

```txt
app/src/main/java/com/example/compose_clean_architecture/
 ├── core/              # Global Utilities (State helpers, RemoteConfigManager)
 ├── data/              # Repositories & Data Source implementations (SharedPreferences)
 ├── domain/            # Pure Business logic contracts (Entities, Repository interfaces)
 ├── presentation/      # UI ViewModels, Voyager Screens, and Composables
 └── ui/theme/          # Custom Neon Palette (Colors, Typography, DarkTheme)
```

- **Framework**: Jetpack Compose (Declarative UI)
- **Navigation**: Voyager (Screen-based navigation & tab navigator)
- **Dependency Injection**: Koin (KSP Annotation-driven metadata binder)
- **Storage**: SharedPreferences & Gson (Local custom words persistence)
- **Backend Services**: Firebase Remote Config & Analytics

---

## 👥 Contributors

- **[towhaEL](https://github.com/towhaEL)** — Creator & Lead Android Engineer 🚀

