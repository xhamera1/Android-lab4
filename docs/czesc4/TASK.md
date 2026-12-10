# Lab 4: zadania na Karcie produktu

Uzupełniasz luki w działającej aplikacji **Karta produktu**. Każda luka jest oznaczona w kodzie komentarzem `TODO(UCZESTNIK)` z numerem. **Zadania są od siebie niezależne:** możesz zacząć od dowolnego, a starter kompiluje się bez uzupełnionych luk.

## Uruchomienie (5 min)

1. Rozpakuj `Karta-produktu-starter.zip`. W Android Studio wybierz **File → Open** i wskaż folder z plikiem `settings.gradle.kts`.
2. Poczekaj na **Gradle Sync**. Projekt potrzebuje *Android SDK Platform 37* i JDK 25 (wbudowany w Android Studio: **JetBrains Runtime**).
3. Wybierz emulator z **API 33 lub nowszym** (np. Medium Phone API 36) i kliknij **Run**.
4. Luki znajdziesz przez **Edit → Find → Find in Files** (`Ctrl+Shift+F`), wpisując `TODO(UCZESTNIK)`. Możesz też otworzyć okno **TODO** (**View → Tool Windows → TODO**).

> Jeśli Gradle zgłasza `jlink executable ... does not exist`, w **Settings → Build Tools → Gradle → Gradle JDK** wybierz *JetBrains Runtime 25*.

## Mapa luk

| Luka | Plik | Co uzupełniasz | Oczekiwany efekt | Teoria |
|---|---|---|---|---|
| **1a** | `ProductActivity.kt` | Jawny `Intent` do `ProductCheckService` z ID produktu i `startService()` | Usługa startuje po kliknięciu „Sprawdź dostępność” | slajdy 8–12 |
| **1b** | `ProductResultReceiver.kt` | `onReceive()`: sprawdzenie akcji, odczyt statusu i przekazanie go do `onResult` | Na karcie pojawia się „Produkt dostępny” | slajdy 17–23 |
| **2a** | `ProductSharing.kt` | Zamiana `File` na adres `content://` przez `ProductFileProvider.uriFor()` | Odbiorca dostaje adres pliku, a nie ścieżkę | slajdy 36–37 |
| **2b** | `ProductSharing.kt` | `ACTION_SEND` z typem `image/png`, `EXTRA_STREAM` i prawem odczytu | Panel udostępniania z podglądem obrazu | slajdy 36–37 |
| **3a** | `ProductActivity.kt` | `requestNotification()`: prośba o zgodę na API 33+ albo od razu publikacja | Dialog Androida przy pierwszej próbie | slajdy 25–27 |
| **3b** | `ProductActivity.kt` | Callback launchera: publikacja po zgodzie, komunikat po odmowie | Powiadomienie albo komunikat na karcie | slajdy 40–43 |

Numery slajdów pochodzą z planu prezentacji. W PDF-ie z zajęć mogą się różnić o jeden.

---

## Zadanie 1: Sprawdź dostępność (7 min)

Usługa `ProductCheckService` jest gotowa. Liczy wynik, wysyła broadcast `ACTION_PRODUCT_CHECKED` do własnej aplikacji i sama się zatrzymuje. Rejestracja odbiornika w `onStart()` i `onStop()` też jest gotowa. Brakuje uruchomienia usługi i odczytu wyniku.

**1a.** W listenerze przycisku „Sprawdź dostępność” uruchom usługę jawnym intentem.
**1b.** W `ProductResultReceiver.onReceive()` odczytaj wynik i przekaż go dalej.

<details><summary>Podpowiedź 1</summary>

- Jawny intent wskazuje klasę komponentu: `Intent(kontekst, Klasa::class.java)`.
- Nazwy akcji i kluczy extras są w `ProductCheckContract`. Nie wpisuj ich jako tekst.
- Odbiornik może dostać dowolną intencję pasującą do filtra, więc najpierw porównaj `intent.action`.
</details>

<details><summary>Podpowiedź 2</summary>

```kotlin
// 1a
val request = Intent(this, ProductCheckService::class.java)
    .putExtra(ProductCheckContract.EXTRA_PRODUCT_ID, /* ? */)
/* uruchom usługę */

// 1b
if (intent.action != /* ? */) return
val status = intent.getStringExtra(/* ? */) ?: return
val productId = intent.getIntExtra(/* klucz */, /* wartość domyślna */)
/* przekaż dalej */
```
</details>

**Sprawdzenie**
1. Kliknij **Sprawdź dostępność**. Napis zmienia się na **Produkt dostępny**.
2. W **Logcat** ustaw filtr `tag:ProductCheckService`. Po kliknięciu widać `onCreate`, `onStartCommand` z `productId=1` i `onDestroy`.
3. Opcjonalnie uruchom test: prawy przycisk na `app/src/androidTest/.../ProductActivityTest.kt` → **Run**. Test `checkingAvailability…` przechodzi.

---

## Zadanie 2: Udostępnij zdjęcie produktu (7 min)

