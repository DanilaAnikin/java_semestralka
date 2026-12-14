# Dokončení semestrální práce – závazná specifikace

Návrh aplikace je v PDF „Studijní a týmový přehled – návrh semestrální práce“. Tento dokument určuje, **kdo co dodělá, jaké přesně budou názvy tříd a metod, texty hlášek a formát dat**, aby do sebe jednotlivé části zapadly. Když se kód a tento dokument rozcházejí, platí dokument. Když je v něm něco nejasného, nic si nevymýšlej: domluvte se v týmu a dokument opravte.

## Stav na začátku

- **`main`:**
  - Maven (Java 21, JUnit 6),
  - uvítací obrazovka a menu (`ui/Menu`),
  - třídy `StudijniPolozka`, `Zkouska`, `OsobniUkol`, `ClenTymu`, `Prispevek`,
  - převod data a skupiny přehledu (`logika/Terminy`, `Skupina`).
- **Větev `dolejsi/clenove_tymu` (41 testů, hotová, zatím nemergnutá):**
  - `EvidenceClenu`, `EvidenceTymu`, `PracovniTym`,
  - podmenu členů a týmů (`ClenoveUi`, `TymyUi`) včetně kódů A–Z/AA a potvrzení Y/N.
- **Kontrakt od Dana (commit `dan/kontrakt`):**
  - `model/TymovyUkol` (hotová třída),
  - `data/Ukladani` (rozhraní pro uložení po změně),
  - tento dokument a CI.

Zbývá: evidence položek, přehled termínů, detail, přidání termínu, příspěvku a dokončení, ukládání do `prehled.txt` a propojení menu.

## Postup ve vlnách

| Vlna | Kdo | Větev | Co |
|---|---|---|---|
| 0 | Dolejší | `dolejsi/clenove_tymu` | mergnout hotovou větev do `main` |
| 0 | Dan | `dan/kontrakt` | `TymovyUkol`, `Ukladani`, dokumentace, CI |
| 1 | Petr | `petr/evidence-polozek` | testy `TymovyUkol`, `EvidencePolozek` |
| 1 | Páleník | `palenik/prehled-terminu` | `PrehledTerminu` (texty přehledu, historie a detailu) |
| 1 | Dolejší | `dolejsi/obnova-vstup` | obnova členů a týmů po načtení, společné čtení vstupu `Vstup` |
| 1 | Dan | `dan/zaznam-txt` | `ZaznamTxt` (řádek souboru se středníky) |
| 2 | Páleník | `palenik/prehled-ui` | volby menu 1, 4, 5 (`PrehledUi`) |
| 2 | Dolejší | `dolejsi/polozky-ukladani` | volby menu 2, 6 (`PolozkyUi`), ukládání a ochrana při mazání členů |
| 2 | Dan | `dan/soubor` | `SouborPrehledu` (uložení a načtení `prehled.txt`), ukázková data |
| 3 | Dan | `dan/aplikace` | `Aplikace`, propojení menu, test celého běhu, README |

- Vlna 1 začne, až budou obě části vlny 0 v `main`. V rámci vlny se pracuje souběžně a merguje se v libovolném pořadí, Petr co nejdřív.
- Vlna 2 začne, až budou **všechny** čtyři větve vlny 1 v `main`.
- Vlna 3 začne, až budou v `main` všechny tři větve vlny 2.

## Kdo vlastní které soubory

Cesty jsou zkrácené: `model/…` = `src/main/java/cz/vse/prehled/model/…` a `test/model/…` = `src/test/java/cz/vse/prehled/model/…`.

| Kdo | Smí měnit a vytvářet |
|---|---|
| Petr | `model/StudijniPolozka`, `Zkouska`, `OsobniUkol`, nové `logika/EvidencePolozek`, `test/model/StudijniPolozkaTest`, nové `test/model/TymovyUkolTest`, `test/logika/EvidencePolozekTest` |
| Páleník | `model/ClenTymu`, `Prispevek`, nové `logika/PrehledTerminu`, `ui/PrehledUi`, jejich testy, `test/model/PrispevekTest` |
| Dolejší | `logika/Skupina`, `Terminy`, `EvidenceClenu`, `EvidenceTymu`, `model/PracovniTym`, `ui/ClenoveUi`, `TymyUi`, nové `ui/Vstup`, `ui/PolozkyUi`, jejich testy. Ve vlně 2 v `Main` jen volání `ClenoveUi.spust` a k němu potřebné importy. |
| Dan | `pom.xml`, Maven Wrapper, `README.md`, `docs/`, `.github/`, `.gitignore`, `.gitattributes`, `ui/Menu`, `test/ui/MenuTest`, `model/TymovyUkol`, `data/*`, nové `Aplikace`, `Main` (vlna 3), `ukazka/*`, testy `data/*`, `AplikaceTest` a `MainTest` |

Na cizí soubor se nesahá. Když je změna nutná, napiš autorovi, co potřebuješ.

## Společná pravidla

- **Viditelnost:** všechny třídy a metody z tabulek v tomto dokumentu jsou `public`, i když tam slovo `public` pro stručnost chybí. Statické třídy (`PrehledTerminu`, `Vstup`, `PrehledUi`, `PolozkyUi`) jsou `public final class` s privátním konstruktorem. Package-private jsou jen `data/ZaznamTxt` a `Main.vytvorHodiny`. Volají je totiž třídy z jiných balíčků (`Aplikace` z `cz.vse.prehled`, `SouborPrehledu` z `cz.vse.prehled.data`).
- **Jazyk kódu:** názvy tříd, metod a proměnných česky bez diakritiky, stejně jako zbytek projektu (`EvidenceClenu.najdi`, `oznacJakoHotovou`). Hlášky pro uživatele a zprávy výjimek česky s diakritikou, jako věty s tečkou na konci. Výzvy k zadání a položky menu tečku nemají.
- **Výjimky:**
  - Neplatný vstup a neexistující číslo či kód vyhodí `IllegalArgumentException`. UI ji zachytí, vypíše `getMessage()` a nechá vstup opravit.
  - Zneužití stavu objektu v modelu (např. příspěvek k hotovému úkolu přímo přes `TymovyUkol`) vyhodí `IllegalStateException`.
  - Chyba souboru vyhodí `IOException`.
