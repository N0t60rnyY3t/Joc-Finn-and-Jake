# Întrebări și răspunsuri despre cod

Acest document centralizează răspunsurile date în conversație despre codul proiectului. Este bazat pe sursa curentă din `src/`.

## Cum funcționează sistemul de salvare și încărcare a jocului?

Sistemul folosește trei sloturi și o bază de date SQLite.

Când jucătorul apasă **F5** într-un nivel, `State.handleSaveLoadKeys()` caută un slot liber prin `SaveManager.getNextFreeSlot()`. Dacă există unul, nivelul curent construiește un obiect `SaveData` cu nivelul, pozițiile și viața lui Finn și Jake, scorul, valul curent și starea unor inamici sau rune. Apoi `SaveManager.saveGame()` scrie aceste date în tabelul SQLite `game_save`.

Dacă toate sloturile sunt ocupate, se deschide `SlotSelectState` în modul `SAVE`, unde utilizatorul alege un slot și confirmă suprascrierea.

Încărcarea se face cu **F6** în niveluri sau cu butonul **Load** din `MenuState`. `SlotSelectState` în modul `LOAD` citește salvările prin `SaveManager.loadAllSaves()`. La alegerea unui slot, `SaveManager.loadGame(slot)` citește datele și întoarce `SaveData`.

Dacă salvarea este din nivelul curent, metoda nivelului `loadCurrentGame()` restaurează direct pozițiile, viața și starea specifică. Dacă este din alt nivel, `CrossLevelLoadingState` creează nivelul corect și aplică salvarea.

Clasele importante sunt:

- `State` — tastele F5/F6;
- `SlotSelectState` — interfața cu sloturile;
- `SaveData` — datele salvării;
- `SaveManager` — operațiile de salvare/încărcare;
- `DataBaseManager` și `DataBaseConnection` — conexiunea SQLite;
- `CrossLevelLoadingState` — redirecționarea către nivelul salvat.

În Hardcore Mode, `SaveManager.saveGame()` și `SaveManager.loadGame()` dezactivează salvarea și încărcarea.

Observație: în codul curent, `MenuState` are doar butonul **Load**, iar `PauseState` are Resume, Retry, Levels, Settings și Exit. Salvarea se deschide prin F5 din stările de nivel.

## Ce spun despre șabloanele de proiectare?

„În proiect am folosit clar două șabloane de proiectare: Factory Method și Singleton. Mai apare și pattern-ul State.

Factory Method apare în `PlayerFactory`, `FinnFactory` și `JakeFactory`. `PlayerFactory` este clasa abstractă care declară `createPlayer()` și `createLevel2Player()`, iar clasele concrete aleg ce obiect creează. `FinnFactory.createPlayer()` întoarce `Finn`, iar `JakeFactory.createPlayer()` întoarce `Jake`.

În `Game.reset()`, jocul creează jucătorii astfel:

```java
finn = new FinnFactory().createPlayer(80, 2020);
jake = new JakeFactory().createPlayer(40, 2020);
```

Am folosit Factory Method deoarece `Game` depinde mai puțin de implementările concrete ale jucătorilor. `Game` lucrează cu tipul general `Player`, iar fabrica decide dacă obiectul este Finn sau Jake. Dacă vreau să schimb implementarea sau să adaug un jucător, modific în principal fabrica, nu logica centrală.

Singleton apare în `AudioManager`, `KillTracker` și `DataBaseManager`. Aceste clase au constructor privat, câmp static `instance` și metodă statică `getInstance()`. Am folosit Singleton pentru un singur manager global al sunetului, o singură gestionare a conexiunii la baza de date și un singur contor de eliminări pe sesiune.

State Pattern apare prin clasa abstractă `State`, care definește `update()`, `draw(Graphics)` și `handleInput(KeyEvent)`. `MenuState`, `GameState`, `PauseState`, `SettingsState`, `DeathState` și celelalte ecrane sunt stări concrete. `Game` păstrează un `State currentState` și apelează `currentState.update()` sau `currentState.draw(...)`. Astfel, fiecare ecran își păstrează propria logică, fără un lanț mare de condiții în `Game`.

Nu spun că folosesc sigur Abstract Factory, Visitor, Observer, Composite sau Decorator:

