# THE LAST ROOM
### A 2D Horror Mystery Escape Room Game

> Rekonstruksi PBO II sedang dilakukan bertahap dengan mempertahankan gameplay, cerita, empat ruangan, aset, dan kontrol yang sudah ada.

**THE LAST ROOM** is a 2D horror mystery escape room game developed using Java Swing and Java2D. Players explore an abandoned experimental facility, discover hidden clues, solve puzzles, and uncover the truth behind a mysterious experiment.

Every room contains secrets, mysterious documents, and disturbing discoveries that gradually reveal the player's forgotten identity.

---

## About the Game

You wake up in an unfamiliar room with no memory of who you are or how you got there.

As you explore the abandoned facility, you begin discovering strange documents, mysterious recordings, and traces of a forgotten experiment.

What begins as an attempt to escape slowly turns into a journey to uncover the truth.

**But the deeper you go, the more disturbing the truth becomes.**

---

## Features

- **2D Top-Down Gameplay** — Explore the environment from a top-down perspective.
- **Pixel Art-Inspired Visuals** — Dark atmosphere and horror-themed environments.
- **Four Playable Rooms** — Explore four different environments with unique challenges.
- **Puzzle System** — Solve puzzles and discover hidden codes.
- **Interactive Objects** — Examine documents, computers, recordings, and other objects.
- **Inventory System** — Collect and manage important items.
- **Lighting Effects** — Dynamic darkness and atmospheric lighting.
- **Sound Effects** — Ambient sounds, footsteps, and horror sound effects.
- **Story Progression** — Discover the story through notes and environmental clues.
- **Multiple Endings** — Your final decision determines how the story concludes.

---

## Rooms

| Room | Name | Description |
|---|---|---|
| 01 | The Forgotten Bedroom | Begin your journey and discover the first clues. |
| 02 | The Silent Generator | Restore the power and investigate the facility. |
| 03 | The Buried Memories | Explore the underground archive and uncover forgotten memories. |
| 04 | The Truth Behind The Door | Discover the truth behind the mysterious experiment. |
| Ending | The Last Room | Make the final decision that determines your ending. |

---

## Controls

| Key | Action |
|---|---|
| W / ↑ | Move Up |
| A / ← | Move Left |
| S / ↓ | Move Down |
| D / → | Move Right |
| E | Interact with Objects |
| I | Open Inventory |

---

## Technologies Used

- **Java 17** — Required Java version for the PBO II project.
- **Java Swing** — Graphical User Interface.
- **Java2D** — 2D graphics rendering and visual effects.
- **Apache NetBeans IDE** — Development environment.
- **Java Sound API** — Background music and sound effects.

---

## Project Structure

```text
THE-LAST-ROOM/
│
├── src/
│   ├── controller/
│   │   └── InputController.java
│   │
│   ├── gui/
│   │   ├── GamePanel.java
│   │   ├── GameWindow.java
│   │   ├── MainMenu.java
│   │   ├── Room1.java
│   │   ├── Room2.java
│   │   ├── Room3.java
│   │   ├── Room4.java
│   │   └── StoryEvent.java
│   │
│   ├── model/
│   │   ├── GameObject.java
│   │   ├── Collidable.java
│   │   ├── Character.java
│   │   ├── InteractableObject.java
│   │   └── Inventory.java
│   │
│   ├── service/
│   │   ├── AudioManager.java
│   │   └── LightingEffect.java
│   │
│   ├── main/
│   │   └── Main.java
│   │
│   └── audio/
│       ├── ambience.wav
│       ├── footsteps.wav
│       ├── generator.wav
│       └── horror.wav
│
└── README.md
```

*Note: The project structure may vary depending on the final source organization.*

---

## How to Run

1. Clone this repository:

```bash
git clone https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
```

2. Open **Apache NetBeans IDE**.
3. Select **File → Open Project**.
4. Choose the cloned project folder.
5. Make sure the audio resources are included in the project.
6. Locate `Main.java` inside the `main` package.
7. Right-click `Main.java` and select **Run File**, or run the project.

**Requirements:**
- Java JDK installed.
- Apache NetBeans IDE.
- Java Swing and Java2D support.

---

## Story Endings

The game features two possible endings based on the player's final decision.

### True Ending — The Truth Revealed

Reveal the truth by uploading all experimental data to the public network. However, the experiment may not be over yet.

### Bad Ending — The Last Secret

Erase the evidence and leave the facility. But some secrets are never truly forgotten.

---

## Developer

Developed as a Java Object-Oriented Programming project.

**Project:** THE LAST ROOM  
**Genre:** 2D Horror / Mystery / Escape Room  
**Language:** Java  
**Framework:** Java Swing & Java2D

---

*Every room hides a memory. Every memory reveals a truth. And every truth has a price.*

**THE LAST ROOM — The experiment never ends.**



## Rekonstruksi PBO II

Tahap pertama menambahkan fondasi OOP tanpa mengubah alur permainan:

- `GameObject` menjadi abstract class untuk objek di dunia permainan.
- `Character` dan `InteractableObject` menjadi turunan `GameObject`.
- `Collidable` menjadi interface yang digunakan oleh kedua kelas tersebut untuk menyediakan kontrak area collision.
- Target kompilasi proyek disesuaikan ke Java 17 sesuai panduan proyek mandiri.

Lihat `REKONSTRUKSI_PBO2.md` untuk catatan perubahan dan pekerjaan yang masih harus diselesaikan.


## Save/Load Progress MySQL (Tahap 5)

Progress permainan dapat disimpan ke beberapa slot terpisah melalui menu pause (`ESC`). Setiap slot menyimpan ruangan dan posisi karakter, inventory, status puzzle/pintu/generator, flag kejadian cerita, serta status objek yang telah diperiksa. Nama slot yang sama akan menimpa save sebelumnya; nama berbeda membuat perjalanan cerita baru.

Jalankan `database/the_last_room.sql`, tambahkan MySQL Connector/J ke Libraries NetBeans, lalu ikuti `PANDUAN_DATABASE.md`. Fitur ini menggunakan `SaveSlotDAO` dan `SaveSlot`; koneksi MySQL harus aktif saat menyimpan atau memuat.

## Atribusi AI

AI digunakan untuk membantu menyusun abstraksi OOP, layanan koleksi dan collision, hierarki exception, serta kerangka JDBC/DAO dan dokumentasi. Pengembang tetap wajib memeriksa, memahami, menguji, dan menyesuaikan seluruh kode sebelum demo.