W menu **Udostępnij kartę** jest nowa opcja **Jako zdjęcie**. Kod przygotowuje już plik PNG w `cacheDir/card-exports/`. Użyje zdjęcia z karty, a jeśli go nie ma, wygeneruje grafikę z nazwą i ceną. Dlatego zadanie działa także na emulatorze z pustą galerią. Brakuje przekazania pliku innej aplikacji.

**2a.** W `ProductSharing.shareImage()` zamień `file` na `Uri` z `content://`.
**2b.** Uzupełnij intent udostępniania obrazu.

<details><summary>Podpowiedź 1</summary>

- Spójrz na gotową funkcję `shareFile()` (wariant „Jako plik TXT”) w tym samym pliku. Zadanie 2 to ta sama ścieżka, ale z innym typem danych.
- Do innej aplikacji nie przekazuje się `File` ani `file://`, tylko adres z `FileProvider`. Katalog `card-exports/` jest już opisany w `res/xml/product_file_paths.xml`.
</details>

<details><summary>Podpowiedź 2</summary>

```kotlin
val uri = ProductFileProvider.uriFor(/* ? */, /* ? */)
Intent(Intent.ACTION_SEND).apply {
    type = /* typ MIME obrazu PNG */
    putExtra(/* klucz dla strumienia danych */, uri)
    clipData = ClipData.newRawUri(product.name, uri)
    addFlags(/* prawo odczytu dla odbiorcy */)
}
```
</details>

**Sprawdzenie**
1. **Udostępnij kartę → Jako zdjęcie.** Panel Androida pokazuje „Sharing image” z miniaturą obrazu.
2. Jeśli na karcie jest zdjęcie (np. z **Wybierz zdjęcie demo**), miniatura pokazuje właśnie to zdjęcie.
3. Bez prawa odczytu albo z `Uri.EMPTY` panel nie pokaże podglądu, a odbiorca nie otworzy pliku. Warto to sprawdzić.
4. Opcjonalnie uruchom test `imageSharingExposesAReadablePng…` w `ProductSharingTest.kt`.

---

## Zadanie 3: Opublikuj powiadomienie po zgodzie (7 min)

Gotowe są: wpis `POST_NOTIFICATIONS` w manifeście, launcher `notificationPermission`, kanał, `ProductNotification.show()` z `PendingIntent` oraz funkcje `publishNotification()` i `showNotificationStatus()`. Teraz przycisk od razu próbuje publikować. Na API 33+ bez zgody karta pokazuje tylko „Powiadomienia są wyłączone…”.

**3a.** W `requestNotification()` zdecyduj: prośba o zgodę czy od razu publikacja.
**3b.** W callbacku launchera obsłuż zgodę i odmowę.

<details><summary>Podpowiedź 1</summary>

- Zgoda w czasie działania istnieje od Androida 13, czyli `Build.VERSION_CODES.TIRAMISU`. Na starszych wersjach publikuj od razu.
- Stan zgody sprawdza `ContextCompat.checkSelfPermission(...)`, który zwraca `PackageManager.PERMISSION_GRANTED` albo `PERMISSION_DENIED`.
- Callback dostaje `granted: Boolean`.
</details>

<details><summary>Podpowiedź 2</summary>

```kotlin
// 3a
if (Build.VERSION.SDK_INT >= /* ? */ &&
    ContextCompat.checkSelfPermission(this, /* ? */) != PackageManager.PERMISSION_GRANTED
) {
    notificationPermission.launch(/* ? */)
} else {
    publishNotification()
}

// 3b
if (granted) /* publikuj */ else /* pokaż komunikat o odmowie */
```
</details>

**Sprawdzenie** (emulator API 33+)
1. Kliknij **Pokaż powiadomienie** → **Nie zezwalaj**. Karta pokazuje „Brak zgody na powiadomienia…”.
2. Żeby dialog pojawił się znowu, odinstaluj aplikację (przytrzymaj ikonę → **Odinstaluj**) i uruchom ją ponownie przez **Run**. Po zmianie zgody w Ustawieniach Android często przestaje pokazywać dialog.
3. Kliknij **Pokaż powiadomienie** → **Zezwól**. Karta pokazuje „Powiadomienie opublikowane.”
4. Przejdź na ekran główny, rozwiń panel i dotknij **Słuchawki Nova**. Otwiera się karta.

---

## Praca własna: 15 min (wybierz jedno)

- **Skopiuj pełną kartę.** Do tekstu w schowku dodaj opis z gotowego `ProductReader`. W `ProductSharing.kt` przygotuj `ClipData` z nazwą, ceną i opisem, a efekt sprawdź, wklejając tekst w dowolne pole.
- **Otwórz kartę z załadowanym opisem.** Do intentu w `ProductNotification.kt` dodaj extra „pobierz opis po otwarciu”. Odczytaj je w `onCreate()` i `onNewIntent()`, a potem wywołaj `loadDescription()`. Sprawdź oba przypadki: kartę zamkniętą i kartę otwartą wcześniej.
- **Pusty wynik providera.** Wywołaj `ProductReader.findDescription()` z nieistniejącym ID (np. `99`) i pokaż komunikat `R.string.description_missing`. Co zwraca provider: `null` czy pusty kursor?

Wersja wzorcowa (`Karta-produktu-wzorcowa.zip`) jest dostępna po omówieniu zadań.