- `PlayerFactory` seamănă cu Abstract Factory prin `createLevel2Player()`, dar Factory Method este eticheta sigură;
- `ButtonTile` are un callback `Runnable`, dar nu există un Observer complet cu abonare și notificare;
- nu există `accept()` pentru Visitor;
- nu există ierarhie Composite;
- nu există obiecte împachetate cu aceeași interfață pentru Decorator.

Prefer să numesc pattern doar unde structura codului îl susține clar, nu doar pentru o asemănare superficială.”

## Cum am folosit bazele de date? Avem leaderboard?

„Am folosit SQLite pentru salvările jocului și pentru leaderboard. Baza locală este fișierul `game_data.db`, creat de `DataBaseConnection`. Această clasă folosește URL-ul JDBC `jdbc:sqlite:...` și driverul `org.sqlite.JDBC`; proiectul include `sqlite-jdbc-3.7.2.jar`.

`DataBaseManager` este Singleton și inițializează tabelele dacă nu există:

- `game_save`, pentru sloturile de salvare;
- `scores`, pentru leaderboard.

`game_save` păstrează slotul, nivelul, pozițiile și viața lui Finn și Jake, scorul, valul, starea inamicilor/runele și data salvării. `SaveData` reprezintă aceste date în Java, iar `SaveManager` le citește și le scrie.

La salvare, `SaveManager.saveGame()` folosește `PreparedStatement` și `INSERT OR REPLACE`; astfel, un slot existent este actualizat, iar unul nou este creat. La încărcare, `SaveManager.loadGame(slot)` face un `SELECT` și construiește un obiect `SaveData`.

Da, există leaderboard. `SaveManager.addScore(playerName, score, level)` inserează un rezultat în tabela `scores`. `SaveManager.getTopScores(int limit)` citește rezultatele ordonate descrescător după scor, iar `LeaderboardState` le afișează.”

### Este `addScore()` apelată la finalul unei sesiuni?

Da. `ScoreBoardState` apelează în constructor:

```java
saveManager.addScore("Finn & Jake", totalScore, "Final - Lich invins");
```

Prin urmare, când se creează ecranul final de scor, rezultatul este introdus în tabela `scores`, iar `LeaderboardState` îl poate afișa.

## După învingerea ultimului inamic, de ce nu se redirecționează la ecranul final?

Cauza era în `Level2_2`.

În `updateFightPhase()`, când `lich.isAlive()` devine `false`, codul setează `levelComplete = true` și începe să incrementeze `victoryTimer`. Redirecționarea la `ScoreBoardState` este condiționată de `victoryTimer >= VICTORY_DISPLAY`, unde `VICTORY_DISPLAY` este 180, adică aproximativ trei secunde la 60 FPS.

Problema era că `Level2_2.update()` avea la început:

```java
if (levelComplete) return;
```

După primul frame de victorie, `levelComplete` devenea `true`, iar cadrele următoare ieșeau imediat din `update()`. Astfel, `victoryTimer` rămânea la 1 și nu ajungea niciodată la 180. Mesajul de victorie putea fi desenat, dar starea nu se schimba.

Corecția aplicată în `Level2_2.update()` permite timerului să continue după victorie și schimbă starea după durata intenționată:

```java
if (levelComplete) {
    victoryTimer++;
    if (victoryTimer >= VICTORY_DISPLAY) {
        game.setCurrentState(new states.ScoreBoardState(game));
    }
    return;
}
```

După această corecție, ecranul de victorie rămâne aproximativ trei secunde, apoi se deschide `ScoreBoardState`, iar constructorul lui salvează scorul pentru leaderboard.

---

# Raportul inițial de analiză a proiectului

## Delimitarea contribuției și observații importante

Codul sursă nu păstrează o atribuire sigură pe linii sau clase. Git conține în principal un snapshot mare, astfel încât nu se poate demonstra numai din istoric că o anumită clasă a fost scrisă de o anumită persoană. În acest document, „partea mea” înseamnă clasele care corespund direct responsabilităților declarate.

Există câteva comentarii explicite de autor pentru alte contribuții: `GamePanel`, `Fireball` și `KillTracker` au comentarii care indică Tautul Danil. Aceste clase pot fi dependințe ale părții vizuale, dar nu sunt atribuite sigur acestei părți.

Diferențe între responsabilitățile declarate și codul activ:

- există `DeathState`, nu `DefeatState`;
- există `ScoreBoardState`, nu `VictoryState`;
- există `InventoryState`, nu `InventoryWindow`;
- nu există `CutsceneState`, textul „Phase 1 Completed!” sau animație de typing în codul actual;
- Finn este controlat cu WASD și Space, iar Jake cu săgeți și Enter;
- `ComboInput` există, dar nu este instanțiat sau utilizat;
- `EffectRenderer` există, dar nu este instanțiat sau apelat;
- fog of war este utilizat în `Level2_1`, nu în `Level2_2`;
- camera este utilizată efectiv în `GameState` / `Level1_1`, nu în nivelurile ulterioare;
- nu există o coliziune fizică directă între cei doi jucători; `GameState.enforceCameraBounds()` limitează doar depărtarea dintre ei;
- `EnemySprites.java` este integral comentat. Skeleton, Monster și Princess Bubblegum apar doar în acel comentariu și nu sunt clase active.

## Rezumat al contribuției

„Am lucrat predominant la experiența vizuală și la integrarea jocului: fereastra de 1280×720, meniul, resursele grafice și animațiile. Am implementat încărcarea imaginilor și decuparea sprite sheet-urilor, camera pentru primul nivel și inputul de tastatură/mouse.

Am contribuit și la interfața jocului — meniul, setările cu slider de volum, selectarea nivelului, ecranele de pauză, moarte și scor. Pentru mecanici, am lucrat la efecte vizuale, fog of war și la logica de bază a boss-ului HarapAlb, inclusiv proiectile. Partea mea se leagă de clasele de infrastructură precum `Game`, `State`, `Player`, `SaveManager` și niveluri, care coordonează fluxul jocului.”

## Clase importante

| Clasă | Rol | Concepte relevante |
|---|---|---|
| `main.Main` | punct de intrare; creează `Game` și apelează `startGame()` | metodă statică |
| `main.Game` | inițializare, game loop, starea curentă, input, cameră | `Runnable`, compoziție, încapsulare |
| `game.GameWindow` | fereastră Swing și fullscreen cu F11 | constructor, event handling |
| `graphics.Assets` | încarcă imagini și pregătește frame-uri de animație | resurse, compoziție |
| `graphics.ImageLoader` | citește imagini din resurse | excepții IO |
| `graphics.SpriteSheet` | decupează sprite-uri cu `crop()` | încapsulare |
| `graphics.Animation` | actualizează frame-ul curent în funcție de timp | compoziție |
| `graphics.Camera` | urmărește jucătorii în primul nivel | încapsulare |
| `input.KeyInput` | gestionează tastele și trimite evenimentul stării | moștenire, event handling |
| `input.MouseInput` | convertește mouse-ul în coordonate logice | moștenire, event handling |
| `enemy.HarapAlb` | viață, enrage și proiectile către țintă | clase imbricate, colecții |
| `graphics.EffectRenderer` | tipuri de efecte vizuale și listele lor | clase imbricate, interfață privată |
| `player.CollisionDetector` | coliziuni cu platforme, lavă și uși | polimorfism, excepții |
| `states.MenuState` | meniul principal | moștenire, UI |
| `states.SettingsState` | volum, music toggle, hardcore toggle, slider | constructori supraîncărcați |
| `states.LevelSelectState` | alegerea nivelului deblocat | moștenire |
| `states.PauseState` | meniul de pauză | reflexie, excepții |
| `states.DeathState` | ecran retry / exit | constructori supraîncărcați |
| `states.SlotSelectState` | sloturi save/load | `enum`, thread secundar |
| `map.FogOfWarEffect` | ceață și surse de lumină | clase imbricate, compoziție |

## POO: exemple și formulări pentru profesor

### Încapsulare

`Camera` are câmpuri private `x`, `y`, `mapWidth`, `mapHeight`, iar accesul se face prin getteri și `setMapSize()`. Starea internă a camerei nu este modificată direct din exterior.

Formulare: „Camera își ascunde poziția și expune numai operațiile necesare.”

`HarapAlb` are `private int health`; viața este modificată prin `takeDamage()` și citită prin `getHealth()`.

Formulare: „Nu modific viața boss-ului direct; folosesc metodele publice ale obiectului.”

### Moștenire

`MenuState`, `SettingsState`, `LevelSelectState`, `PauseState`, `DeathState` și celelalte ecrane extind `State`. `Finn` și `Jake` extind `Player`; `FinnL2` extinde `Finn`, iar `JakeL2` extinde `Jake`.

Formulare: „Am extras comportamentul comun într-o clasă de bază, iar clasele concrete îl specializează.”

### Polimorfism