- **Zapouzdření:** atributy jsou `private` (`final`, kde to jde). Gettery kolekcí vrací nemodifikovatelný pohled (`Collections.unmodifiable…` nebo `.toList()`).
- **Kolekce a streamy:** položky a příspěvky jsou v `ArrayList`, členové v `HashMap`, týmy v `LinkedHashMap`, čísla členů týmu v `TreeSet`. Výběry, filtrování a řazení se dělají přes Stream API a lambdy nebo odkazy na metody.
- **Datum:** vstup i výstup je ve tvaru `DD.MM.RRRR`. Nový kód převádí přes `Terminy.parsuj` a `Terminy.formatuj`. Stávající `toString()` v `StudijniPolozka`, `Prispevek` a `Menu` se nemění.
- **„0 pro zpět“** platí jen u výzev, které to mají v textu (`Volba`, `Číslo … (0 pro zpět)`). U výzev `Název`, `Popis` a `Termín (DD.MM.RRRR)` je `0` obyčejný text nebo chybné datum. Zpět se z nich dostane jen koncem vstupu. Když testy mluví o „0 v krocích“, myslí se číselné kroky.
- **Opakovaný dotaz:** po neplatné volbě se vypíše jen hláška a znovu výzva `Volba > `. Nabídka možností se znovu nevypisuje (stejně jako u výběru čísla).
- **Soubory:** čti a zapisuj s explicitním `StandardCharsets.UTF_8`. Streamy souborů zavírej (`try-with-resources`), jinak na Windows nejde smazat dočasná složka testu.
- **Žádné komentáře v kódu** (ani Javadoc, ani `TODO`). Žádné nové závislosti, Java 21.
- **Testy:**
  - JUnit Jupiter a názvy testovacích metod česky v camelCase (`vcerejsiTerminJePoTerminu`).
  - Pevné datum `LocalDate.of(2026, 12, 7)`, nikdy `LocalDate.now()`.
  - Testy konzole zachytávají výstup do `ByteArrayOutputStream` a kontrolují ho přes `contains`, nebo nejdřív udělají `replace("\r\n", "\n")`, protože Windows píše `\r\n`.
- **Uložení po změně:** UI dostává `Ukladani` a po každé úspěšné změně volá `ukladani.ulozAOznam(out, "<zpráva>")`. Zpráva o úspěchu se tak vypíše až po dokončení zápisu, jak žádá PDF. V testech se předává lambda `() -> { }`, případně lambda, která počítá volání.

## Hotové API, na kterém se staví

| Třída | Co je k dispozici |
|---|---|
| `StudijniPolozka` (abstraktní) | `getCislo()`, `getNazev()`, `getTermin()`, `isHotova()`, `oznacJakoHotovou()` (už hotová vyhodí `IllegalStateException` „Položka už je hotová.“), `getTyp()`, `toString()` = `#1 Zkouška \| Programování v Javě \| 10.12.2026` |
| `Zkouska`, `OsobniUkol` | konstruktor `(int cislo, String nazev, LocalDate termin)`, typ `Zkouška` / `Osobní úkol` |
| `TymovyUkol` (kontrakt) | konstruktor `(int cislo, String nazev, LocalDate termin, ClenTymu odpovedny)`. Bez odpovědného vyhodí „Odpovědný člen je povinný.“ Dále `getTyp()` = `Týmový úkol`, `getOdpovedny()`, `getPrispevky()` (nemodifikovatelný seznam v pořadí zápisu), `getPosledniPrispevek()` (`Optional`) a `pridejPrispevek(Prispevek)`. Ta při `null` vyhodí `IllegalArgumentException` „Příspěvek je povinný.“ a u hotového úkolu `IllegalStateException` „Úkol je hotový, příspěvek už nelze přidat.“ |
| `ClenTymu` | `(int cislo, String jmeno)`, `getCislo()`, `getJmeno()`, `toString()` = `#1 Klára` |
| `Prispevek` | `(ClenTymu autor, LocalDate datum, String popis)`, gettery, `toString()` = `07.12.2026 \| Klára \| Připravila jsem osnovu prezentace.` |
| `Terminy` | `parsuj(String)` (chyby „Datum je povinné.“ a „Neplatné datum, zadej ho ve tvaru DD.MM.RRRR.“), `formatuj(LocalDate)`, `zarad(LocalDate termin, LocalDate dnes)` → `Skupina` |
| `Skupina` | `PO_TERMINU` „Po termínu“, `TENTO_TYDEN` „Dnes a dalších 7 dní“, `POZDEJI` „Později“ (`getPopis()`) |
| `EvidenceClenu` | `pridej(String jmeno)`, `getVsichni()` (podle čísla), `najdi(int)` („Člen s tímto číslem neexistuje.“), `odstran(int)` |
| `EvidenceTymu` | `vytvor(String cil)`, `getVsichni()`, `najdi(String kod)` („Tým s tímto kódem neexistuje.“), `pridejClena`, `odeberClena`, `tymyClena(int)`, `odeberClenaZeVsechTymu(int)`, `odstran(String)`, `generujKod(int)` |
| `PracovniTym` | `getKod()`, `getCil()`, `getCislaClenu()`, `toString()` = `A - Webová prezentace` |
| `Ukladani` (kontrakt) | `void uloz() throws IOException` a `default boolean ulozAOznam(PrintStream out, String zprava)`. Ta zavolá `uloz()` a vypíše `zprava`. Při `IOException` místo toho vypíše `Změnu se nepodařilo uložit: <zpráva>` a vrátí `false`. |

