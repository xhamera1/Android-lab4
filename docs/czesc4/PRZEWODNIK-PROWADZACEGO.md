# Część 4: zadania, omówienia i praca własna (przewodnik prowadzącego)

**Czas:** 65 min (0:55–2:00) · **Slajdy:** 45–58 w planie. Numery mogą przesunąć się o jeden, bo część 1 ma 17 slajdów.
**Materiały:** [TASK.md](TASK.md) (dla uczestników), [make_starter.py](make_starter.py) (tworzy starter i wersję wzorcową), [zrzuty/](zrzuty/).

## Co jest gotowe

| Element | Stan | Gdzie |
|---|---|---|
| Wersja wzorcowa z opcją **Jako zdjęcie** | Gotowa, przetestowana na emulatorze API 36 (test `imageSharingExposesAReadablePng…`) | `main` w repozytorium, `ProductSharing.shareImage()` |
| Starter z lukami 1a, 1b, 2a, 2b, 3a, 3b | Generowany skryptem. Kompiluje się, a niewypełnione luki nie powodują awarii aplikacji. | `dist/Karta-produktu-starter.zip` |
| `TASK.md` | Mapa luk, po dwie podpowiedzi do każdego zadania, kroki sprawdzenia, trzy rozszerzenia | [TASK.md](TASK.md), dołączany do obu ZIP-ów |
| Zrzuty do slajdów 45–55 | Karta, panel udostępniania obrazu, starter bez rozwiązania, dialog zgody, odmowa, panel powiadomień | [zrzuty/](zrzuty/) |

### Jak wygenerować paczki dla grupy

Uruchom w PowerShellu, w głównym folderze repozytorium:

```powershell
python docs/czesc4/make_starter.py
```

Skrypt tworzy w `dist/` (ignorowany przez git) foldery `Karta-produktu-starter` i `Karta-produktu-wzorcowa` oraz ZIP-y do wrzucenia na **Files**. Starter powstaje z aktualnej wersji wzorcowej przez podmianę sześciu fragmentów kodu na komentarze `TODO(UCZESTNIK)`. Jeśli ktoś zmieni kod aplikacji tak, że fragment przestanie pasować, skrypt zatrzyma się i wskaże lukę do poprawienia. Po każdej zmianie w aplikacji uruchom go ponownie.

**Przed zajęciami:** wrzuć `Karta-produktu-starter.zip` i `TASK.md` na Files kanału grupy (najlepiej dzień wcześniej, żeby uczestnicy zdążyli zrobić Gradle Sync). `Karta-produktu-wzorcowa.zip` udostępnij dopiero po omówieniu zadania 3, czyli na slajdzie 56.

## Harmonogram

| Czas | Slajd | Co robisz | Co pokazujesz |
|---|---|---|---|
| 0:55–1:00 | 45–46 | Uruchomienie startera, mapa luk, wyszukiwanie `TODO(UCZESTNIK)` (`Ctrl+Shift+F` albo okno TODO) | `zrzuty/karta-start.png`, tabela z TASK.md |
| 1:00–1:01 | 47 | Polecenie zadania 1 | Pliki `ProductActivity.kt`, `ProductResultReceiver.kt` |
| 1:01–1:08 | 48 | **7 min pracy.** Chodzisz po sali. | Na ekranie: „Produkt dostępny” i filtr `tag:ProductCheckService` |
| 1:08–1:11 | 49 | Rozwiązanie 1 i pokaz | Kod poniżej → klik → status → Logcat |
| 1:11–1:12 | 50 | Polecenie zadania 2 | `ProductSharing.kt`, menu **Jako zdjęcie** |
| 1:12–1:19 | 51 | **7 min pracy** | `zrzuty/zad2-panel-grafika.png` |
| 1:19–1:22 | 52 | Rozwiązanie 2 i pokaz | Kod → panel z podglądem, potem z wybranym zdjęciem demo |
| 1:22–1:23 | 53 | Polecenie zadania 3 | `ProductActivity.kt`: `requestNotification()` i launcher |
| 1:23–1:30 | 54 | **7 min pracy** | `zad3-dialog.png`, `zad3-panel.png` |
| 1:30–1:33 | 55 | Rozwiązanie 3 i pokaz | Odmowa (zrzut) → zgoda na żywo → panel → karta |
| 1:33–1:35 | 56 | Link do wersji wzorcowej i TASK.md | Rezerwa na problemy techniczne |
| 1:35–1:45 | 57 | Pytania i dyskusja | Pytania poniżej |
| 1:45–2:00 | 58 | Praca własna | Trzy rozszerzenia z TASK.md |

