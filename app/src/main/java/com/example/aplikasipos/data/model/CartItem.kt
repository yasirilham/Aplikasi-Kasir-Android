package com.example.aplikasipos.data.model

data class CartItem(
    val product: Product,
    var quantity: Int = 1,
    var discount: Double = 0.0
) {
    val subtotal: Double
        get() = product.price * quantity
        
    val total: Double
        get() = subtotal - discount
        
    val profit: Double
        get() = (product.price - product.cost) * quantity - discount
}

