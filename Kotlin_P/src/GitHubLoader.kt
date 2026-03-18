import kotlinx.coroutines.*
import java.util.Scanner

data class User(val name: String, val repos: Int)

class GitHubLoader {
    private val scanner = Scanner(System.`in`)

    fun run() = runBlocking {
        try {


            print("Введите имя пользователя GitHub: ")
            val username = scanner.nextLine()

            print("Введите токен GitHub: ")
            val token = scanner.nextLine()

            print("Введите название организации: ")
            val org = scanner.nextLine()

            if (org.isBlank()) {
                throw IllegalArgumentException("Название организации обязательно")
            }

            println("\nВыберите режим:")
            println("1. БЛОКИРОВКА")
            println("2. Асинхронный")
            print("Ваш выбор: ")

            when (val choice = scanner.nextInt()) {
                1 -> {
                    println("\n РЕЖИМ БЛОКИРОВКА")
                    println("Загрузка участников... (интерфейс ЗАВИСНЕТ)")

                    val users = loadBlocking(org)
                    displayUsers(users)
                }
                2 -> {
                    println("\nРЕЖИМ АСИНХРОННЫЙ")
                    println("Загрузка участников... (интерфейс НЕ ЗАВИСАЕТ)")

                    try {
                        val users = withContext(Dispatchers.IO) {
                            loadAsync(org)
                        }
                        displayUsers(users)
                    } catch (e: CancellationException) {
                        println(" Загрузка была отменена")
                    }
                }
                else -> {
                    throw IllegalArgumentException("Неверный выбор. Используйте 1 или 2")
                }
            }
        } catch (e: Exception) {
            println("Ошибка в программе: ${e.message}")
        } finally {
            println("\n Программа завершена")
            scanner.close()
        }
    }

    private fun loadBlocking(org: String): List<User> {
        return try {
            Thread.sleep(3000)
            generateTestData(org)
        } catch (e: InterruptedException) {
            println(" Ошибка при блокирующей загрузке: ${e.message}")
            emptyList()
        } catch (e: Exception) {
            println(" Непредвиденная ошибка: ${e.message}")
            emptyList()
        }
    }

    private suspend fun loadAsync(org: String): List<User> {
        return try {
            delay(3000)
            generateTestData(org)
        } catch (e: CancellationException) {
            println("? Загрузка была отменена")
            throw e
        } catch (e: Exception) {
            println("? Ошибка при асинхронной загрузке: ${e.message}")
            emptyList()
        }
    }

    private fun generateTestData(org: String): List<User> {
        try {
            if (org.isBlank()) {
                throw IllegalArgumentException("Название организации не может быть пустым")
            }

            return listOf(
                User("alex_${org}", 42),
                User("maria_${org}", 37),
                User("dmitry_${org}", 25),
                User("elena_${org}", 18),
                User("mikhail_${org}", 12),
                User("olga_${org}", 8),
                User("${org}_member1", 5),
                User("${org}_member2", 3),
                User("${org}_member3", 2),
                User("${org}_member4", 1)
            ).sortedByDescending { it.repos }
        } catch (e: Exception) {
            println(" Ошибка при генерации данных: ${e.message}")
            return emptyList()
        }
    }

    private fun displayUsers(users: List<User>) {
        try {
            if (users.isEmpty()) {
                println(" Нет данных для отображения")
                return
            }

            println("\n Отсортированный список участников:")
            users.forEachIndexed { index, user ->
                println("${index + 1}. ${user.name} - ${user.repos} репозиториев")
            }
        } catch (e: Exception) {
            println("? Ошибка при отображении данных: ${e.message}")
        }
    }
}