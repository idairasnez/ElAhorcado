# El Ahorcado (Jetpack Compose)

Proyecto del 1.º trimestre de **Programación Multimedia y Dispositivos Móviles** (2.º DAM).
Es el juego del ahorcado para Android, hecho con **Kotlin** y **Jetpack Compose** (Material 3).

El jugador escribe su nombre y elige una categoría y una dificultad. Después adivina las palabras letra a letra antes de quedarse sin intentos. Al final ve su puntuación y un resumen de las palabras jugadas, y puede compartir el resultado.

## Requisitos
- Android Studio (versión reciente) con JDK incluido.
- Un emulador o un móvil con Android 7.0 (API 24) o superior.

## Cómo ejecutarlo
1. Clona el repositorio:
   ```
   git clone <URL de este repositorio>
   ```
2. En Android Studio: **File › Open** y elige la carpeta del proyecto.
3. Espera a que termine la sincronización de Gradle (o pulsa **Sync Now**).
4. Elige un emulador o un móvil conectado en la barra superior y pulsa **Run ▶** (configuración `app`).

## Funcionalidades
- **Inicio:** nombre del jugador (validación de campo vacío), categoría con RadioButton (Animales, Informática, Deportes) y dificultad con un desplegable (Fácil 8, Normal 6 o Difícil 4 intentos).
- **Juego:** palabra oculta, campo para probar letras (se marca el error si la letra se repite), letras usadas, dibujo del ahorcado según los fallos, barra de intentos restantes, pistas y botón Abandonar con diálogo de confirmación.
- **Resultado:** puntuación final, lista de las palabras jugadas (acertadas o falladas) y botón para compartir con un Intent implícito (`ACTION_SEND`).
- **Ajustes:** tema oscuro (se aplica en el momento), palabras por partida (5 o 10), permitir pistas y mostrar la categoría durante la partida.
- Funciona en vertical y en horizontal sin perder la partida, y está en **español e inglés** (según el idioma del dispositivo).

## Puntuación
Cada palabra adivinada suma `SCORE_INCREASE` (20) puntos más 5 por cada intento que sobre. Una palabra perdida no suma nada.

## Arquitectura (UI · ViewModel · Datos)
```
com.dam.ahorcado
├── data/model        Category, Difficulty, PlayedWord
├── data/words        AnimalWords.kt, ComputerWords.kt, SportWords.kt (un Set<String> por categoría)
├── data              GameConstants.kt
├── ui/navigation     AhorcadoScreen (rutas), AppNavHost (Scaffold + NavigationBar + NavHost)
├── ui/screens        HomeScreen, GameScreen, ResultScreen, SettingsScreen
├── ui/theme          Color, Type, Shape, Theme
└── viewmodel         GameViewModel + GameUiState, SettingsViewModel + SettingsUiState
```
- Las pantallas solo acceden a los datos a través de los ViewModel. Cada ViewModel expone un `StateFlow<UiState>` inmutable.
- `GameViewModel` se crea a nivel del NavHost y lo comparten Juego y Resultado.
- Las rutas con argumentos son `juego/{jugador}/{categoria}/{dificultad}` y `resultado/{jugador}/{puntuacion}`.
- Los datos se guardan en memoria y se pierden al cerrar la app, que es lo que pide el enunciado.

## Créditos
- Fuente **Special Elite** (Google Fonts, licencia Apache 2.0).
- Iconos de la barra inferior basados en Material Icons (licencia Apache 2.0).
