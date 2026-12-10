"""Builds the Lab 4 starter (with TODO(UCZESTNIK) gaps) and the reference solution from this repository.

Run from the repository root:

    python docs/czesc4/make_starter.py

Output (ignored by git):
    dist/Karta-produktu-starter/      project with six gaps 1a-3b
    dist/Karta-produktu-wzorcowa/     the working reference app
    dist/*.zip                        archives to upload to the group's Files

Every replacement below must match the reference code exactly once. When the app code changes,
the script stops with a message that names the gap to update, so the starter never drifts silently.
"""
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DIST = ROOT / "dist"
PKG = "app/src/main/java/pl/edu/agh/lab4"

# Files and folders copied into both projects.
INCLUDE = [
    "app/build.gradle.kts", "app/.gitignore", "app/src",
    "gradle", "build.gradle.kts", "settings.gradle.kts", "gradle.properties",
    "gradlew", "gradlew.bat", ".gitignore", "LICENSE",
]

GAPS = [
    ("1a", f"{PKG}/ProductActivity.kt",
     """        binding.checkAvailabilityButton.setOnClickListener {
            val request = Intent(this, ProductCheckService::class.java)
                .putExtra(ProductCheckContract.EXTRA_PRODUCT_ID, product.id)
            startService(request)
        }""",
     """        binding.checkAvailabilityButton.setOnClickListener {
            // TODO(UCZESTNIK) 1a: utwórz jawny Intent do ProductCheckService,
            //  dołącz ID produktu (klucz ProductCheckContract.EXTRA_PRODUCT_ID, wartość product.id)
            //  i uruchom usługę przez startService().
        }"""),
    ("1b", f"{PKG}/ProductResultReceiver.kt",
     """    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ProductCheckContract.ACTION_PRODUCT_CHECKED) return

        val status = intent.getStringExtra(ProductCheckContract.EXTRA_STATUS) ?: return
        val productId = intent.getIntExtra(
            ProductCheckContract.EXTRA_PRODUCT_ID,
            ProductCheckContract.UNKNOWN_PRODUCT_ID
        )
        onResult(productId, status)
    }""",
     """    override fun onReceive(context: Context, intent: Intent) {
        // TODO(UCZESTNIK) 1b: zakończ, jeśli akcja intencji to nie ProductCheckContract.ACTION_PRODUCT_CHECKED.
        //  Odczytaj status (EXTRA_STATUS, bez statusu zakończ) i ID produktu
        //  (EXTRA_PRODUCT_ID, domyślnie UNKNOWN_PRODUCT_ID), a potem wywołaj onResult(productId, status).
    }"""),
    ("2a+2b", f"{PKG}/ProductSharing.kt",
     """            val uri = ProductFileProvider.uriFor(context, file)
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri(product.name, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }""",
     """            // TODO(UCZESTNIK) 2a: zamień plik na adres content:// przez ProductFileProvider.uriFor(context, file).
            val uri: Uri = Uri.EMPTY
            Intent(Intent.ACTION_SEND).apply {
                // TODO(UCZESTNIK) 2b: ustaw typ "image/png", dołącz uri jako Intent.EXTRA_STREAM
                //  i dodaj flagę Intent.FLAG_GRANT_READ_URI_PERMISSION.
                clipData = ClipData.newRawUri(product.name, uri)
            }"""),
    ("3a", f"{PKG}/ProductActivity.kt",
     """    private fun requestNotification() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            publishNotification()
        }
    }""",
     """    private fun requestNotification() {
        // TODO(UCZESTNIK) 3a: na API 33+ (Build.VERSION_CODES.TIRAMISU), gdy brak zgody
        //  Manifest.permission.POST_NOTIFICATIONS (ContextCompat.checkSelfPermission), poproś o nią:
        //  notificationPermission.launch(...). W przeciwnym razie od razu wywołaj publishNotification().
        publishNotification()
    }"""),
    ("3b", f"{PKG}/ProductActivity.kt",
     """        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                publishNotification()
            } else {
                showNotificationStatus(getString(R.string.notification_permission_denied))
            }
        }""",
     """        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // TODO(UCZESTNIK) 3b: po zgodzie wywołaj publishNotification(), a po odmowie pokaż komunikat
            //  showNotificationStatus(getString(R.string.notification_permission_denied)).
        }"""),
]


def copy_project(target: Path) -> None:
    if target.exists():
        shutil.rmtree(target)
    for item in INCLUDE:
        src = ROOT / item
        dst = target / item
        dst.parent.mkdir(parents=True, exist_ok=True)
        if src.is_dir():
            shutil.copytree(src, dst, ignore=shutil.ignore_patterns("build", ".gradle"))
        else:
            shutil.copy2(src, dst)


def apply_gaps(target: Path) -> None:
    for gap, rel, old, new in GAPS:
        path = target / rel
        text = path.read_text(encoding="utf-8")
        count = text.count(old)
        if count != 1:
            sys.exit(f"Luka {gap}: oczekiwany fragment w {rel} występuje {count} razy. Zaktualizuj GAPS w {__file__}.")
        path.write_text(text.replace(old, new), encoding="utf-8")


def main() -> None:
    DIST.mkdir(exist_ok=True)
    reference = DIST / "Karta-produktu-wzorcowa"
    starter = DIST / "Karta-produktu-starter"
    copy_project(reference)
    copy_project(starter)
    apply_gaps(starter)
    for project in (reference, starter):
        shutil.copy2(ROOT / "docs/czesc4/TASK.md", project / "TASK.md")
        local = ROOT / "local.properties"
        archive = shutil.make_archive(str(project), "zip", DIST, project.name)
        if local.exists():  # lets this machine build the folder; never put into the zip
            shutil.copy2(local, project / "local.properties")
        print("gotowe:", archive)


if __name__ == "__main__":
    main()
