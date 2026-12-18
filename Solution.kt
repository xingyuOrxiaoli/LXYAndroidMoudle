import java.util.LinkedList
import kotlin.math.max

class Solution {
    fun colorGrid(n: Int, m: Int, sources: Array<IntArray>): Array<IntArray> {
        val graph = Array(n) { IntArray(m) }
        val queue = LinkedList<IntArray>()
        val visited = Array(n) { BooleanArray(m) }
        val level = Array(n) { IntArray(m) }
        for (source in sources) {
            graph[source[0]][source[1]] = source[2]
            queue.offer(intArrayOf(source[0], source[1], 1))
            visited[source[0]][source[1]] = true
        }
        val dx = intArrayOf(0, 0, 1, -1)
        val dy = intArrayOf(1, -1, 0, 0)
        while (queue.isNotEmpty()) {
            val pos = queue.pop()
            for (k in 0 until 4) {
                val x = pos[0] + dx[k]
                val y = pos[1] + dy[k]
                if (x >= 0 && x < n && y >= 0 && y < m) {
                    if (!visited[x][y]) {
                        queue.offer(intArrayOf(x, y, pos[2] + 1))
                        graph[x][y] = graph[pos[0]][pos[1]]
                        level[x][y] = pos[2] + 1
                    } else if (level[x][y] == pos[2] + 1) {
                        graph[x][y] = max(graph[x][y], graph[pos[0]][pos[1]])
                    }
                    visited[x][y] = true
                }
            }
        }
        return graph
    }
}