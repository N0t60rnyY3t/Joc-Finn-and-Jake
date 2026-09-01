# Analiza POO a proiectului „Finn și Jake"

> Analiză realizată fără modificarea codului sursă. Proiectul este un joc Java/Swing 2D cu doi jucători controlați local: Finn și Jake.

## 1. Imagine de ansamblu

Arhitectura combină:

- un **game loop** central, în `main.Game`;
- pattern-ul **State**, pentru ecrane și niveluri;
- moștenire/polimorfism pentru jucători, tile-uri și stări;
- persistență prin SQLite pentru salvări și scoruri;
- resurse grafice și audio încărcate din directorul `resources`.

```text
main.Main
  └─ main.Game                         coordonator + game loop
      ├─ game.GameWindow / GamePanel   fereastră Swing + randare
      ├─ states.State                  ecranul/starea curentă
      │   ├─ meniuri şi ecrane auxiliare
      │   └─ niveluri
      ├─ player.Player                 Finn şi Jake
      ├─ input.KeyInput / MouseInput
      └─ graphics.Camera

Niveluri → jucători + obiecte hartă + inamici + coliziuni
Persistenţă → SaveManager → DataBaseManager → SQLite
```

## 2. Punctul de intrare și game loop-ul

### `main.Main`

Este punctul de intrare al aplicației. Metoda `main` creează un obiect `Game` și apelează `startGame()`.

### `main.Game`

Este coordonatorul principal al jocului. Responsabilități:

- inițializează `Assets`, progresul salvat, fereastra, panoul și inputul;
- păstrează referința la starea curentă: `State currentState`;
- păstrează jucătorii activi (`Player finn`, `Player jake`) și camera;
- schimbă ecranele prin `setCurrentState(State)`;
- pornește thread-ul jocului și rulează la aproximativ 60 FPS;
- conține configurări globale, precum volum, hardcore mode și nivel deblocat.

Bucla principală este:

```text
Game.run() la ~60 FPS
  → currentState.update()
  → GamePanel.repaint()
      → currentState.draw(...)
```

`update()` actualizează logica, iar `render()` cere Swing să redeseneze panoul. Temporizarea este bazată pe `System.nanoTime()` și o variabilă `delta`.

## 3. Interfața grafică și inputul

| Clase | Responsabilitate |
|---|---|
| `GameWindow` | Construiește fereastra Swing și poate comuta fullscreen. |
| `GamePanel` | Este suprafața de desen; folosește double buffering manual și păstrează raportul 16:9. |
| `KeyInput` | Extinde `KeyAdapter`; trimite evenimentele de tastatură către starea curentă. |
| `MouseInput` | Extinde `MouseAdapter`; convertește coordonatele ferestrei în rezoluția logică 1280×720 și trimite clickurile către starea curentă. |
| `Camera` | Urmărește cei doi jucători și permite desenarea hărților mari. |

Fluxul inputului:

```text
Tastatură / mouse Swing
  → KeyInput / MouseInput
  → Game.getCurrentState().handleInput(...) / handleMouseClick(...)
  → starea curentă decide acțiunea
```

## 4. Pattern-ul State: ecrane și niveluri

### `states.State` (abstractă)

Definește contractul comun pentru fiecare ecran/stare:

- `update()` — actualizarea logicii;
- `draw(Graphics)` — desenarea;
- `handleInput(KeyEvent)` — input de tastatură;
- metode opționale pentru click și mișcarea mouse-ului;
- logică comună pentru F5/F6, salvare și încărcare.

`Game` lucrează cu referințe de tip `State`, fără să depindă de o clasă concretă. Aceasta este folosirea centrală a polimorfismului în proiect.

```text
State (abstract)
├─ MenuState
├─ SettingsState
├─ LevelSelectState
├─ SlotSelectState
├─ LeaderboardState
├─ ScoreBoardState
├─ PauseState
├─ DeathState
├─ LoadingState
├─ CrossLevelLoadingState
├─ NextLevelState
├─ InventoryState
├─ GameState
│  ├─ Level1_2
│  ├─ Level1_3
│  └─ Level2_1
└─ Level2_2
```

### Stări de interfață

| Clasă | Rol |
|---|---|
| `MenuState` | Meniul principal: Start, niveluri, setări, load, leaderboard, exit. |
| `LevelSelectState` | Permite alegerea unui nivel deblocat. |
| `SettingsState` | Setări de sunet și hardcore mode. |
| `SlotSelectState` | Alegerea sloturilor de salvare/încărcare. |
| `LeaderboardState` | Afișează scorurile din baza de date. |
| `ScoreBoardState` | Ecranul de rezultat final. |
| `PauseState` | Oprește evoluția jocului, păstrează referința la starea anterioară și permite revenirea. |
| `DeathState` | Oferă retry sau întoarcerea în meniu. |
| `LoadingState` | Ecran temporar între nivelurile 1-1, 1-2 și 1-3. |
| `CrossLevelLoadingState` | Creează nivelul corespunzător unei salvări și îi restaurează starea. |
| `Level2_2_Loading` | Ecran de încărcare înainte de ultimul nivel. |

