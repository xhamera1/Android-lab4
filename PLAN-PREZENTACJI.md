# Lab 4 — Integracja z platformą Android

**Laboratorium Programowanie Urządzeń Android · 11.12**\
Prowadzący: dr inż. Paweł Skrzyński

## Podział pracy i czas zajęć

| Osoba | Czas od startu | Slajdy | Co przygotowuje i prowadzi |
|---|---:|---:|---|
| 1 | 0:00–0:19 (19 min) | 1–16 | Wprowadzenie, mapa funkcji **Karty produktu** i **Services**. Jawny intent, manifest, cykl życia, pojęcia bound i foreground service. Pokaz sprawdzenia dostępności z Logcat. |
| 2 | 0:19–0:37 (18 min) | 18–31 | **Broadcast Receivers i uprawnienia**. Przepływ wyniku z usługi, rejestracja w cyklu życia, zgoda w czasie działania. Pokaz **Photo Picker i aparatu** jako przykładów dostępu do jednego zdjęcia. |
| 3 | 0:37–0:55 (18 min) | 30–44 | **Content Providers i powiadomienia**. Odczyt opisu, `FileProvider`, udostępnianie tekstu i TXT, kontakt i szkic SMS, schowek. Kanał powiadomień, zgoda i `PendingIntent`. |
| 4 | 0:55–2:00 (65 min) | 45–58 | **40 min praktyki** z pokazem rozwiązania po każdym zadaniu, **10 min pytań i dyskusji** oraz **15 min pracy własnej**. Przygotowuje starter i wersję wzorcową z rozszerzeniem **Udostępnij zdjęcie**. |

**120 minut zajęć** to 55 min wykładu i pokazów, 40 min praktyki, 10 min pytań i dyskusji oraz ostatnie 15 min pracy własnej. W częściach 1–3 prezenterzy samodzielnie prowadzą pokazy. Pytania do grupy są przewidziane w osobnym bloku po ćwiczeniach. [Zasady i zakres laboratorium, s. 1–2](../wyklady/General/General/00-lab-intro.pdf)

### Działające demo „Karta produktu”

Jedna aplikacja z lokalnymi danymi produktu **Słuchawki Nova** prowadzi przez cały wykład. Na początku pokaż dwa zrzuty przewijanej karty. Pierwszy obejmuje nazwę, cenę i trzy główne akcje, drugi sekcje **Zdjęcie produktu** i **Udostępnianie**. Powiąż każdą funkcję z Androidem w jednym zdaniu. Szczegóły pojawiają się w kolejnych częściach. Projekt jest napisany w Kotlinie, ma layout XML i używa View Binding. [Działający projekt](README.md) · [Uruchomienie i scenariusze demo](Postepy-projektu.md)

| Funkcja karty | Mechanizm Androida i obserwacja | Gdzie w prezentacji |
|---|---|---:|
| **Sprawdź dostępność** | `Service` oblicza lokalny wynik. Własny broadcast przekazuje go do `BroadcastReceiver`, a karta pokazuje „Produkt dostępny”. | 6–24 |
| **Pobierz opis** | `ContentResolver` pobiera jeden rekord z prywatnego `ProductProvider` po URI `content://`. | 30–35 |
| **Pokaż powiadomienie** | Zgoda `POST_NOTIFICATIONS`, kanał i powiadomienie. Dotknięcie otwiera kartę przez `PendingIntent`. | 25–27, 40–43 |
| **Wybierz zdjęcie** i **Zrób zdjęcie** | Photo Picker daje dostęp do wybranego obrazu. Systemowy aparat zapisuje zdjęcie pod przekazanym URI `FileProvider`. Oba wyniki trafiają do podglądu na karcie. | 28–29, 36 |
| **Udostępnij kartę** | `ACTION_SEND` otwiera systemowy panel z tekstem albo plikiem `karta-produktu.txt`. Wariant pliku przekazuje URI i czasowe prawo odczytu. | 36–37 |
| **Skopiuj nazwę i cenę** | `ClipboardManager` przekazuje tekst do systemowego schowka. | 39 |
| **Poleć kontaktowi przez SMS** | Systemowy wybierak udostępnia wybrany numer. Aplikacja otwiera szkic SMS z adresatem i tekstem karty. | 38 |

