data class MenuItem(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Double
)

data class Cliente(
    val nombre: String,
    val cedula: String,
    val telefono: String
)

class Pedido(val cliente: Cliente) {
    private val items: MutableList<MenuItem> = mutableListOf()

    val IVA = 0.19
    val PORCENTAJE_DESCUENTO = 0.10
    val UMBRAL_DESCUENTO = 100_000.0

    fun agregarItem(item: MenuItem) {
        items.add(item)
        println("Listo, '${item.nombre}' quedo en el pedido.")
    }

    fun eliminarItem(id: Int) {
        val item = items.firstOrNull { it.id == id }
        if (item != null) {
            items.remove(item)
            println("'${item.nombre}' fue quitado del pedido.")
        } else {
            println("No hay ningun producto con ese ID en tu pedido.")
        }
    }

    fun calcularSubtotal(): Double = items.sumOf { it.precio }

    fun calcularIva(): Double = calcularSubtotal() * IVA

    fun calcularSubtotalConIva(): Double = calcularSubtotal() + calcularIva()

    fun tieneDescuento(): Boolean = calcularSubtotalConIva() > UMBRAL_DESCUENTO

    fun calcularDescuento(): Double =
        if (tieneDescuento()) calcularSubtotalConIva() * PORCENTAJE_DESCUENTO else 0.0

    fun calcularTotal(): Double = calcularSubtotalConIva() - calcularDescuento()

    fun cantidadItems(): Int = items.size

    fun estaVacio(): Boolean = items.isEmpty()

    fun mostrarPedido() {
        if (items.isEmpty()) {
            println("El pedido esta vacio.")
            return
        }
        println()
        println("=== PEDIDO DE ${cliente.nombre.uppercase()} ===")
        items.forEach { item ->
            println("  [${item.id}] ${item.nombre} - $${"%,.0f".format(item.precio)} COP")
        }
        println("---------------------------------------------")
        val subtotal    = calcularSubtotal()
        val iva         = calcularIva()
        val subtotalIva = calcularSubtotalConIva()
        val descuento   = calcularDescuento()
        val total       = calcularTotal()

        println("  Subtotal      : $${"%,.0f".format(subtotal)} COP")
        println("  IVA (19%)     : $${"%,.0f".format(iva)} COP")
        println("  Subtotal + IVA: $${"%,.0f".format(subtotalIva)} COP")
        if (tieneDescuento()) {
            println("  Descuento 10% : -$${"%,.0f".format(descuento)} COP")
        }
        println("  TOTAL A PAGAR : $${"%,.0f".format(total)} COP")
        println("=============================================")
    }
}

val menu: List<MenuItem> = listOf(
    MenuItem(1,  "Morzilla",        "Morzilla criolla hecha en casa, asada lentamente al carbon hasta quedar doradita por fuera y jugosa por dentro. La favorita del chuzo.",           12_000.0),
    MenuItem(2,  "Mondongo",        "Sopa de mondongo bien sazonada con papa, mazorca, zanahoria y cilantro. De esas que te recuerdan a la casa de la abuela un domingo.",              18_000.0),
    MenuItem(3,  "Ajiaco",          "Ajiaco bogotano de verdad: tres tipos de papa, pollo desmechado, guascas y una crema espesa encima. Cuchara obligatoria.",                         20_000.0),
    MenuItem(4,  "Bandeja Paisa",   "La reina de la mesa: frijoles rojos, arroz, carne molida, chicharron crocante, chorizo, aguacate, platano maduro y arepa. Todo en un plato.",     28_000.0),
    MenuItem(5,  "Marranitas",      "Bolitas de platano maduro rellenas de chicharron y fritas hasta quedar caramelizadas. Dulces, saladas y adictivas al mismo tiempo.",               14_000.0),
    MenuItem(6,  "Empanadas",       "Tres empanadas de pipian con masa de maiz amarillo, fritas al momento. Crocantes por fuera, con ese relleno de papa y maiz que no falla.",         9_000.0),
    MenuItem(7,  "Arepa con Queso", "Arepa de choclo dulce hecha a la plancha con queso campesino derretido encima. Sencilla pero de las cosas mas ricas que hay.",                     8_000.0),
    MenuItem(8,  "Chunchulla",      "Chunchulla de res limpia y bien sazonada, asada a la brasa hasta quedar crocante. Se sirve con limon, sal y aji. No es para corazon debil.",      15_000.0),
    MenuItem(9,  "Bofe",            "Bofe de res guisado despacio con hogao, papa criolla y arroz blanco. Sabor intenso y contundente, de los que llenan el cuerpo y el alma.",        16_000.0),
    MenuItem(10, "Mote de Queso",   "Sopa costeña de name majado con queso costeno desmenuzado y hogao. Cremosa, espesa y con ese sabor del Caribe que no se consigue en cualquier lado.", 17_000.0)
)