## 5. Jucătorii

### Ierarhia

```text
Player (abstract)
├─ Finn
│  └─ FinnL2
└─ Jake
   └─ JakeL2
```

### `player.Player` (abstractă)

Este baza comună. Încapsulează:

- poziție și viteză: `x`, `y`, `velX`, `velY`;
- gravitație, viteză, săritură și limite de hartă;
- viață, starea alive/dead și posesia unui item;
- stări de input, animații și direcția de orientare;
- modurile de mișcare `platformer` și `topDown`.

Metode abstracte:

- `getName()`;
- `handleKeyPress(int)`;
- `handleKeyRelease(int)`;
- `getOffsetBottom()`.

Metodele `performSwordAttack(...)` și `shootFireball(...)` au implementări goale în clasa de bază și sunt suprascrise de subclase când este cazul.

### `game.Finn`

- este controlat cu A/D/W/S;
- atacă cu Space;
- efectuează un atac de sabie corp-la-corp;
- detectează inamicii într-un dreptunghi din fața sa;
- are damage mai mare la nivelul 2 prin `setLevel(2)`.

### `game.Jake`

- este controlat cu săgețile;
- atacă cu Enter;
- creează obiecte `Fireball`;
- deține și actualizează propria listă de proiectile;
- are cooldown și damage mai mare la nivelul 2 prin `setLevel(2)`.

### Factory Method

```text
PlayerFactory (abstract)
├─ FinnFactory → Finn / FinnL2
└─ JakeFactory → Jake / JakeL2
```

`Game.reset()` folosește fabricile pentru a crea jucători, reducând dependența directă de clasele concrete. Acesta este pattern-ul **Factory Method**.

## 6. Niveluri și progres

```text
Meniu
  → Level 1-1: GameState
  → LoadingState
  → Level 1-2: Level1_2
  → LoadingState
  → Level 1-3: Level1_3
  → Level 2-1: Level2_1
  → Level2_2_Loading
  → Level 2-2: Level2_2
  → ScoreBoardState
```

### `GameState`: nivelul 1-1

Gestionează prima hartă, creată prin `Level1_1`:

- actualizează Finn, Jake, camera și coliziunile;
- permite colectarea sabiei lui Finn și a bilei de foc a lui Jake;
- verifică dacă ambii jucători au itemele și se află la ușa de ieșire;
- salvează progresul și trece la `LoadingState`.

### `Level1_2`

Arena cu valuri de `HarapAlbMinion`:

- patru valuri de inamici;
- monede obținute de la inamici;
- `Shop` pentru vindecare;
- după ultimul val apare un `PortalTile`;
- portalul trece jocul spre `Level1_3`.

### `Level1_3`

Nivel cu boss-ul `HarapAlb`. Gestionează arena, atacurile, coliziunile, viața boss-ului, salvarea și deblocarea următorului nivel.

### `Level2_1`

Nivel top-down cu:

- ceață prin `FogOfWarEffect`;
- cufăr cu darul luminii;
- rune de activat;
- portal pentru trecerea spre ultimul nivel.

### `Level2_2`

Confruntarea finală cu `Lich`:

- rune pentru Finn și Jake;
- fază de activare a runelor;
- fază de luptă cu boss-ul;
- proiectilele boss-ului;
- la victorie se ajunge la `ScoreBoardState`.

## 7. Hartă, tile-uri și coliziuni

### Ierarhii

```text
Tile (abstract)
├─ LavaTile
├─ DoorTile
├─ ChestTile
└─ ButtonTile

PlatformTile
└─ MovingPlatform
```

| Clasă | Rol |
|---|---|
| `Tile` | Bază pentru tile-uri cu poziție, imagine, soliditate, vizibilitate și bounds. |
| `PlatformTile` | Platformă rectangulară solidă. |
| `MovingPlatform` | Extinde platforma; se deplasează orizontal și poate transporta jucătorul. |
| `LavaTile` | Zonă periculoasă; contactul duce la moarte. |
| `DoorTile` | Ușă cu stare internă deschisă/închisă. |
| `ChestTile` | Cufăr cu item, de exemplu `sword`, `fireball` sau `light_gift`. |
| `ButtonTile` | Buton care poate executa un callback `Runnable` la activare. |
| `PortalTile` | Portal animat utilizat pentru tranziții. |
| `RuneTile`, `Rune` | Elemente ale mecanicii de activare a runelor. |
| `MagicOrb` | Obiect interactiv asociat mecanicilor de lumină. |

### `CollisionDetector`

Are metoda statică `resolve(Player, ...)`, care primește un `Player` și colecții de obiecte ale hărții. Ea:

- detectează contactul cu platformele;
- stabilește dacă jucătorul aterizează, lovește plafonul sau o latură;
- permite coborârea prin platformele subțiri;
- transportă jucătorul pe `MovingPlatform`;
- tratează cuferele ca obstacole;
- omoară jucătorul la contact cu lavă prin `DeathException`;
- verifică ușile.

Faptul că lucrează cu `Player`, nu cu `Finn` sau `Jake`, este un exemplu de polimorfism.

## 8. Inamici și luptă

