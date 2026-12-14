# Studijní a týmový přehled

Konzolová aplikace pro sledování termínů zkoušek, osobních a týmových úkolů, semestrální práce 4IT107. Aplikace ukáže, co je po termínu, co se blíží v nejbližších sedmi dnech a co přijde později. U týmových úkolů eviduje odpovědného člena a příspěvky jednotlivých členů. Data se ukládají do textového souboru `prehled.txt`, takže po novém spuštění nic nechybí.

Hotovo: všechny volby menu podle návrhu, ukládání a načítání `prehled.txt`, test celého běhu

## Tým a rozdělení práce

| Člen | Část |
|---|---|
| Petr Mrázek | studijní položky (`StudijniPolozka`, `Zkouska`, `OsobniUkol`), evidence položek (`EvidencePolozek`), testy týmového úkolu |
| Jan Páleník | členové a příspěvky (`ClenTymu`, `Prispevek`), přehled termínů a detail (`PrehledTerminu`, `PrehledUi`) |
| Jan Dolejší | termíny a skupiny (`Terminy`, `Skupina`), členové a pracovní týmy (`EvidenceClenu`, `EvidenceTymu`, `PracovniTym`, `ClenoveUi`, `TymyUi`), vstup (`Vstup`), přidání termínu a dokončení (`PolozkyUi`) |
| Danila Anikin | Maven, CI a menu (`Menu`), týmový úkol (`TymovyUkol`), soubor (`ZaznamTxt`, `SouborPrehledu`, `Ukladani`), propojení aplikace (`Aplikace`, `Main`), test celého běhu |

Přesné rozhraní mezi částmi, texty hlášek a formát souboru jsou v [docs/SPECIFIKACE.md](docs/SPECIFIKACE.md).

## Sestavení a testy

Potřeba je jen Java 21 nebo novější, Maven se stáhne sám přes Maven Wrapper.

```bash
./mvnw clean verify
```

Ve Windows PowerShellu:

```powershell
.\mvnw.cmd clean verify
```

Příkaz přeloží projekt, spustí všechny testy JUnit a vytvoří `target/studijni-prehled.jar`.

## Spuštění

```bash
java -jar target/studijni-prehled.jar
```

- Bez parametru aplikace pracuje se souborem `prehled.txt` v aktuální složce. Jiný soubor se zadá parametrem: `java -jar target/studijni-prehled.jar muj-prehled.txt`.
- Při prvním spuštění soubor neexistuje a přehled je prázdný. Soubor vznikne po první změně.
- Datum „dnes“ se dá pro předvedení pevně nastavit: `java "-Dprehled.dnes=07.12.2026" -jar target/studijni-prehled.jar`. Uvozovky kolem `-D…` jsou potřeba ve Windows PowerShellu.
- Přes Maven: `./mvnw -q compile exec:java`, ve Windows `.\mvnw.cmd -q compile exec:java`.

Když soubor nejde načíst (je poškozený nebo není v UTF-8), aplikace vypíše řádek s chybou a skončí. Soubor nepřepíše, aby se data neztratila.

## Ovládání

```
1  Zobrazit přehled       otevřené položky po skupinách, nebo historie hotových
2  Přidat termín          zkouška, osobní úkol, nebo týmový úkol s odpovědným členem
3  Členové týmu           přidání a odstranění členů, pracovní týmy A, B, … a jejich členové
4  Přidat příspěvek       zápis práce člena k otevřenému týmovému úkolu
5  Zobrazit detail        stav položky a všechny příspěvky týmového úkolu
6  Označit jako hotové    přesun položky do historie hotových
0  Konec
```

- Datum se zadává ve tvaru `DD.MM.RRRR`.
- U výzev s textem „(0 pro zpět)“ se nulou vrátíš o krok zpět, bez jakékoli změny.
- Po chybném vstupu aplikace vypíše, co je špatně, a zeptá se znovu.
- Každá změna se hned uloží do souboru. Teprve potom aplikace oznámí, že je uložená.

## Předvedení podle návrhu

Ukázková data v `ukazka/prehled.txt` odpovídají ukázce běhu v kapitole 7 návrhu (dnes = 07.12.2026):

```bash
./mvnw clean package
cp ukazka/prehled.txt prehled.txt
java "-Dprehled.dnes=07.12.2026" -jar target/studijni-prehled.jar
```

Ve Windows PowerShellu je druhý řádek `Copy-Item ukazka\prehled.txt prehled.txt`. Soubor `prehled.txt` v kořeni repozitáře je v `.gitignore`. Aplikaci nikdy nespouštěj přímo nad `ukazka/prehled.txt`, přepsala by data, se kterými počítají testy.