În `Game`, câmpul `currentState` are tipul `State`. În `Game.update()` se apelează `currentState.update()`, iar la rulare se execută implementarea clasei concrete, de exemplu `MenuState`, `GameState` sau `PauseState`.

`CollisionDetector.resolve(Player p, ...)` primește tipul general `Player` și poate lucra cu Finn sau Jake.

Formulare: „Codul lucrează cu tipul general, iar Java alege implementarea concretă la rulare.”

### Abstractizare și clase abstracte

`State` declară metodele abstracte `update()`, `draw(Graphics)` și `handleInput(KeyEvent)`. `Player` declară `getName()`, `handleKeyPress()`, `handleKeyRelease()` și `getOffsetBottom()`.

Formulare: „Clasa abstractă definește contractul comun fără să impună aceeași implementare pentru fiecare subclasă.”

### Constructori, overloading și overriding

Constructori: `Game()`, `Camera()`, `HarapAlb(float x, float y)` și altele inițializează obiecte într-o stare utilizabilă.

Overloading apare în `Fireball`: există constructorul `Fireball(float, float, boolean)` pentru direcția stânga/dreapta și `Fireball(float, float, float, float)` pentru direcție liberă. Mai apar constructori supraîncărcați în `SettingsState`, `DeathState`, `SaveData` și `HarapAlbMinion`.

Overriding apare în metode precum `MenuState.update()/draw()/handleInput()` și `Finn.handleKeyPress()`, `Jake.handleKeyPress()`.

Formulare: „Overloading înseamnă același nume, parametri diferiți; overriding înseamnă redefinirea comportamentului moștenit.”

### Enum-uri

- `SlotSelectState.Mode { SAVE, LOAD }`;
- `HarapAlbMinion.HitBy`;
- `DoorTile.DoorState`;
- `DeathException.Cause`;
- `Level2_2.LichPhase`.

Formulare: „Enum-ul modelează un set închis și sigur de stări posibile.”

### Clase imbricate

`HarapAlb.Projectile` este clasă statică imbricată; proiectilul aparține logic boss-ului. `FogOfWarEffect.LightSource` și `FogOfWarEffect.RectLight` descriu detaliile interne ale ceții. `EffectRenderer` are clase private pentru tipurile de efecte.

Formulare: „Am pus tipul auxiliar în clasa căreia îi aparține semantic.”

### Interfețe

`Game implements Runnable`, deci poate fi rulat de un `Thread`. `EffectRenderer` declară interfața privată `Effect`, însă clasele efectelor nu o implementează efectiv în versiunea actuală, deci nu trebuie prezentată drept polimorfism activ.

Formulare: „`Runnable` separă logica de executat de firul de execuție care o rulează.”

### Compoziție și agregare

`Game` creează și păstrează `Camera`, `GamePanel` și `GameWindow`; `HarapAlb` creează animația și păstrează lista de proiectile. Acestea sunt exemple de compoziție.

`State` primește `Game` prin constructor, iar `PauseState` primește și păstrează `previousState`; acestea sunt relații de asociere/agregare, deoarece obiectele vin din exterior.

### Modificatori de acces

`private` protejează detalii interne, de exemplu câmpurile camerei. `protected` în `Player` permite subclaselor `Finn` și `Jake` să folosească poziția, viteza sau animațiile. `public` expune API-ul utilizabil din alte clase.

Observație: `Assets` are multe câmpuri `public static`, util pentru acces rapid, dar nu este un exemplu ideal de încapsulare strictă.

## Cursuri și concepte găsite

| Concept | Statut | Exemple |
|---|---|---|
| Moștenire | PREZENT | `State`, `Player`, `Tile` și subclasele lor |
| Constructori | PREZENT | `Game`, `Fireball`, `SaveData`, `SettingsState` |
| Enum | PREZENT | `Mode`, `Cause`, `HitBy`, `LichPhase` |
| Clase abstracte | PREZENT | `State`, `Player`, `Tile`, `PlayerFactory` |
| Interfețe | PREZENT | `Game implements Runnable` |
| SQLite | PREZENT | `DataBaseConnection`, `DataBaseManager`, `SaveManager` |
| Factory Method | PREZENT | `PlayerFactory`, `FinnFactory`, `JakeFactory` |
| Singleton | PREZENT | `AudioManager`, `KillTracker`, `DataBaseManager` |
| Abstract Factory | POSIBILĂ ASEMĂNARE | există `createLevel2Player()`, dar nu este utilizată de client ca familie completă |
| Visitor | NU AM GĂSIT | nu există `accept()` / Visitor |
| Observer | NU AM GĂSIT | nu există subscribe/unsubscribe/notify |
| Composite | NU AM GĂSIT | colecțiile nu implementează modelul container-frunză |
| Decorator | NU AM GĂSIT | nu există împachetare prin aceeași interfață |
| Excepții | PREZENT | `DeathException`, `LevelLoadException`, JDBC/IO |
| Colecții | PREZENT | `ArrayList`, `List`, `HashMap`, `HashSet` |
| Thread-uri | PREZENT | `Game`, `SlotSelectState` |
| Executor / thread pool / Lock | NU AM GĂSIT | — |
| AWT/Swing și event handling | PREZENT | `JFrame`, `JPanel`, adaptoare de mouse/tastatură |

