package com.example.apprestaurante.modelo

import kotlin.math.roundToInt

class CuentaMesa(
    val mesa: Int,
    private val items: MutableList<ItemMesa> = mutableListOf(),
    var aceptaPropina: Boolean = true
) {
    fun agregarItem(itemMenu: ItemMenu, cantidad: Int) {
        val existente = items.find { it.itemMenu.nombre == itemMenu.nombre }
        if (existente != null) {
            existente.cantidad = cantidad.coerceAtLeast(0)
        } else {
            items.add(ItemMesa(itemMenu, cantidad.coerceAtLeast(0)))
        }
    }

    fun agregarItem(itemMesa: ItemMesa) {
        val existente = items.find { it.itemMenu.nombre == itemMesa.itemMenu.nombre }
        if (existente != null) {
            existente.cantidad = itemMesa.cantidad.coerceAtLeast(0)
        } else {
            items.add(itemMesa)
        }
    }

    fun calcularTotalSinPropina(): Int = items.sumOf { it.calcularSubtotal() }

    fun calcularPropina(): Int {
        if (!aceptaPropina) return 0
        return (calcularTotalSinPropina() * PORCENTAJE_PROPINA).roundToInt()
    }

    fun calcularTotalConPropina(): Int = calcularTotalSinPropina() + calcularPropina()

    companion object {
        private const val PORCENTAJE_PROPINA = 0.10
    }
}