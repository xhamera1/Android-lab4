# Lab 4 — Integracja z platformą Android

[Wspólna prezentacja Lab 4 na SharePoincie](https://aghedupl-my.sharepoint.com/:p:/g/personal/pchamera_student_agh_edu_pl/IQAU2seGffEASpqTCAoYodKEAc1WCAqI5ZsmTJd7XS1gm14?e=njfVf9)

## Podział pracy i czas zajęć

| Osoba | Czas od startu | Slajdy | Co przygotowuje i prowadzi |
|---|---:|---:|---|
| 1 | 0:00–0:28 (28 min) | 1–17 | Otwarcie zajęć i komunikacja z innymi aplikacjami. Intenty jawne i niejawne, `ACTION_SEND`, systemowy panel udostępniania. Pokaz udostępnienia tekstu. |
| 2 | 0:28–0:55 (27 min) | 18–33 | Wynik operacji systemowej i dostęp do danych użytkownika. Activity Result API, Photo Picker, `Uri` i uprawnienia. Pokaz wyboru zdjęcia i anulowania. |
| 3 | 0:55–1:20 (25 min) | 34–49 | Powiadomienia lokalne. Kanały, `POST_NOTIFICATIONS`, `NotificationCompat`, `PendingIntent`. Pokaz odmowy, zgody i otwarcia karty z powiadomienia. |
| 4 | 1:20–2:00 (40 min) | 50–58 | Prowadzenie ćwiczeń. Składa starter i wersję wzorcową, przygotowuje instrukcję oraz mapę TODO, pilnuje czasu i omawia rozwiązania. |

**Forma zajęć.** Części 1–3 to wykład i pokazy na emulatorze prowadzone przez prezenterów. Uczestnicy uruchamiają projekt, uzupełniają kod i sprawdzają wyniki w części 4. Rozpiska obejmuje **58 slajdów**. Na slajdach technicznych wystarczy jeden schemat, zrzut ekranu albo krótki fragment kodu z komentarzem prowadzącego.

**Wspólna aplikacja — „Karta produktu”.** Jeden gotowy ekran z przykładowym produktem i trzema przyciskami: **Udostępnij**, **Wybierz zdjęcie**, **Pokaż powiadomienie**. Przykład nawiązuje do Gadżetowni z labu 3. Proponowany starter używa Kotlin, widoków XML i View Binding, jak wcześniejsze projekty. Dane produktu są lokalne, więc wszystkie trzy funkcje można wypróbować po uruchomieniu aplikacji bez internetu.

**Co wykorzystujemy z poprzednich zajęć.** Lab 1 wprowadził manifest, nawigację i podstawy uprawnień, a ćwiczenie filmowe dawało gotową listę i numerowane TODO. Lab 2 połączył demo z działającym szkieletem, mapą luk i podpowiedziami w `TASK.md`. Lab 3 pokazał, jak przypisać każdej luce konkretny plik, slajd i sposób sprawdzenia. W labie 4 przejmujemy ten format. Uprawnienia i manifest z labu 1 pokazujemy teraz w konkretnym przepływie, a nawiązanie do WorkManagera z labu 3 wystarczy przy omawianiu zastosowań powiadomień. [Zadanie z labu 1](../lab1/ZadanieLab1/ZadanieLab1/README.md) · [Instrukcja labu 2](../lab2/CatalogLab2-task/CatalogLab2/TASK.md) · [Slajdy 58–59 labu 3](../lab3/lab3-siec_i_synchronizacja_danych.pdf#page=58) · [Instrukcja labu 3](../lab3/Gadzetownia-task/gadzetownia-main/TASK.md)

## Część 1 — Intenty i komunikacja z innymi aplikacjami

1. **Integracja z platformą Android.** Tytuł przedmiotu, numer laboratorium, temat i skład zespołu.
2. **Plan zajęć.** Przedstaw trzy bloki wykładu i blok ćwiczeń. Na osi czasu zaznacz rozpoczęcie pracy ze starterem.
3. **Aplikacja „Karta produktu”.** Pokaż zrzut karty z danymi produktu i trzema przyciskami. Podpisz, która funkcja otwiera panel udostępniania, która picker, a która publikuje powiadomienie.
4. **Platforma obsługuje operacje poza ekranem aplikacji.** Pokaż schemat `Karta produktu → Android → aplikacja odbierająca tekst`. Opisz, gdzie powstają dane i gdzie użytkownik wybiera odbiorcę.
5. **Intent jako żądanie wykonania akcji.** Zdefiniuj `Intent` i powiąż go z `startActivity()` na schemacie od kliknięcia do uruchomienia aktywności.
6. **Co można zapisać w intencie.** Zestaw nazwę komponentu, akcję, dane lub typ MIME oraz extras. Do każdego pola dopisz konkretny przykład z prezentacji.
7. **Intent jawny.** Pokaż krótkie wywołanie z `ProductActivity::class.java` i wskaż klasę, która zostanie uruchomiona. Do tego przykładu wraca część o powiadomieniach.
8. **Intent niejawny.** Pokaż `ACTION_VIEW` z adresem HTTPS. Android dobiera aplikację, która może obsłużyć tę akcję i dane.
9. **Filtr intencji w manifeście.** Przypomnij wpis `MAIN` / `LAUNCHER` z labu 1, a następnie pokaż krótki filtr odbiorcy deklarujący obsługę `ACTION_SEND` dla `text/plain`.
10. **Jak system dobiera odbiorcę.** Na przykładzie tekstu prześledź dopasowanie akcji i typu MIME. Pokaż, skąd bierze się lista aplikacji w panelu.
11. **Dane udostępniane z karty.** Pokaż przykładową wiadomość z nazwą i ceną produktu. Wskaż, skąd funkcja udostępniania bierze gotowy tekst.
12. **Akcja** `ACTION_SEND`**.** Pokaż pierwszy fragment funkcji Kotlin, który tworzy intent do udostępnienia i ustawia typ `text/plain`.
13. **Treść w** `EXTRA_TEXT`**.** Rozwiń ten sam przykład o przekazanie gotowego tekstu przez `putExtra()`.
14. **Systemowy panel udostępniania.** Pokaż `Intent.createChooser()` i zrzut panelu. Wskaż podgląd treści oraz wybór aplikacji.
15. **Od przycisku do otwarcia panelu.** Złóż krótkie fragmenty w ciąg `onClick → shareProduct() → createChooser() → startActivity()`. Zaznacz miejsce, w którym zaczyna się działanie systemu.
16. **Powrót do karty po zamknięciu panelu.** Na dwóch zrzutach pokaż panel i kartę po naciśnięciu Wstecz. Wprowadź następną część przykładem wyboru zdjęcia, którego wynik aktualizuje kartę.
17. **Pokaz udostępniania na emulatorze.** Prowadzący uruchamia kartę, otwiera panel, pokazuje w nim tekst produktu i wraca do aplikacji.

**Czas.** 4 min na slajdy 1–3, 17 min na slajdy 4–16 i 7 min na pokaz ze slajdu 17. Osoba 1 przekazuje osobie 4 działającą funkcję udostępniania i opis oczekiwanego efektu TODO 1. [Intenty i filtry](https://developer.android.com/guide/components/intents-filters) · [Udostępnianie danych](https://developer.android.com/training/sharing/send)

## Część 2 — Activity Result API, Photo Picker i uprawnienia

18. **Operacja z wynikiem.** Na schemacie zaznacz przepływ `przycisk → ekran systemowy → wynik → aktualizacja karty`.
19. **Photo Picker w systemie Android.** Pokaż zrzut ekranu wyboru zdjęcia. Wybrany obraz trafi do podglądu na karcie produktu.
20. **Elementy Activity Result API.** Na jednym schemacie przedstaw kontrakt, launcher i callback. Podpisz, który element opisuje operację, który ją wywołuje, a który odbiera wynik.
21. **Wejście i wynik kontraktu.** Dla `ActivityResultContracts.PickVisualMedia()` pokaż wejściowy `PickVisualMediaRequest` i wynik `Uri?`.
22. **Rejestracja launchera.** Pokaż `registerForActivityResult` jako pole `ProductActivity` i wskaż miejsce na callback. Rejestracja odbywa się przy tworzeniu aktywności.
23. **Uruchomienie wyboru obrazu.** Przedstaw `launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))` w obsłudze przycisku „Wybierz zdjęcie”.
24. **Callback po wybraniu pliku.** Przejdź od zwróconego `Uri` do wywołania `showPreview(uri)`. Pokaż stan karty przed i po wyborze.
25. **Anulowanie wyboru.** Pokaż przypadek `null` i zachowanie dotychczasowego obrazu. Na schemacie zaznacz oba możliwe wyniki callbacku.
26. **Co oznacza** `content://`**.** Pokaż przykładowy `Uri` i wyjaśnij, że wskazuje treść udostępnioną przez dostawcę danych. Android pozwala odczytać ją przez `ContentResolver`.
27. **Podgląd obrazu w widoku XML.** Wskaż `ImageView` na layoucie i metodę `showPreview(uri)` w aktywności. Wyjaśnij, gdzie wynik systemowy staje się zmianą widoczną w aplikacji.
28. **Dostęp do wskazanego obrazu.** Pokaż, jak wybór w Photo Pickerze daje aplikacji dostęp do konkretnego zdjęcia bez proszenia o szeroki dostęp do galerii.
29. **Deklarowanie uprawnienia w manifeście.** Pokaż `uses-permission` dla `CAMERA` jako przykład bezpośredniego użycia aparatu. Powiąż deklarację z późniejszym sprawdzeniem stanu zgody.
30. **Sprawdzenie zgody przed użyciem funkcji.** Na krótkim przykładzie pokaż `ContextCompat.checkSelfPermission()` i warunek `PackageManager.PERMISSION_GRANTED`.
31. **Systemowa prośba o uprawnienie.** Pokaż osobny kontrakt `ActivityResultContracts.RequestPermission()`. Kliknięcie przycisku daje kontekst dla żądania, a callback zwraca `Boolean`.
32. **Co robi aplikacja po zgodzie i odmowie.** Schemat prowadzi do wykonania akcji po zgodzie albo komunikatu w aplikacji po odmowie. Zapowiedz zastosowanie tego wzorca do `POST_NOTIFICATIONS`.
33. **Pokaz Photo Pickera na emulatorze.** Prowadzący wybiera przygotowany obraz, pokazuje podgląd, otwiera picker ponownie i anuluje. Na karcie pozostaje poprzedni obraz.

**Czas.** 18 min na slajdy 18–32 i 9 min na pokaz ze slajdu 33. Osoba 2 przekazuje osobie 4 działający picker, przykładowy obraz i zachowanie na wypadek anulowania. [Activity Result API](https://developer.android.com/training/basics/intents/result) · [Photo Picker](https://developer.android.com/training/data-storage/shared/photo-picker) · [Uprawnienia w czasie działania](https://developer.android.com/training/permissions/requesting)

## Część 3 — Powiadomienia i powrót do aplikacji

34. **Powiadomienie lokalne.** Pokaż powiadomienie w panelu Androida. We wspólnej aplikacji publikuje je kliknięcie przycisku, a zakończenie synchronizacji jest przykładem zastosowania znanym z kontekstu labu 3.
35. **Elementy powiadomienia.** Na zrzucie podpisz małą ikonę, tytuł i treść. Zaznacz obszar, którego dotknięcie otwiera kartę.
36. **Zachowanie na różnych wersjach Androida.** Na osi zaznacz kanały powiadomień od API 26 i zgodę `POST_NOTIFICATIONS` od API 33. Starter celuje w API 33 lub nowsze, więc aplikacja decyduje, kiedy poprosić użytkownika o zgodę.
37. **Parametry kanału.** Pokaż stałe ID, nazwę widoczną w ustawieniach i początkowy poziom ważności. Użyj jednego kanału „Karty produktów”.
38. **Rejestracja kanału.** Pokaż `NotificationChannel` i `createNotificationChannel()` w funkcji wywoływanej przed publikacją. Podpisz, gdzie kod sprawdza próg API 26.
39. **Ustawienia powiadomień użytkownika.** Na zrzucie systemowych ustawień pokaż przełącznik aplikacji i ustawienia kanału. Wyjaśnij, gdzie sprawdzić, czy system może wyświetlić powiadomienie.
40. `POST_NOTIFICATIONS` **w manifeście.** Pokaż deklarację i przypomnij z części 2, gdzie jest wykonywane sprawdzenie zgody w czasie działania.
41. **Decyzja po kliknięciu przycisku.** Pokaż na schemacie API poniżej 33 oraz dwa przypadki na API 33+, z przyznaną zgodą i bez zgody. Wskaż ścieżki do publikacji i do prośby systemowej.
42. **Dialog i callback po zgodzie.** Na zrzucie pokaż dialog Androida. Po odpowiedzi pozytywnej callback wywołuje funkcję publikacji dla produktu.
43. **Zachowanie po odmowie.** Pokaż komunikat na karcie, że powiadomienie jest wyłączone. Krótko wskaż, gdzie użytkownik może później zmienić zgodę.
44. **Budowanie treści z** `NotificationCompat.Builder`**.** Na fragmencie kodu zaznacz ID kanału, `setSmallIcon()`, tytuł i treść. Użyj nazwy produktu w tytule.
45. **Publikacja i identyfikator powiadomienia.** Pokaż `notify(id, notification)`. Na przykładzie ponownego kliknięcia wyjaśnij, że publikacja z tym samym ID aktualizuje aktywne powiadomienie.
46. `PendingIntent` **do otwarcia karty.** Wróć do jawnego intentu ze slajdu 7. Pokaż opakowanie go w `PendingIntent.getActivity()` z `FLAG_IMMUTABLE`.
47. **Dotknięcie powiadomienia.** Pokaż podpięcie akcji przez `setContentIntent()`. Wyjaśnij, jak `setAutoCancel(true)` usuwa powiadomienie po jego dotknięciu.
48. **Cały przepływ publikacji.** Diagram pokazuje przycisk, sprawdzenie uprawnienia, publikację w kanale i powrót do karty. Zaznacz osobną ścieżkę odmowy z komunikatem w aplikacji.
49. **Pokaz zgody i powiadomienia na emulatorze.** Na świeżej instalacji prowadzący pokazuje odmowę, potem ponawia próbę i wybiera zgodę. Następnie otwiera kartę z panelu powiadomień.

**Czas.** 17 min na slajdy 34–48 i 8 min na pokaz ze slajdu 49. Osoba 3 przekazuje osobie 4 działający kanał, obsługę zgody i przykład powrotu do karty. [Kanały powiadomień](https://developer.android.com/develop/ui/compose/notifications/channels) · [Zgoda na powiadomienia](https://developer.android.com/develop/ui/compose/notifications/notification-permission) · [Budowanie powiadomienia](https://developer.android.com/develop/ui/compose/notifications/create-notification)

## Część 4 — Trzy krótkie zadania z TODO

### Slajdy i przebieg

50. **Uruchomienie projektu.** Umieść link do startera, wskaż folder z `settings.gradle.kts` i pokaż zrzut gotowej karty. Starter udostępnijcie przed zajęciami, żeby uczestnicy mogli wcześniej uruchomić emulator i pobrać zależności.
51. **Mapa TODO.** W jednej tabeli pokaż numer luki, plik, odsyłacz do slajdu i oczekiwany efekt. Wskaż `TASK.md` oraz wyszukiwanie `TODO(UCZESTNIK)` w Android Studio.
52. **Zadanie 1 — udostępnij kartę.** Pokaż `ProductShare.kt`, gotowy tekst produktu oraz dwa miejsca do uzupełnienia. Na slajdzie podaj limit 7 min i odsyłacz do slajdów 11–15.
53. **Sprawdzenie zadania 1.** Pokaż zrzut karty i panelu udostępniania. Uczestnicy sprawdzają treść z nazwą i ceną oraz powrót do karty po zamknięciu panelu.
54. **Zadanie 2 — wybierz zdjęcie do podglądu.** Pokaż `ProductActivity.kt` z gotowym launcherem i metodą `showPreview(uri)`. Polecenie obejmuje uruchomienie wyboru i obsługę wyniku. Na slajdzie podaj limit 7 min i odsyłacz do slajdów 21–27.
55. **Sprawdzenie zadania 2.** Pokaż kartę przed wyborem i po nim. Uwzględnij próbę ponownego otwarcia pickera i anulowania z zachowaniem wcześniejszego obrazu.
56. **Zadanie 3 — pokaż powiadomienie.** Wskaż miejsca z decyzją o prośbie o zgodę i obsługą wyniku. Na slajdzie podaj limit 8 min i odsyłacz do slajdów 40–43.
57. **Sprawdzenie zadania 3.** Podaj kolejność weryfikacji na API 33+ obejmującą odmowę, zgodę i otwarcie karty z powiadomienia. Dodaj zrzut spodziewanego powiadomienia.
58. **Rozwiązania i materiały.** Zestaw po jednym kluczowym fragmencie rozwiązania z każdego zadania i pokaż efekty na emulatorze. Po zajęciach udostępnijcie wersję wzorcową.

**Czas od 1:20.** 5 min przerwy, 5 min na starter i instrukcję (slajdy 50–51), 7 min na udostępnianie (52–53), 7 min na wybór zdjęcia (54–55), 8 min na powiadomienia (56–57), 6 min na omówienie (58) i 2 min rezerwy.

### Propozycje luk w kodzie

Nazwy plików są robocze. Każde ćwiczenie ma własny przycisk i działa niezależnie od pozostałych.

| Zadanie i slajdy z teorią | Co działa w starterze | Co uzupełniają uczestnicy | Jak sprawdzić |
|---|---|---|---|
| **1. Udostępnij kartę** (7 min, slajdy 11–15) | `ProductShare.kt`, gotowy tekst z nazwą i ceną, przycisk wywołuje funkcję udostępniania. | `TODO(UCZESTNIK) 1a` — ustaw akcję `ACTION_SEND`, typ `text/plain` i `EXTRA_TEXT`. `1b` — uruchom wybór aplikacji przez `Intent.createChooser()`. | „Udostępnij” otwiera panel systemowy z tekstem produktu. Wstecz wraca do karty. |
| **2. Dodaj zdjęcie do podglądu** (7 min, slajdy 21–27) | `ProductActivity.kt`, zarejestrowany launcher Photo Pickera, klikalny przycisk i gotowa funkcja `showPreview(uri)`. | `TODO(UCZESTNIK) 2a` — uruchom launcher dla obrazów. `2b` — przekaż wybrane `Uri` do podglądu, a przy `null` zachowaj bieżący obraz. | Wybierz plik graficzny, sprawdź podgląd, otwórz picker ponownie i anuluj. Pierwsze zdjęcie nadal jest widoczne. |
| **3. Pokaż powiadomienie** (8 min, slajdy 40–43) | `ProductActivity.kt` i `ProductNotification.kt`. Manifest, launcher uprawnienia, kanał, builder z ikoną i `PendingIntent` są gotowe. | `TODO(UCZESTNIK) 3a` — uzupełnij decyzję po kliknięciu. Na API 33+ bez zgody uruchom gotową prośbę, w pozostałych przypadkach wywołaj funkcję publikacji. `3b` — w callbacku po zgodzie pokaż powiadomienie, po odmowie wywołaj gotowy komunikat. | Na świeżej instalacji z API 33+ odmów zgody i sprawdź komunikat. Ponów próbę i wybierz „Zezwól”. Powiadomienie ma pojawić się od razu, a dotknięcie ma otworzyć kartę. Kolejne kliknięcie przycisku publikuje powiadomienie bez dialogu. |

### Przygotowanie startera przez zespół

1. Osoby 1–3 przekazują osobie 4 po jednym działającym przykładzie i krokach weryfikacji. Osoba 4 łączy je w projekcie wzorcowym, a następnie przygotowuje wersję startową z krótkimi, kompilującymi się zaślepkami. W trakcie zajęć osoby 1–3 pomagają przy swoim zadaniu.
2. W `TASK.md` wpisz wymagania uruchomienia, mapę luk i po jednym scenariuszu ręcznym na zadanie. Dodaj po dwie rozwijane podpowiedzi, od wskazania API do fragmentu kodu z luką. Przykładowy obraz dołącz do paczki i podaj sposób wgrania go na emulator. Proponowany wspólny emulator na zajęcia to API 36, zgodnie ze środowiskiem używanym w poprzednich labach, z działającym Photo Pickerem i odbiorcą tekstu.
3. Na próbie odpalcie zarówno czysty starter, jak i wersję wzorcową. Sprawdźcie, czy każde zadanie można wykonać w wyznaczonym czasie i czy efekt jest widoczny od razu. Przygotujcie zrzuty udostępniania, pickera i powiadomienia na wypadek problemu z pokazem.

## Wspólna edycja i eksport do PDF

**PowerPoint w przeglądarce na uczelnianym SharePoincie.** W prezentacji podlinkowanej na początku dokumentu dodajcie cztery sekcje i sprawdźcie dostęp całego zespołu. Każdy pracuje w swojej sekcji, korzystając ze wspólnego motywu 16:9. Po wspólnej próbie jedna osoba eksportuje PDF i sprawdza kolejność slajdów, link do startera oraz czytelność fragmentów kodu. W PowerPoint w przeglądarce służy do tego **Plik → Eksportuj → Pobierz jako PDF**.