Na pokaz przygotujcie **Medium Phone API 37**. Do systemowego wybieraka skopiujcie [zdjęcia demonstracyjne](app/src/main/assets/demo-photos/) z repozytorium do albumu **Lab4** na emulatorze. Zdjęcia można też otworzyć na karcie przez **Wybierz zdjęcie demo**, korzystając z plików dołączonych do APK. Sprawdźcie aparat i lokalny kontakt **Anna Testowa** lub **Marek Testowy**. Zróbcie zapasowe zrzuty wyboru zdjęcia, obu wariantów udostępniania, dialogu zgody i panelu powiadomień. Do pokazu wysyłania wystarczy widok szkicu SMS. [Instrukcja uruchomienia](README.md#run-the-app)

## Co już jest na wykładach

| Materiał | Co można wykorzystać w Lab 4 |
|---|---|
| **Wykład 1, s. 38–42, 46–52 i 70–72** | Na s. 38–42 prowadzący wprowadza cztery rodzaje komponentów i pokazuje proste deklaracje `Service`, `ContentProvider` oraz `BroadcastReceiver` w Javie. S. 46–52 omawiają `Intent`, a s. 70–72 manifest, uprawnienia w czasie działania, zgodę na powiadomienia i ograniczenia pracy w tle. Dobre otwarcie wykładu. U nas rozwijamy przykłady w Kotlinie i pokazujemy cały przepływ od kodu do efektu na ekranie. [Wykład 1 — Wprowadzenie](../wyklady/General/General/wyklad1-2026/01-wprowadzenie.pdf#page=38) |
| **Wykład 2, s. 37–43, 53–58 i 60–64** | Manifest, `android:exported` i uprawnienia są już objaśnione. Na s. 57 jest kod `ACTION_SEND` i systemowego panelu udostępniania, a na s. 58 przykład wyniku z systemowego wyboru obrazu. Najbardziej przydatne są s. 60–64 z odbiornikiem własnego broadcastu, rejestracją w `onStart()`, wyrejestrowaniem w `onStop()`, flagą `RECEIVER_NOT_EXPORTED` i `setPackage()`. U nas nadawcą zdarzenia jest usługa, a odbiornikiem karta produktu. [Wykład 2 — SDK, Studio i Gradle](../wyklady/General/General/wyklad2-2026/02-android-sdk-studio-gradle-2026.pdf#page=60) |
| **Wykłady 3–4, materiały o GUI, Kotlinie i Compose** | Materiały o GUI koncentrują się na widokach, listach i fragmentach. W prezentacji o Kotlinie jest gotowy przykład bezpiecznego odczytu opcjonalnej wartości z extras, s. 40 w PPTX z wykładu 3 i s. 44 w PDF z wykładu 4. Można wykorzystać ten zapis przy odbiorze broadcastu. Slajdy o Compose są przydatne do UI, a przykład integracji z platformą jest w towarzyszącym im projekcie JetSurvey. [Kotlin, s. 44](../wyklady/General/General/Wyklad4-2026/04-kotlin-dla-programistow-java-android-2026.pdf#page=44) |
| **JetSurvey z wykładu 4** | W `AndroidManifest.xml` jest deklaracja `FileProvider` z `android:exported="false"` i czasowym przyznawaniem praw do URI. `filepaths.xml` ogranicza dostęp do katalogu `photos` w cache, a `PhotoUriManager.kt` tworzy URI przez `getUriForFile()`. To materiał uzupełniający do slajdu 36, który pokazuje odpowiednik z naszej aplikacji. [Manifest JetSurvey](../wyklady/General/General/Wyklad4-2026/05-JetSurvey-example/app/src/main/AndroidManifest.xml) · [PhotoUriManager.kt](../wyklady/General/General/Wyklad4-2026/05-JetSurvey-example/app/src/main/java/com/example/compose/jetsurvey/survey/PhotoUriManager.kt) |

Intenty przypominamy krótko na przykładzie usługi. Przy zdjęciach, udostępnianiu i kontaktach wracamy do tego samego schematu. Pokazujemy, co karta przekazuje do Androida, który ekran otwiera system i co aplikacja dostaje z powrotem.

## Część 1 — Services

1. **Integracja z platformą Android.** Zachowaj tytuł i skład zespołu. W podtytule wpisz nazwę z materiałów prowadzącego „Programowanie Urządzeń Android” i pozostaw oznaczenie „Laboratorium 4”.
2. **Plan zajęć.** Na agendzie wpisz cztery bloki: „Wykład i pokazy — 55 min”, „Trzy zadania z omówieniem — 40 min”, „Pytania i dyskusja — 10 min” oraz „Praca własna — 15 min”. Pod agendą podaj pięć tematów z zakresu Lab 4.
3. **Karta produktu.** Wstaw dwa zrzuty aktualnej aplikacji. Użyj krótkich podpisów „Dostępność, opis i powiadomienie”, „Zdjęcie z galerii lub aparatu” oraz „Udostępnianie, schowek i SMS”. Zapowiedz szczegóły w częściach 1–3.
4. **Pięć mechanizmów Androida.** Wstaw krótką tabelę z pięcioma tematami Lab 4. Podaj po jednym zdaniu i znanym przykładzie dla usługi, odbiornika, dostawcy treści, uprawnień i powiadomień. Przypomnij ustnie, że kartę wyświetla `Activity`. Pod tabelą wpisz „Szczegóły i przykłady kodu w dalszych częściach prezentacji”.
5. **Intent jako żądanie dla komponentu.** Krótko przypomnij akcję, komponent i extras. Pokaż jawny intent do `ProductCheckService::class.java` z ID produktu. Obok daj mały zrzut systemowego panelu z „Udostępnij kartę”, w którym Android wyszukuje aplikacje obsługujące `ACTION_SEND`. Szczegóły udostępniania są na slajdzie 37.
6. **Do czego służy Service.** Wyjaśnij na przykładzie odtwarzania muzyki, że Android potrafi utrzymywać komponent pracy poza ekranem. W ćwiczeniu krótka symulacja sprawdzenia dostępności pozwala zobaczyć uruchomienie i zakończenie usługi.
7. **Dwa sposoby użycia usługi.** Pokaż rozpoczęcie pracy przez `startService()` i połączenie z działającą usługą przez `bindService()`. Zapowiedz tryb foreground jako sposób wykonywania pracy widocznej dla użytkownika.
8. **Service w manifeście.** Wstaw dwie linie z deklaracją `<service>` i `android:exported="false"` dla wewnętrznego `ProductCheckService`. Powiąż to z manifestem z wykładu 2, s. 37–40.
9. **Start z przycisku na widocznym ekranie.** Pokaż listener „Sprawdź dostępność”, jawny `Intent` oraz `startService(intent)`. Na schemacie połącz kartę z usługą.
10. **Cykl życia usługi uruchomionej.** Narysuj standardowy przepływ `onCreate()`, `onStartCommand()`, zakończenie pracy i `onDestroy()`. Podpisz, że kolejne żądanie startu trafia do `onStartCommand()`.
11. **Kod `onStartCommand()`.** Na fragmencie `ProductCheckService.kt` wskaż odczyt wejścia, przygotowanie lokalnego wyniku, wysłanie zdarzenia `ACTION_PRODUCT_CHECKED` i `stopSelf(startId)`. Zaznacz, że `START_NOT_STICKY` pasuje do jednorazowego pokazu.
12. **Service a wątek główny.** Wyjaśnij, że callbacki usługi domyślnie wykonują się na głównym wątku. W przykładzie robimy od razu krótką operację na gotowych danych. Wolne I/O potrzebuje rozwiązania asynchronicznego.
13. **Bound Service.** Pokaż prosty schemat ekran–usługa z `bindService()`, `onBind()` i `unbindService()`. Przykład to ekran odtwarzacza, który łączy się z usługą, by odczytać bieżący stan.
14. **Foreground Service.** Wstaw zrzut powiadomienia odtwarzacza i schemat `startForegroundService()`, a następnie `startForeground()`. Zasygnalizuj ograniczenia startu z tła oraz wymagania typu i związanych uprawnień zależne od `targetSdk`.
15. **Gdzie wraca WorkManager z labu 3.** Pokaż przykład odtwarzania kontrolowanego przez użytkownika i przykład odroczonej synchronizacji z warunkiem sieci. Podpisz, które narzędzie pasuje do którego scenariusza.
16. **Pokaz usługi.** Prowadzący klika „Sprawdź dostępność”, pokazuje wynik i trzy krótkie wpisy w Logcat z uruchomienia, obsługi żądania i zatrzymania usługi. Następna część wyjaśni, jak wynik trafia na kartę.

**Czas.** 4 min na slajdy 1–4, 12 min na slajdy 5–15 i 3 min na pokaz. Osoba 1 bierze kod usługi i jej startu z projektu. Przygotowuje zrzuty całej karty oraz zapis przebiegu w Logcat. Bound Service i Foreground Service objaśnia schematami jako pojęcia z zakresu tematu. [Kod usługi](app/src/main/java/pl/edu/agh/lab4/ProductCheckService.kt) · [Kod ekranu](app/src/main/java/pl/edu/agh/lab4/ProductActivity.kt) · [Services](https://developer.android.com/develop/background-work/services) · [Bound services](https://developer.android.com/develop/background-work/services/bound-services) · [Foreground services](https://developer.android.com/develop/background-work/services/fgs/launch)

## Część 2 — Broadcast Receivers i uprawnienia

> **Co się zmieniło (10.12).** Część 2 ma teraz **14 slajdów (18–31)** zamiast 13. Numeracja zaczyna się od 18, bo część 1 ma 17 slajdów. Ogólny slajd o broadcastach podzielono na dwa (schemat i przykłady), a osobny slajd o `IntentFilter` usunięto. Filtr jest objaśniony przy rejestracji odbiorcy. Blok odbiorcy idzie w kolejności: klasa → rejestracja → działanie `onReceive()`. Slajdy z kodem zaczynają się od zasady ogólnej, a potem pokazują przykład z Karty produktu. **Numery od części 3 przesuwają się o +2** (część 3: 32–46, część 4: 47–60). Do poprawienia są odsyłacze do części 2 w tabeli funkcji karty i w slajdach do ćwiczeń (np. „17–23”, „25–27”). Slajd o aparacie kończy się pytaniem „skąd aparat ma prawo pisać do naszego pliku?”. Osoba 3 może zacząć `FileProvider` od odpowiedzi na nie.

18. **Broadcast informuje o zdarzeniu.** Schemat „nadawca → Android → Broadcast Receiver”. Nadawcą może być system albo aplikacja. Podsumowanie: nadawca nie wie, kto odbierze komunikat.
19. **Kto wysyła broadcasty.** Tabela zdarzeń systemowych z akcjami, np. `ACTION_POWER_CONNECTED`, `ACTION_BATTERY_LOW`, `ACTION_BOOT_COMPLETED`, `ACTION_TIMEZONE_CHANGED`. Obok dwa przykłady aplikacji nadających do innych aplikacji. Spotify ogłasza zmianę utworu, z czego korzystają np. aplikacje Last.fm. Usługi Google Play przekazują wiadomość push do właściwej aplikacji, która nie musi stale działać.
20. **Usługa wysyła wynik.** Ogólnie: akcja, extras, odbiorcy i `sendBroadcast()`, a `setPackage()` zostawia komunikat w jednej aplikacji. Przykład: `sendResult()` z `ProductCheckService.kt` z komentarzami przy każdym kroku.
21. **Tworzymy odbiorcę.** Szkielet `ProductResultReceiver` dziedziczącego po `BroadcastReceiver` z nadpisanym `onReceive()` i lambdą `onResult` od karty. Podkreśl, że `onReceive()` wywołuje Android, podobnie jak przy kliknięciu przycisku.
22. **Rejestracja odbiorcy.** Obiekt odbiorcy, `ContextCompat.registerReceiver()` z `IntentFilter(ACTION_PRODUCT_CHECKED)` i `RECEIVER_NOT_EXPORTED` w `onStart()` oraz `unregisterReceiver()` w `onStop()`. Filtr zawiera tę samą akcję co u nadawcy. Karta nasłuchuje tylko wtedy, gdy jest widoczna.
23. **Jak działa `onReceive()`.** Przepływ „broadcast → Android szuka pasującego filtra → `onReceive()` → `onResult()`”. Kod sprawdza akcję, odczytuje `EXTRA_STATUS` i ID produktu. Obok zrzut karty z „Produkt dostępny”.
24. **Rejestracja w kodzie i w manifeście.** Tabela: kiedy działa odbiorca, przykład i ograniczenie. Przy manifeście zaznacz, że od API 26 większość niejawnych broadcastów nie trafia do odbiorców z manifestu.
25. **Odbiorca reaguje krótko.** Krótka reakcja to zmiana tekstu na karcie, dłuższa praca idzie do WorkManagera albo korutyny. Ramka „Dlaczego?”: `onReceive()` działa na głównym wątku, aplikacja stoi do końca metody, a po ok. 10 s Android pokazuje „Aplikacja nie odpowiada”.
26. **Przykład.** Pokaz: zrzuty karty przed sprawdzeniem i po nim oraz linia w Logcat z `tag:ProductCheckService`. Wskaż `ACTION_PRODUCT_CHECKED` u nadawcy i w filtrze. Po powrocie na kartę sprawdzenie działa dzięki ponownej rejestracji w `onStart()`.
27. **Uprawnienia Androida.** Dwie tabele. Zwykłe bez okna zgody: `INTERNET`, `ACCESS_NETWORK_STATE`, `VIBRATE`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`. Runtime z oknem zgody: `CAMERA`, `RECORD_AUDIO`, `ACCESS_FINE_LOCATION`, `READ_CONTACTS`, `READ_MEDIA_IMAGES`, `BLUETOOTH_CONNECT`, `POST_NOTIFICATIONS`. Pod spodem zmiany z Androida 11, 12 i 13: „Tylko tym razem”, wskaźniki aparatu i mikrofonu, zgoda na powiadomienia.
28. **Manifest i sprawdzenie zgody.** Ogólnie: wpis w manifeście, skutek użycia bez zgody i wzorzec „sprawdź → zapytaj → użyj” przy każdym użyciu. Przykład: `requestNotification()` z `checkSelfPermission()` i ścieżką dla API poniżej 33.
29. **Zgoda i odmowa w kodzie.** Ogólnie: launcher `RequestPermission()`, zgoda i odmowa, po dwóch odmowach zostają ustawienia. Przykład: callback z `publishNotification()` albo komunikatem o braku zgody. Obok zrzut systemowego okna zgody. Pokaz do końca ścieżki jest w części 3.
30. **Zdjęcie z Photo Picker.** Ogólnie: systemowy wybierak, brak potrzeby `READ_MEDIA_IMAGES` i wynik jako tymczasowy URI `content://`. Przykład: `PickVisualMedia(ImageOnly)` i `photos.save(uri)`. Pokaz z albumem Lab4, a w razie problemu „Wybierz zdjęcie demo”.
31. **Zdjęcie z systemowego aparatu.** Ogólnie: zdjęcie robi aplikacja aparatu, więc nie prosimy o `CAMERA`. Aplikacja daje aparatowi URI własnego pliku, a wynik to `true` albo `false`. Przykład: `createCameraOutput()`, `ProductFileProvider.uriFor()` i callback `TakePicture()`. Zestaw z Photo Picker: tam Android daje URI aplikacji, tu aplikacja daje URI aparatowi. Przejście do `FileProvider` w części 3.

**Czas.** Według notatek: ok. 9 min na slajdy 18–25, 2 min na pokaz broadcastu (26), 4,5 min na uprawnienia (27–29) i 5 min na zdjęcia z pokazem (30–31). Razem ok. 20 min, czyli ok. 2 min ponad przydział. Do skrócenia są slajdy 19, 24 i 27. Osoba 2 przygotowuje fragment odbiornika i zrzuty karty, dialogu zgody, wybieraka oraz aparatu. W kodzie zdjęć pokazuje launcher i obsługę wyniku. [Kod odbiornika](app/src/main/java/pl/edu/agh/lab4/ProductResultReceiver.kt) · [Kod zdjęć](app/src/main/java/pl/edu/agh/lab4/ProductPhotos.kt) · [Broadcasts](https://developer.android.com/develop/background-work/background-tasks/broadcasts) · [Uprawnienia w czasie działania](https://developer.android.com/training/permissions/requesting) · [Photo Picker](https://developer.android.com/training/data-storage/shared/photo-picker)

## Część 3 — Content Providers i powiadomienia

30. **Content Provider udostępnia dane przez interfejs Androida.** Pokaż schemat `karta → ContentResolver → ContentProvider → dane`. Zapowiedz przykłady z karty. `ProductProvider` obsługuje rekord, `FileProvider` udostępnia plik, a systemowy wybierak daje dostęp do danych wybranego kontaktu.
31. **Anatomia URI `content://`.** Podpisz schemat, `authority`, ścieżkę i identyfikator na faktycznym URI `content://pl.edu.agh.lab4.products/products/1`. Zestaw to z URI pliku zaczynającym się od `content://pl.edu.agh.lab4.files/`.
32. **Deklaracja dostawcy.** Wstaw `<provider>` z `android:authorities` i `android:exported="false"`. Wyjaśnij, że karta używa standardowego interfejsu odczytu z własnym, prywatnym providerem.
33. **Co robi `ProductProvider.query()`.** Pokaż, jak provider rozpoznaje URI i zwraca próbny rekord z nazwą i opisem. Wskaż `MatrixCursor` jako prosty sposób zwrócenia danych testowych.
34. **Zapytanie po stronie klienta.** Pokaż fragment `ProductReader.findDescription()` z `ContentResolver.query()`, wyborem kolumny opisu i `Dispatchers.IO`. URI określa, którego produktu szukamy, a `projection` określa żądane kolumny.
35. **`Cursor` i pokaz odczytu.** Zaznacz `use`, `moveToFirst()` oraz odczyt opisu. Prowadzący klika „Pobierz opis” i wskazuje tekst „Bezprzewodowe słuchawki z etui ładującym”. Przy pustym wyniku gotowy kod wyświetla komunikat o braku opisu.
36. **FileProvider w naszej Karcie produktu.** Wstaw skrócony wpis `ProductFileProvider` z manifestu, dwa wpisy z `product_file_paths.xml` i wywołanie `getUriForFile()`. Zestaw `card-exports/` dla odbiorcy pliku TXT i `product-camera/` dla zapisu przez aparat. Podkreśl, że aplikacja przekazuje URI konkretnego pliku oraz przyznaje dostęp do operacji, której potrzebuje odbiorca. [Manifest karty](app/src/main/AndroidManifest.xml) · [Katalogi FileProvider](app/src/main/res/xml/product_file_paths.xml)
37. **Udostępnij kartę jako tekst lub TXT.** Wstaw dwa zrzuty systemowego panelu. W kodzie `ProductSharing.kt` zestaw `ACTION_SEND` z `EXTRA_TEXT` oraz `ACTION_SEND` z `EXTRA_STREAM`, `ClipData` i `FLAG_GRANT_READ_URI_PERMISSION`. Prowadzący otwiera oba warianty, pokazuje cenę i nazwę `karta-produktu.txt`, a potem zapowiada zmianę typu pliku na obraz w zadaniu 2.
38. **Wybierz kontakt i otwórz szkic SMS.** Pokaż prosty przepływ z `ACTION_PICK`, odczytem numeru dla zwróconego URI i `ACTION_SENDTO` z `smsto:`. Wybierz Annę Testową i pokaż gotowy szkic z danymi karty. Android udostępnia wybrany numer, a użytkownik decyduje o wysłaniu wiadomości.
39. **Skopiuj nazwę i cenę.** Wstaw trzy linie z `ClipData.newPlainText()` i `ClipboardManager.setPrimaryClip()`. Pokaż zrzut systemowego podglądu albo wklej skopiowany tekst do pola na emulatorze.
40. **Powiadomienie i kanał od API 26.** Na zrzucie wskaż ikonę, tytuł „Słuchawki Nova” i treść. Pokaż ID `product_cards`, nazwę „Karty produktów” i decyzję użytkownika w ustawieniach kanału.
41. **Zbuduj i opublikuj powiadomienie.** Na wycinku `ProductNotification.show()` wskaż `NotificationCompat.Builder`, małą ikonę, tytuł, treść i `NotificationManagerCompat.notify()`. Przypomnij kontrolę zgody dla API 33+ z części 2.
42. **Otwórz kartę po dotknięciu.** Połącz jawny intent do `ProductActivity` z `PendingIntent.getActivity()`, `FLAG_IMMUTABLE` i `setContentIntent()`. Wskaż, że system wykona tę operację po dotknięciu powiadomienia.
43. **Pokaz zgody i otwarcia karty.** Pokaż zrzut odmowy i komunikatu w aplikacji. Na przygotowanym emulatorze wykonaj ścieżkę ze zgodą, przejdź na ekran główny i otwórz kartę z panelu powiadomień. Przed zajęciami sprawdź stan `POST_NOTIFICATIONS`, żeby móc pokazać dialog.
44. **Od przykładu do zadań.** Na slajdzie połącz sprawdzenie dostępności z zadaniem 1, udostępnianie pliku TXT z nową opcją udostępnienia zdjęcia w zadaniu 2 oraz ścieżkę zgody z zadaniem 3.

**Czas.** 4 min na slajdy 30–34, 1 min na pokaz opisu (35), 6 min na `FileProvider`, udostępnianie, kontakt i schowek (36–39), 3 min na kod powiadomień (40–42), 3 min na pokaz (43) i 1 min na przejście do ćwiczeń (44). Osoba 3 przygotowuje krótkie fragmenty kodu i zrzuty ekranów systemowych. Przy pokazie udostępniania, schowka i SMS-a wystarczy pokazać efekt w systemie. [Kod udostępniania](app/src/main/java/pl/edu/agh/lab4/ProductSharing.kt) · [Kod powiadomień](app/src/main/java/pl/edu/agh/lab4/ProductNotification.kt) · [FileProvider](https://developer.android.com/training/secure-file-sharing/setup-sharing) · [Udostępnianie przez `ACTION_SEND`](https://developer.android.com/training/sharing/send) · [Intenty kontaktu i SMS](https://developer.android.com/guide/components/intents-common) · [Schowek](https://developer.android.com/develop/ui/views/touch-and-input/copy-paste) · [Kanały](https://developer.android.com/develop/ui/compose/notifications/channels) · [Zgoda na powiadomienia](https://developer.android.com/develop/ui/compose/notifications/notification-permission)

## Część 4 — Zadania, omówienia i praca własna

| Czas od startu | Slajdy | Przebieg |
|---|---:|---|
| 0:55–1:00 (5 min) | 45–46 | Uruchomienie startera i mapa `TODO(UCZESTNIK)`. |
| 1:00–1:11 (11 min) | 47–49 | Service + Broadcast Receiver. 1 min na polecenie, 7 min na kod, 3 min na pokaz i omówienie rozwiązania. |
| 1:11–1:22 (11 min) | 50–52 | Nowa funkcja **Udostępnij zdjęcie** przez `FileProvider`. 1 min na polecenie, 7 min na kod, 3 min na pokaz i omówienie rozwiązania. |
| 1:22–1:33 (11 min) | 53–55 | Uprawnienie i powiadomienie. 1 min na polecenie, 7 min na kod, 3 min na pokaz i omówienie rozwiązania. |
| 1:33–1:35 (2 min) | 56 | Domknięcie części praktycznej i rezerwa techniczna. |
| 1:35–1:45 (10 min) | 57 | Pytania i dyskusja. |
| 1:45–2:00 (15 min) | 58 | Samodzielna praca uczestników z przykładami z zajęć. |

### Slajdy do ćwiczeń

45. **Uruchom starter.** Link do projektu w **Files** na kanale grupy, folder z `settings.gradle.kts`, wybór emulatora i zrzut oczekiwanej karty.
46. **Mapa TODO.** Dla każdej luki pokaż numer, plik, oczekiwany efekt i slajdy z teorią. Wskaż `TASK.md` oraz sposób wyszukania `TODO(UCZESTNIK)` w Android Studio.
47. **Zadanie 1 — sprawdź dostępność.** Polecenie obejmuje wywołanie usługi i pokazanie wyniku w odbiorcy broadcastu. Podaj dwa pliki, limit 7 min i odsyłacze do slajdów 8–12 i 17–23.
48. **Samodzielne sprawdzenie zadania 1.** Na ekranie zostaw oczekiwany napis „Produkt dostępny” oraz filtr `tag:ProductCheckService` do obserwacji startu i zakończenia usługi w Logcat. Uczestnicy uzupełniają kod i uruchamiają kartę.
49. **Rozwiązanie zadania 1.** Od razu po upływie czasu pokaż jawny intent i krótki kod `onReceive()`. Przejdź na emulatorze od kliknięcia do wyświetlenia statusu.
50. **Zadanie 2 — udostępnij zdjęcie produktu.** Starter ma trzecią opcję **Jako zdjęcie** w menu „Udostępnij kartę”, obok tekstu i TXT. Uczestnik uzupełnia dwie luki dotyczące URI i intencji udostępnienia obrazu. Podaj limit 7 min i odsyłacz do slajdów 36–37.
51. **Samodzielne sprawdzenie zadania 2.** Pokaż oczekiwany systemowy panel z podglądem obrazu. Uczestnik może wykonać próbę od razu z grafiką dołączoną do startera. Kto ma zdjęcie na karcie, może sprawdzić, czy panel pokazuje właśnie ten obraz.
52. **Rozwiązanie zadania 2.** Pokaż wywołanie `uriFor()` i fragment `ACTION_SEND` z `image/png`, `EXTRA_STREAM` i prawem odczytu. Na emulatorze otwórz panel z podglądem. Wskaż w kodzie URI pliku, którego dotyczy przyznany dostęp.
53. **Zadanie 3 — opublikuj powiadomienie po zgodzie.** Wskaż gotowy launcher i funkcję publikacji. Podaj limit 7 min i odsyłacze do slajdów 25–27 i 40–43.
54. **Samodzielne sprawdzenie zadania 3.** Na emulatorze API 33+ uczestnicy sprawdzają odmowę, zgodę i otwieranie karty. Pokaż zrzut dialogu i oczekiwanego powiadomienia.
55. **Rozwiązanie zadania 3.** Pokaż warunek przed wywołaniem launchera oraz callback zgody. Na emulatorze sprawdź odmowę i publikację oraz otwórz kartę z panelu.
56. **Materiały po ćwiczeniach.** Pokaż link do wersji wzorcowej i do `TASK.md` z krokami sprawdzenia. Uczestnicy mogą z nich skorzystać w ostatnich 15 min.
57. **Pytania i dyskusja.** Przykładowe pytania na ten blok dotyczą zatrzymania usługi, zakresu nasłuchu odbiornika, roli URI i zachowania po odmowie zgody. W odpowiedziach wracaj do działających przykładów.
58. **Ostatnie 15 min — praca własna.** Uczestnik wybiera jedną małą zmianę z listy poniżej. Na slajdzie pozostaw przykłady funkcji, miejsca w kodzie i pomysł na szybkie sprawdzenie efektu. Każdy pracuje we własnym tempie.

### Luki do przygotowania w starterze

| Zadanie | Gotowe w starterze | Co uzupełniają uczestnicy | Oczekiwany efekt |
|---|---|---|---|
| **1. Service i Broadcast Receiver** | `ProductCheckService.kt` z `onStartCommand()`, wynikiem z lokalnych danych, wysłaniem zdarzenia do własnego pakietu i `stopSelf(startId)`. Wpis `<service>`, filtr, rejestracja odbiornika i przycisk są gotowe. | **1a** w `ProductActivity.kt` tworzy jawny `Intent` do usługi i uruchamia ją z widocznej karty. **1b** w `ProductResultReceiver.kt` odczytuje status dla właściwej akcji i przekazuje go do gotowej funkcji aktualizacji widoku. | Kliknięcie „Sprawdź dostępność” pokazuje status. Logcat potwierdza, że usługa kończy pracę. |
| **2. Udostępnij zdjęcie przez FileProvider** | Wpis menu **Jako zdjęcie**, obsługa menu i systemowego panelu, `ProductFileProvider` oraz przygotowanie pliku PNG w `cacheDir/card-exports/`. Gotowy kod używa zdjęcia z karty lub małej grafiki demonstracyjnej ze startera. | **2a** w `ProductSharing.kt` zamienia gotowy `File` na `content://` przez `ProductFileProvider.uriFor()`. **2b** uzupełnia szkielet `ACTION_SEND` o `image/png`, `EXTRA_STREAM` i `FLAG_GRANT_READ_URI_PERMISSION`. Przygotowane `ClipData` korzysta z tego samego URI. | Android otwiera panel udostępniania obrazu z jego podglądem. Uczestnik może uruchomić zadanie na pustej galerii. |
| **3. Uprawnienie i powiadomienie** | Zgłoszenie `POST_NOTIFICATIONS` w manifeście, launcher, kanał, `ProductNotification.kt` z małą ikoną oraz `PendingIntent` do karty. | **3a** w `ProductActivity.kt` wybiera po kliknięciu między publikacją a prośbą o uprawnienie na API 33+. **3b** w callbacku publikuje po zgodzie lub wywołuje gotowy komunikat po odmowie. | Po zgodzie pojawia się powiadomienie, a dotknięcie otwiera kartę. Po odmowie aplikacja pokazuje komunikat. |

### Przygotowanie i udostępnienie materiałów

1. Osoby 1–3 dostarczają slajdy, scenariusze i zrzuty z działającej aplikacji. Osoba 4 przygotowuje wersję wzorcową z dodatkową opcją **Jako zdjęcie**, a z niej tworzy kompilujący się starter. Do luk wstawia komentarze `TODO(UCZESTNIK)` z numerami i bezpieczne wartości tymczasowe. Każde zadanie powinno dać się wykonać bez uzupełniania wcześniejszego.
2. `TASK.md` powinien zawierać mapę luk, odsyłacze do slajdów, po dwie stopniowane podpowiedzi i kroki weryfikacji. Można przejąć format z labu 3, gdzie mapa łączyła każdą lukę z plikiem i oczekiwanym efektem. [Lab 3, slajdy 58–59](../lab3/lab3-siec_i_synchronizacja_danych.pdf#page=58) · [Instrukcja labu 3](../lab3/Gadzetownia-task/gadzetownia-main/TASK.md)
3. Przed zajęciami sprawdźcie instalację startera po świeżym Gradle Sync, każde ćwiczenie oddzielnie i oba wyniki zgody. Projekt kompiluje się z SDK 37, a demo i testy wykonano na **Medium Phone API 37**. Do ćwiczenia zgody potrzebny jest emulator lub telefon z API 33+. Przekażcie starter wcześniej, żeby w sali zostało pełne 7 min na kod w każdym zadaniu.
4. Zgodnie z instrukcją prowadzącego zamieśćcie **PDF, starter i `TASK.md` w sekcji Files na kanale grupy**. Zaplanujcie dostęp do wersji wzorcowej po pokazach rozwiązań, tak żeby można jej było użyć w bloku pracy własnej. [Zasady udostępniania, s. 2](../wyklady/General/General/00-lab-intro.pdf#page=2)

### Propozycje rozszerzeń na 15 minut pracy własnej

- **Skopiuj pełną kartę.** Uzupełnij tekst w schowku o opis odczytany przez gotowy `ProductReader`. W `ProductSharing.kt` przygotuj `ClipData` z nazwą, ceną i opisem, a efekt sprawdź przez wklejenie tekstu.
- **Otwórz kartę z załadowanym opisem.** Dodaj do intentu w `ProductNotification.kt` informację „pobierz opis po otwarciu”. Odczytaj ją w `onCreate()` oraz `onNewIntent()` i użyj istniejącej funkcji pobierania. Sprawdź efekt z ekranu głównego i przy karcie otwartej wcześniej.
- **Wyświetl stan pusty providera.** Użyj gotowego `ProductReader` z nieistniejącym ID i pokaż komunikat o braku opisu. Jako zamiennik zadania 2 wariant może mieć dwie luki w `ProductReader.kt`. Pierwsza obejmuje wywołanie `query()`, druga odczyt przez `Cursor.use`. Wtedy uczestnik sprawdza istniejący rekord i brak wyniku.

## Wspólna edycja i eksport do PDF

Każdy edytuje swoją sekcję we wspólnym PowerPoincie. Przed eksportem zaktualizujcie agendę na slajdzie 2 według nowego harmonogramu i sprawdźcie odsyłacze z mapy TODO. Gotowy PDF można nazwać `lab4-integracja-z-platforma-android.pdf`. [Eksport PowerPointa do PDF](https://support.microsoft.com/en-us/powerpoint/training/save-powerpoint-presentations-as-pdf-files)
