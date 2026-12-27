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

| Splash | Home | Quiz |
|:---:|:---:|:---:|
| <img src="screenshots/abertura.png" width="220"> | <img src="screenshots/inicio.png" width="220"> | <img src="screenshots/quiz.png" width="220"> |
| **Result** | **Search** | **Dieter's guess** |
| <img src="screenshots/resultado.png" width="220"> | <img src="screenshots/pesquisa.png" width="220"> | <img src="screenshots/palpite.png" width="220"> |

## Features

- **1,036 everyday nouns** in 15 categories (home, food, work, city, transport, nature and more), each with its article and a Portuguese translation
- **Choose categories** (or all of them) and a **session size** of 10 to 50 words; sizes a selection can't fill are disabled
- **Smart word draw**: every session is different, and words you get wrong come back more often until you learn them
- **Progress saved on the device**, so the app remembers your difficult words after it is closed
- **Instant feedback**: the correct button turns green, a wrong choice turns red, and the word shows its article
- **Translation on demand**: hidden behind an arrow, so you can check the meaning before or after answering
- **Result screen** with a percentage ring and a motivating message
- **Word search**: look up any word in German or Portuguese and see its article, translation and plural right away. It ignores accents and capital letters and accepts *ae, oe, ue* for *ä, ö, ü*
- **Dieter's guess**: for words that are not in the app, it works out the probable article from compound nouns (*Autobahnbrücke* ends in *Brücke*, so **die**) or from typical endings (*-ung*, *-chen*, *-ismus*...), and explains why
- **Plural forms** for 994 of the nouns (the others have no plural)
- **Pronunciation**: hear the article and the word in German, offline, with Android's text-to-speech
- **Long words adapt**: the font size adjusts so words like *Vorstellungsgespräch* always fit
- **Dieter, the mascot**: waves on the home screen and reacts to your score (celebrates, smiles or says "oops")
- Custom app icon, splash screen and a blue and yellow visual identity

## Tech stack

- **Kotlin**
- **Jetpack Compose** with Material 3
- Compose state (`remember`, `mutableStateOf`) and simple screen navigation with an `enum`
- **Canvas** drawing (progress ring) and **Compose animations** (`rememberInfiniteTransition`, `Animatable`)
- **LazyColumn** for the search results and `BoxWithConstraints` to fit long words
- **TextToSpeech** for German pronunciation, released with `DisposableEffect`
- Text normalization with `java.text.Normalizer` for accent-insensitive search
- **SharedPreferences** for saving learning progress
- Word bank as a **JSON file in `assets`**, parsed with `org.json`
- **Vector drawables** for the mascot and the logo, and a custom font (Plus Jakarta Sans)

## How the smart draw works

Each word has a weight from 1 to 7, stored on the device. A wrong answer adds 2, a right answer removes 1 (never below 1). When a session starts, every word gets a random "ticket" biased by its weight (`random ^ (1 / weight)`), and the words with the highest tickets are picked, then shuffled. Difficult words show up much more often, but every word still has a chance to appear.

## How Dieter's guess works

When a search finds no exact word, the app tries two things:

1. **Compound nouns.** In German, the article of a compound noun always comes from its last part. The app looks for the longest word it knows at the end of the search (at least 4 letters, with at least 3 letters left in front, to avoid false matches like *Armut* / *Mut*) and uses its article.
2. **Endings.** If no known word fits, it checks endings that almost always have the same article: *-ung, -heit, -keit, -schaft, -ion, -tät* → **die**; *-chen, -lein* → **das**; *-ling, -ismus* → **der**.

The app always says "probably" and shows the reason, because German has exceptions.

## Project structure

```
app/src/main/
├── assets/palavras.json        # word bank: noun, article, translation, plural, category
├── java/com/marcosmay/dieartikel/
│   ├── MainActivity.kt         # app entry, screen navigation and quiz screen
│   ├── TelaAbertura.kt         # splash screen with the animated logo
│   ├── TelaInicial.kt          # home: categories and session size
│   ├── TelaFinal.kt            # result: percentage ring and Dieter's reaction
│   ├── TelaPesquisa.kt         # search screen and Dieter's guess
│   ├── PalavraDoQuiz.kt        # quiz word that fits any length, plural and audio button
│   ├── Pronuncia.kt            # German text-to-speech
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

- [x] Word search
- [x] Pronunciation with text-to-speech
- [x] Plural forms
- [x] Article guess for compound nouns and typical endings
- [ ] More translation languages (English, Turkish, Arabic, Ukrainian, Russian, Polish, Romanian, Persian)
- [ ] Favorites and a "my difficult words" list
- [ ] Statistics and daily streak
- [ ] Practice German cases (nominative, accusative, dative)
- [ ] Publish on Google Play

## Credits

- Articles and plurals were cross-checked against noun data derived from Wiktionary (CC BY-SA)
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
- Pesquisa de qualquer palavra, em alemão ou português, com artigo, tradução e plural
- Palpite do Dieter: para palavras que não estão no app, ele descobre o artigo provável pelas palavras compostas ou pelas terminações, e explica o motivo
- Plural de 994 palavras e pronúncia em alemão (sem internet)
- Ícone próprio, tela de abertura e identidade visual em azul e amarelo

**Tecnologias:** Kotlin, Jetpack Compose (Material 3), animações e Canvas do Compose, LazyColumn, TextToSpeech, SharedPreferences, JSON na pasta `assets` e vector drawables.

**Como rodar:** clone o repositório, abra no Android Studio e clique em **Run** num emulador ou celular Android (8.0 ou mais novo).
