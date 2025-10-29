# Paperlite

Paperlite is a **minimal document and note-taking app** built for simplicity, speed, and focus.  
It allows you to create and organize notes using flexible content blocks — all stored locally with full offline support.

<img width="200" height="600" alt="image" src="https://github.com/user-attachments/assets/47875052-7945-4c51-8638-3f0617596817" />
<img width="200" height="600" alt="image" src="https://github.com/user-attachments/assets/25261bec-917a-4f92-b11e-03a6cc802c5a" />
<img width="200" height="600" alt="image" src="https://github.com/user-attachments/assets/b4d25372-7d0b-4153-bfeb-70e168557373" />


## ✨ Features
- 🧱 Block-based note editing
- 🕒 Real-time reactive updates using Kotlin Flow
- 💾 Local data storage with Room Database
- 🔄 Automatic syncing of content within documents
- 🧹 Clean, distraction-free UI built with Jetpack Compose

## 🧩 Tech Stack
- **Kotlin** — Core language
- **Jetpack Compose** — UI layer
- **Room** — Local persistence
- **Hilt** — Dependency Injection
- **Coroutines & Flow** — Reactive data handling

## 🚀 Architecture
Paperlite follows **Clean Architecture** principles:
- **Domain Layer** — Business logic and models
- **Data Layer** — Room entities, DAOs, and repository implementations
- **UI Layer** — Compose screens and state management

## 🗂️ Repository Structure
```
paperlite/
 ├── data/
 │   ├── room/
 │   │   ├── dao/
 │   │   ├── entity/
 │   │   └── mappers/
 │   └── repository/
 ├── domain/
 │   ├── model/
 │   ├── repository/
 │   └── usecase/
 └── ui/
     ├── screens/
     └── components/
```

## 🧠 Philosophy
Paperlite focuses on **minimalism** and **performance**.  
No unnecessary syncs, no cloud dependency — just fast, lightweight note-taking designed to help you think better.

---

Made with ❤️ by Prateek Thakur