---

## Vlna 1

### Petr – `EvidencePolozek` a testy týmového úkolu

**`test/model/TymovyUkolTest`** ověří u hotové třídy `TymovyUkol`:
- typ a `toString()`,
- povinného odpovědného člena,
- pořadí příspěvků a `getPosledniPrispevek()` (prázdný i neprázdný),
- že `getPrispevky()` nejde měnit,
- že přidání příspěvku **nezmění stav** úkolu (zůstane otevřený),
- že k hotovému úkolu příspěvek přidat nejde.

**`logika/EvidencePolozek`** spravuje všechny položky v `ArrayList<StudijniPolozka>` a přiděluje čísla od 1. Čísla se nikdy znovu nepoužijí.

| Metoda | Chování |
|---|---|
| `Zkouska pridejZkousku(String nazev, LocalDate termin)` | Ořízne název (`trim`, `null` nechá být), vytvoří položku s dalším číslem a přidá ji. Při chybě z konstruktoru (prázdný název, chybějící termín) se číslo neposune. |
| `OsobniUkol pridejOsobniUkol(String nazev, LocalDate termin)` | Stejně. |
| `TymovyUkol pridejTymovyUkol(String nazev, LocalDate termin, ClenTymu odpovedny)` | Stejně. |
| `StudijniPolozka najdi(int cislo)` | Neexistující číslo vyhodí „Položka s tímto číslem neexistuje.“ |
| `TymovyUkol najdiOtevrenyTymovyUkol(int cislo)` | Pomocí `najdi`. Když to není týmový úkol, vyhodí „Položka #2 není týmový úkol.“, když je hotový, vyhodí „Úkol #2 je už hotový.“ (vždy se skutečným číslem). |
| `StudijniPolozka oznacHotovou(int cislo)` | Pomocí `najdi`. Už hotová vyhodí `IllegalArgumentException` „Položka už je hotová.“ Jinak zavolá `oznacJakoHotovou()` a položku vrátí. |
| `Prispevek pridejPrispevek(int cisloUkolu, ClenTymu autor, LocalDate datum, String popis)` | Pomocí `najdiOtevrenyTymovyUkol`. Ořízne popis, vytvoří `Prispevek`, přidá ho k úkolu a vrátí. |
| `List<StudijniPolozka> getVsechny()` | Všechny podle čísla. |
| `List<StudijniPolozka> getOtevrene()` | Nehotové podle termínu, při shodě podle čísla. |
| `List<StudijniPolozka> getHotove()` | Hotové podle termínu, při shodě podle čísla. |
| `List<TymovyUkol> getOtevreneTymoveUkoly()` | Otevřené týmové úkoly podle termínu, při shodě podle čísla (`filter(TymovyUkol.class::isInstance).map(TymovyUkol.class::cast)`). |
| `boolean jeClenVyuzity(int cisloClena)` | `true`, když je člen odpovědný za některý týmový úkol (i hotový) nebo je autorem některého příspěvku. |
| `void obnov(StudijniPolozka polozka)` | Pro načtení ze souboru. Přidá položku s jejím vlastním číslem a `dalsiCislo` posune na `max(dalsiCislo, cislo + 1)`. `null` vyhodí „Položka je povinná.“, existující číslo „Položka #3 už existuje.“ |
| `int getDalsiCislo()` / `void nastavDalsiCislo(int)` | Čítač pro soubor. Menší hodnota než nejvyšší existující číslo + 1 vyhodí „Další číslo položky musí být alespoň N.“ |

**Testy (`EvidencePolozekTest`):**
- číslování 1, 2, 3 přes všechny typy a neposunutí čísla po chybě,
- `najdi` s neexistujícím číslem,
- `najdiOtevrenyTymovyUkol` se všemi třemi chybami,
- řazení `getOtevrene` podle termínu a čísla,
- **dokončená položka zůstane v historii** (`getHotove`) se svým termínem a příspěvky,
- dvojí dokončení,
- **příspěvek zachová stav úkolu**,
- `jeClenVyuzity` (odpovědný, autor, nevyužitý),
- `obnov` a čítač včetně chyb.

### Páleník – `PrehledTerminu`

Statická třída `logika/PrehledTerminu` s privátním konstruktorem. Pracuje se seznamy položek, takže nepotřebuje `EvidencePolozek`.

| Metoda | Chování |
|---|---|
| `Map<Skupina, List<StudijniPolozka>> rozdelDoSkupin(List<StudijniPolozka> polozky, LocalDate dnes)` | Jen nehotové. Řazení podle termínu a čísla, `groupingBy(Terminy.zarad(…))` do `EnumMap`, takže skupiny jdou v pořadí výčtu. Prázdné skupiny v mapě nejsou. |
| `List<String> otevrenePolozky(List<StudijniPolozka> polozky, LocalDate dnes)` | Řádky přehledu přesně podle formátu níže. Když nic není otevřené, vrátí `["Žádné otevřené položky."]`. |
| `String stavTymovehoUkolu(TymovyUkol ukol)` | Vrátí `Odpovídá Klára \| Zatím bez příspěvku`, nebo s příspěvkem `Odpovídá Klára \| Poslední příspěvek 07.12.2026` (datum posledního zapsaného příspěvku). |
| `List<String> historie(List<StudijniPolozka> polozky)` | Jen hotové podle termínu a čísla, každá jako `"  " + polozka`. U týmového úkolu pod ní následují všechny jeho příspěvky v pořadí zápisu, každý jako `"     " + prispevek` (5 mezer), protože podle PDF 4.4 zůstávají příspěvky i v historii. Když hotové nejsou, vrátí `["Historie je prázdná."]`. |
| `List<String> detail(StudijniPolozka polozka)` | První řádek `#2 Prezentace \| Otevřená \| Termín 11.12.2026` (stav `Otevřená` nebo `Hotová`). U týmového úkolu pak každý příspěvek jako `prispevek.toString()` v pořadí zápisu, nebo `Zatím bez příspěvku`, když žádný nemá. U zkoušky a osobního úkolu jen první řádek. |

