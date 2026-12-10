# Część 3: Content Providers i powiadomienia (scenariusz prowadzącej)

**Czas:** 18 min (0:37–0:55) · **Slajdy:** 30–44 w planie. We wspólnym decku numery mogą się przesunąć, bo część 1 ma 17 slajdów zamiast 16. · **Plik:** [Czesc3-ContentProviders-i-powiadomienia.pptx](Czesc3-ContentProviders-i-powiadomienia.pptx). Każdy slajd ma w notatkach prelegenta tekst do powiedzenia i orientacyjny czas.

Slajdy mają ten sam układ i kolory co wspólny deck. Żeby je wstawić: **Narzędzia główne → Nowy slajd → Użyj ponownie slajdów** (Reuse Slides) i wybierz ten plik. Możesz też skopiować i wkleić slajdy z opcją **Użyj motywu docelowego**.

## Plan minutowy

| Czas | Slajd | Temat | Pokaz na emulatorze |
|---|---|---|---|
| 0:37–0:41 | 30–34 | Idea providera, URI, manifest, `query()` po obu stronach | – |
| 0:41–0:42 | 35 | Cursor | **Pobierz opis** |
| 0:42–0:48 | 36–39 | FileProvider, udostępnianie, kontakt i SMS, schowek | **Udostępnij kartę** (oba warianty), **Poleć kontaktowi przez SMS**, **Skopiuj nazwę i cenę** |
| 0:48–0:51 | 40–42 | Kanał, Builder, PendingIntent | – |
| 0:51–0:54 | 43 | Pokaz zgody i powiadomienia | **Pokaż powiadomienie** → Zezwól → panel → dotknięcie |
| 0:54–0:55 | 44 | Przejście do zadań | Oddajesz głos osobie 4 |

Jeśli brakuje czasu, skróć slajdy 33–34 (wystarczy pokazać wyróżnione linie kodu) i slajd 39 (schowek). Pokazu na slajdzie 43 nie skracaj, bo wiąże się z nim zadanie 3.

## Przygotowanie przed zajęciami (10 min)

1. **Emulator:** użyj **Medium_Phone (API 36)**. Uruchamia się w około 1,5 min. Emulator „Medium Phone API 37” nie uruchamia się poprawnie na tym komputerze.
2. **Aplikacja:** w Android Studio kliknij **Run**, tak żeby na emulatorze była aktualna wersja.
3. **Kontakt testowy:** na emulatorze jest już **Anna Testowa, +1 202 555 0123**. Na innym emulatorze dodaj go w aplikacji Kontakty.
4. **Zresetuj zgodę na powiadomienia**, żeby dialog pojawił się na żywo. Najprościej wpisz w PowerShellu poniższe dwa polecenia (po kolei):

```powershell
adb shell pm revoke pl.edu.agh.lab4 android.permission.POST_NOTIFICATIONS
```

```powershell
adb shell pm clear-permission-flags pl.edu.agh.lab4 android.permission.POST_NOTIFICATIONS user-set user-fixed
```

   Jeśli `adb` nie jest rozpoznawany, użyj pełnej ścieżki `$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe`. Na wszelki wypadek możesz też odinstalować aplikację i zainstalować ją ponownie przez **Run**.
5. **Wyczyść panel powiadomień** (Clear all), żeby na pokazie było widać tylko „Słuchawki Nova”.
6. **Otwórz kartę** i zostaw ją na górze ekranu. Zamknij inne aplikacje (Wiadomości, Ustawienia).
7. Za pierwszym razem aplikacja Wiadomości otwiera się na emulatorze kilka sekund. **Przed zajęciami przejdź raz całą ścieżkę SMS**, żeby na pokazie działała od razu.
8. **Zapasowe zrzuty** są w [zrzuty/](zrzuty/). Gdyby emulator zawiódł, pokaż je zamiast pokazu na żywo.

## Pokazy krok po kroku

### Slajd 35: odczyt opisu
1. Karta, sekcja **Opis**: tekst „Opis do pobrania”.
2. Kliknij **Pobierz opis** → pojawia się „Bezprzewodowe słuchawki z etui ładującym.”
3. Powiedz: *„To był ContentResolver → ProductProvider → MatrixCursor, wszystko poza wątkiem głównym.”*

### Slajd 37: udostępnianie
1. **Udostępnij kartę → Jako tekst.** W panelu widać „Słuchawki Nova, cena 149,99 zł”. Wróć przyciskiem Wstecz.
2. **Udostępnij kartę → Jako plik TXT.** Panel pokazuje „Sharing 1 file” i `karta-produktu.txt`. Wróć.
3. Powiedz: *„W drugim wariancie odbiorca dostaje URI z FileProvidera i czasowe prawo odczytu. W zadaniu 2 zrobicie to samo dla zdjęcia.”*