**Przygotowanie emulatora do pokazu rozwiązań:** zainstaluj **wersję wzorcową** (otwórz folder `dist/Karta-produktu-wzorcowa` w Android Studio → **Run**). Przed zadaniem 3 zresetuj zgodę dwoma poleceniami:

```powershell
adb shell pm revoke pl.edu.agh.lab4 android.permission.POST_NOTIFICATIONS
```

```powershell
adb shell pm clear-permission-flags pl.edu.agh.lab4 android.permission.POST_NOTIFICATIONS user-set user-fixed
```

Możesz też odinstalować aplikację i zainstalować ją ponownie. Wyczyść panel powiadomień.

---

## Zadanie 1: Service + Broadcast Receiver

**Polecenie (slajd 47):** „Po kliknięciu Sprawdź dostępność uruchom usługę jawnym intentem (1a), a w odbiorniku odczytaj wynik i przekaż go do karty (1b). Teoria: slajdy 8–12 i 17–23.”

**Rozwiązanie (slajd 49)**

```kotlin
// 1a – ProductActivity.onCreate()
binding.checkAvailabilityButton.setOnClickListener {
    val request = Intent(this, ProductCheckService::class.java)
        .putExtra(ProductCheckContract.EXTRA_PRODUCT_ID, product.id)
    startService(request)
}

// 1b – ProductResultReceiver
override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != ProductCheckContract.ACTION_PRODUCT_CHECKED) return
    val status = intent.getStringExtra(ProductCheckContract.EXTRA_STATUS) ?: return
    val productId = intent.getIntExtra(
        ProductCheckContract.EXTRA_PRODUCT_ID,
        ProductCheckContract.UNKNOWN_PRODUCT_ID
    )
    onResult(productId, status)
}
```

**Co powiedzieć przy omówieniu:** jawny intent wskazuje klasę, więc Android nie szuka odbiorcy. Usługa sama się kończy (`stopSelf`), co widać w Logcat jako `onDestroy`. Odbiornik jest zarejestrowany tylko wtedy, gdy karta jest widoczna (`onStart`/`onStop`).

**Typowe błędy**

| Objaw | Przyczyna |
|---|---|
| Kliknięcie nic nie zmienia, a Logcat pokazuje `productId=-1` | Brak `putExtra` z ID. Usługa odsyła wynik dla `-1`, a karta ignoruje inne ID niż własne (`if (productId == product.id)` w `ProductActivity`). |
| Status „Brak danych o produkcie” | Złe ID albo zły klucz extras, np. wpisany ręcznie tekst zamiast stałej. |
| Logcat pokazuje usługę, a karta się nie zmienia | Luka 1b niewypełniona albo zły klucz `EXTRA_STATUS`. |
| Wywołanie `sendBroadcast(...)` zamiast `startService` | Pomylenie kierunków. Wróć do schematu karta → usługa → broadcast → karta. |

---

## Zadanie 2: Udostępnij zdjęcie przez FileProvider

**Polecenie (slajd 50):** „W menu Udostępnij kartę jest opcja Jako zdjęcie. Plik PNG jest już przygotowany. Zamień go na adres `content://` (2a) i uzupełnij intent udostępniania obrazu (2b). Wzoruj się na gotowym wariancie TXT. Teoria: slajdy 36–37.”

**Rozwiązanie (slajd 52)**

