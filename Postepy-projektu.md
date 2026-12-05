# Postępy projektu — Karta produktu

Karta **Słuchawki Nova** to działający przykład do Lab 4. Nazwa, cena i opis pochodzą z jednego lokalnego rekordu w [DemoProducts.kt](app/src/main/java/pl/edu/agh/lab4/DemoProducts.kt). Po pobraniu zależności projekt można uruchomić i pokazać bez dostępu do internetu.

## Co już działa

| Funkcja | Przebieg w aplikacji | Kod do pokazania na slajdach |
|---|---|---|
| **Sprawdź dostępność** | Karta przekazuje ID produktu jawnym intentem do krótkiej usługi. Usługa wysyła wynik broadcastem ograniczonym do własnej aplikacji i kończy pracę. Odbiornik aktywny podczas wyświetlania karty aktualizuje napis. | [ProductActivity.kt](app/src/main/java/pl/edu/agh/lab4/ProductActivity.kt), [ProductCheckService.kt](app/src/main/java/pl/edu/agh/lab4/ProductCheckService.kt), [ProductResultReceiver.kt](app/src/main/java/pl/edu/agh/lab4/ProductResultReceiver.kt) |
| **Pobierz opis** | `ContentResolver` odczytuje opis po URI `content://pl.edu.agh.lab4.products/products/1`. Zwrócony `Cursor` jest zamykany po odczycie. Odczyt odbywa się poza głównym wątkiem. | [ProductProvider.kt](app/src/main/java/pl/edu/agh/lab4/ProductProvider.kt), [ProductReader.kt](app/src/main/java/pl/edu/agh/lab4/ProductReader.kt) |
| **Pokaż powiadomienie** | Od API 33 aplikacja sprawdza zgodę `POST_NOTIFICATIONS`. Po zgodzie publikuje powiadomienie w kanale „Karty produktów”. Dotknięcie go otwiera kartę przez `PendingIntent`. Po odmowie karta pokazuje komunikat. | [ProductActivity.kt](app/src/main/java/pl/edu/agh/lab4/ProductActivity.kt), [ProductNotification.kt](app/src/main/java/pl/edu/agh/lab4/ProductNotification.kt) |
| **Udostępnij kartę** | Menu daje wybór **Jako tekst** albo **Jako plik TXT**. W obu przypadkach Android otwiera systemowy panel. W drugim dostaje URI pliku `karta-produktu.txt` z `FileProvider` i czasowym prawem odczytu. | [ProductSharing.kt](app/src/main/java/pl/edu/agh/lab4/ProductSharing.kt), [ProductFileProvider.kt](app/src/main/java/pl/edu/agh/lab4/ProductFileProvider.kt), [product_file_paths.xml](app/src/main/res/xml/product_file_paths.xml) |
| **Wybierz zdjęcie** | Photo Picker udostępnia wybrany obraz. Aplikacja zapisuje jego podgląd prywatnie i odtwarza go po ponownym otwarciu karty. | [ProductActivity.kt](app/src/main/java/pl/edu/agh/lab4/ProductActivity.kt), [ProductPhotos.kt](app/src/main/java/pl/edu/agh/lab4/ProductPhotos.kt) |
| **Zrób zdjęcie** | Systemowy aparat zapisuje zdjęcie pod przekazanym URI `FileProvider`. Po zatwierdzeniu zdjęcie pojawia się na karcie. Przerwanie wyboru albo fotografowania zachowuje dotychczasowe zdjęcie. | [ProductActivity.kt](app/src/main/java/pl/edu/agh/lab4/ProductActivity.kt), [ProductPhotos.kt](app/src/main/java/pl/edu/agh/lab4/ProductPhotos.kt) |
| **Wybierz zdjęcie demo** | Aplikacja odczytuje listę obrazów dołączonych do APK i zapisuje podgląd wybranego zdjęcia. Funkcja działa także na urządzeniu z pustą galerią. | [Pliki JPG](app/src/main/assets/demo-photos/), [ProductPhotos.kt](app/src/main/java/pl/edu/agh/lab4/ProductPhotos.kt) |
| **Skopiuj nazwę i cenę** | `ClipboardManager` zapisuje w systemowym schowku tekst „Słuchawki Nova, cena 149,99 zł”. | [ProductSharing.kt](app/src/main/java/pl/edu/agh/lab4/ProductSharing.kt) |
| **Poleć kontaktowi przez SMS** | Systemowy wybór kontaktu udostępnia tylko wybrany numer. Aplikacja otwiera w aplikacji SMS szkic z tym numerem i tekstem karty. Użytkownik sam decyduje, czy wysłać wiadomość. | [ProductActivity.kt](app/src/main/java/pl/edu/agh/lab4/ProductActivity.kt), [ProductSharing.kt](app/src/main/java/pl/edu/agh/lab4/ProductSharing.kt) |

