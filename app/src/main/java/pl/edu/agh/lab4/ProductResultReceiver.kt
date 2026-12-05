package pl.edu.agh.lab4

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ProductResultReceiver(
    private val onResult: (productId: Int, status: String) -> Unit
) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ProductCheckContract.ACTION_PRODUCT_CHECKED) return

        val status = intent.getStringExtra(ProductCheckContract.EXTRA_STATUS) ?: return
        val productId = intent.getIntExtra(
            ProductCheckContract.EXTRA_PRODUCT_ID,
            ProductCheckContract.UNKNOWN_PRODUCT_ID
        )
        onResult(productId, status)
    }
}
