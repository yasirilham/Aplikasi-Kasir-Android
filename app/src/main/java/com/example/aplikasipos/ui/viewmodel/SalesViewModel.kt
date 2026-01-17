package com.example.aplikasipos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasipos.data.model.*
import com.example.aplikasipos.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SalesViewModel : ViewModel() {
    private val repository = TransactionRepository()
    
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()
    
    private val _subtotal = MutableStateFlow(0.0)
    val subtotal: StateFlow<Double> = _subtotal.asStateFlow()
    
    private val _tax = MutableStateFlow(0.0)
    val tax: StateFlow<Double> = _tax.asStateFlow()
    
    private val _discount = MutableStateFlow(0.0)
    val discount: StateFlow<Double> = _discount.asStateFlow()
    
    private val _total = MutableStateFlow(0.0)
    val total: StateFlow<Double> = _total.asStateFlow()
    
    private val _paymentMethod = MutableStateFlow(PaymentMethod.CASH)
    val paymentMethod: StateFlow<PaymentMethod> = _paymentMethod.asStateFlow()
    
    private val taxRate = 0.0 // 0% tax, bisa diubah sesuai kebutuhan
    
    fun addToCart(product: Product) {
        if (product.stock <= 0) {
            return
        }
        val currentCart = _cartItems.value
        val index = currentCart.indexOfFirst { it.product.id == product.id }

        val updatedCart = if (index >= 0) {
            val existing = currentCart[index]
            val newQty = (existing.quantity + 1).coerceAtMost(product.stock)
            currentCart.toMutableList().apply {
                this[index] = existing.copy(quantity = newQty)
            }
        } else {
            currentCart + CartItem(product = product, quantity = 1)
        }

        _cartItems.value = updatedCart
        calculateTotals()
    }
    
    fun removeFromCart(productId: String) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
        calculateTotals()
    }
    
    fun updateQuantity(productId: String, quantity: Int) {
        val currentCart = _cartItems.value
        val index = currentCart.indexOfFirst { it.product.id == productId }
        if (index < 0) {
            return
        }

        val item = currentCart[index]
        val maxQty = item.product.stock

        val updatedCart = if (quantity <= 0 || maxQty <= 0) {
            currentCart.filterNot { it.product.id == productId }
        } else {
            val newQty = quantity.coerceIn(1, maxQty)
            currentCart.toMutableList().apply {
                this[index] = item.copy(quantity = newQty)
            }
        }

        _cartItems.value = updatedCart
        calculateTotals()
    }
    
    fun updateItemDiscount(productId: String, discount: Double) {
        val currentCart = _cartItems.value
        val index = currentCart.indexOfFirst { it.product.id == productId }
        if (index < 0) {
            return
        }

        val item = currentCart[index]
        val updatedCart = currentCart.toMutableList().apply {
            this[index] = item.copy(discount = discount)
        }

        _cartItems.value = updatedCart
        calculateTotals()
    }
    
    fun setDiscount(discount: Double) {
        _discount.value = discount
        calculateTotals()
    }
    
    fun setPaymentMethod(method: PaymentMethod) {
        _paymentMethod.value = method
    }
    
    private fun calculateTotals() {
        val sub = _cartItems.value.sumOf { it.subtotal }
        val itemDiscounts = _cartItems.value.sumOf { it.discount }
        val subtotalAfterItemDiscount = sub - itemDiscounts
        val taxAmount = subtotalAfterItemDiscount * taxRate
        val totalAmount = subtotalAfterItemDiscount + taxAmount - _discount.value
        
        _subtotal.value = sub
        _tax.value = taxAmount
        _total.value = totalAmount.coerceAtLeast(0.0)
    }
    
    fun processTransaction(
        cashierId: String,
        cashierName: String,
        customerName: String = "",
        customerPhone: String = "",
        amountPaid: Double,
        notes: String = "",
        onResult: (Boolean, String, Transaction?) -> Unit
    ) {
        viewModelScope.launch {
            if (_cartItems.value.isEmpty()) {
                onResult(false, "Cart is empty", null)
                return@launch
            }
            
            if (amountPaid < _total.value) {
                onResult(false, "Insufficient payment", null)
                return@launch
            }
            
            val transactionItems = _cartItems.value.map { cartItem ->
                TransactionItem(
                    productId = cartItem.product.id,
                    productName = cartItem.product.name,
                    quantity = cartItem.quantity,
                    price = cartItem.product.price,
                    cost = cartItem.product.cost,
                    subtotal = cartItem.subtotal,
                    discount = cartItem.discount,
                    total = cartItem.total
                )
            }
            
            val transaction = Transaction(
                items = transactionItems,
                subtotal = _subtotal.value,
                tax = _tax.value,
                discount = _discount.value,
                total = _total.value,
                paymentMethod = _paymentMethod.value,
                amountPaid = amountPaid,
                change = amountPaid - _total.value,
                cashierId = cashierId,
                cashierName = cashierName,
                customerName = customerName,
                customerPhone = customerPhone,
                notes = notes,
                status = TransactionStatus.COMPLETED
            )
            
            val result = repository.addTransaction(transaction)
            
            if (result.isSuccess) {
                clearCart()
                onResult(true, "Transaction completed successfully", transaction)
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Transaction failed", null)
            }
        }
    }
    
    fun clearCart() {
        _cartItems.value = emptyList()
        _discount.value = 0.0
        _paymentMethod.value = PaymentMethod.CASH
        calculateTotals()
    }
}

