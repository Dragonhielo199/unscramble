# El Ahorcado

![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![License](https://img.shields.io/badge/Licencia-Apache%202.0-blue)

## Descripción

**El Ahorcado** es una aplicación para Android desarrollada en Kotlin y Jetpack Compose. El objetivo del juego es descubrir palabras letra a letra antes de agotar los intentos y conseguir la mayor puntuación posible.

El proyecto se ha desarrollado para el módulo de **Programación Multimedia y Dispositivos Móviles (PMDM)** del ciclo de Desarrollo de Aplicaciones Multiplataforma (DAM), tomando como punto de partida el proyecto Unscramble de Android Basics with Compose.

## Características principales

- Partidas personalizadas con nombre de jugador, categoría y dificultad.
- Tres categorías: animales, informática y deportes, con 20 palabras cada una.
- Selección aleatoria de palabras sin repetirlas durante una misma partida.
- Tres niveles de dificultad.
- Sistema de puntuación basado en los intentos restantes.
- Control de letras utilizadas.
- Pistas opcionales.
- Indicador de intentos restantes.
- Partidas de 5 o 10 palabras.
- Confirmación antes de abandonar una partida.
- Resumen final de palabras acertadas y falladas.
- Opción de compartir la puntuación.
- Tema claro y oscuro.
- Opción de mostrar u ocultar la categoría.
- Interfaz disponible en español e inglés.

## Cómo jugar

1. Introduce tu nombre en la pantalla de inicio.
2. Selecciona una categoría y un nivel de dificultad.
3. Pulsa **Jugar** para comenzar la partida.
4. Introduce una letra y pulsa **Probar letra**.
5. Si la letra es correcta, se revelan todas sus apariciones en la palabra. Si es incorrecta, pierdes un intento.
6. Las letras repetidas se marcan como error sin consumir otro intento.
7. Si las pistas están activadas, puedes revelar una letra a cambio de un intento.
8. Pulsa **Continuar** al terminar cada palabra.
9. Al finalizar la partida, consulta tu puntuación y el historial de palabras, comparte el resultado o vuelve a jugar.

### Dificultades

| Dificultad | Intentos por palabra |
| :--- | :---: |
| Fácil | 8 |
| Normal | 6 |
| Difícil | 4 |

### Categorías

| Categoría | Número de palabras |
| :--- | :---: |
| Animales | 20 |
| Informática | 20 |
| Deportes | 20 |
| **Total** | **60** |

### Sistema de puntuación

Cada palabra acertada concede 20 puntos más 5 puntos por cada intento restante. Las palabras falladas no suman puntos.

```
Puntos por palabra = 20 + (5 × intentos restantes)
```

Por ejemplo, acertar una palabra con 4 intentos restantes proporciona 40 puntos. Si se agotan los intentos, la palabra se considera fallada.

## Ajustes

La aplicación permite personalizar diferentes aspectos de la partida desde la pantalla de ajustes.

| Ajuste | Opciones | Valor inicial |
| :--- | :--- | :--- |
| Tema | Claro / Oscuro | Claro |
| Palabras por partida | 5 / 10 | 10 |
| Pistas | Activadas / Desactivadas | Activadas |
| Mostrar categoría | Sí / No | Sí |

El número de palabras se aplica al iniciar una nueva partida. El tema, las pistas y la visibilidad de la categoría pueden modificarse desde Ajustes.

Los datos se mantienen en memoria y no se guardan de forma permanente al cerrar la aplicación.

## Pantallas

La aplicación está formada por cuatro pantallas principales.

| Pantalla | Función |
| :--- | :--- |
| Inicio (`HomeScreen`) | Configurar el jugador, la categoría y la dificultad. |
| Juego (`GameScreen`) | Probar letras, consultar los intentos y avanzar entre palabras. |
| Resultado (`ResultScreen`) | Mostrar la puntuación, consultar el historial y compartir el resultado. |
| Ajustes (`SettingsScreen`) | Personalizar el tema y las opciones de la partida. |

La aplicación utiliza una barra de navegación inferior con dos secciones: **Jugar** y **Ajustes**.

## Tecnologías utilizadas

- **Kotlin 2.1.0:** lenguaje de programación.
- **Jetpack Compose:** desarrollo de interfaces declarativas.
- **Material 3:** componentes y diseño de la interfaz.
- **Navigation Compose 2.7.4:** navegación entre pantallas y paso de argumentos.
- **ViewModel:** gestión de la lógica y del estado de la aplicación.
- **StateFlow:** gestión reactiva del estado.
- **Gradle 8.12:** sistema de compilación.
- **Android Gradle Plugin 8.8.0:** configuración del proyecto Android.
- **Android Studio:** entorno de desarrollo.

## Arquitectura

El proyecto sigue una arquitectura dividida en tres capas: datos, ViewModel e interfaz de usuario.

### Datos (Data)

Contiene los modelos, las constantes del juego y los conjuntos de palabras de cada categoría.

Las palabras se almacenan mediante conjuntos `Set<String>` definidos en archivos Kotlin independientes.

### ViewModel

Contiene la lógica de la partida y los ajustes de la aplicación.

- `GameViewModel`: gestiona las palabras, los intentos, las letras utilizadas, las pistas, la puntuación y el historial de la partida.
- `SettingsViewModel`: gestiona las preferencias del usuario.
- `GameUiState`: representa el estado actual de la partida.
- `SettingsUiState`: representa el estado de los ajustes.

Los ViewModels exponen el estado mediante `StateFlow`, permitiendo que la interfaz se actualice cuando se producen cambios.

### Interfaz de usuario (UI)

Contiene las pantallas, los componentes de Jetpack Compose, el tema y la navegación.

Las pantallas de Juego y Resultado comparten el mismo `GameViewModel`, lo que permite acceder al historial y al estado de la partida.

## Estructura del proyecto

```text
app/src/main/java/com/dam/ahorcado/
├── MainActivity.kt
├── data/
│   ├── GameConstants.kt
│   ├── model/
│   │   ├── Category.kt
│   │   ├── Difficulty.kt
│   │   └── WordResult.kt
│   └── words/
│       ├── AnimalWords.kt
│       ├── ComputerWords.kt
│       └── SportsWords.kt
├── ui/
│   ├── navigation/
│   │   ├── AppNavHost.kt
│   │   └── AppRoutes.kt
│   ├── screens/
│   │   ├── HomeScreen.kt
│   │   ├── GameScreen.kt
│   │   ├── ResultScreen.kt
│   │   └── SettingsScreens.kt
│   └── theme/
│       ├── Color.kt
│       ├── Shape.kt
│       ├── Theme.kt
│       └── Type.kt
└── viewmodel/
    ├── GameUiState.kt
    ├── GameViewModel.kt
    ├── SettingsUiState.kt
    └── SettingsViewModel.kt
```

Los recursos gráficos y los textos de la interfaz se encuentran en `app/src/main/res/`.

## Instalación y ejecución

### Requisitos previos

Para ejecutar correctamente el proyecto es necesario disponer de:

- Android Studio compatible con Android Gradle Plugin 8.8.0.
- JDK 17.
- Android SDK 35.
- Un emulador o dispositivo físico con Android 7.0 (API 24) o superior.
- Conexión a Internet para descargar las dependencias durante la primera sincronización.

### Instrucciones de ejecución

1. Clonar el repositorio mediante Git o descargar el código fuente desde GitHub.

   ```bash
   git clone https://github.com/Dragonhielo199/unscramble.git
   ```

2. Abrir Android Studio.

3. Seleccionar la opción **Open**.

4. Seleccionar la carpeta `unscramble` que contiene el archivo `settings.gradle.kts`.

5. Esperar a que termine la sincronización de Gradle e instalar los componentes del SDK que sean necesarios.

6. Crear o seleccionar un emulador desde **Device Manager**. También es posible conectar un dispositivo Android físico con la depuración USB activada.

7. Seleccionar la configuración de ejecución `app`.

8. Pulsar el botón **Run** (▶) para compilar e iniciar la aplicación.

## Créditos

Proyecto académico desarrollado para el módulo de Programación Multimedia y Dispositivos Móviles del ciclo de Desarrollo de Aplicaciones Multiplataforma.

**Desarrollador:** [Dragonhielo199](https://github.com/Dragonhielo199).

El proyecto toma como base la práctica Unscramble del curso Android Basics with Compose, con código original de The Android Open Source Project.

## Licencia

Este proyecto conserva la licencia [Apache 2.0](LICENSE) del proyecto original.