## Tratarea excepțiilor

`CollisionDetector.resolve(...) throws DeathException` aruncă excepția când jucătorul intră în lavă. `Level2_1.checkDarknessDeaths()` aruncă aceeași excepție când jucătorul stă prea mult în întuneric. Nivelurile și `GameState` prind `DeathException` și schimbă starea în `DeathState`.

`LevelLoadException` se folosește la probleme de încărcare/parcurgere a hărților CSV. `SaveManager`, `DataBaseConnection`, `ImageLoader` și `AudioManager` folosesc `try/catch`; la JDBC există și try-with-resources pentru a închide automat statement-uri și result set-uri.

Nu a fost găsit `finally`. Excepțiile personalizate existente sunt `DeathException`, `DoorException`, `InventoryException` și `LevelLoadException`; `DoorException` și `InventoryException` nu au utilizări active găsite.

## Colecții

- `ArrayList` și `List` sunt folosite pentru proiectile, efecte, minioni, rune, platforme și salvări; sunt potrivite pentru adăugare, parcurgere și eliminare frecventă;
- `Iterator` este folosit în `Jake.updateFireballs()` pentru eliminare sigură a proiectilelor inactive;
- `HashMap` în `AudioManager` mapează chei precum `menu` sau `hit` la fișiere și date cache;
- `HashSet` în `Level2_2.SOLID_BASE_IDS` verifică eficient dacă un ID de tile este solid;
- nu există `Queue`.

`KeyInput.keys` este un `boolean[256]`; alegerea este potrivită deoarece codul tastei poate fi utilizat direct ca index.

## Fire de execuție

`Game implements Runnable`, iar `Game.startGame()` pornește `new Thread(this)`. `Game.run()` este game loop-ul: folosește `System.nanoTime()`, calculează `delta`, apoi cheamă `update()` și `render()` la aproximativ 60 FPS.

`SlotSelectState.executeSave()` pornește un thread temporar care așteaptă 1,2 secunde și apoi folosește `SwingUtilities.invokeLater()` pentru schimbarea stării pe EDT-ul Swing.

`synchronized` este utilizat în `Game.startGame()` și în metodele Singleton. Nu există `Executor`, thread pool, `Lock` sau `ReentrantLock`.

## AWT/Swing și tratarea evenimentelor

Fluxul tastaturii este:

```text
KeyInput.keyPressed()/keyReleased()
→ State.handleInput(KeyEvent)
→ nivelul activ
→ Finn.handleKeyPress() / Jake.handleKeyPress()
→ Player.update()
→ Animation.update() și Player.draw()
```

`KeyInput` extinde `KeyAdapter`. Finn folosește A/D/W/S și Space; Jake folosește săgețile și Enter.

Fluxul mouse-ului este:

```text
MouseInput.mousePressed()
→ MouseInput.mapToGame()
→ State.handleMouseClick()
→ MenuState / SettingsState / SlotSelectState / PauseState
```

`MouseInput.mapToGame()` convertește poziția reală a ferestrei la spațiul logic 1280×720 și ține cont de letterboxing. `GameWindow` creează `JFrame`; `GamePanel extends JPanel` desenează în buffer și păstrează raportul 16:9 în `paintComponent()`.

## Hartă de navigare în cod

### Pornire și randare

```text
Main.main()
→ new Game()
→ Game.init()
→ Assets.init()
→ GameWindow + GamePanel + input listeners
→ new MenuState(game)
→ Game.startGame()
→ Thread(Game).run()
→ currentState.update()
→ GamePanel.repaint()
→ GamePanel.paintComponent()
→ currentState.draw(...)
```

