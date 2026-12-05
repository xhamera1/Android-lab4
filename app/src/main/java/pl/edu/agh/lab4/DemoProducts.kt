package pl.edu.agh.lab4

data class Product(
    val id: Int,
    val name: String,
    val price: String,
    val description: String,
    val available: Boolean
)

object DemoProducts {
    const val PRODUCT_ID = 1

    private val product = Product(
        id = PRODUCT_ID,
        name = "Słuchawki Nova",
        price = "149,99 zł",
        description = "Bezprzewodowe słuchawki z etui ładującym.",
        available = true
    )

    fun find(id: Int): Product? = product.takeIf { it.id == id }
}
