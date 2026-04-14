# Exchange Rate App & Widget (HyperOS Style)

Una aplicación de Android moderna y minimalista diseñada con **Jetpack Compose** y **Google Glance**, que permite consultar tasas de cambio en tiempo real con una estética inspirada en HyperOS.

## 🚀 Características

- **Interfaz Moderna**: UI construida íntegramente con Jetpack Compose siguiendo principios de diseño premium y Glassmorphism.
- **Widget dinámico**: Widget interactivo para la pantalla de inicio desarrollado con Glance, que permite actualizaciones instantáneas al tocarlo.
- **Soporte Multimoneda**: Selector de más de 160 divisas con nombres traducidos al castellano.
- **Sincronización en Segundo Plano**: Uso de `WorkManager` para mantener las tasas actualizadas automáticamente.
- **Arquitectura Ligera**: Sistema de caché inteligente mediante `OkHttp` que reduce el consumo de datos y mejora la velocidad sin necesidad de bases de datos pesadas.
- **Seguridad**: Almacenamiento cifrado de API Keys mediante `EncryptedSharedPreferences`.

## 🛠️ Tecnologías y Librerías

- **Lenguaje**: Kotlin + Coroutines.
- **UI**: Jetpack Compose (Material 3).
- **Widgets**: Google Glance (AppWidget).
- **Red**: Retrofit + Moshi para el consumo de la API de [ExchangeRate-API](https://www.exchangerate-api.com/).
- **Caché**: OkHttp Cache (5 MB).
- **Tareas de fondo**: WorkManager.
- **Persistencia**: SharedPreferences (Preferencias de usuario y estado del widget).

## 📦 Instalación y Configuración

1. **Clonar el repositorio**:
   ```bash
   git clone <url-del-repositorio>
   ```

2. **Configurar la API Key**:
   La aplicación requiere una clave de `ExchangeRate-API`. 
   - Abre el archivo `app/src/main/java/com/example/exchangerate/security/Secrets.kt`.
   - Reemplaza `"API_KEY"` por tu clave personal.
   - *Nota: En producción, se recomienda inyectar esta clave mediante archivos de propiedades locales o variables de entorno.*

3. **Icono de la Aplicación**:
   Asegúrate de colocar tu archivo `exchange_icon.png` en la ruta:
   `app/src/main/res/drawable/exchange_icon.png`

4. **Compilar**:
   Usa Gradle para compilar el proyecto:
   ```bash
   ./gradlew assembleDebug
   ```

## 📱 Uso

1. Abre la aplicación para seleccionar tu moneda base (Base) y la moneda de destino (Target).
2. Agrega el widget de "Exchange Rate" a tu pantalla de inicio.
3. Toca el widget en cualquier momento para forzar una actualización rápida con una respuesta háptica (vibración).