**Formát přehledu otevřených položek** (závazný, mezery na začátku řádků jsou přesně takto):
```
Po termínu
  #3 Osobní úkol | Domácí úloha | 06.12.2026
Dnes a dalších 7 dní
  #1 Zkouška | Programování v Javě | 10.12.2026
  #2 Týmový úkol | Prezentace | 11.12.2026
     Odpovídá Klára | Zatím bez příspěvku
Později
  #4 Zkouška | Matematika | 18.12.2026
```
- Nadpis skupiny je `Skupina.getPopis()`, bez odsazení. Skupina bez položek se nevypisuje.
- Řádek položky = 2 mezery + `polozka.toString()`.
- Řádek `Odpovídá …` = 5 mezer + `stavTymovehoUkolu(ukol)`. Přidává se **jen u týmových úkolů ve skupině „Dnes a dalších 7 dní“**, protože PDF 4.3 mluví o „blížících se týmových úkolech“.

**Testy (`PrehledTerminuTest`):**
- přesný přehled z ukázky PDF k 07.12.2026 (výše),
- hranice skupin (včera, dnes, 7. a 8. den),
- hotové položky se do přehledu nedostanou,
- prázdný přehled,
- `stavTymovehoUkolu` bez příspěvku a s posledním příspěvkem,
- historie i prázdná historie a příspěvky hotového týmového úkolu v historii,
- detail zkoušky, detail týmového úkolu s příspěvky i bez nich a detail hotové položky.

### Dolejší – obnova po načtení a `Vstup`

**`EvidenceClenu`:**
- `ClenTymu obnov(int cislo, String jmeno)`: přidá člena s daným číslem (jméno ořízne) a `dalsiCislo` posune na `max(dalsiCislo, cislo + 1)`. Existující číslo vyhodí „Člen #1 už existuje.“
- `int getDalsiCislo()`.
- `void nastavDalsiCislo(int)`: menší než nejvyšší číslo + 1 vyhodí „Další číslo člena musí být alespoň N.“

**`EvidenceTymu`:**
- `PracovniTym obnov(String kod, String cil, Collection<Integer> cislaClenu)`: kód se normalizuje, existující vyhodí „Tým A už existuje.“ Přidá členy (duplicita vyhodí chybu z `PracovniTym`) a `dalsiPoradi` posune na `max(dalsiPoradi, poradiKodu(kod) + 1)`.
- `int getDalsiPoradi()`.
- `void nastavDalsiPoradi(int)`: menší než nejvyšší pořadí + 1 vyhodí „Další pořadí týmu musí být alespoň N.“
- `static int poradiKodu(String kod)`: opak `generujKod`, tedy `A` = 1, `Z` = 26, `AA` = 27, `AAA` = 703. Cokoli jiného než velká písmena A–Z vyhodí „Neplatný kód týmu.“

**`ui/Vstup`** (statická třída) je společné čtení vstupu pro nové obrazovky. Každá výzva se vypíše jako `vyzva + " > "`. Konec vstupu vrací vždy `Optional.empty()` a odřádkuje.

| Metoda | Chování |
|---|---|
| `Optional<String> radek(Scanner, PrintStream, String vyzva)` | Přečte řádek a ořízne ho. |
| `Optional<Integer> cislo(Scanner, PrintStream, String vyzva)` | Opakuje dotaz při nečíselném vstupu („Zadej platné číslo.“, `try-catch NumberFormatException`) i při záporném čísle („Zadej kladné číslo nebo 0 pro zpět.“). `0` znamená zpět, tedy `Optional.empty()`. |
| `<T> Optional<T> vyber(Scanner, PrintStream, String vyzva, IntFunction<T> hledani)` | Přečte číslo přes `cislo` a zavolá `hledani`. Když ta vyhodí `IllegalArgumentException`, vypíše její zprávu a ptá se znovu. Volá se např. `Vstup.vyber(scanner, out, "Číslo člena (0 pro zpět)", clenove::najdi)`. |
| `Optional<String> text(Scanner, PrintStream, String vyzva, String chybaPrazdneho)` | Opakuje dotaz, dokud není neprázdný. Při prázdném vypíše `chybaPrazdneho`. |
| `Optional<LocalDate> datum(Scanner, PrintStream, String vyzva)` | Převede přes `Terminy.parsuj`. Při chybě vypíše její zprávu a ptá se znovu. |

**Testy:** obnova a čítače včetně chyb, `poradiKodu` (A, Z, AA, AZ, BA, AAA, neplatné kódy), round-trip `poradiKodu(generujKod(n)) == n` pro 1–1000 a každá metoda `Vstup` (správný vstup, chybný vstup s opravou, `0`, konec vstupu).

### Dan – `ZaznamTxt`

