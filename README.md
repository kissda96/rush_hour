# Rush Hour NxM – Konzolos Logikai Játék

Java 21 és Maven alapú, parancssori **Rush Hour** játék, amelyben egy humán játékos és egy gépi ellenfél (AI) mérkőzik meg egymással egy $N \times M$-es (alapértelmezetten $6 \times 12$-es) táblán.

---

## Játékszabályok

1. **A tábla és a járművek:**
   * A játék egy $N \times M$-es rácson zajlik (oszlopok: `a–l`, sorok: `1–6`), amelyen különböző hosszúságú (2–3 mezős) járművek helyezkednek el.
   * **Céljárművek (Hősök):**
     * **`A` jármű:** A humán játékos céljárműve.
     * **`B` jármű:** A gépi ellenfél (AI) céljárműve.
   * **Akadályok (`C`, `D`, `E`, ...):** Semleges járművek, amelyek elállják az utat, de mindkét játékos eltolhatja őket a saját körében.
2. **Mozgási szabályok:**
   * Minden járműnek rögzített orientációja van: **vízszintes** (`HORIZONTAL` – csak balra/jobbra mozoghat) vagy **függőleges** (`VERTICAL` – csak fel/le mozoghat). A járművek nem forgathatóak.
   * Egy lépésben egyetlen jármű tetszőleges számú üres mezővel elcsúsztatható a saját tengelye mentén.
   * **Ütközés tilalma:** A járművek nem léphetnek ki a tábla határain kívülre, és **nem ugorhatnak át** más járműveket (a program mezőről mezőre ellenőrzi a teljes útvonalat).
3. **Körök menete:**
   * A játék körökre osztott: először a humán játékos ad ki egy érvényes lépést, majd azonnal a gépi játékos (`AIPlayer`) következik.
   * A gépi ellenfél a tábla bármelyik szabadon mozdítható járművét (beleértve a saját `B` céljárművét vagy az akadályokat is) eltolhatja.
4. **Győzelmi feltétel:**
   * Az a játékos nyeri meg a játszmát, akinek a saját céljárműve (`A` vagy `B`) előbb eléri a tábla szélén kijelölt saját kijáratát (pl. `[Kijarat A: l3]`, `[Kijarat B: a4]`).
   * A győzelem automatikusan rögzítésre kerül a High Score adatbázisba.

---

## Parancsok és Használat

Játék közben az alábbi parancsokat adhatod ki a konzolon:

| Parancs | Leírás | Példa |
| :--- | :--- | :--- |
| `move <ID> <távolság>` | A megadott azonosítójú jármű elcsúsztatása. Pozitív szám: **jobbra / le**, negatív szám: **balra / fel**. | `move A 2`<br>`move C -1` |
| `save [fájlnév.json]` | Az aktuális játékállás elmentése JSON fájlba (ha nem adsz meg fájlnevet, a `savegame.json`-ba ment). | `save`<br>`save allas1.json` |
| `load [fájlnév.json]` | Mentett állás vagy egyedi pálya betöltése JSON fájlból (alapértelmezett: `savegame.json`). | `load`<br>`load palya2.json` |
| `score` | A High Score ranglista (játékosok és győzelmeik száma) megjelenítése az SQLite adatbázisból. | `score` |
| `help` | Az elérhető parancsok és rövid súgó kiírása a képernyőre. | `help` |
| `exit` | Azonnali kilépés a játékból. | `exit` |

---

## Technológiák és Architektúra

* **Nyelv és build rendszer:** Java 21, Apache Maven
* **Külső könyvtárak:** Jackson Databind (JSON), SQLite JDBC, SLF4J & Logback
* **Tesztelés és kódminőség:** JUnit 5, Mockito, JaCoCo (kódlefedettség), Checkstyle (`checkstyle.xml`)

### Csomagstruktúra
```text
src/main/java/hu/david/rushhour/
├── Main.java                        # Alkalmazás belépési pontja
├── Game.java                        # Konzolos UI és fő játékciklus
├── model/                           # Immutábilis Value Object-ek (VO)
│   ├── GameState.java               # Teljes játékállapot pillanatkép
│   ├── Move.java                    # Egyetlen lépés reprezentációja
│   ├── Orientation.java             # Jármű orientáció (HORIZONTAL, VERTICAL)
│   ├── Position.java                # Táblabeli (sor, oszlop) koordináta
│   └── Vehicle.java                 # Jármű entitás
├── service/                         # Üzleti logika és mesterséges intelligencia
│   ├── AIPlayer.java                # Gépi ellenfél lépésválasztó algoritmusa
│   └── BoardService.java            # Ütközésvizsgálat, léptetés, győzelem ellenőrzése
└── persistence/                     # Adat- és fájlkezelés
    ├── DatabaseManager.java         # SQLite JDBC kapcsolat és High Score lekérdezések
    └── GameStorageService.java      # JSON szerializáció és deszerializáció
