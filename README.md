# SpendsTracker

Aplicación Android para registrar gastos personales y ver su equivalente convertido a una moneda de reporte, usando tasas de cambio reales. Proyecto final individual de la asignatura Aplicaciones Móviles.

## Descripción

SpendsTracker permite:

- Registrar gastos con monto, moneda (con su bandera correspondiente, cargada desde internet con Coil), categoría, descripción y fecha.
- Etiquetar opcionalmente un gasto con la ubicación GPS donde ocurrió.
- Ver un resumen de gastos agrupados por moneda, convertidos automáticamente a una moneda de reporte elegida por el usuario, usando tasas de cambio actuales.
- Elegir la moneda de reporte y el modo oscuro desde Ajustes (persistidos con DataStore).
- Seguir usando la app sin conexión: si no hay internet, se muestra la última tasa de cambio guardada localmente con un aviso de que está desactualizada.

## Pantallas

| Gastos | Nuevo gasto | Resumen | Ajustes |
|---|---|---|---|
| ![Lista de gastos](docs/screenshots/lista_gastos.png) | ![Nuevo gasto](docs/screenshots/nuevo_gasto.png) | ![Resumen](docs/screenshots/resumen.png) | ![Ajustes](docs/screenshots/ajustes_modo_oscuro.png) |

## Arquitectura

MVVM + patrón Repositorio, en capas `data / domain / ui`:

- **ui**: pantallas en Jetpack Compose + ViewModels con `StateFlow`. Navegación con Navigation Compose (bottom bar + rutas).
- **domain**: modelos de negocio puros (`Expense`, `RatesSnapshot`, `Resource`), sin dependencias de Android/Room/Retrofit.
- **data**: fuentes de datos y repositorios.
  - `local`: Room (`ExpenseEntity`, `RateCacheEntity`) para gastos y caché de tasas.
  - `remote`: Retrofit + Gson para consumir la API de tasas de cambio.
  - `preferences`: DataStore para moneda de reporte y modo oscuro.
  - `location`: `LocationProvider`, envoltorio sobre `FusedLocationProviderClient`.
  - `repository`: `ExpenseRepository` y `RateRepository` combinan las fuentes anteriores; son el único punto de acceso a datos para los ViewModels.

El ViewModel nunca llama directo a Retrofit ni a los DAOs — siempre pasa por un Repository.

```mermaid
flowchart TB
    subgraph UI["ui — Jetpack Compose"]
        Screens["Screens\n(ExpenseList, ExpenseEntry, Dashboard, Settings)"]
        ViewModels["ViewModels\n(StateFlow)"]
    end

    subgraph Domain["domain"]
        Models["Modelos\n(Expense, RatesSnapshot, Resource)"]
    end

    subgraph Data["data"]
        Repos["Repositories\n(ExpenseRepository, RateRepository)"]
        Room["Room\n(ExpenseEntity, RateCacheEntity)"]
        Retrofit["Retrofit\n(open.er-api.com)"]
        DataStore["DataStore\n(preferencias)"]
        Location["LocationProvider\n(FusedLocationProviderClient)"]
    end

    Screens --> ViewModels
    ViewModels --> Repos
    ViewModels --> Domain
    Repos --> Room
    Repos --> Retrofit
    ViewModels --> DataStore
    ViewModels --> Location
    Repos --> Models
```

## API utilizada

[open.er-api.com](https://www.exchangerate-api.com/docs/free) — API pública y gratuita de tasas de cambio, sin necesidad de API key. Se consume el endpoint `GET /v6/latest/{moneda}` para obtener las tasas respecto a la moneda de reporte elegida. Cubre monedas latinoamericanas (PEN, COP, ARS, CLP, entre otras).

## Hardware y permisos

Ubicación GPS (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`), solicitada en tiempo de ejecución al presionar "Usar mi ubicación" en el formulario de nuevo gasto. Si el usuario rechaza el permiso o la ubicación no está disponible, el gasto se puede guardar igualmente sin ubicación, mostrando un mensaje explicativo.

## Stack técnico

Kotlin, Jetpack Compose (Material 3), Navigation Compose, Room, DataStore Preferences, Retrofit + Gson, Coil, Coroutines + Flow, Play Services Location.

## Cómo compilar

```bash
./gradlew assembleDebug      # APK de depuración
./gradlew bundleRelease      # AAB firmado (requiere keystore.properties local, no versionado)
./gradlew assembleRelease    # APK firmado de instalación directa
```

El proyecto usa el wrapper de Gradle incluido; no requiere instalar Gradle por separado. El `.aab` y `.apk` de release se generaron y se verificó su firma con `apksigner verify` (esquema v2, correctamente firmado).

> Nota: el diagrama de arquitectura de esta sección usa sintaxis Mermaid. Se renderiza automáticamente en GitHub; la vista previa de Markdown de Android Studio no lo interpreta por defecto y muestra el bloque de código en texto plano — eso es normal, no un error del archivo.
