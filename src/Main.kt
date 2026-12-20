import kotlin.math.abs

open class Matrix(val rows: Int, val cols: Int) {
    init {
        require(rows > 0 && cols > 0) { "Размеры должны быть положительными: $rows x $cols" }
    }

    val data: Array<DoubleArray> = Array(rows) { DoubleArray(cols) }

    constructor(rows: Int, cols: Int, maxValue: Int) : this(rows, cols) {
        for (i in 0..<rows)
            for (j in 0..<cols)
                data[i][j] = (0..maxValue).random().toDouble()
    }

    operator fun plus(o: Matrix): Matrix {
        require(rows == o.rows && cols == o.cols) { "Для сложения размеры должны совпадать" }
        val r = Matrix(rows, cols)
        for (i in 0..<rows) for (j in 0..<cols) r.data[i][j] = data[i][j] + o.data[i][j]
        return r
    }

    operator fun minus(o: Matrix): Matrix {
        require(rows == o.rows && cols == o.cols) { "Для вычитания размеры должны совпадать" }
        val r = Matrix(rows, cols)
        for (i in 0..<rows) for (j in 0..<cols) r.data[i][j] = data[i][j] - o.data[i][j]
        return r
    }

    operator fun times(o: Matrix): Matrix {
        require(cols == o.rows) { "Столбцов первой ($cols) должно быть столько же, сколько строк второй (${o.rows})" }
        val r = Matrix(rows, o.cols)
        for (i in 0..<rows)
            for (j in 0..<o.cols)
                for (k in 0..<cols)
                    r.data[i][j] += data[i][k] * o.data[k][j]
        return r
    }

    fun transpose(): Matrix {
        val r = Matrix(cols, rows)
        for (i in 0..<rows) for (j in 0..<cols) r.data[j][i] = data[i][j]
        return r
    }

    fun show(title: String = "") {
        if (title.isNotEmpty()) println(title)
        for (row in data) println(row.joinToString("\t") { "%.2f".format(it) })
        println()
    }
}

class SquareMatrix(n: Int) : Matrix(n, n) {

    constructor(n: Int, maxValue: Int) : this(n) {
        for (i in 0..<n) for (j in 0..<n) data[i][j] = (0..maxValue).random().toDouble()
    }

    constructor(values: Array<DoubleArray>) : this(values.size.coerceAtLeast(1)) {
        require(values.isNotEmpty()) { "Массив не должен быть пустым" }
        require(values[0].isNotEmpty()) { "Строки не должны быть пустыми" }
        require(values.all { it.size == values.size }) { "Матрица должна быть квадратной" }
        for (i in 0..<rows) for (j in 0..<cols) data[i][j] = values[i][j]
    }

    // метод Гаусса
    fun determinant(): Double {
        val a = Array(rows) { data[it].copyOf() }
        var det = 1.0
        for (c in 0..<rows) {
            var p = c
            for (r in c + 1..<rows) if (abs(a[r][c]) > abs(a[p][c])) p = r
            if (abs(a[p][c]) < 1e-12) return 0.0
            if (p != c) { val t = a[p]; a[p] = a[c]; a[c] = t; det = -det }
            det *= a[c][c]
            for (r in c + 1..<rows) {
                val f = a[r][c] / a[c][c]
                for (k in c..<rows) a[r][k] -= f * a[c][k]
            }
        }
        return det
    }

    fun inverse(): SquareMatrix {
        val n = rows
        val a = Array(n) { i -> DoubleArray(2 * n) { j -> if (j < n) data[i][j] else if (j - n == i) 1.0 else 0.0 } }
        for (c in 0..<n) {
            var p = c
            for (r in c + 1..<n) if (abs(a[r][c]) > abs(a[p][c])) p = r
            if (abs(a[p][c]) < 1e-12) throw ArithmeticException("Определитель равен 0, обратной матрицы нет")
            val t = a[p]; a[p] = a[c]; a[c] = t
            val d = a[c][c]
            for (k in 0..<2 * n) a[c][k] /= d
            for (r in 0..<n) if (r != c) {
                val f = a[r][c]
                for (k in 0..<2 * n) a[r][k] -= f * a[c][k]
            }
        }
        val res = SquareMatrix(n)
        for (i in 0..<n) for (j in 0..<n) res.data[i][j] = a[i][n + j]
        return res
    }
}

fun main() {
    val a = Matrix(2, 3, 9)
    val b = Matrix(2, 3, 9)
    a.show("A"); b.show("B")
    (a + b).show("A + B")
    (a - b).show("A - B")
    a.transpose().show("A транспонированная")
    (a * b.transpose()).show("A * B^T")

    val s = SquareMatrix(arrayOf(doubleArrayOf(2.0, 1.0), doubleArrayOf(5.0, 3.0)))
    s.show("S")
    println("Определитель: ${s.determinant()}\n")
    s.inverse().show("Обратная")
    (s * s.inverse()).show("S * S^-1 (должна быть единичная)")

    val rnd = SquareMatrix(3, 9)
    rnd.show("Случайная квадратная 3x3")
    println("Её определитель: ${rnd.determinant()}\n")

    try {
        Matrix(-2, 3)
    } catch (e: IllegalArgumentException) {
        println("Ошибка: ${e.message}")
    }
    try {
        Matrix(2, 3) * Matrix(2, 3)
    } catch (e: IllegalArgumentException) {
        println("Ошибка умножения: ${e.message}")
    }
    try {
        SquareMatrix(arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(2.0, 4.0))).inverse()
    } catch (e: ArithmeticException) {
        println("Ошибка обращения: ${e.message}")
    }
}