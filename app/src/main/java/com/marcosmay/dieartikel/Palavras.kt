package com.marcosmay.dieartikel

// O "molde" de cada palavra: todo item do banco tem essas 4 informações
data class Palavra(
    val alemao: String,
    val artigo: String,
    val traducao: String,
    val categoria: String
)

// O banco de palavras (por enquanto pequeno, para testar)
val listaDePalavras = listOf(
    Palavra("Auto", "das", "o carro", "transporte"),
    Palavra("Zug", "der", "o trem", "transporte"),
    Palavra("Haus", "das", "a casa", "casa"),
    Palavra("Tür", "die", "a porta", "casa"),
    Palavra("Tisch", "der", "a mesa", "casa"),
    Palavra("Brot", "das", "o pão", "comida"),
    Palavra("Milch", "die", "o leite", "comida"),
    Palavra("Apfel", "der", "a maçã", "comida"),
    Palavra("Hund", "der", "o cachorro", "animais"),
    Palavra("Katze", "die", "o gato", "animais"),
    Palavra("Kind", "das", "a criança", "pessoas"),
    Palavra("Mädchen", "das", "a menina", "pessoas"),
    Palavra("Sonne", "die", "o sol", "natureza"),
    Palavra("Mond", "der", "a lua", "natureza"),
    Palavra("Zeitung", "die", "o jornal", "objetos")
)