Kontrolní průchod: `1`, `1` ukáže přehled, `4`, `2`, `1` a popis přidá Klářin příspěvek k prezentaci, `5`, `2` ukáže detail, `1`, `2` historii, `3` členy s týmy, `0` zpět a `0` konec.

## Formát souboru `prehled.txt`

Textový soubor v UTF-8, jeden záznam na řádek, pole oddělená středníkem. Středník uvnitř textu se zapíše jako `\;` a zpětné lomítko jako `\\`.

```
PREHLED;1
CITAC;CLEN;5
CITAC;TYM;3
CITAC;POLOZKA;7
CLEN;1;Klára
TYM;A;Webová prezentace;1,2
POLOZKA;ZKOUSKA;1;Programování v Javě;10.12.2026;OTEVRENA
POLOZKA;TYMOVY_UKOL;2;Prezentace;11.12.2026;OTEVRENA;1
PRISPEVEK;6;3;03.12.2026;Sepsala jsem požadavky\; prošli jsme je spolu.
```

- `PREHLED;1` je hlavička s verzí formátu.
- `CITAC` jsou další volná čísla členů, týmů a položek. Číslo smazaného člena se tak znovu nepoužije.
- `CLEN` je číslo a jméno člena.
- `TYM` je kód, cíl a čísla členů oddělená čárkou (prázdné pole = tým bez členů).
- `POLOZKA` je typ (`ZKOUSKA`, `OSOBNI_UKOL`, `TYMOVY_UKOL`), číslo, název, termín a stav (`OTEVRENA`, `HOTOVA`). U týmového úkolu je navíc číslo odpovědného člena.
- `PRISPEVEK` je číslo úkolu, číslo autora, datum a popis.

Ukládá se nejdřív do `prehled.txt.tmp`, který pak nahradí původní soubor. Když zápis selže, původní data zůstanou celá.

## Jak projekt plní zadání

| Požadavek | Kde |
|---|---|
| Doménové třídy s jednou odpovědností | `model/*` (data), `logika/*` (evidence a pravidla), `ui/*` (konzole), `data/*` (soubor) |
| Zapouzdření | `private` atributy, stav se mění jen metodami (`oznacJakoHotovou`, `pridejPrispevek`), kolekce se ven vrací jen pro čtení |
| Dědičnost a rozhraní | abstraktní `StudijniPolozka` a potomci `Zkouska`, `OsobniUkol`, `TymovyUkol`, rozhraní `Ukladani` s `default` metodou |
| Kolekce | `ArrayList` (položky, příspěvky), `HashMap` (členové), `LinkedHashMap` (týmy), `TreeSet` (členové týmu), `EnumMap` (skupiny přehledu) |
| Stream API a lambdy | řazení a filtrování v `EvidencePolozek`, skupiny v `PrehledTerminu`, `EvidenceTymu.tymyClena`, zápis v `SouborPrehledu`, `Vstup.vyber(…, clenove::najdi)` |
| Práce se souborem | `SouborPrehledu` a `ZaznamTxt`: UTF-8, vlastní escapování středníku, bezpečné přepsání přes dočasný soubor |
| Výjimky | `IllegalArgumentException` u chybného vstupu, `IllegalStateException` u porušení stavu, `IOException` s číslem řádku u poškozeného souboru, `try-catch` u čísel a dat |
| Testy | JUnit u každé části, kontrola dat po restartu, celý scénář z návrhu v `AplikaceTest` |
| Git a Maven | Maven Wrapper, vlastní větve každého člena a merge `--no-ff`, CI na GitHubu (Linux a Windows, Java 21 a 25) |

## Vědomé odchylky a doplnění oproti návrhu

- **Ochrana při mazání člena.** Člena, který je odpovědný za týmový úkol nebo je autorem příspěvku, nejde smazat. Jinak by v `prehled.txt` zůstaly odkazy na neexistujícího člena a data by po restartu nešla načíst.
- **„Odpovídá … | Zatím bez příspěvku“** se ukazuje jen u týmových úkolů ve skupině „Dnes a dalších 7 dní“, protože návrh mluví o blížících se úkolech. Stav ostatních ukáže detail.
- **Výběr čísla.** Před zadáním čísla úkolu nebo člena se vypíše seznam možností a výzva má „(0 pro zpět)“. Ukázka v návrhu to zjednodušuje.
- **Předvedení s pevným datem** přes `-Dprehled.dnes`, aby šla ukázka z návrhu (7. 12. 2026) zopakovat kdykoli.