```kotlin
// ProductSharing.shareImage()
val uri = ProductFileProvider.uriFor(context, file)                // 2a
Intent(Intent.ACTION_SEND).apply {
    type = "image/png"                                             // 2b
    putExtra(Intent.EXTRA_STREAM, uri)                             // 2b
    clipData = ClipData.newRawUri(product.name, uri)               // gotowe
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)                // 2b
}
```

**Pokaz:** **Udostępnij kartę → Jako zdjęcie**. Panel „Sharing image” pokazuje wygenerowaną grafikę z nazwą i ceną ([zrzut](zrzuty/zad2-panel-grafika.png)). Potem **Wybierz zdjęcie demo → krakow.jpg**, przewiń kartę w dół i udostępnij ponownie. W podglądzie jest teraz to zdjęcie ([zrzut](zrzuty/zad2-panel-zdjecie.png)).

**Co powiedzieć przy omówieniu:** odbiorca dostaje URI jednego pliku z katalogu `card-exports/`, opisanego w `product_file_paths.xml`, i tylko prawo odczytu. Różnica względem wariantu TXT to tylko typ MIME. Starter bez rozwiązania pokazuje „No apps can perform this action.”, bo intent nie ma typu ani danych ([zrzut](zrzuty/zad2-starter-bez-rozwiazania.png)).

**Typowe błędy**

| Objaw | Przyczyna |
|---|---|
| Aplikacja się zamyka z `FileUriExposedException` | Użyto `Uri.fromFile(file)` albo `file.toUri()`. Od Androida 7 nie wolno przekazywać `file://`. |
| `IllegalArgumentException: Failed to find configured root` | Plik spoza katalogów z `product_file_paths.xml`. Tu nie wystąpi, chyba że ktoś zmieni ścieżkę. |
| Panel bez podglądu albo odbiorca nie otwiera pliku | Brak `FLAG_GRANT_READ_URI_PERMISSION`. |
| Panel pokazuje tekst zamiast obrazu | Użyto `EXTRA_TEXT` zamiast `EXTRA_STREAM` albo typu `text/plain`. |
| Brak przycisku „Udostępnij kartę” po wybraniu zdjęcia | Zdjęcie przesunęło przycisk niżej. Trzeba przewinąć kartę. |

---

## Zadanie 3: Uprawnienie i powiadomienie

**Polecenie (slajd 53):** „Launcher i publikacja są gotowe. W `requestNotification()` zdecyduj, czy prosić o zgodę (3a), a w callbacku obsłuż zgodę i odmowę (3b). Potrzebny emulator API 33+. Teoria: slajdy 25–27 i 40–43.”

**Rozwiązanie (slajd 55)**

```kotlin
// 3a – ProductActivity
private fun requestNotification() {
    if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        publishNotification()
    }
}

// 3b – callback launchera
registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    if (granted) {
        publishNotification()
    } else {
        showNotificationStatus(getString(R.string.notification_permission_denied))
    }
}
```

**Pokaz:** najpierw zrzut odmowy ([zad3-odmowa.png](zrzuty/zad3-odmowa.png)). Potem na żywo **Pokaż powiadomienie → Allow** → „Powiadomienie opublikowane.” → Home → panel → dotknij **Słuchawki Nova** → otwiera się karta.

**Co powiedzieć przy omówieniu:** warunek SDK jest potrzebny, bo na API poniżej 33 to uprawnienie nie istnieje, więc launcher od razu zwróciłby `false`. Po dwóch odmowach Android przestaje pokazywać dialog i callback od razu dostaje `false`. Wtedy jedyną drogą są Ustawienia.

**Typowe błędy**

| Objaw | Przyczyna |
|---|---|
| Dialog się nie pojawia, od razu „Brak zgody…” | Zgoda była już odrzucona (dwa razy) albo emulator ma API poniżej 33. Odinstaluj aplikację albo użyj komend `pm revoke`. |
| Na API poniżej 33 zawsze „Brak zgody…” | Brak warunku `SDK_INT >= TIRAMISU`. |
| „Powiadomienie opublikowane”, ale go nie widać | Panel ma zgrupowane powiadomienia albo kanał wyłączono w Ustawieniach. Kod sprawdza kanał i wtedy pokazuje „Powiadomienia są wyłączone…”. |
| Dotknięcie nie otwiera karty | Uczestnik zmienił `ProductNotification`. Na zajęciach ten plik jest gotowy. |

