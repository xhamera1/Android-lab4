package pl.edu.agh.lab4

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class ProductCheckService : Service() {
    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "onCreate: utworzono usługę")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val productId = intent?.getIntExtra(
            ProductCheckContract.EXTRA_PRODUCT_ID,
            ProductCheckContract.UNKNOWN_PRODUCT_ID
        ) ?: ProductCheckContract.UNKNOWN_PRODUCT_ID
        val status = checkAvailability(productId)
        Log.i(TAG, "onStartCommand: startId=$startId, productId=$productId, status=$status")

        sendResult(productId, status)
        stopSelf(startId)
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Log.i(TAG, "onDestroy: zakończono usługę")
        super.onDestroy()
    }

    private fun checkAvailability(productId: Int): String {
        val product = DemoProducts.find(productId)
        val status = when {
            product == null -> R.string.availability_unknown
            product.available -> R.string.availability_in_stock
            else -> R.string.availability_out_of_stock
        }
        return getString(status)
    }

    private fun sendResult(productId: Int, status: String) {
        val result = Intent(ProductCheckContract.ACTION_PRODUCT_CHECKED)
            .setPackage(packageName)
            .putExtra(ProductCheckContract.EXTRA_PRODUCT_ID, productId)
            .putExtra(ProductCheckContract.EXTRA_STATUS, status)
        sendBroadcast(result)
    }

    private companion object {
        const val TAG = "ProductCheckService"
    }
}