fun mostrarMenu() {
    println()
    println("================================================")
    println("         CHUZO DE SAM Y LUI - MENU             ")
    println("  (Precios base sin IVA)                       ")
    println("================================================")
    println("   ID     Plato                      Precio COP")
    println("------------------------------------------------")
    menu.forEach { item ->
        val id     = "[${item.id}]".padEnd(6)
        val nombre = item.nombre.padEnd(24)
        val precio = "$${"%,.0f".format(item.precio)}".padStart(10)
        println("  $id $nombre $precio")
    }
    println("================================================")
}

fun mostrarDetalleProducto() {
    mostrarMenu()
    val id = leerEntero("  ID del plato a consultar: ")
    val item = menu.firstOrNull { it.id == id }
    if (item == null) {
        println("Ese ID no existe en el menu.")
        return
    }
    println()
    println("================================================")
    println("  [${item.id}] ${item.nombre}")
    println("------------------------------------------------")
    println("  Descripcion:")
    // Partir la descripcion en lineas de max 46 chars para que no se salga
    val palabras = item.descripcion.split(" ")
    var linea = "  "
    for (palabra in palabras) {
        if ((linea + palabra).length > 48) {
            println(linea)
            linea = "  $palabra "
        } else {
            linea += "$palabra "
        }
    }
    if (linea.trim().isNotEmpty()) println(linea)
    println("------------------------------------------------")
    println("  Precio base : $${"%,.0f".format(item.precio)} COP")
    println("  IVA (19%)   : $${"%,.0f".format(item.precio * 0.19)} COP")
    println("  Precio final: $${"%,.0f".format(item.precio * 1.19)} COP")
    println("================================================")
}

fun filtrarPorRangoPrecio(min: Double, max: Double) {
    if (min > max) {
        println("El precio minimo no puede ser mayor al maximo.")
        return
    }
    val resultado = menu.filter { it.precio in min..max }
    if (resultado.isEmpty()) {
        println("No hay platos en ese rango de precios.")
    } else {
        println()
        println("Platos entre $${"%,.0f".format(min)} y $${"%,.0f".format(max)} COP (precio base):")
        resultado.forEach {
            println("  [${it.id}] ${it.nombre} - $${"%,.0f".format(it.precio)}")
        }
    }
}

fun leerEntero(mensaje: String): Int {
    while (true) {
        try {
            print(mensaje)
            val entrada = readln().trim()
            if (entrada.isEmpty()) {
                println("No puede quedar vacio, intenta de nuevo.")
                continue
            }
            return entrada.toInt()
        } catch (e: NumberFormatException) {
            println("Solo se permiten numeros enteros, nada de letras ni simbolos.")
        } catch (e: Exception) {
            println("Ocurrio un error leyendo la entrada: ${e.message}")
        }
    }
}

fun leerDouble(mensaje: String): Double {
    while (true) {
        try {
            print(mensaje)
            val entrada = readln().trim()
            if (entrada.isEmpty()) {
                println("No puede quedar vacio, intenta de nuevo.")
                continue
            }
            return entrada.toDouble()
        } catch (e: NumberFormatException) {
            println("Ingresa un valor numerico valido, por ejemplo: 15000")
        } catch (e: Exception) {
            println("Ocurrio un error leyendo la entrada: ${e.message}")
        }
    }
}

fun leerTexto(mensaje: String): String {
    while (true) {
        try {
            print(mensaje)
            val entrada = readln().trim()
            if (entrada.isEmpty()) {
                println("Este campo no puede quedar vacio.")
                continue
            }
            return entrada
        } catch (e: Exception) {
            println("Ocurrio un error leyendo la entrada: ${e.message}")
        }
    }
}

fun leerSoloCedula(mensaje: String): String {
    while (true) {
        try {
            print(mensaje)
            val entrada = readln().trim()
            if (entrada.isEmpty()) {
                println("La cedula no puede quedar vacia.")
                continue
            }
            if (!entrada.all { it.isDigit() }) {
                println("La cedula solo puede contener numeros, sin letras ni espacios.")
                continue
            }
            if (entrada.length < 6 || entrada.length > 11) {
                println("La cedula debe tener entre 6 y 11 digitos.")
                continue
            }
            return entrada
        } catch (e: Exception) {
            println("Ocurrio un error leyendo la cedula: ${e.message}")
        }
    }
}