Ekran jest zrobiony w XML i używa View Binding. Rejestrację komponentów i deklarację uprawnienia można pokazać w [AndroidManifest.xml](app/src/main/AndroidManifest.xml).

**Dwa przykłady providerów.** `ProductProvider` obsługuje zapytanie o rekord produktu. `FileProvider` przydziela czasowy dostęp do konkretnego pliku. Systemowy picker ogranicza dostęp do wybranego zdjęcia lub numeru telefonu. Do pokazu można użyć lokalnego kontaktu testowego.

## Jak uruchomić

1. W Android Studio wybierz **File → Open** i otwórz folder **Android-lab4** z plikiem `settings.gradle.kts`.
2. Poczekaj na **Gradle Sync**. Projekt używa platformy SDK **API 37.0** i Gradle Wrappera **9.6.0**. Gradle ma skonfigurowany JDK **25** dla demona. Przy pierwszym uruchomieniu może pobrać narzędzia i zależności.
3. Na górnym pasku wybierz **app** i emulator. Do pokazu można użyć **Medium Phone API 37.0**. Do zobaczenia dialogu uprawnienia do powiadomień potrzebny jest Android z API 33 lub nowszym.
4. Kliknij zielony trójkąt **Run**. Otworzy się karta produktu z ceną **149,99 zł**. Po trzech podstawowych akcjach przewiń kartę niżej do sekcji **Zdjęcie produktu** i **Udostępnianie**.

## Co obserwować