---

## Slajd 57: pytania do dyskusji (z odpowiedziami)

1. **Kiedy usługa się zatrzymuje i co by się stało bez `stopSelf()`?** Usługa działa dalej bez pracy i marnuje zasoby, dopóki system jej nie zabije. `START_NOT_STICKY` oznacza, że po zabiciu nie zostanie wznowiona.
2. **Dlaczego karta nasłuchuje tylko między `onStart()` a `onStop()`?** Wynik dotyczy widocznego ekranu. Odbiornik zarejestrowany na stałe wyciekłby razem z aktywnością. Przy powrocie na kartę rejestracja zaczyna się od nowa.
3. **Co zawiera URI z FileProvidera, a czego nie zdradza?** Zawiera authority, nazwę katalogu z XML i nazwę pliku. Nie zdradza prawdziwej ścieżki w `cacheDir`. Prawo obejmuje jeden plik i jedną operację (odczyt).
4. **Co powinna zrobić aplikacja po odmowie zgody?** Działać dalej bez tej funkcji, wyjaśnić użytkownikowi skutek i nie pytać w kółko. System i tak blokuje dialog po dwóch odmowach.
5. **Dlaczego SMS otwieramy jako szkic, a nie wysyłamy sami?** `SEND_SMS` to uprawnienie niebezpieczne i ograniczane przez Google Play. Szkic zostawia decyzję użytkownikowi.

## Slajd 58: rozwiązania rozszerzeń (do konsultacji w trakcie pracy własnej)

**Skopiuj pełną kartę**

```kotlin
// ProductSharing
fun copyFullCard(product: Product, description: String?) {
    val text = listOfNotNull(textFor(product), description).joinToString("\n")
    context.getSystemService(ClipboardManager::class.java)
        .setPrimaryClip(ClipData.newPlainText(context.getString(R.string.app_name), text))
}
// ProductActivity – w listenerze przycisku kopiowania
lifecycleScope.launch { sharing.copyFullCard(product, reader.findDescription(product.id)) }
```

**Otwórz kartę z załadowanym opisem**

```kotlin
// ProductNotification.show()
val openCard = Intent(context, ProductActivity::class.java)
    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    .putExtra(EXTRA_LOAD_DESCRIPTION, true)      // const val w ProductNotification

// ProductActivity
override fun onCreate(savedInstanceState: Bundle?) {
    // … na końcu:
    if (savedInstanceState == null) handleOpenIntent(intent)
}
override fun onNewIntent(intent: Intent) {       // karta była już otwarta (SINGLE_TOP)
    super.onNewIntent(intent)
    setIntent(intent)
    handleOpenIntent(intent)
}
private fun handleOpenIntent(intent: Intent) {
    if (intent.getBooleanExtra(ProductNotification.EXTRA_LOAD_DESCRIPTION, false)) loadDescription()
}
```

`FLAG_UPDATE_CURRENT` w `PendingIntent` sprawia, że nowe extras trafią też do już opublikowanego powiadomienia po ponownym kliknięciu „Pokaż powiadomienie”.

**Pusty wynik providera:** `reader.findDescription(99)` zwraca `null`. Provider zwraca **pusty** `MatrixCursor`, a nie `null`, więc `moveToFirst()` daje `false`. Na karcie pojawia się `R.string.description_missing`.

## Plan B

- **Gradle Sync nie działa u uczestnika:** sprawdź Gradle JDK (*JetBrains Runtime 25*) i SDK Platform 37 w SDK Managerze. Jeśli to nie pomaga, uczestnik pracuje w parze z sąsiadem.
- **Emulator z API poniżej 33:** zadanie 3 da się zrobić, ale bez dialogu. Poproś o sprawdzenie u sąsiada albo pokaż na swoim emulatorze.
- **Brak czasu:** skróć pokaz do kodu rozwiązania i efektu na ekranie. 2 min rezerwy są na slajdzie 56.