fun leerSoloTelefono(mensaje: String): String {
    while (true) {
        try {
            print(mensaje)
            val entrada = readln().trim()
            if (entrada.isEmpty()) {
                println("El telefono no puede quedar vacio.")
                continue
            }
            if (!entrada.all { it.isDigit() }) {
                println("El telefono solo puede contener numeros.")
                continue
            }
            if (entrada.length < 7 || entrada.length > 10) {
                println("El telefono debe tener entre 7 y 10 digitos.")
                continue
            }
            return entrada
        } catch (e: Exception) {
            println("Ocurrio un error leyendo el telefono: ${e.message}")
        }
    }
}

fun registrarCliente(): Cliente {
    println()
    println("=== REGISTRO DE CLIENTE ===")
    val nombre   = leerTexto("   Nombre    : ")
    val cedula   = leerSoloCedula("   Cedula    : ")
    val telefono = leerSoloTelefono("   Telefono  : ")
    val cliente  = Cliente(nombre, cedula, telefono)
    println("Cliente '${cliente.nombre}' registrado.")
    return cliente
}

fun menuPedido(pedido: Pedido) {
    var continuar = true
    while (continuar) {
        println()
        println("--- Que deseas hacer? ---")
        println("  1. Agregar plato")
        println("  2. Quitar plato")
        println("  3. Ver pedido")
        println("  4. Confirmar y cerrar pedido")
        when (leerEntero("  Opcion: ")) {
            1 -> {
                mostrarMenu()
                val id = leerEntero("  ID del plato a agregar: ")
                val item = menu.firstOrNull { it.id == id }
                if (item != null) {
                    pedido.agregarItem(item)
                } else {
                    println("Ese ID no existe en el menu, revisa y vuelve a intentar.")
                }
            }
            2 -> {
                if (pedido.estaVacio()) {
                    println("El pedido ya esta vacio, no hay nada que quitar.")
                } else {
                    val id = leerEntero("  ID del plato a quitar: ")
                    pedido.eliminarItem(id)
                }
            }
            3 -> pedido.mostrarPedido()
            4 -> {
                pedido.mostrarPedido()
                continuar = false
            }
            else -> println("Opcion no valida, elige entre 1 y 4.")
        }
    }
}

fun main() {
    val pedidosRealizados: MutableList<Pedido> = mutableListOf()
    var seguir = true

    println("============================================")
    println("    BIENVENIDO AL CHUZO DE SAM Y LUI       ")
    println("============================================")

    while (seguir) {
        println()
        println("=== MENU PRINCIPAL ===")
        println("  1. Nuevo pedido")
        println("  2. Ver menu")
        println("  3. Ver detalle de un plato")
        println("  4. Filtrar menu por precio")
        println("  5. Ver reporte de pedidos")
        println("  6. Salir")
        when (leerEntero("  Opcion: ")) {
            1 -> {
                val cliente = registrarCliente()
                val pedido  = Pedido(cliente)
                mostrarMenu()
                menuPedido(pedido)
                if (!pedido.estaVacio()) {
                    pedidosRealizados.add(pedido)
                    println("Pedido de ${cliente.nombre} guardado.")
                } else {
                    println("El pedido estaba vacio, no se guardo.")
                }
            }
            2 -> mostrarMenu()
            3 -> mostrarDetalleProducto()
            4 -> {
                val min = leerDouble("  Precio minimo (COP): ")
                val max = leerDouble("  Precio maximo (COP): ")
                filtrarPorRangoPrecio(min, max)
            }
            5 -> {
                if (pedidosRealizados.isEmpty()) {
                    println("Aun no hay pedidos registrados.")
                } else {
                    println()
                    println("============================================")
                    println("       REPORTE GENERAL DE PEDIDOS          ")
                    println("============================================")
                    pedidosRealizados.forEachIndexed { i, pedido ->
                        val descuento = if (pedido.tieneDescuento()) " (desc. 10% aplicado)" else ""
                        println("  ${i + 1}. ${pedido.cliente.nombre}")
                        println("     Items : ${pedido.cantidadItems()}")
                        println("     IVA   : $${"%,.0f".format(pedido.calcularIva())} COP")
                        println("     Total : $${"%,.0f".format(pedido.calcularTotal())} COP$descuento")
                        println("--------------------------------------------")
                    }
                }
            }
            6 -> seguir = false
            else -> println("Opcion no valida, elige entre 1 y 6.")
        }
    }
    println()
    println("Hasta luego, gracias por visitar el Chuzo de Sam y Lui!")
}