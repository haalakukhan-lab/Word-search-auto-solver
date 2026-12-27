package com.example.wordsearchsolver

 data class ParsedPuzzle(val grid: List<String>, val words: List<String>)

object PuzzleParser {
    private val common = setOf("BUFFALO", "CHEETAH", "COYOTE", "GIRAFFE", "HIPPO", "LION", "ORANGUTAN", "SNAKES", "TIGER", "ZEBRA", "BEAR", "WOLF", "MONKEY", "ELEPHANT")

    fun parse(ocr: String): ParsedPuzzle {
        val tokens = ocr.uppercase().split(Regex("[^A-Z]+" )).filter { it.length >= 3 }
        val words = tokens.filter { it in common }.distinct()
        // OCR line text can provide candidate grid rows, but this heuristic is intentionally conservative.
        val rows = ocr.uppercase().lines().map { it.filter { c -> c in 'A'..'Z' } }
            .filter { it.length in 6..15 && it.all { c -> c in 'A'..'Z' } }
        val grid = if (rows.size >= 5) rows else emptyList()
        return ParsedPuzzle(grid, words)
    }
}