Package-private `final` třída `data/ZaznamTxt` převádí jeden záznam souboru na řádek a zpět.
- `static String sloz(List<String> pole)` spojí pole středníkem. Uvnitř hodnoty se `\` zapíše jako `\\` a `;` jako `\;`. `null` nebo konec řádku v hodnotě vyhodí `IllegalArgumentException`.
- `static List<String> rozloz(String radek)` je opak a zachová **všechna** prázdná pole, i poslední. Například `a;;b` dá `[a, "", b]`, `a;` dá `[a, ""]` a `""` dá `[""]`. Nepoužívej proto `String.split(";")`, který prázdná pole na konci zahodí. `\` na konci řádku nebo jiná escape sekvence než `\\` a `\;` vyhodí `IllegalArgumentException`.

Testy: obyčejný řádek, prázdná pole včetně prázdného posledního pole, středník a zpětné lomítko v hodnotě, round-trip, chybné escape sekvence a konec řádku.

---

## Vlna 2

### Páleník – `PrehledUi` (volby 1, 4, 5)

Statická třída `ui/PrehledUi`, vstup čte přes `Vstup`.

**`static void zobrazPrehled(Scanner scanner, PrintStream out, EvidencePolozek polozky, LocalDate dnes)`:**
1. Vypíše `1  Otevřené položky`, `2  Historie hotových` a `0  Zpět`.
2. Čte `Vstup.radek(…, "Volba")`:
   - `1` vypíše řádek `Otevřené položky` a **hned pod ním, bez prázdného řádku**, řádky `PrehledTerminu.otevrenePolozky(polozky.getOtevrene(), dnes)`,
   - `2` vypíše řádek `Historie hotových položek` a hned pod ním řádky `PrehledTerminu.historie(polozky.getHotove())`,
   - `0` nebo konec vstupu se vrátí do menu,
   - cokoli jiného vypíše `Zadej číslo 0–2.` a znovu jen výzvu `Volba > `.
3. Po **jednom** výpisu metoda skončí a vrací se do hlavního menu. Není to smyčka jako v `ClenoveUi`. Další vstup patří hlavnímu menu.

**`static void pridejPrispevek(Scanner scanner, PrintStream out, EvidencePolozek polozky, EvidenceClenu clenove, LocalDate dnes, Ukladani ukladani)`:**
1. Když `getOtevreneTymoveUkoly()` je prázdný, vypíše `Žádný otevřený týmový úkol.` a skončí.
2. Vypíše `Otevřené týmové úkoly:` a každý úkol jako `"  " + ukol`.
3. `Vstup.vyber(…, "Číslo úkolu (0 pro zpět)", polozky::najdiOtevrenyTymovyUkol)`.
4. Vypíše `Členové:` a každého člena jako `"  " + clen`.
5. `Vstup.vyber(…, "Číslo člena (0 pro zpět)", clenove::najdi)`.
6. `Vstup.text(…, "Popis", "Popis je povinný.")`.
7. `polozky.pridejPrispevek(cislo, autor, dnes, popis)` a `ukladani.ulozAOznam(out, "Příspěvek uložen.")`.

Zpět nebo konec vstupu v kterémkoli kroku vrací do menu bez změny.

**`static void zobrazDetail(Scanner scanner, PrintStream out, EvidencePolozek polozky)`:**
1. Bez položek vypíše `Zatím nejsou žádné položky.`
2. Jinak `Vstup.vyber(…, "Číslo položky (0 pro zpět)", polozky::najdi)` a vypíše řádky `PrehledTerminu.detail(polozka)`.

**Testy (`PrehledUiTest`):**
- přehled otevřených položek nad daty z ukázky PDF k 07.12.2026: výstup po `replace("\r\n", "\n")` obsahuje **celý blok** `Otevřené položky\nPo termínu\n  #3 …` až po `#4 …` tak, jak je v kontrolním scénáři,
- historie včetně příspěvků hotového týmového úkolu,
- neplatná volba,
- že po jednom výpisu metoda skončí a zbytek vstupu zůstane ve `Scanner` (`scanner.hasNextLine()` je pořád `true`),
- celý průběh příspěvku z ukázky PDF (číslo úkolu 2, člen 1, popis) včetně oprav: neexistující úkol, položka, která není týmový úkol, neexistující člen a prázdný popis,
- že se zavolalo `uloz()`,
- že úkol zůstal otevřený,
- `0` v obou číselných krocích,
- detail včetně chybného čísla.

### Dolejší – `PolozkyUi` (volby 2, 6), ukládání a ochrana členů

**`ui/PolozkyUi.pridejTermin(Scanner scanner, PrintStream out, EvidencePolozek polozky, EvidenceClenu clenove, Ukladani ukladani)`:**
1. Vypíše `Typ položky:`, `1  Zkouška`, `2  Osobní úkol`, `3  Týmový úkol` a `0  Zpět`.
2. Čte `Vstup.radek(…, "Volba")`. Jiná volba než 0–3 vypíše `Zadej číslo 0–3.` a znovu jen výzvu `Volba > `. `0` nebo konec vstupu skončí.
3. Typ 3 bez jediného člena vypíše `Nejdřív přidej člena týmu (volba 3).` a skončí.
4. `Vstup.text(…, "Název", "Název je povinný.")`.
5. `Vstup.datum(…, "Termín (DD.MM.RRRR)")`.
6. U typu 3 vypíše `Členové:`, každého jako `"  " + clen`, a pak `Vstup.vyber(…, "Číslo odpovědného člena (0 pro zpět)", clenove::najdi)`.
7. Založí položku přes `EvidencePolozek` a zavolá `ukladani.ulozAOznam(out, "Termín uložen: " + polozka)`.