| Clase | Responsabilitate |
|---|---|
| `HarapAlbMinion` | Inamic obișnuit: urmărește jucătorii, atacă și poate lăsa monede. Reține cine a dat ultima lovitură. |
| `HarapAlb` | Boss pentru `Level1_3`; are viață, stare enrage și proiectile. |
| `Lich` | Boss final; urmărește jucătorii, trage proiectile și devine vulnerabil după rune. |
| `Fireball` | Proiectilul creat de Jake. |
| `LichProjectile` | Proiectilul creat de Lich. |
| `Coin` | Monedă colectabilă. |
| `Shop`, `ShopItem` | Magazin și obiecte cumpărabile, în principal vindecare. |

`KillTracker` este un Singleton care reține kills și monede pentru Finn/Jake, inclusiv pe niveluri.

## 9. Grafică, resurse și sunet

| Clasă | Rol |
|---|---|
| `Assets` | Încarcă și expune sprite-urile ca resurse statice. |
| `ResourceLoader` | Încarcă imagini individuale din `resources`. |
| `Animation` | Parcurge cadrele unui sprite sheet după un interval de timp. |
| `Camera` | Urmărește poziția jucătorilor și limitează zona vizibilă. |
| `EffectRenderer` | Gestionează efecte vizuale temporare. |
| `AudioManager` | Singleton pentru muzică și SFX, cu cache pentru efecte audio. |

## 10. Salvare, bază de date și leaderboard

```text
SaveData
  ↕
SaveManager
  → DataBaseManager (Singleton)
      → DataBaseConnection
          → SQLite: game_data.db
```

| Clasă | Rol |
|---|---|
| `SaveData` | DTO cu slot, nivel, poziții, viață, scor, val, viața inamicilor și rune. |
| `SaveManager` | Salvează/încarcă jocul, administrează sloturi, progresul deblocat și scorurile. |
| `DataBaseManager` | Singleton care inițializează tabelele `game_save` și `scores`. |
| `DataBaseConnection` | Deschide și închide conexiunea SQLite. |

F5 realizează Quick Save, iar F6 deschide meniul de load. În hardcore mode, încărcarea este dezactivată. Progresul global este stocat separat în `unlocked_level.txt`.

## 11. Concepte POO identificate

### Încapsulare

Obiectele își păstrează starea internă și oferă operații specifice:

- `ChestTile.open()`;
- `DoorTile.open()`;
- `Player.takeDamage()`;
- `HarapAlbMinion.takeDamageFrom(...)`;
- `SaveData` cu câmpuri private și getteri/setteri.

### Moștenire

Se folosește pentru familii de obiecte cu caracteristici comune:

- `State` → ecrane și niveluri;
- `Player` → Finn și Jake;
- `Tile` → lavă, uși, cufere, butoane;
- `PlatformTile` → platformă mobilă;
- `PlayerFactory` → fabrici concrete;
- `Exception` → excepțiile proiectului.

### Abstractizare

`State`, `Player`, `Tile` și `PlayerFactory` exprimă contracte generale, iar subclasele furnizează comportament concret.

### Polimorfism

- `Game.currentState` este de tip `State`, dar poate referi orice ecran sau nivel;
- `Game` păstrează jucătorii ca `Player`, deși instanțele sunt Finn/Jake;
- `CollisionDetector.resolve(...)` acceptă un `Player`;
- colecțiile pot conține subtipuri de platforme, inclusiv `MovingPlatform`.

### Pattern-uri

| Pattern | Implementare |
|---|---|
| State | `State` și subclasele sale; `Game.setCurrentState(...)`. |
| Factory Method | `PlayerFactory`, `FinnFactory`, `JakeFactory`. |
| Singleton | `AudioManager`, `DataBaseManager`, `KillTracker`. |
| DTO | `SaveData`. |
| Callback / Command simplificat | `ButtonTile` primește un `Runnable`. |

## 12. Observații de design

- `Health`, `Links`, `InventoryState`, `NextLevelState`, unele excepții și `EffectRenderer` par puțin sau deloc conectate la fluxul principal.
- `EnemySprites.java` pare să conțină cod vechi/comentat; există deja o implementare activă în `enemy/Lich.java`.
- `Level1_2`, `Level1_3` și `Level2_1` extind `GameState`, dar implementează multă logică proprie. O clasă de bază mai neutră pentru niveluri ar fi o separare mai clară.
- `Player` gestionează viața printr-un `int`, în timp ce există și o clasă `Health`; aceasta sugerează o refactorizare rămasă neintegrată complet.
- Persistența este bine separată de ecrane prin `SaveManager` și `SaveData`, însă nivelurile încă au detalii explicite despre formatul de salvare.

## 13. Rezumat scurt

Jocul este condus de `Game`, care rulează la 60 FPS și deleagă comportamentul către starea curentă. Sistemul `State` organizează meniurile, loading screens și nivelurile. Finn și Jake extind `Player`, iar obiectele hărții și inamicii cooperează cu clasele de nivel pentru mecanicile jocului. Salvarea este realizată în SQLite, iar audio și statistici folosesc Singleton-uri.
