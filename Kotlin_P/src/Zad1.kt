import kotlinx.coroutines.*
import kotlin.random.Random
import kotlin.random.nextLong

fun main() = runBlocking{
    println("Введите количество функций n: ");
    try {
        val n = readln()!!.toInt()
        val click = launch {
            for (i in 1..3) {
                delay(800L)
                val time = Random.nextLong(500, 1000)
                delay(time)
                println("Клик $i (${time}ms)")
            }
        }
        val dan = launch {
            for (i in 1..n) {
                launch {
                    val time = Random.nextLong(500, 1000)
                    delay(time)
                    println("Данные от источника $i (${time}ms)")
                }
            }
        }
        click.join()
        delay(2000)
    }
    catch (e:NumberFormatException)
    {
        println("Неверный формат!!")
    }
}