**`ui/PolozkyUi.oznacHotove(Scanner scanner, PrintStream out, EvidencePolozek polozky, Ukladani ukladani)`:**
1. Bez otevřených položek vypíše `Žádná otevřená položka.`
2. Jinak `Vstup.vyber(…, "Číslo položky (0 pro zpět)", polozky::oznacHotovou)`.
3. Pak `ukladani.ulozAOznam(out, "Položka #N přesunuta do historie hotových.")`.

**`ClenoveUi` a `TymyUi`:**
- Nové signatury:
  - `ClenoveUi.spust(Scanner, PrintStream, EvidenceClenu, EvidenceTymu, EvidencePolozek, Ukladani)`,
  - `TymyUi.spust(Scanner, PrintStream, EvidenceClenu, EvidenceTymu, Ukladani)`.
- Každá úspěšná změna (přidání a odstranění člena, vytvoření a odstranění týmu, přidání a odebrání člena v týmu) se vypíše přes `ukladani.ulozAOznam(out, "<stávající zpráva>")`. Zprávy zůstávají stejné jako teď.
- **Ochrana:** když `polozky.jeClenVyuzity(cislo)`, odstranění člena vypíše `Člena nelze odstranit, je odpovědný za týmový úkol nebo má příspěvky.` a skončí. Kontroluje se hned po ověření, že člen existuje, ještě před varováním o týmech. Bez toho by v souboru zůstaly odkazy na neexistujícího člena.
- `Main`: upravit jen volání `ClenoveUi.spust(…)` na novou signaturu s `new EvidencePolozek()` a `() -> { }`. Ve vlně 3 Dan `Main` přepíše.

**Testy:**
- `PolozkyUiTest`: všechny tři typy, opravy chybného data, prázdného názvu, neplatného typu a neexistujícího člena, týmový úkol bez členů, `0` ve volbě typu a v číselných krocích, dokončení včetně už hotové a neexistující položky a že se zavolalo `uloz()`.
- Úprava stávajících testů UI na nové signatury a test ochrany při mazání.

### Dan – `SouborPrehledu` a ukázková data

**`data/SouborPrehledu`:**
- `public SouborPrehledu(Path soubor)` (`null` vyhodí `IllegalArgumentException`) a `public Path getSoubor()`.
- `public void uloz(EvidenceClenu clenove, EvidenceTymu tymy, EvidencePolozek polozky) throws IOException`.
- `public boolean nacti(EvidenceClenu clenove, EvidenceTymu tymy, EvidencePolozek polozky) throws IOException`:
  - vrací `false`, když soubor neexistuje (první spuštění = prázdný přehled),
  - jinak naplní **prázdné** evidence a vrátí `true`.

**Formát `prehled.txt`** (UTF-8, konce řádků `\n`, každý řádek přes `ZaznamTxt`):
```
PREHLED;1
CITAC;CLEN;<další číslo člena>
CITAC;TYM;<další pořadí týmu>
CITAC;POLOZKA;<další číslo položky>
CLEN;<číslo>;<jméno>
TYM;<kód>;<cíl>;<čísla členů oddělená čárkou, může být prázdné>
POLOZKA;ZKOUSKA|OSOBNI_UKOL;<číslo>;<název>;<DD.MM.RRRR>;OTEVRENA|HOTOVA
POLOZKA;TYMOVY_UKOL;<číslo>;<název>;<DD.MM.RRRR>;OTEVRENA|HOTOVA;<číslo odpovědného člena>
PRISPEVEK;<číslo úkolu>;<číslo autora>;<DD.MM.RRRR>;<popis>
```

**Uložení:**
1. Záznamy jdou v tomto pořadí: hlavička, 3 čítače, členové podle čísla, týmy v pořadí vytvoření, položky podle čísla, příspěvky podle čísla úkolu a v pořadí zápisu.
2. Zapisuje se do `<soubor>.tmp` a pak se soubor nahradí přes `Files.move(…, REPLACE_EXISTING, ATOMIC_MOVE)`. Když systém atomický přesun neumí, použije se samotné `REPLACE_EXISTING`. `.tmp` se maže ve `finally`.

**Načtení:**
1. Čte se přes `Files.readAllLines(soubor, StandardCharsets.UTF_8)`, takže projdou konce řádků `\n` i `\r\n` (Windows). Soubor, který není v UTF-8 (`MalformedInputException`), vyhodí `IOException` „prehled.txt: soubor není v kódování UTF-8.“
2. První řádek musí být přesně `PREHLED;1`, jen BOM na začátku se ignoruje. Jinak chyba na řádku 1. Další prázdné řádky se přeskočí.
3. Záznamy se zpracují v pořadí souboru, takže odkaz musí mířit na dříve načtený záznam.
4. Členové přes `obnov`. Týmy přes `obnov`: každé číslo člena musí existovat a **prázdné pole členů znamená tým bez členů** (`"".split(",")` by vrátil `[""]`). Položky přes `obnov`.
5. Příspěvky přes `TymovyUkol.pridejPrispevek`. Příspěvek k položce, která není týmový úkol, je chyba.
6. Stav `HOTOVA` se nastaví **až po načtení všech příspěvků**. Pak se nastaví čítače.
   - Každý čítač smí být v souboru nejvýš jednou a musí být kladný.
   - Chybějící čítač nevadí, protože `obnov` ho posouvá samo.
   - Příliš malý čítač vyhodí chybu z `nastav…` jako `prehled.txt: <důvod>` (bez čísla řádku).
7. Každá jiná chyba vyhodí `IOException` se zprávou `prehled.txt, řádek N: <důvod>`. Patří sem špatný počet polí, neznámý typ záznamu, položky, stavu nebo čítače, neplatné číslo nebo datum, neexistující odkaz a výjimka z modelu. Použije se název souboru, ne celá cesta, řádky se číslují od 1 a původní výjimka se předá jako `cause`.

