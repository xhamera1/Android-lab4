package pl.edu.agh.lab4

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import pl.edu.agh.lab4.databinding.ActivityMainBinding

class ProductActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val product = checkNotNull(DemoProducts.find(DemoProducts.PRODUCT_ID))
    private val reader by lazy { ProductReader(applicationContext) }
    private val photos by lazy { ProductPhotos(applicationContext) }
    private val sharing by lazy { ProductSharing(applicationContext) }
    private var pendingCameraName: String? = null
    private var photoJob: Job? = null

    private val productResultReceiver = ProductResultReceiver { productId, status ->
        if (productId == product.id) {
            binding.availabilityText.text = status
        }
    }

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                publishNotification()
            } else {
                showNotificationStatus(getString(R.string.notification_permission_denied))
            }
        }

    private val pickPhoto =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) displayPhoto { photos.save(uri) }
        }

    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        val name = pendingCameraName
        pendingCameraName = null
        if (taken && name != null) {
            val file = photos.cameraOutput(name)
            displayPhoto(cameraFile = file) { photos.save(ProductFileProvider.uriFor(this, file)) }
        } else {
            if (name != null) photos.cameraOutput(name).delete()
            enablePhotoActions(busy = photoJob?.isActive == true)
        }
    }

    private val pickContact =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val uri = result.data?.data
            if (result.resultCode == RESULT_OK && uri != null) recommendTo(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        pendingCameraName = savedInstanceState?.getString(STATE_CAMERA_OUTPUT)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(safeArea.left, safeArea.top, safeArea.right, safeArea.bottom)
            insets
        }

        binding.productNameText.text = product.name
        binding.productPriceText.text = product.price
        savedInstanceState?.getCharSequence(STATE_AVAILABILITY)?.let {
            binding.availabilityText.text = it
        }
        savedInstanceState?.getCharSequence(STATE_DESCRIPTION)?.let {
            binding.descriptionText.text = it
        }
        savedInstanceState?.getCharSequence(STATE_NOTIFICATION)?.let(::showNotificationStatus)

        binding.checkAvailabilityButton.setOnClickListener {
            val request = Intent(this, ProductCheckService::class.java)
                .putExtra(ProductCheckContract.EXTRA_PRODUCT_ID, product.id)
            startService(request)
        }
        binding.loadDescriptionButton.setOnClickListener { loadDescription() }
        binding.showNotificationButton.setOnClickListener { requestNotification() }
        binding.pickPhotoButton.setOnClickListener {
            try {
                pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } catch (_: ActivityNotFoundException) {
                showStatus(binding.photoStatusText, R.string.photo_picker_unavailable)
            }
        }
        binding.takePhotoButton.setOnClickListener { openCamera() }
        binding.pickDemoPhotoButton.setOnClickListener { chooseDemoPhoto() }
        binding.shareProductButton.setOnClickListener { showShareMenu() }
        binding.copyProductButton.setOnClickListener {
            sharing.copyToClipboard(product)
            showStatus(binding.sharingStatusText, null)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                Toast.makeText(this, R.string.product_copied, Toast.LENGTH_SHORT).show()
            }
        }
        binding.recommendProductButton.setOnClickListener {
            showStatus(binding.sharingStatusText, null)
            try {
                pickContact.launch(sharing.pickContactPhone())
            } catch (_: ActivityNotFoundException) {
                showStatus(binding.sharingStatusText, R.string.contacts_unavailable)
            }
        }
        displayPhoto { photos.load() }
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            this,
            productResultReceiver,
            IntentFilter(ProductCheckContract.ACTION_PRODUCT_CHECKED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        unregisterReceiver(productResultReceiver)
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putCharSequence(STATE_AVAILABILITY, binding.availabilityText.text)
        outState.putCharSequence(STATE_DESCRIPTION, binding.descriptionText.text)
        outState.putCharSequence(STATE_NOTIFICATION, binding.notificationStatusText.text)
        outState.putString(STATE_CAMERA_OUTPUT, pendingCameraName)
        super.onSaveInstanceState(outState)
    }

    private fun loadDescription() {
        binding.loadDescriptionButton.isEnabled = false
        lifecycleScope.launch {
            try {
                binding.descriptionText.text =
                    reader.findDescription(product.id) ?: getString(R.string.description_missing)
            } finally {
                binding.loadDescriptionButton.isEnabled = true
            }
        }
    }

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

    private fun publishNotification() {
        val published = ProductNotification.show(this, product)
        val message = if (published) {
            R.string.notification_posted
        } else {
            R.string.notification_disabled
        }
        showNotificationStatus(getString(message))
    }

    private fun showNotificationStatus(message: CharSequence) {
        binding.notificationStatusText.text = message
        binding.notificationStatusText.isVisible = message.isNotEmpty()
    }

    private fun openCamera() {
        val file = try {
            photos.createCameraOutput()
        } catch (_: IOException) {
            showStatus(binding.photoStatusText, R.string.photo_open_error)
            return
        }
        pendingCameraName = file.name
        enablePhotoActions(busy = false)
        showStatus(binding.photoStatusText, null)
        try {
            takePhoto.launch(ProductFileProvider.uriFor(this, file))
        } catch (_: ActivityNotFoundException) {
            file.delete()
            pendingCameraName = null
            enablePhotoActions(busy = false)
            showStatus(binding.photoStatusText, R.string.camera_unavailable)
        }
    }

    private fun chooseDemoPhoto() {
        val names = try {
            photos.demoPhotoNames().toTypedArray()
        } catch (_: IOException) {
            showStatus(binding.photoStatusText, R.string.photo_open_error)
            return
        }
        if (names.isEmpty()) {
            showStatus(binding.photoStatusText, R.string.demo_photos_unavailable)
            return
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.pick_demo_photo)
            .setItems(names) { _, selected ->
                displayPhoto { photos.saveDemoPhoto(names[selected]) }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun displayPhoto(cameraFile: File? = null, load: suspend () -> Bitmap?) {
        photoJob?.cancel()
        enablePhotoActions(busy = true)
        showStatus(binding.photoStatusText, null)
        photoJob = lifecycleScope.launch {
            try {
                val bitmap = load()
                binding.productPhotoImage.setImageBitmap(bitmap)
                binding.productPhotoImage.isVisible = bitmap != null
            } catch (_: IOException) {
                showStatus(binding.photoStatusText, R.string.photo_open_error)
            } catch (_: SecurityException) {
                showStatus(binding.photoStatusText, R.string.photo_open_error)
            } finally {
                cameraFile?.delete()
                if (isActive) enablePhotoActions(busy = false)
            }
        }
    }

    private fun enablePhotoActions(busy: Boolean) {
        val enabled = !busy && pendingCameraName == null
        binding.pickPhotoButton.isEnabled = enabled
        binding.takePhotoButton.isEnabled = enabled
        binding.pickDemoPhotoButton.isEnabled = enabled
    }

    private fun showShareMenu() {
        val menu = PopupMenu(this, binding.shareProductButton)
        menu.inflate(R.menu.product_share)
        menu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.share_as_text -> {
                    openShareSheet(sharing.shareText(product))
                    true
                }
                R.id.share_as_file -> {
                    shareFile()
                    true
                }
                R.id.share_as_image -> {
                    shareImage()
                    true
                }
                else -> false
            }
        }
        menu.show()
    }

    private fun shareFile() {
        binding.shareProductButton.isEnabled = false
        lifecycleScope.launch {
            try {
                openShareSheet(sharing.shareFile(product))
            } catch (_: IOException) {
                showStatus(binding.sharingStatusText, R.string.share_file_error)
            } finally {
                binding.shareProductButton.isEnabled = true
            }
        }
    }

    private fun shareImage() {
        binding.shareProductButton.isEnabled = false
        lifecycleScope.launch {
            try {
                openShareSheet(sharing.shareImage(product, photos.load()))
            } catch (_: IOException) {
                showStatus(binding.sharingStatusText, R.string.share_image_error)
            } finally {
                binding.shareProductButton.isEnabled = true
            }
        }
    }

    private fun openShareSheet(intent: Intent) {
        showStatus(binding.sharingStatusText, null)
        startActivity(Intent.createChooser(intent, null))
    }

    private fun recommendTo(uri: Uri) {
        binding.recommendProductButton.isEnabled = false
        lifecycleScope.launch {
            try {
                val phone = sharing.readSelectedPhone(uri)
                if (phone == null) {
                    showStatus(binding.sharingStatusText, R.string.contact_without_phone)
                } else {
                    startActivity(sharing.smsDraft(phone, product))
                }
            } catch (_: ActivityNotFoundException) {
                showStatus(binding.sharingStatusText, R.string.sms_unavailable)
            } catch (_: SecurityException) {
                showStatus(binding.sharingStatusText, R.string.contact_without_phone)
            } finally {
                binding.recommendProductButton.isEnabled = true
            }
        }
    }

    private fun showStatus(view: TextView, @StringRes message: Int?) {
        view.text = message?.let(::getString)
        view.isVisible = message != null
    }

    private companion object {
        const val STATE_AVAILABILITY = "availability"
        const val STATE_DESCRIPTION = "description"
        const val STATE_NOTIFICATION = "notification"
        const val STATE_CAMERA_OUTPUT = "camera_output"
    }
}