1. **Sprawdź dostępność.** Status zmienia się na **Produkt dostępny**. W **Logcat** ustaw filtr `tag:ProductCheckService`. Po kliknięciu zobaczysz `onCreate`, `onStartCommand` z numerem produktu i wynikiem oraz `onDestroy` po zakończeniu usługi.
2. **Pobierz opis.** Tekst „Opis do pobrania” zmienia się na **Bezprzewodowe słuchawki z etui ładującym.** Status dostępności można sprawdzić przed tą operacją lub po niej.
3. **Pokaż powiadomienie.** Przy pierwszej próbie na API 33+ może pojawić się dialog Androida. Po wybraniu **Nie zezwalaj** karta pokazuje brak zgody. Po wybraniu **Zezwól** rozwiń górny panel telefonu i dotknij powiadomienia **Słuchawki Nova**. Powinna otworzyć się karta. Stan zgody można sprawdzić lub zmienić w **Ustawienia → Aplikacje → Karta produktu → Powiadomienia**.
4. **Udostępnij kartę.** Wybierz **Jako tekst** i sprawdź nazwę oraz cenę w systemowym panelu. Cofnij się i wybierz **Jako plik TXT**. Wybrany odbiorca plików powinien dostać `karta-produktu.txt` z nazwą, ceną i opisem.
5. **Wybierz zdjęcie** otwiera Photo Picker. Wybierz obraz, a jeśli wybierak pokazuje przycisk **Done**, zatwierdź wybór. Wróć na kartę i sprawdź podgląd. Obróć ekran lub ponownie otwórz aplikację, żeby zobaczyć, czy zdjęcie pozostało.
6. **Zrób zdjęcie** otwiera systemowy aparat. Zrób i zatwierdź zdjęcie. Podgląd na karcie powinien się zmienić. Przy następnym otwarciu aparatu anuluj zdjęcie i sprawdź, czy podgląd pozostał.
7. **Wybierz zdjęcie demo.** Wybierz `krakow.jpg` lub jedno ze zdjęć z serii `lewy`. Pliki są w repozytorium, a po zbudowaniu aplikacja odczytuje je z APK. Dla próby w systemowym wybieraku można skopiować te same pliki do galerii emulatora. [Instrukcja w README](README.md#try-the-demos)
8. **Skopiuj nazwę i cenę.** Wklej tekst w dowolne pole w emulatorze i sprawdź jego treść. Na nowszym Androidzie system zwykle pokazuje też podgląd skopiowanego tekstu.
9. **Poleć kontaktowi przez SMS.** Na pustym emulatorze dodaj w systemowej aplikacji Kontakty wpis testowy z fikcyjnym numerem, np. `+1 202 555 0123`. Wybierz ten wpis z poziomu karty i zatwierdź, jeśli wybierak pokazuje **Done**. W aplikacji SMS sprawdź adresata i przygotowany tekst karty. Do pokazania działania wystarczy sam szkic.

## Jak uruchomić testy

W PowerShellu, w folderze **Android-lab4**:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

Ostatnie polecenie wymaga uruchomionego emulatora lub telefonu. Testy sprawdzają dane lokalne, usługę i odbiór wyniku, zapytanie do providera, stan ekranu oraz publikację powiadomienia. Dodatkowe testy obejmują treść udostępniania, tekst w systemowym schowku po kliknięciu przycisku, odczyt pliku UTF-8 z `FileProvider`, zapis zdjęcia, zachowanie starego zdjęcia po uszkodzonym wejściu oraz przygotowanie wyboru kontaktu i szkicu SMS.

Test powiadomienia przyznaje zgodę testowanej aplikacji na emulatorze. Dialog najłatwiej pokazać na świeżej instalacji albo na emulatorze z przygotowanym stanem uprawnienia.

### Wynik weryfikacji

- Kompilacja APK wersji debug zakończyła się poprawnie.
- Po dołączeniu zdjęć do APK przeszły **2 testy jednostkowe** i **2 testy zapisu zdjęć** na emulatorze **Medium Phone API 37.0**. Nowy test sprawdza wszystkie cztery obrazy demonstracyjne i odtworzenie zapisanego podglądu.
- Na emulatorze sprawdzono, że **Wybierz zdjęcie demo** wyświetla wszystkie cztery pliki i że **Wybierz zdjęcie** otwiera systemowy Photo Picker. Przed dołączeniem zdjęć do APK przeszła pełna seria 10 testów instrumentacyjnych.
- Android Lint przeszedł. Zostały sugestie aktualizacji zależności, ostrzeżenia o nieużywanych kolorach szablonu oraz zalecenie użycia biblioteki AndroidX do odczytu orientacji zdjęć na API 24–27.
- Na emulatorze sprawdzono oba warianty systemowego panelu udostępniania, wybór zdjęcia przez Photo Picker, zrobienie zdjęcia aparatem, odtworzenie podglądu po ponownym otwarciu aplikacji oraz szkic SMS dla lokalnego kontaktu testowego.
- We wcześniejszej wersji sprawdzono też oba wyniki dialogu zgody i otwarcie karty po dotknięciu powiadomienia z ekranu głównego.

## Co dalej

1. Zrobić zrzuty karty przed i po sprawdzeniu dostępności, fragmentów kodu, Logcat i panelu powiadomień do prezentacji.
2. Rozpisać zadania w `TASK.md` i przygotować osobną wersję startową z lukami TODO na podstawie tej działającej wersji.
3. Sprawdzić czas każdego zadania na próbie i umieścić materiały dla grupy w sekcji **Files** na kanale zajęć.