### Slajd 38: kontakt i SMS
1. **Poleć kontaktowi przez SMS** → wybierak „Choose a contact” → **Anna Testowa**.
2. Otwiera się Wiadomości ze szkicem „Słuchawki Nova, cena 149,99 zł” do Anny. **Nie wysyłaj.** Wróć do karty.
3. Powiedz: *„Nie mamy uprawnienia READ_CONTACTS, a dostaliśmy numer. System dał dostęp tylko do wybranego wpisu.”*
4. Uwaga: wybierak kontaktów jest chroniony przed zrzutami ekranu. Na slajdzie jest więc tylko szkic SMS, a sam wybierak pokazujesz na żywo.

### Slajd 39: schowek (opcjonalnie)
Kliknij **Skopiuj nazwę i cenę**, potem przytrzymaj dowolne pole tekstowe, np. wyszukiwarkę na ekranie głównym, i wybierz **Wklej**. Systemowy podgląd schowka na tym emulatorze się nie pojawia, więc pokaż samo wklejenie.

### Slajd 43: zgoda i powiadomienie
1. Pokaż na slajdzie zrzut **odmowy** („Brak zgody na powiadomienia…”). Na żywo tego nie klikasz, bo potem trzeba by resetować zgodę.
2. Na emulatorze: **Pokaż powiadomienie** → dialog „Allow Karta produktu to send you notifications?” → **Allow**.
3. Karta pokazuje „Powiadomienie opublikowane.”
4. Przejdź na ekran główny (Home), przeciągnij panel z góry ekranu i dotknij **Słuchawki Nova** → otwiera się karta.
5. Powiedz: *„To dotknięcie obsłużył PendingIntent. System uruchomił kartę w imieniu naszej aplikacji.”*

## Pytania, które mogą paść, i krótkie odpowiedzi

| Pytanie | Odpowiedź |
|---|---|
| Po co provider, skoro karta może wywołać `DemoProducts.find()`? | Wewnątrz jednej aplikacji provider nie jest konieczny, a tu jest przykładem. Ten sam interfejs pozwala jednak czytać dane z innych aplikacji (kontakty, kalendarz, media) i udostępniać je bezpiecznie przez URI i uprawnienia. |
| Czym różni się `FileProvider` od `ProductProvider`? | `ProductProvider` zwraca wiersze (`Cursor`), a `FileProvider` udostępnia strumień pliku. Oba to `ContentProvider` z adresem `content://`. |
| Dlaczego nie można przekazać `file:///…`? | Od Androida 7 przekazanie `file://` innej aplikacji kończy się wyjątkiem `FileUriExposedException`. Inna aplikacja i tak nie ma dostępu do prywatnego katalogu karty. |
| Jak długo odbiorca ma prawo do pliku? | Prawo z `FLAG_GRANT_READ_URI_PERMISSION` trwa, dopóki działa aktywność odbiorcy, która dostała intent. Obejmuje tylko to jedno URI. |
| Czemu w kodzie jest `ClipData` z tym samym URI? | Android przenosi uprawnienie przez `ClipData`. `Intent.createChooser` kopiuje je do panelu, dzięki czemu panel może pokazać podgląd pliku. |
| Co, jeśli użytkownik wyłączy kanał? | `areNotificationsEnabled()` albo ważność kanału `IMPORTANCE_NONE` powodują, że `show()` zwraca false, a karta pokazuje komunikat. Aplikacja nie może sama włączyć kanału z powrotem. |
| Po co `FLAG_IMMUTABLE`? | Od Androida 12 trzeba podać, czy PendingIntent jest zmienny. Niezmienny gwarantuje, że nikt nie podmieni naszego intentu. |
| Czemu SMS się nie wysyła? | Używamy `ACTION_SENDTO`, czyli otwieramy szkic. Wysłanie bez udziału użytkownika wymagałoby uprawnienia `SEND_SMS`, a Google Play bardzo je ogranicza. |

## Gdzie jest kod

| Temat | Plik |
|---|---|
| Provider i URI | [ProductProvider.kt](../../app/src/main/java/pl/edu/agh/lab4/ProductProvider.kt), [ProductContract.kt](../../app/src/main/java/pl/edu/agh/lab4/ProductContract.kt), [ProductReader.kt](../../app/src/main/java/pl/edu/agh/lab4/ProductReader.kt) |
| FileProvider | [ProductFileProvider.kt](../../app/src/main/java/pl/edu/agh/lab4/ProductFileProvider.kt), [product_file_paths.xml](../../app/src/main/res/xml/product_file_paths.xml), [AndroidManifest.xml](../../app/src/main/AndroidManifest.xml) |
| Udostępnianie, schowek, SMS | [ProductSharing.kt](../../app/src/main/java/pl/edu/agh/lab4/ProductSharing.kt) |
| Powiadomienia | [ProductNotification.kt](../../app/src/main/java/pl/edu/agh/lab4/ProductNotification.kt), `requestNotification()` w [ProductActivity.kt](../../app/src/main/java/pl/edu/agh/lab4/ProductActivity.kt) |
