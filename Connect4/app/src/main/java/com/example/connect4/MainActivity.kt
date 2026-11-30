package com.example.connect4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.connect4.ui.theme.Connect4Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Connect4Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

val map = mutableStateListOf(
    mutableStateListOf(0, 0, 0, 0, 0, 0, 0),
    mutableStateListOf(0, 0, 0, 0, 0, 0, 0),
    mutableStateListOf(0, 0, 0, 0, 0, 0, 0),
    mutableStateListOf(0, 0, 0, 0, 0, 0, 0),
    mutableStateListOf(0, 0, 0, 0, 0, 0, 0),
    mutableStateListOf(0, 0, 0, 0, 0, 0, 0)
)

var currentPlayer by mutableStateOf(1)
var gameOver by mutableStateOf(false)
var winner by mutableStateOf(0)

var twoPlayers by mutableStateOf(false)

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    val map = remember {
        map
    }

    var showMenu by remember { mutableStateOf(true) }

    val emptyTile = painterResource(R.drawable.empty_tile)
    val redTile = painterResource(R.drawable.red_tile)
    val yellowTile = painterResource(R.drawable.yellow_tile)

    // Automatically trigger AI move when it's Player 2's turn
    LaunchedEffect(currentPlayer, gameOver, twoPlayers) {
        if (!twoPlayers && !gameOver && currentPlayer == 2) {
            val aiCol = findBestAICol(2)
            if (aiCol != -1) {
                start(aiCol)
            }
        }
    }

    if (showMenu) {
        MainMenu(
            onPlayAI = {
                restart()
                twoPlayers = false
                showMenu = false
            },
            onPlayTwoPlayers = {
                restart()
                twoPlayers = true
                showMenu = false
            }
        )
    } else {

        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text("Connect 4")

                Spacer(modifier = Modifier.height(8.dp))

                // Game Status / Winner Text Message
                val statusText = when {
                    gameOver && winner == 1 -> "Red Wins! 🎉"
                    gameOver && winner == 2 -> "Yellow Wins! 🎉"
                    gameOver -> "Draw!"
                    currentPlayer == 1 -> "Red's Turn"
                    twoPlayers -> "Yellow's Turn"
                    else -> "Yellow's Turn (AI Thinking...)"
                }

                Text(
                    text = statusText,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    val tileSize = maxWidth / 7

                    Column {
                        for (a in 0 until map.size) {
                            Row {
                                for (b in 0 until map[a].size) {
                                    val tileImage = when (map[a][b]) {
                                        1 -> redTile
                                        2 -> yellowTile
                                        else -> emptyTile
                                    }
                                    Image(
                                        tileImage,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(tileSize)
                                            .clickable {
                                                if (!gameOver && (currentPlayer == 1 || twoPlayers)) {
                                                    start(b)
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        restart()
                    }
                ) {
                    Text("Restart")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        restart()
                        showMenu = true
                    }
                ) {
                    Text("Main Menu")
                }
            }
        }
    }
}

fun start(col: Int) {
    fun winningConditions() {
        // Rows
        for (a in 0..5) {
            for (b in 0..3) {
                if (map[a][b] == map[a][b + 1] && map[a][b] == map[a][b + 2] && map[a][b] == map[a][b + 3] && map[a][b] != 0) {
                    gameOver = true
                    winner = currentPlayer
                    return
                }
            }
        }

        // Columns
        for (a in 0..2) {
            for (b in 0..6) {
                if (map[a][b] == map[a + 1][b] && map[a][b] == map[a + 2][b] && map[a][b] == map[a + 3][b] && map[a][b] != 0) {
                    gameOver = true
                    winner = currentPlayer
                    return
                }
            }
        }

        // Top Diagonal
        for (a in 0..2) {
            for (b in 0..3) {
                if (map[a][b] == map[a + 1][b + 1] && map[a][b] == map[a + 2][b + 2] && map[a][b] == map[a + 3][b + 3] && map[a][b] != 0) {
                    gameOver = true
                    winner = currentPlayer
                    return
                }
            }
        }

        // Bottom Diagonal
        for (a in 5 downTo 3) {
            for (b in 0..3) {
                if (map[a][b] == map[a - 1][b + 1] && map[a][b] == map[a - 2][b + 2] && map[a][b] == map[a - 3][b + 3] && map[a][b] != 0) {
                    gameOver = true
                    winner = currentPlayer
                    return
                }
            }
        }
    }

    fun updateMap(col: Int) {
        if (col >= 7 || map[0][col] != 0) {
            println("Illegal move")
            return
        }

        for (a in 5 downTo 0) {
            if (map[a][col] == 0) {
                map[a][col] = currentPlayer
                break
            }
        }

        winningConditions()

        if (!gameOver) {
            currentPlayer = if (currentPlayer == 1) 2 else 1
        }
    }

    updateMap(col)
}

fun restart() {
    for (a in 0 until map.size) {
        for (b in 0 until map[a].size) {
            map[a][b] = 0
        }
    }

    gameOver = false
    winner = 0
    currentPlayer = 1
}

// AI
fun getValidMoves(): List<Int> {
    val validMoves = mutableListOf<Int>()
    for (col in 0..6) {
        if (map[0][col] == 0) {
            validMoves.add(col)
        }
    }
    return validMoves
}

fun simulateDrop(board: SnapshotStateList<SnapshotStateList<Int>>, col: Int, player: Int) {
    for (row in 5 downTo 0) {
        if (board[row][col] == 0) {
            board[row][col] = player
            break
        }
    }
}

fun checkWinnerForAI(board: SnapshotStateList<SnapshotStateList<Int>>): Int {
    for (a in 0..5) {
        for (b in 0..3) {
            if (board[a][b] != 0 && board[a][b] == board[a][b + 1] && board[a][b] == board[a][b + 2] && board[a][b] == board[a][b + 3]) {
                return board[a][b]
            }
        }
    }
    for (a in 0..2) {
        for (b in 0..6) {
            if (board[a][b] != 0 && board[a][b] == board[a + 1][b] && board[a][b] == board[a + 2][b] && board[a][b] == board[a + 3][b]) {
                return board[a][b]
            }
        }
    }
    for (a in 0..2) {
        for (b in 0..3) {
            if (board[a][b] != 0 && board[a][b] == board[a + 1][b + 1] && board[a][b] == board[a + 2][b + 2] && board[a][b] == board[a + 3][b + 3]) {
                return board[a][b]
            }
        }
    }
    for (a in 5 downTo 3) {
        for (b in 0..3) {
            if (board[a][b] != 0 && board[a][b] == board[a - 1][b + 1] && board[a][b] == board[a - 2][b + 2] && board[a][b] == board[a - 3][b + 3]) {
                return board[a][b]
            }
        }
    }
    return 0
}

fun evaluateWindow(window: List<Int>, player: Int): Int {
    var score = 0
    val opponent = if (player == 1) 2 else 1

    val playerCount = window.count { it == player }
    val emptyCount = window.count { it == 0 }
    val opponentCount = window.count { it == opponent }

    if (playerCount == 4) {
        score += 100
    } else if (playerCount == 3 && emptyCount == 1) {
        score += 5
    } else if (playerCount == 2 && emptyCount == 2) {
        score += 2
    }

    if (opponentCount == 3 && emptyCount == 1) {
        score -= 80
    }

    return score
}

fun scoreBoard(board: SnapshotStateList<SnapshotStateList<Int>>, player: Int): Int {
    var score = 0

    val centerCount = board.map { it[3] }.count { it == player }
    score += centerCount * 3

    // Rows
    for (r in 0..5) {
        val row = board[r]
        for (c in 0..3) {
            score += evaluateWindow(row.subList(c, c + 4), player)
        }
    }

    // Columns
    for (c in 0..6) {
        val col = board.map { it[c] }
        for (r in 0..2) {
            score += evaluateWindow(col.subList(r, r + 4), player)
        }
    }

    // Diagonals (+ slope)
    for (r in 0..2) {
        for (c in 0..3) {
            val window = listOf(board[r][c], board[r + 1][c + 1], board[r + 2][c + 2], board[r + 3][c + 3])
            score += evaluateWindow(window, player)
        }
    }

    // Diagonals (- slope)
    for (r in 3..5) {
        for (c in 0..3) {
            val window = listOf(board[r][c], board[r - 1][c + 1], board[r - 2][c + 2], board[r - 3][c + 3])
            score += evaluateWindow(window, player)
        }
    }

    return score
}

fun copyBoard(board: SnapshotStateList<SnapshotStateList<Int>>): SnapshotStateList<SnapshotStateList<Int>> {
    val newBoard = mutableStateListOf<SnapshotStateList<Int>>()
    for (row in board) {
        newBoard.add(mutableStateListOf(*row.toTypedArray()))
    }
    return newBoard
}

fun minimax(
    board: SnapshotStateList<SnapshotStateList<Int>>,
    depth: Int,
    alpha: Int,
    beta: Int,
    maximizingPlayer: Boolean,
    aiPlayer: Int
): Pair<Int, Int> {
    val validMoves = getValidMoves()
    val winnerFound = checkWinnerForAI(board)

    if (winnerFound != 0) {
        return if (winnerFound == aiPlayer) Pair(-1, 100000 + depth) else Pair(-1, -100000 - depth)
    }
    if (validMoves.isEmpty() || depth == 0) {
        return Pair(-1, scoreBoard(board, aiPlayer))
    }

    val orderedMoves = validMoves.sortedBy { kotlin.math.abs(it - 3) }
    var bestCol = orderedMoves.firstOrNull() ?: 0

    if (maximizingPlayer) {
        var maxEval = Int.MIN_VALUE
        var currentAlpha = alpha
        for (col in orderedMoves) {
            val boardCopy = copyBoard(board)
            simulateDrop(boardCopy, col, aiPlayer)
            val eval = minimax(boardCopy, depth - 1, currentAlpha, beta, false, aiPlayer).second
            if (eval > maxEval) {
                maxEval = eval
                bestCol = col
            }
            currentAlpha = maxOf(currentAlpha, eval)
            if (beta <= currentAlpha) break
        }
        return Pair(bestCol, maxEval)
    } else {
        var minEval = Int.MAX_VALUE
        var currentBeta = beta
        val humanPlayer = if (aiPlayer == 1) 2 else 1
        for (col in orderedMoves) {
            val boardCopy = copyBoard(board)
            simulateDrop(boardCopy, col, humanPlayer)
            val eval = minimax(boardCopy, depth - 1, alpha, currentBeta, true, aiPlayer).second
            if (eval < minEval) {
                minEval = eval
                bestCol = col
            }
            currentBeta = minOf(currentBeta, eval)
            if (currentBeta <= alpha) break
        }
        return Pair(bestCol, minEval)
    }
}

fun findBestAICol(aiPlayer: Int): Int {
    val result = minimax(map, depth = 4, alpha = Int.MIN_VALUE, beta = Int.MAX_VALUE, maximizingPlayer = true, aiPlayer = aiPlayer)
    return result.first
}

@Composable
fun MainMenu(
    onPlayAI: () -> Unit,
    onPlayTwoPlayers: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "CONNECT 4",
            fontSize = 38.sp,
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onPlayAI,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Player vs AI")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onPlayTwoPlayers,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("2 Players")
        }
    }
}