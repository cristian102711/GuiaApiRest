# Explicación de Componentes - Guía API REST

Este archivo explica el propósito y funcionamiento de cada uno de los componentes clave que hemos implementado en el proyecto de práctica. El objetivo es que comprendas el rol de cada pieza para que puedas aplicar estos conocimientos en tus propias aplicaciones.

---

### 1. `build.gradle.kts` (Archivo de Dependencias)

Este es el corazón de la configuración de tu proyecto. Aquí declaramos las "dependencias", que son bibliotecas de código de terceros que nos dan funcionalidades ya hechas.

- **Jetpack Compose y Material 3** (`activity-compose`, `material3`): Son las herramientas que usamos para construir la interfaz de usuario de forma moderna y declarativa con Kotlin. Permiten describir cómo se ve la UI y la biblioteca se encarga de dibujarla.
- **ViewModel** (`lifecycle-viewmodel-compose`): Es un componente de arquitectura que sobrevive a cambios de configuración (como rotar el teléfono) y mantiene los datos de la UI, separando la lógica de la presentación.
- **Retrofit y Gson Converter** (`retrofit`, `converter-gson`): **Retrofit** es el cliente HTTP que usamos para comunicarnos con la API REST. Facilita enormemente la tarea de hacer peticiones a un servidor. **Gson** es el conversor que Retrofit usa para transformar automáticamente las respuestas JSON de la API en objetos de Kotlin (`Post.kt`).
- **Corrutinas** (`kotlinx-coroutines-android`): Son la herramienta de Kotlin para manejar tareas asíncronas (como una llamada a la red) de una manera sencilla y legible, sin bloquear el hilo principal de la aplicación y evitando que la app se "congele".

---

### 2. `AndroidManifest.xml` (Manifiesto de la App)

Este archivo es la "cédula de identidad" de tu aplicación. Contiene información esencial sobre la app para el sistema operativo Android.

- **Permiso de Internet** (`<uses-permission android:name="android.permission.INTERNET" />`): Es fundamental. Le pedimos permiso al sistema operativo para que nuestra aplicación pueda acceder a Internet. Sin esto, Retrofit no podría hacer ninguna petición a la API y fallaría.

---

### 3. `data/model/Post.kt` (Clase de Datos)

Esta es una `data class` de Kotlin. Su único propósito es servir como un molde o modelo que representa la estructura de un "post" que recibimos de la API. Cada campo (`userId`, `id`, `title`, `body`) corresponde a una clave en el objeto JSON que la API nos devuelve. Gracias a esto, Gson sabe cómo convertir el JSON en un objeto `Post`.

---

### 4. `data/remote/ApiService.kt` (Interfaz de API)

Esta interfaz es donde definimos todos los "endpoints" (puntos de acceso) de la API con los que queremos interactuar. Es el contrato entre nuestra app y Retrofit.

- **`interface`**: No contiene código de implementación, solo definiciones.
- **`@GET("posts")`**: Es una anotación de Retrofit que indica que la función `getPosts()` realizará una petición HTTP GET al endpoint `posts` de la URL base que definimos en `RetrofitInstance`.
- **`suspend fun`**: La palabra `suspend` le dice a Kotlin que esta función es una corrutina. Puede ser pausada y reanudada sin bloquear el hilo, lo que es perfecto para operaciones de red que pueden tardar.

---

### 5. `data/remote/RetrofitInstance.kt` (Configuración de Retrofit)

Este es un objeto **Singleton**. Un singleton es un patrón de diseño que asegura que solo exista una única instancia de este objeto en toda la aplicación. Es ideal para componentes costosos de crear como la instancia de Retrofit.

- **`object`**: En Kotlin, `object` crea un singleton automáticamente.
- **`baseUrl(...)`**: Aquí definimos la URL base de la API. Todas las peticiones que definamos en `ApiService` partirán de esta URL.
- **`addConverterFactory(GsonConverterFactory.create())`**: Le decimos a Retrofit que use Gson para convertir el JSON de las respuestas en nuestros objetos de Kotlin (como `Post`).
- **`.create(ApiService::class.java)`**: Finalmente, Retrofit crea una implementación concreta de nuestra interfaz `ApiService` con toda la lógica necesaria para hacer las llamadas de red.

---

### 6. `repository/PostRepository.kt` (Repositorio)

El repositorio es un componente de arquitectura que actúa como intermediario entre la fuente de datos (en este caso, la API a través de Retrofit) y el resto de la app (el `ViewModel`).

- **Propósito**: Su objetivo es abstraer el origen de los datos. El `ViewModel` no sabe ni le importa si los datos vienen de una API, una base de datos local o un archivo. Solo le pide los datos al repositorio. Esto hace que la app sea más fácil de mantener y probar.

---

### 7. `viewmodel/PostViewModel.kt` (ViewModel)

El `ViewModel` es el cerebro que conecta la lógica de negocio con la interfaz de usuario.

- **`StateFlow`**: Es un flujo de datos que mantiene un estado. `_postList` es el flujo mutable (privado, solo el ViewModel puede cambiarlo) y `postList` es el flujo de solo lectura que se expone a la UI para que lo observe. Cuando el valor de `_postList` cambia, la UI que lo está observando se actualiza automáticamente.
- **`viewModelScope.launch`**: Es un ámbito de corrutinas ligado al ciclo de vida del ViewModel. Cuando el ViewModel se destruye (por ejemplo, cuando se cierra la pantalla), todas las corrutinas lanzadas en este `scope` se cancelan automáticamente para evitar fugas de memoria.
- **`fetchPosts()`**: Dentro de una corrutina, llamamos al repositorio para obtener los datos y actualizamos el `_postList.value`. El bloque `try-catch` es para manejar posibles errores de red.

---

### 8. `screens/PostScreen.kt` (Pantalla de Compose)

Este es un **Composable**, una función que define una parte de la interfaz de usuario.

- **`viewModel.postList.collectAsState().value`**: Esta línea es clave. `collectAsState()` convierte el `StateFlow` del ViewModel en un `State` de Compose. Cada vez que el `StateFlow` emite un nuevo valor (una nueva lista de posts), este `State` se actualiza, y Compose automáticamente "recompone" (redibuja) la UI que depende de él.
- **`LazyColumn`**: Es el equivalente a `RecyclerView` en Compose. Es una lista "perezosa" que solo crea y muestra los elementos que son visibles en la pantalla, lo que la hace muy eficiente para listas largas.

---

### 9. `MainActivity.kt` (Actividad Principal)

Es el punto de entrada de tu aplicación. Su responsabilidad principal es configurar el entorno de la UI.

- **`enableEdgeToEdge()`**: Una función moderna que permite que tu app se dibuje a pantalla completa, ocupando el espacio detrás de las barras de estado y navegación, para una apariencia más inmersiva.
- **`setContent { ... }`**: Es el puente entre el mundo de las Actividades y el de Jetpack Compose. Aquí le dices a la actividad que su contenido será una interfaz de Compose.
- **`PostScreen(viewModel = postViewModel)`**: Aquí creamos nuestra pantalla principal y le pasamos la instancia del `ViewModel`. Así, la pantalla tiene acceso a los datos y la lógica que el ViewModel le provee.