### Meniu

```text
click mouse
→ MouseInput.mousePressed()
→ mapToGame()
→ MenuState.handleMouseClick()
→ Game.setCurrentState(...)
→ GameState / LevelSelectState / SettingsState / SlotSelectState / LeaderboardState
```

### Cameră în primul nivel

```text
GameState.update()
→ enforceCameraBounds()
→ Camera.update(finnLogic x/y, jakeLogic x/y)
→ GameState.draw()
→ Level1_1.draw(g, camera)
→ Camera.getY()/isVisible()
```

`Camera.update()` urmărește media coordonatelor X ale jucătorilor, dar minimul coordonatelor Y. Astfel, camera nu coboară după jucătorul care a căzut mai jos și rămâne orientată spre jucătorul aflat mai sus. Apoi poziția este limitată la dimensiunile hărții.

### Coliziune cu lavă

```text
GameState.update()
→ CollisionDetector.resolve(Player, ...)
→ intersecție între Player bounds și LavaTile bounds
→ Player.kill()
→ throw DeathException
→ GameState catch (DeathException)
→ new DeathState(game)
```

### Atacurile jucătorilor

```text
Space / Enter
→ GameState.handleInput()
→ Finn.performSwordAttack(...) / Jake.shootFireball(...)
→ Finn.checkSwordHit() / Jake.updateFireballs(...)
→ HarapAlbMinion.takeDamageFrom(...)
→ KillTracker
```

### HarapAlb

```text
Level1_3.update()
→ HarapAlb.update(targetX, targetY)
→ List<HarapAlb.Projectile>
→ proiectilul se deplasează
→ Level1_3 verifică Rectangle.intersects(...)
→ Player.takeDamage(1)
```

`HarapAlb` activ implementează proiectile și enrage la viață redusă. Arcul de sabie descris în comentariile lui `EffectRenderer` nu este conectat la `HarapAlb` în codul activ.

### Fog of war

```text
Level2_1.update()
→ updateFogLights()
→ FogOfWarEffect.clearLights()
→ addRectLight() / addLight()
→ checkDarknessDeaths()
→ Level2_1.draw()
→ FogOfWarEffect.draw()
→ BufferedImage negru + AlphaComposite.DST_OUT + RadialGradientPaint
```

`FogOfWarEffect.draw()` creează un strat negru semitransparent într-un `BufferedImage`. Prin `AlphaComposite.DST_OUT`, zonele de lumină sunt eliminate din această mască. `RadialGradientPaint` face tranziția mai naturală între lumină și întuneric.

## Întrebări posibile pentru prezentare

### Ușoare

1. Care este punctul de intrare al jocului?
2. Ce face `Game.init()`?
3. De ce dimensiunile jocului sunt constante în `Game`?
4. Ce face `Assets.init()`?
5. Care este diferența dintre `ImageLoader` și `SpriteSheet`?
6. Cum alege `Animation` frame-ul următor?
7. Ce taste controlează Finn și Jake?
8. Cum ajunge un click la `MenuState`?
9. Ce face `Camera.update()`?
10. Ce reprezintă `SlotSelectState.Mode`?

### Medii

11. Explică game loop-ul din `Game.run()`.
12. De ce `Game` implementează `Runnable`?
13. De ce `State` este abstractă?
14. Arată un exemplu de polimorfism cu `State`.
15. Arată un exemplu de polimorfism cu `Player`.
16. Cum este construit și actualizat un `Fireball`?
17. De ce `Jake.updateFireballs()` folosește `Iterator`?
18. Cum funcționează salvarea într-un slot?
19. Cum funcționează load-ul de pe alt nivel?
20. Ce se întâmplă când jucătorul cade în lavă?

### Dificile

21. De ce camera folosește media pe X și minimul pe Y?
22. Care este diferența dintre `try/catch` și try-with-resources în `SaveManager`?
23. Explică relația dintre `DeathException`, `CollisionDetector` și `DeathState`.
24. Cum funcționează `AlphaComposite.DST_OUT` în fog of war?
25. De ce Factory Method este sigur, dar Abstract Factory este doar posibilă asemănare?
26. Ce limită are `EffectRenderer` în versiunea curentă?
27. Ce limită are `ComboInput` în versiunea curentă?
28. Ce problemă a blocat redirecționarea la scoreboard după moartea Lich-ului?