**`ukazka/prehled.txt`** jsou ukázková data přesně podle [kontrolního scénáře](#kontrolní-scénář).

**Testy (`SouborPrehleduTest`, `@TempDir`):**
- **kontrola po restartu**: uložení a načtení zachová všechny členy, týmy a členství, položky se stavem, odpovědné členy, příspěvky s autory, daty a pořadím a všechny tři čítače (smazané číslo člena se nepoužije znovu),
- vazby vedou na **stejné objekty**: `assertSame(clenove.najdi(1), ukol.getOdpovedny())` a totéž pro autora příspěvku,
- tým bez členů přežije restart,
- hodnota se středníkem a zpětným lomítkem,
- konce řádků `\r\n` se načtou,
- chybějící soubor,
- každý druh chyby s číslem řádku a soubor, který není v UTF-8,
- že po uložení nezůstane `.tmp`,
- načtení `ukazka/prehled.txt`.

---

## Vlna 3 – Dan: `Aplikace`, propojení a odevzdání

**`cz.vse.prehled.Aplikace`:**
- Konstruktor `public Aplikace(Scanner scanner, PrintStream out, Clock hodiny, Path cesta)`:
  - `null` vyhodí `IllegalArgumentException`,
  - vytvoří tři evidence a atribut `soubor = new SouborPrehledu(cesta)`,
  - vytvoří `Ukladani` jako lambdu `() -> soubor.uloz(clenove, tymy, polozky)`.
- `public boolean spust()`:
  1. Načte data. Při `IOException` vypíše `Data se nepodařilo načíst: <zpráva>` a `Oprav nebo přejmenuj soubor <cesta> a spusť aplikaci znovu.` (`<cesta>` je `soubor.getSoubor()` tak, jak byla zadaná) a vrátí `false`. Soubor se v tom případě nikdy nepřepíše.
  2. Vypíše `Menu.uvitani(dnes)` a hlavní menu jako dosud.
  3. Volby:
     - 1 → `PrehledUi.zobrazPrehled`,
     - 2 → `PolozkyUi.pridejTermin`,
     - 3 → `ClenoveUi.spust`,
     - 4 → `PrehledUi.pridejPrispevek`,
     - 5 → `PrehledUi.zobrazDetail`,
     - 6 → `PolozkyUi.oznacHotove`,
     - 0 → `Na shledanou.` a `true`.
  4. Konec vstupu v hlavním menu aplikaci ukončí bez dalšího výpisu a vrátí `true`.
- „Dnes“ je `LocalDate.now(hodiny)`.

**`Main`:**
- `java -jar target/studijni-prehled.jar [soubor]`, výchozí soubor je `prehled.txt` v aktuální složce.
- Systémová vlastnost `-Dprehled.dnes=DD.MM.RRRR` nastaví pevné datum pro předvedení. Neplatné datum vypíše chybu na `System.err` a skončí kódem 1.
- Při `false` ze `spust()` skončí kódem 1.
- `Scanner` dostane kódování konzole (`System.console().charset()`, jinak `Charset.defaultCharset()`), aby fungovala diakritika na Windows.
- Logika data je v package-private `static Clock vytvorHodiny(String datum)`.

**`AplikaceTest`:**
1. Přehraje kontrolní scénář nad kopií `ukazka/prehled.txt` v `@TempDir` s pevnými hodinami 07.12.2026 a ověří výstup.
2. Spustí aplikaci znovu nad stejným souborem a ověří řádek `Odpovídá Klára | Poslední příspěvek 07.12.2026`.
3. Ověří poškozený soubor (`false` a soubor beze změny) a konec vstupu.

**README** obsahuje:
- popis a tým s rozdělením práce,
- spuštění a ovládání a formát souboru,
- předvedení: zkopírovat `ukazka/prehled.txt` do `prehled.txt` v kořeni repa (je v `.gitignore`) a spustit `java "-Dprehled.dnes=07.12.2026" -jar target/studijni-prehled.jar`. Aplikaci nikdy nespouštět přímo nad `ukazka/prehled.txt`, přepsala by testovací data. Uvozovky kolem `-D…` jsou kvůli Windows PowerShellu.
- spuštění přes Maven pro Windows (`.\mvnw.cmd -q compile exec:java`),
- odkaz na tuto specifikaci,
- tabulku „jak plníme zadání“,
- [vědomé odchylky od návrhu](#vědomé-odchylky-a-doplnění-oproti-pdf).

---

## Kontrolní scénář

Odpovídá kapitole 7 PDF, jen je doplněný o skupinu „Později“ a historii. **`ukazka/prehled.txt`:**
```
PREHLED;1
CITAC;CLEN;5
CITAC;TYM;3
CITAC;POLOZKA;7
CLEN;1;Klára
CLEN;2;Tomáš
CLEN;3;Eva
TYM;A;Webová prezentace;1,2
TYM;B;Semestrální práce v Javě;1,3
POLOZKA;ZKOUSKA;1;Programování v Javě;10.12.2026;OTEVRENA
POLOZKA;TYMOVY_UKOL;2;Prezentace;11.12.2026;OTEVRENA;1
POLOZKA;OSOBNI_UKOL;3;Domácí úloha;06.12.2026;OTEVRENA
POLOZKA;ZKOUSKA;4;Matematika;18.12.2026;OTEVRENA
POLOZKA;OSOBNI_UKOL;5;Esej z ekonomie;01.12.2026;HOTOVA
POLOZKA;TYMOVY_UKOL;6;Analýza požadavků;04.12.2026;HOTOVA;3
PRISPEVEK;6;3;03.12.2026;Sepsala jsem požadavky\; prošli jsme je spolu.
```
Čítač členů je 5, i když nejvyšší člen má číslo 3: člen #4 byl smazaný a jeho číslo se znovu nepoužije.

**Vstup** (dnes = 07.12.2026), jedna hodnota na řádek: `1`, `1`, `4`, `2`, `1`, `Připravila jsem osnovu prezentace.`, `5`, `2`, `1`, `2`, `3`, `0`, `0`.

**Výstup musí obsahovat v tomto pořadí:**
1. blok přehledu přesně tak, jak je ve formátu u `PrehledTerminu` výše (začíná řádkem `Otevřené položky`),
2. `Příspěvek uložen.`,
3. `#2 Prezentace | Otevřená | Termín 11.12.2026` a hned na dalším řádku `07.12.2026 | Klára | Připravila jsem osnovu prezentace.`,
4. `Historie hotových položek`, `  #5 Osobní úkol | Esej z ekonomie | 01.12.2026`, `  #6 Týmový úkol | Analýza požadavků | 04.12.2026` a `     03.12.2026 | Eva | Sepsala jsem požadavky; prošli jsme je spolu.` (každé na samostatném řádku, hned za sebou),
5. `  #1 Klára [A, B]`, `  #2 Tomáš [A]` a `  #3 Eva [B]`,
6. `Na shledanou.`

Po skončení soubor navíc obsahuje řádek `PRISPEVEK;2;1;07.12.2026;Připravila jsem osnovu prezentace.` hned před příspěvkem úkolu 6. Po novém spuštění přehled ukáže `     Odpovídá Klára | Poslední příspěvek 07.12.2026`.

Scénář odpovídá ukázce běhu v kapitole 7 návrhu.

---

## Jak projekt plní zadání

| Požadavek | Kde |
|---|---|
| ≥ 4–5 doménových tříd, jedna odpovědnost | `model/*`, `logika/*`, `ui/*`, `data/*` |
| Zapouzdření | `private` atributy, změny stavu jen metodami (`oznacJakoHotovou`, `pridejPrispevek`), nemodifikovatelné kolekce |
| Dědičnost / rozhraní | `StudijniPolozka` → `Zkouska`, `OsobniUkol`, `TymovyUkol`, rozhraní `Ukladani` s default metodou |
| Kolekce | `ArrayList`, `HashMap`, `LinkedHashMap`, `TreeSet`, `EnumMap` |
| Stream API a lambdy | `EvidencePolozek`, `PrehledTerminu`, `EvidenceTymu.tymyClena`, `Vstup.vyber(…, clenove::najdi)` |
| Soubor a výjimky | `SouborPrehledu`, `ZaznamTxt`, `try-catch` u čísel a dat (`Vstup`, `Terminy`) |
| Testy | JUnit u každé části, kontrola po restartu, celý scénář v `AplikaceTest` |
| Git a Maven | větve každého člena, merge `--no-ff`, CI na GitHubu |

## Vědomé odchylky a doplnění oproti PDF

- **Ochrana při mazání člena.** Člena, který je odpovědný za týmový úkol nebo je autorem příspěvku, nejde smazat. PDF 4.5 to neřeší, ale bez toho by v `prehled.txt` zůstaly odkazy na neexistujícího člena a data by po restartu nešla načíst.
- **`Odpovídá … | Zatím bez příspěvku`** je jen u týmových úkolů ve skupině „Dnes a dalších 7 dní“, jak říká PDF 4.3 („u blížících se týmových úkolů“). Úkol po termínu bez příspěvku je vidět ve skupině „Po termínu“ a jeho stav ukáže detail.
- **Výběr čísla.** Před zadáním čísla úkolu nebo člena se vypíše seznam možností a výzvy mají „(0 pro zpět)“. Ukázka v PDF 7 to zjednodušuje.
- **Předvedení s pevným datem** přes `-Dprehled.dnes`, aby šla ukázka z PDF (7. 12. 2026) zopakovat kdykoli.

## Opravy po mergi

Když se chyba najde až po mergi (při kontrole, v testu celého běhu nebo u ruční zkoušky):
- Opravuje ji **vlastník souboru**, ne ten, kdo ji našel.
- Vlastník si udělá novou větev z aktuálního `main`: `<jméno>/oprava-<co>`, např. `palenik/oprava-odsazeni`.
- Oprava jde stejným postupem po krocích, s testem, který chybu zachytí, a merge postupem níže.
- Kdo na opravu čeká, nic nepřepisuje ani nerebasuje. Až je oprava v `main`, udělá si ve své větvi `git merge --no-edit main`.

## Jak se merguje

Nová větev vždy z aktuálního `main`:
```bash
git switch main
git pull --ff-only
git switch -c <větev>
```

Práce s commity po krocích, pak push a merge:
```bash
git push -u origin <větev>
git switch main
git pull --ff-only
git merge --no-ff --no-edit <větev>
./mvnw -B clean verify
git push
```

- Ve Windows PowerShellu se místo `./mvnw` píše `.\mvnw.cmd`.
- `--no-ff` nechá větev vidět v historii, `--no-edit` zabrání otevření editoru a `--ff-only` nedovolí `git pull`, aby potichu přepsal lokální merge.
- Když `git push` neprojde kvůli mezitím pushnutému `main`, spusť `git pull --no-rebase --no-edit`, znovu `./mvnw -B clean verify` a pak `git push`.
- Když `./mvnw -B clean verify` po mergi **neprojde**, nepushuj. Lokální merge vrátí `git reset --hard origin/main`. To smí jen člověk a jen když nemá žádné necommitnuté změny. Pak se chyba opraví ve větvi.
- Nikdy se nepoužívá squash, rebase sdíleného `main` ani `git push --force`.
- Commity dělá každý sám ze svého účtu, po malých krocích.
