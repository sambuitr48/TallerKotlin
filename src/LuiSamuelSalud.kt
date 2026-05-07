data class Paciente(val name: String, val document: String, val eps: String)

data class Medico(
    val name: String,
    val specialty: String,
    val availableHours: MutableList<Int> = (8..17).toMutableList()
)

data class Cita(val paciente: Paciente, val medico: Medico, val hour: Int)

val doctors: List<Medico> = listOf(
    Medico("Dr. Arley", "Medicina general"),
    Medico("Dra. Ana Lucelly", "Otorrinonaringóloga"),
    Medico("Dr. Esteban Saavedra", "Cardiología"),
    Medico("Dra. Arle ", "Psicología"),
    Medico("Dr. Juan Peñuela", "Cardiología"),
    Medico("Dra. Samanta", "Pediatría")
)

val appointments: MutableList<Cita> = mutableListOf()

fun readText(prompt: String): String {
    while (true) {
        print(prompt)
        val input = readln().trim()
        if (input.isNotEmpty()) return input
        println("  Error: el campo no puede estar vacío.")
    }
}

fun readInt(prompt: String): Int {
    while (true) {
        print(prompt)
        val value = readln().trim().toIntOrNull()
        if (value != null) return value
        println("  Error: ingrese solo números enteros.")
    }
}

fun readOnlyLetters(prompt: String): String {
    while (true) {
        print(prompt)
        val input = readln().trim()
        if (input.isNotEmpty() && input.all { it.isLetter() || it.isWhitespace() }) return input
        println("  Error: solo se permiten letras.")
    }
}

fun readOnlyDigits(prompt: String): String {
    while (true) {
        print(prompt)
        val input = readln().trim()
        if (input.isNotEmpty() && input.all { it.isDigit() }) return input
        println("  Error: solo se permiten dígitos numéricos.")
    }
}

fun registerPaciente(): Paciente {
    println("\n----- REGISTRO DE PACIENTE -----")
    val name = readOnlyLetters("Nombre completo: ")
    val document = readOnlyDigits("Documento (solo numeros): ")
    if (appointments.any { it.paciente.document == document }) {
        println("  Aviso: este paciente ya tiene una cita agendada.")
    }
    val eps = readOnlyLetters("EPS: ")
    return Paciente(name, document, eps)
}

fun scheduleAppointment(paciente: Paciente) {
    val specialties = doctors.map { it.specialty }.distinct()
    println("\n--- Especialidades disponibles ---")
    specialties.forEachIndexed { i, s -> println("  ${i + 1}. $s") }

    val specIndex = readInt("Seleccione especialidad (número): ") - 1
    if (specIndex < 0 || specIndex >= specialties.size) {
        println("  Error: opción de especialidad no válida.")
        return
    }

    val selectedSpecialty = specialties[specIndex]
    val availableDoctors = doctors.filter { it.specialty == selectedSpecialty && it.availableHours.isNotEmpty() }

    if (availableDoctors.isEmpty()) {
        println("  Sin disponibilidad: no hay médicos con horario libre en $selectedSpecialty.")
        return
    }

    println("\n--- Médicos disponibles: $selectedSpecialty ---")
    availableDoctors.forEachIndexed { i, m ->
        val hours = m.availableHours.joinToString(", ") { "${it}:00" }
        println("  ${i + 1}. ${m.name} | Horarios: $hours")
    }

    val docIndex = readInt("Seleccione médico (número): ") - 1
    if (docIndex < 0 || docIndex >= availableDoctors.size) {
        println("  Error: número de médico no válido.")
        return
    }

    val selectedDoctor = availableDoctors[docIndex]
    println("  Horarios disponibles: ${selectedDoctor.availableHours.joinToString(", ") { "${it}:00" }}")

    val hour = readInt("Ingrese hora a agendar (8-17): ")
    if (hour < 8 || hour > 17) {
        println("  Error: la hora debe estar entre 8 y 17.")
        return
    }
    if (!selectedDoctor.availableHours.contains(hour)) {
        println("  Error: esa hora ya está ocupada para ${selectedDoctor.name}.")
        return
    }

    selectedDoctor.availableHours.remove(hour)
    appointments.add(Cita(paciente, selectedDoctor, hour))
    println("  Cita confirmada con ${selectedDoctor.name} a las ${hour}:00.")
}

fun cancelAppointment() {
    val document = readOnlyDigits("Ingrese documento del paciente: ")
    val matches = appointments.filter { it.paciente.document == document }

    if (matches.isEmpty()) {
        println("  Error: no se encontró ninguna cita para el documento $document.")
        return
    }

    if (matches.size > 1) {
        println("\n  Se encontraron varias citas:")
        matches.forEachIndexed { i, c ->
            println("  ${i + 1}. ${c.medico.name} - ${c.medico.specialty} - ${c.hour}:00")
        }
        val choice = readInt("  Seleccione la cita a cancelar (número): ") - 1
        if (choice < 0 || choice >= matches.size) {
            println("  Error: selección no válida.")
            return
        }
        val cita = matches[choice]
        cita.medico.availableHours.add(cita.hour)
        cita.medico.availableHours.sort()
        appointments.remove(cita)
        println("  Cita cancelada. Hora ${cita.hour}:00 liberada para ${cita.medico.name}.")
    } else {
        val cita = matches[0]
        print("  ¿Cancelar cita con ${cita.medico.name} a las ${cita.hour}:00? (s/n): ")
        val confirm = readln().trim().lowercase()
        if (confirm != "s") { println("  Cancelación abortada."); return }
        cita.medico.availableHours.add(cita.hour)
        cita.medico.availableHours.sort()
        appointments.remove(cita)
        println("  Cita cancelada exitosamente.")
    }
}

fun showSummary() {
    if (appointments.isEmpty()) { println("\n  No hay citas programadas actualmente."); return }
    println("\n========== RESUMEN DE CITAS - Hospital Luis Samuel Salud ==========")
    appointments.sortedBy { it.hour }.forEach { c ->
        println("  Paciente: ${c.paciente.name} | Doc: ${c.paciente.document} | EPS: ${c.paciente.eps}")
        println("  Médico: ${c.medico.name} | Especialidad: ${c.medico.specialty} | Hora: ${c.hour}:00")
        println("  -------------------------------------------------------------------")
    }
}

fun main() {
    var running = true
    println("----------------------------------------------------------")
    println("     Bienvenido al Hospital Luis Samuel Salud")
    println("----------------------------------------------------------")
    while (running) {
        println("\n1. Registrar paciente y agendar cita")
        println("2. Cancelar cita")
        println("3. Ver resumen de citas")
        println("4. Salir")
        when (readInt("Opción: ")) {
            1 -> scheduleAppointment(registerPaciente())
            2 -> cancelAppointment()
            3 -> showSummary()
            4 -> running = false
            else -> println("  Error: opción no válida. Elija entre 1 y 4.")
        }
    }
    showSummary()
    println("\nGracias por usar el sistema del Hospital Luis Samuel Salud. Hasta pronto.")
}