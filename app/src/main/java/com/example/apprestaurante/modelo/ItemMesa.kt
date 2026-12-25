package com.example.apprestaurante.modelo

class ItemMesa(
    val itemMenu: ItemMenu,
    var cantidad: Int
) {

    fun calcularSubtotal(): Int {
        val cantidadValida = cantidad.coerceAtLeast(0)
        return itemMenu.precio * cantidadValida
    }
}