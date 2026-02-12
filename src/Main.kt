data class Person(val name: String, val age: Int)

fun main() {
    // Задание 1: Группировка людей по возрасту
    val people = listOf(
        Person("Петя", 25),
        Person("Вася", 30),
        Person("Даша", 25),
        Person("Женя", 30),
        Person("Алексей", 20)
    )

    val groupedByAge = mutableMapOf<Int, Int>()

    for (person in people) {
        if (groupedByAge.containsKey(person.age)) {
            groupedByAge[person.age] = groupedByAge[person.age]!! + 1
        } else {
            groupedByAge[person.age] = 1
        }
    }

    println("=== Группировка людей по возрасту ===")
    for ((age, count) in groupedByAge) {
        println("Возраст $age: $count человек(а)")
    }

    // Задание 2: Фильтрация и группировка слов
    val words = listOf(
        "Амстердам", "Бангкок", "Афины", "Токио", "Анкара",
        "Лондон", "Александрия", "Рим", "Антверпен", "Берлин",
        "Астрахань", "Вена", "Аделаида", "Нью-Йорк", "Архангельск",
        "Мадрид", "Анкоридж", "Париж", "Алматы", "Каир"
    )

    val filtered = mutableListOf<String>()
    for (word in words) {
        if (word.startsWith("А")) {
            filtered.add(word)
        }
    }

    val groupedByLength = mutableMapOf<Int, MutableList<String>>()
    for (word in filtered) {
        val length = word.length
        if (groupedByLength.containsKey(length)) {
            groupedByLength[length]!!.add(word)
        } else {
            groupedByLength[length] = mutableListOf(word)
        }
    }

    println("\n=== Фильтрация и группировка слов на 'А' ===")
    for ((length, group) in groupedByLength) {
        println("Длина $length: $group")
    }
}