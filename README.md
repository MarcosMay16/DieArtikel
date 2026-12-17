<p align="center">
  <img src="screenshots/icone.png" width="128" alt="DieArtikel icon">
</p>

<h1 align="center">DieArtikel</h1>

<p align="center">
  An Android app to practice German articles (<b>der</b>, <b>die</b>, <b>das</b>) together with Dieter, the dachshund.
  <br>
  <a href="#versão-em-português">Versão em português abaixo</a>
</p>

---

## About

In German, every noun has a grammatical gender, and you have to learn its article together with the word: **der** Tisch, **die** Tür, **das** Auto. The gender often has nothing to do with Portuguese or English (*die Sonne* is "o sol", *der Apfel* is "a maçã"), so the only way to learn it is practice.

I live in Germany and I'm learning German, so I built DieArtikel to solve my own problem. My wife and I use it to study. Each session shows a noun, you pick der, die or das, and the app tells you right away whether you got it, with the correct article and the translation.

## Screenshots

| Splash | Home | Quiz | Result |
|:---:|:---:|:---:|:---:|
| <img src="screenshots/abertura.png" width="200"> | <img src="screenshots/inicio.png" width="200"> | <img src="screenshots/quiz.png" width="200"> | <img src="screenshots/resultado.png" width="200"> |

## Features

- **1,036 everyday nouns** in 15 categories (home, food, work, city, transport, nature and more), each with its article and a Portuguese translation
- **Choose categories** (or all of them) and a **session size** of 10 to 50 words; sizes a selection can't fill are disabled
- **Smart word draw**: every session is different, and words you get wrong come back more often until you learn them
- **Progress saved on the device**, so the app remembers your difficult words after it is closed
- **Instant feedback**: the correct button turns green, a wrong choice turns red, and the word shows its article
- **Translation on demand**: hidden behind an arrow, so you can check the meaning before or after answering
- **Result screen** with a percentage ring and a motivating message
- **Dieter, the mascot**: waves on the home screen and reacts to your score (celebrates, smiles or says "oops")
- Custom app icon, splash screen and a blue and yellow visual identity

## Tech stack

- **Kotlin**
- **Jetpack Compose** with Material 3
- Compose state (`remember`, `mutableStateOf`) and simple screen navigation with an `enum`
- **Canvas** drawing (progress ring) and **Compose animations** (`rememberInfiniteTransition`, `Animatable`)
- **SharedPreferences** for saving learning progress
- Word bank as a **JSON file in `assets`**, parsed with `org.json`
- **Vector drawables** for the mascot and the logo, and a custom font (Plus Jakarta Sans)

## How the smart draw works

Each word has a weight from 1 to 7, stored on the device. A wrong answer adds 2, a right answer removes 1 (never below 1). When a session starts, every word gets a random "ticket" biased by its weight (`random ^ (1 / weight)`), and the words with the highest tickets are picked, then shuffled. Difficult words show up much more often, but every word still has a chance to appear.

## Project structure

```
app/src/main/
├── assets/palavras.json        # word bank: noun, article, translation, category
├── java/com/marcosmay/dieartikel/
│   ├── MainActivity.kt         # app entry, screen navigation and quiz screen
│   ├── TelaAbertura.kt         # splash screen with the animated logo
│   ├── TelaInicial.kt          # home: categories and session size
│   ├── TelaFinal.kt            # result: percentage ring and Dieter's reaction
│   ├── Palavras.kt             # Palavra data class and JSON loading
│   ├── Progresso.kt            # weights, saving progress and the smart draw
│   └── Cores.kt                # color palette
└── res/
    ├── drawable/               # Dieter's expressions and the logo
    └── font/                   # Plus Jakarta Sans
```

## How to run

1. Clone the repository: `git clone https://github.com/MarcosMay16/DieArtikel.git`
2. Open the folder in **Android Studio**
3. Wait for Gradle to sync, then click **Run** on an emulator or Android device (Android 8.0 or newer)

## Roadmap

- [ ] More translation languages (English, Spanish, Ukrainian, Turkish, Arabic)
- [ ] Hints with article rules (for example, nouns ending in *-ung* are always **die**)
- [ ] Practice plural forms
- [ ] Pronunciation with text-to-speech
- [ ] Publish on Google Play

## Credits

- Articles were cross-checked against noun data derived from Wiktionary (CC BY-SA)
- Font: [Plus Jakarta Sans](https://github.com/tokotype/PlusJakartaSans), SIL Open Font License
- Dieter, the icon and the visual design were created for this project

## Author

**Marcos Vinicius Dos Santos May**, Software Engineering student, based in Germany.

- GitHub: [@MarcosMay16](https://github.com/MarcosMay16)
- LinkedIn: [marcos-may-5aa260320](https://www.linkedin.com/in/marcos-may-5aa260320)

---

## Versão em português

**DieArtikel** é um app Android para treinar os artigos do alemão (**der**, **die**, **das**) com o Dieter, um salsichinha.

Em alemão, cada substantivo tem um gênero, e o artigo precisa ser aprendido junto com a palavra. Muitas vezes o gênero não tem nada a ver com o português: *die Sonne* é "o sol", *der Apfel* é "a maçã". Eu moro na Alemanha e estou aprendendo alemão, então criei o DieArtikel para resolver um problema meu. Eu e minha esposa usamos o app para estudar.

**Funcionalidades**

- 1.036 substantivos do dia a dia, em 15 categorias, com artigo e tradução em português
- Escolha de categorias e de sessões de 10 a 50 palavras
- Sorteio inteligente: as palavras que você erra aparecem mais vezes, até você aprender
- Progresso salvo no celular
- Resposta na hora, em verde ou vermelho, e tradução escondida numa seta
- Tela de resultado com porcentagem, mensagem motivadora e o Dieter reagindo à sua nota
- Ícone próprio, tela de abertura e identidade visual em azul e amarelo

**Tecnologias:** Kotlin, Jetpack Compose (Material 3), animações e Canvas do Compose, SharedPreferences, JSON na pasta `assets` e vector drawables.

**Como rodar:** clone o repositório, abra no Android Studio e clique em **Run** num emulador ou celular Android (8.0 ou mais novo).
