# Część 4: zacznij tutaj

Dokument dla osoby prowadzącej część 4. Opisuje Twoją rolę, co jest gotowe, co zostało do zrobienia, jak sprawdzić, że wszystko działa, i jak uniknąć typowych wpadek. Szczegóły prowadzenia (rozwiązania, typowe błędy uczestników, odpowiedzi do dyskusji) są w [PRZEWODNIK-PROWADZACEGO.md](PRZEWODNIK-PROWADZACEGO.md). Ten plik mówi, **od czego zacząć**.

## Twoja rola

- **Czas:** 65 min, od 0:55 do 2:00. To połowa zajęć i jedyna część, w której pracują uczestnicy.
- **Slajdy:** 45–58 według [PLAN-PREZENTACJI.md](../../PLAN-PREZENTACJI.md#część-4--zadania-omówienia-i-praca-własna).
- **Przejęcie:** część 3 kończy się slajdem „Od przykładu do zadań”, który zapowiada trzy zadania i oddaje Ci głos. Nie trzeba powtarzać teorii, wystarczy odsyłać do slajdów.
- **Przebieg:** uruchomienie startera (5 min) → trzy zadania po 11 min (1 min polecenie, 7 min kod, 3 min rozwiązanie) → link do wersji wzorcowej (2 min) → dyskusja (10 min) → praca własna (15 min).
- **Najważniejsze:** pilnujesz czasu. Po 7 minutach pokazujesz rozwiązanie, nawet jeśli nie wszyscy skończyli. Zadania są niezależne, więc nikt nie zostaje zablokowany na następnym.

## Co jest gotowe

| Element | Gdzie | Uwagi |
|---|---|---|
| Wersja wzorcowa z opcją **Jako zdjęcie** | kod w repozytorium (`app/`) | Wszystkie 12 testów instrumentacyjnych przechodzi na emulatorze API 36 |
| Generator startera i paczek ZIP | [make_starter.py](make_starter.py) | Tworzy `dist/` z dwoma projektami i ZIP-ami |
| Instrukcja dla uczestników | [TASK.md](TASK.md) | Trafia do obu ZIP-ów |
| Przewodnik prowadzącego | [PRZEWODNIK-PROWADZACEGO.md](PRZEWODNIK-PROWADZACEGO.md) | Harmonogram, kod rozwiązań, błędy uczestników, odpowiedzi |
| Zrzuty do slajdów | [zrzuty/](zrzuty/) i [../czesc3/zrzuty/](../czesc3/zrzuty/) | Karta, panel udostępniania, dialog zgody, odmowa, panel powiadomień |

Luki w starterze:

| Luka | Plik | Co uzupełnia uczestnik |
|---|---|---|
| 1a | `ProductActivity.kt` | Jawny `Intent` do `ProductCheckService` z ID produktu i `startService()` |
| 1b | `ProductResultReceiver.kt` | `onReceive()`: sprawdzenie akcji, odczyt statusu i ID, wywołanie `onResult` |
| 2a | `ProductSharing.kt` | `ProductFileProvider.uriFor(context, file)` zamiast `Uri.EMPTY` |
| 2b | `ProductSharing.kt` | `type = "image/png"`, `EXTRA_STREAM`, `FLAG_GRANT_READ_URI_PERMISSION` |
| 3a | `ProductActivity.kt` | `requestNotification()`: na API 33+ bez zgody uruchom launcher, w przeciwnym razie `publishNotification()` |
| 3b | `ProductActivity.kt` | Callback launchera: zgoda → publikacja, odmowa → komunikat |

## Co należy zrobić

### 1. Slajdy 45–58 (główna praca)

We wspólnym decku są na razie tylko slajdy części 1. Twoje dojdą na końcu. Użyj układu „Lab 4 - slajd merytoryczny”, tego samego co w pozostałych częściach. Treść każdego slajdu opisuje [plan](../../PLAN-PREZENTACJI.md#slajdy-do-ćwiczeń), a materiały do nich:

| Slajd | Co ma pokazać | Skąd wziąć |
|---|---|---|
| 45 Uruchom starter | Gdzie jest ZIP (Files), folder z `settings.gradle.kts`, wybór emulatora API 33+, zrzut karty | [zrzuty/karta-start.png](zrzuty/karta-start.png), sekcja „Uruchomienie” w TASK.md |
| 46 Mapa TODO | Tabela luk 1a–3b: plik, efekt, slajdy z teorią. Jak szukać `TODO(UCZESTNIK)` (`Ctrl+Shift+F`) | Tabela „Mapa luk” z TASK.md |
| 47 / 50 / 53 Polecenia | Jedno zdanie polecenia, pliki, limit 7 min, odsyłacz do teorii | Polecenia w przewodniku |
| 48 / 51 / 54 Sprawdzenie | Oczekiwany efekt, który zostaje na ekranie podczas pracy | `zrzuty/zad2-panel-grafika.png`, `zrzuty/zad3-dialog.png`, `zrzuty/zad3-panel.png` |
| 49 / 52 / 55 Rozwiązania | Krótki kod, maksymalnie 10 linii na slajd | Bloki kodu w przewodniku |
| 56 Materiały | Link do wersji wzorcowej i TASK.md | Files kanału grupy |
| 57 Dyskusja | 4–5 pytań | „Slajd 57” w przewodniku (z odpowiedziami do notatek) |
| 58 Praca własna | Trzy rozszerzenia: co, gdzie w kodzie, jak sprawdzić | „Praca własna” w TASK.md |

Odpowiedzi i kod rozwiązań wpisz do **notatek prelegenta**, nie na slajdy pytań.

### 2. Paczki dla uczestników

W PowerShellu, w głównym folderze repozytorium:

```powershell
python docs/czesc4/make_starter.py
```

Wrzuć `dist/Karta-produktu-starter.zip` oraz `TASK.md` na **Files** kanału grupy najlepiej dzień przed zajęciami. `dist/Karta-produktu-wzorcowa.zip` udostępnij dopiero na slajdzie 56. Do Files trafia też PDF całej prezentacji.

### 3. Numery slajdów w odsyłaczach

Część 1 ma 17 slajdów zamiast planowanych 16, więc numery w gotowym decku mogą przesunąć się o jeden. Po złożeniu decku sprawdź odsyłacze „slajdy 8–12”, „17–23”, „25–27”, „36–37”, „40–43” na swoich slajdach i w TASK.md. Po zmianie TASK.md uruchom `make_starter.py` ponownie.

### 4. Próba

Przejdź całość raz z zegarkiem, rozwiązując luki samodzielnie w świeżo rozpakowanym starterze. Siedem minut na zadanie to niewiele, więc warto wiedzieć, ile zajmuje to Tobie.

## Jak zweryfikować

| Co sprawdzasz | Jak | Oczekiwany wynik |
|---|---|---|
| Wersja wzorcowa działa | Android Studio → otwórz repozytorium → **Run** na Medium Phone API 36 | Karta „Słuchawki Nova” i działające wszystkie przyciski |
| Testy wersji wzorcowej | Zakładka Gradle → `app` → `verification` → `connectedDebugAndroidTest` | 12/12 (zobacz FAQ o niestabilnym teście) |
| Starter się generuje | `python docs/czesc4/make_starter.py` | „gotowe: …starter.zip”. Jeśli skrypt zgłasza, że nie znalazł fragmentu, ktoś zmienił kod w tym miejscu (FAQ) |
| Starter jak u uczestnika | Rozpakuj ZIP do nowego folderu → File → Open → Gradle Sync → Run | Kompiluje się. „Sprawdź dostępność” nic nie zmienia, „Jako zdjęcie” pokazuje „No apps can perform this action.”, „Pokaż powiadomienie” pokazuje komunikat. Aplikacja się nie zamyka |
| Każda luka osobno | W starterze wklej rozwiązanie jednego zadania z przewodnika → Run → sprawdź efekt → powtórz dla kolejnego | Zadanie 1: „Produkt dostępny” i `onDestroy` w Logcat (`tag:ProductCheckService`). Zadanie 2: panel „Sharing image” z podglądem. Zadanie 3: dialog, potem powiadomienie |
| Obie ścieżki zgody | Odinstaluj aplikację → Run → „Pokaż powiadomienie” → **Don't allow**. Potem znów odinstaluj → **Allow** | Odmowa: „Brak zgody na powiadomienia…”. Zgoda: „Powiadomienie opublikowane.” i dotknięcie otwiera kartę |
| Różnice starter–wzorzec | `diff -r` folderów w `dist/` (Git Bash) | Różnią się tylko trzy pliki: `ProductActivity.kt`, `ProductResultReceiver.kt`, `ProductSharing.kt` |

Sprawdzone 10.12: generator, kompilacja startera, zachowanie startera bez rozwiązań, wersja wzorcowa (testy i lint) oraz ręcznie panel udostępniania obrazu. **Nie zostało sprawdzone** wklejanie rozwiązań do startera luka po luce. To zrób w ramach próby.

## Wpadki, których łatwo uniknąć

- **Emulator API 37.** Plan mówi, że testy szły na „Medium Phone API 37”, ale na naszych komputerach ten obraz się zawiesza. Używaj **Medium Phone (API 36)** i takiego zalecaj uczestnikom. Do zadania 3 potrzebne jest API 33+.
- **Dialog zgody pojawia się tylko raz.** Jeśli „Allow” było już kliknięte, na pokazie dialogu nie będzie. Przed zadaniem 3 odinstaluj aplikację albo zresetuj zgodę (polecenia `pm revoke` w przewodniku). Po dwóch odmowach Android już w ogóle nie pyta.
- **Pokazywanie rozwiązań na starterze.** Pokaz rób na wersji wzorcowej albo na starterze, w którym już wkleiłeś rozwiązanie. Nie pisz kodu na żywo, bo na to nie ma czasu.
- **`connectedDebugAndroidTest` odinstalowuje aplikację.** Po testach kliknij **Run** jeszcze raz przed pokazem.
- **Ręczne poprawki w `dist/`.** Ten folder jest generowany i ignorowany przez git. Zmiany wprowadzaj w kodzie aplikacji albo w `make_starter.py` i generuj ponownie, inaczej przepadną.
- **Wersja wzorcowa za wcześnie na Files.** Wtedy część osób skopiuje rozwiązania zamiast pisać. Udostępnij ją na slajdzie 56.
- **Przycisk „Udostępnij kartę” znika po wybraniu zdjęcia.** Zdjęcie wypycha go niżej, więc trzeba przewinąć kartę. Uprzedź o tym w zadaniu 2.
- **Numery slajdów w TASK.md** odnoszą się do planu. Jeśli w PDF-ie są inne, popraw je i wygeneruj paczki ponownie (punkt 3).
- **Gradle u uczestnika** zgłasza `jlink ... does not exist`. Rozwiązanie jest w TASK.md: Gradle JDK = *JetBrains Runtime 25*.

## FAQ

**Czy mogę zmieniać kod aplikacji?**
Tak. Potem uruchom `make_starter.py`. Jeśli zmiana dotyczy fragmentu, który skrypt zamienia na lukę, skrypt przerwie z komunikatem i nazwą luki. Wtedy popraw w `make_starter.py` tekst `old` tej luki, żeby odpowiadał nowemu kodowi.

**Jak zmienić treść luki albo podpowiedzi w komentarzu `TODO`?**
W `make_starter.py`, w liście `GAPS`. Każda luka to krotka: numer, plik, fragment z wersji wzorcowej (musi występować w pliku dokładnie raz) i tekst, który go zastępuje. Podpowiedzi dla uczestników są w TASK.md.

**Dlaczego luki są tak małe?**
Na każde zadanie jest 7 minut, z czego część zajmuje znalezienie pliku i uruchomienie. Luka ma sprawdzać zrozumienie mechanizmu (jawny intent, URI z FileProvidera, warunek zgody), a nie szybkość pisania.

**Czy zadania naprawdę są niezależne?**
Tak. Starter kompiluje się bez żadnej uzupełnionej luki, a każde zadanie dotyczy innej funkcji karty. Luki 1a, 3a i 3b są w tym samym pliku, ale w różnych metodach.

**Co, jeśli uczestnik ma emulator z API poniżej 33?**
Zadania 1 i 2 działają. W zadaniu 3 nie zobaczy dialogu, bo na starszym Androidzie zgoda nie jest potrzebna i powiadomienie pojawia się od razu (o ile kod ma warunek `SDK_INT`). Może sprawdzić dialog u sąsiada.

**`ProductNotificationTest` czasem nie przechodzi. Czy coś jest zepsute?**
Nie. Test czasem sprawdza panel, zanim powiadomienie zdąży się pojawić. Przy ponownym uruchomieniu przechodzi. Znany problem, opisany w [Postepy-projektu.md](../../Postepy-projektu.md).

**Co pokazać, gdy emulator zawiedzie w trakcie zajęć?**
Zrzuty z [zrzuty/](zrzuty/) i [../czesc3/zrzuty/](../czesc3/zrzuty/) pokrywają wszystkie trzy zadania. Warto mieć je na slajdach sprawdzenia (48, 51, 54) niezależnie od tego.

**Skąd na karcie zdjęcie do zadania 2?**
Nie jest potrzebne. Bez zdjęcia aplikacja generuje grafikę z nazwą i ceną, więc panel zawsze ma podgląd. Zdjęcie demo (`krakow.jpg`) można wybrać przyciskiem „Wybierz zdjęcie demo”, żeby pokazać, że udostępnia się właśnie ono.

**Co ma być w Files na kanale grupy?**
PDF prezentacji, `Karta-produktu-starter.zip`, `TASK.md`, a od slajdu 56 także `Karta-produktu-wzorcowa.zip`.

**Gdzie są odpowiedzi na pytania z dyskusji (slajd 57)?**
W przewodniku, w sekcji „Slajd 57”. Pytania o content providery i powiadomienia, zadawane osobie 3, mają odpowiedzi w [../czesc3/SCENARIUSZ.md](../czesc3/SCENARIUSZ.md).
