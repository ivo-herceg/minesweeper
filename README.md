# Minesweeper

A desktop Minesweeper written in Java 17 and JavaFX, with the look of the classic game.

![A game in progress](doc/screenshots/playing.png) ![A lost game, with the mines revealed](doc/screenshots/lost.png)

## Features

- Three classic boards (9×9, 16×16, 16×30) and custom ones up to 24×30
- The first cell you open is always safe
- Opening a number that already has all its flags opens the cells around it
- Timer and mine counter
- Save a game and resume it later
- Italian and English, switchable while playing

## Getting started

You only need a JDK, version 17 or later. Maven is downloaded by the wrapper.

```sh
git clone https://github.com/ivo-herceg/minesweeper.git
cd minesweeper
./mvnw package
java -jar FrontEnd/target/minesweeper.jar
```

On Windows use `.\mvnw.cmd` instead of `./mvnw`.

The jar includes the JavaFX libraries of the system it is built on, so build it on the system where you want to play.

## Controls

| Action                         | Mouse                  |
|--------------------------------|------------------------|
| Open a cell                    | Left click             |
| Place or remove a flag         | Right click            |
| Open the cells around a number | Left click on a number |
| New game                       | Click on the face      |

Saving, preferences and the rules of the game are in the menus.

Preferences and saved games are kept in the `MineSweeper` folder inside your home folder.

## How it is made

The project follows the Model-View-Controller pattern and is split into two Maven modules:

| Module     | Content |
|------------|---------|
| `Backend`  | Rules of the game (`model`), saved games and preferences (`storage`) and the `controller`. It does not depend on JavaFX, so it is tested without opening a window. |
| `FrontEnd` | The JavaFX interface. `MainWindow` implements `GameView`, the interface through which the controller updates the screen. |

All the graphics are vectors drawn in [`Icons`](FrontEnd/src/main/java/ch/supsi/minesweeper/view/Icons.java) and styled in [`style.css`](FrontEnd/src/main/resources/style.css): there are no image files.

Run the tests with `./mvnw test`.

## Authors

Andre Peiti Ocampo, Christian Riggi and Ivo Herceg.

Created for the Software Engineering I course (2024/2025) at [SUPSI](https://www.supsi.ch), and later reworked.
