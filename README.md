# Mercado UPB — 2do Parcial Programación III (Grupo 1)

Explorador de productos y mercado: **DummyJSON + Frankfurter + JSONPlaceholder**, con MVVM, Retrofit y Room.

> README en construcción: el detalle completo se agrega al terminar los checkpoints.

## Checkpoint 1 — Diseño de clases y base de datos

### Arquitectura (2 repositorios × 2 APIs)

![Arquitectura](docs/arquitectura.png)

```mermaid
%% Arquitectura estilo "imagen de referencia" del docente:
%% DataSource (API 1, API 2) -> mapper -> Repository (Modelo) | MVVM
flowchart LR
    subgraph R1["Repositorio 1 · ProductoRepository"]
        direction LR
        subgraph DS1["DataSource"]
            direction TB
            A1["API 1<br/>DummyJSON<br/>/products?limit=0"]
            A2["API 2<br/>Frankfurter<br/>/v2/rates?base=USD#38;quotes=EUR,BOB"]
        end
        M1{{"-mapper-<br/>unirProductosConTasas()"}}
        subgraph REP1["Repository"]
            MOD1["Modelo 1<br/>Producto<br/>(precio USD · BOB · EUR)"]
        end
        A1 -- "List&lt;ProductoDto&gt;" --> M1
        A2 -- "List&lt;TasaCambioDto&gt;" --> M1
        M1 -- "(Model)" --> MOD1
    end

    subgraph R2["Repositorio 2 · PublicacionRepository"]
        direction LR
        subgraph DS2["DataSource"]
            direction TB
            B1["API 1<br/>JSONPlaceholder<br/>/posts"]
            B2["API 2<br/>DummyJSON<br/>/products?limit=100#38;select=..."]
        end
        M2{{"-mapper-<br/>unirPublicacionesConProductos()<br/>regla: productoId = post.id"}}
        subgraph REP2["Repository"]
            MOD2["Modelo 2<br/>Publicacion<br/>(post + producto ligado)"]
        end
        B1 -- "List&lt;PublicacionDto&gt;" --> M2
        B2 -- "List&lt;ProductoDto&gt;" --> M2
        M2 -- "(Model)" --> MOD2
    end

    DB[("Room<br/>fuente única de verdad<br/>productos_cache · tasas_cambio<br/>publicaciones_cache · favoritos")]
    MOD1 -- "guarda / Flow" --> DB
    MOD2 -- "guarda / Flow" --> DB

    subgraph MVVM["MVVM"]
        direction LR
        VM["ViewModels<br/>StateFlow&lt;UiState&gt;<br/>combine(...)"]
        V["Vistas Compose<br/>Productos · Detalle<br/>Publicaciones · Favoritos"]
        VM -- "uiState" --> V
        V -- "eventos" --> VM
    end

    DB -- "Flow&lt;List&lt;Modelo&gt;&gt;" --> VM
```

### Diagrama de clases

![Diagrama de clases](docs/diagrama-clases.png)

```mermaid
%% Diagrama de clases - Mercado UPB (Grupo 1)
%% 2 repositorios x 2 APIs: ProductoRepository (DummyJSON + Frankfurter)
%%                          PublicacionRepository (JSONPlaceholder + DummyJSON)
classDiagram
    direction LR

    %% ===================== MODELO DE DOMINIO =====================
    class Producto {
        +id: Int
        +titulo: String
        +descripcion: String
        +categoria: String
        +marca: String?
        +precios: Precios
        +descuento: Double
        +rating: Double
        +stock: Int
        +miniaturaUrl: String
        +imagenes: List~String~
        +fechaTasa: String
    }
    class Precios {
        +usd: Double
        +bob: Double
        +eur: Double
    }
    class TasasCambio {
        +bob: Double
        +eur: Double
        +fecha: String
        +convertir(usd: Double) Precios
    }
    class Publicacion {
        +id: Int
        +usuarioId: Int
        +titulo: String
        +contenido: String
        +producto: ProductoLigado
    }
    class ProductoLigado {
        +id: Int
        +titulo: String
        +miniaturaUrl: String
        +precioUsd: Double
    }
    class Favorito {
        +productoId: Int
        +titulo: String
        +categoria: String
        +miniaturaUrl: String
        +precioUsd: Double
        +nota: String
        +agregadoEn: Long
    }
    Producto *-- Precios
    Publicacion *-- ProductoLigado
    TasasCambio ..> Precios : crea

    %% ===================== DTOs (JSON de las APIs) =====================
    class ProductosRespuestaDto {
        +products: List~ProductoDto~
        +total: Int
        +skip: Int
        +limit: Int
    }
    class ProductoDto {
        +id: Int
        +title: String
        +description: String?
        +category: String?
        +price: Double
        +discountPercentage: Double?
        +rating: Double?
        +stock: Int?
        +brand: String?
        +thumbnail: String?
        +images: List~String~?
    }
    class TasaCambioDto {
        +date: String
        +base: String
        +quote: String
        +rate: Double
    }
    class PublicacionDto {
        +userId: Int
        +id: Int
        +title: String
        +body: String
    }
    ProductosRespuestaDto *-- ProductoDto

    %% ===================== RETROFIT (un ApiService por API: ISP) =====================
    class DummyJsonApiService {
        <<interface>>
        +obtenerProductos(limite, salto, campos) ProductosRespuestaDto
    }
    class FrankfurterApiService {
        <<interface>>
        +obtenerTasas(base, monedas) List~TasaCambioDto~
    }
    class JsonPlaceholderApiService {
        <<interface>>
        +obtenerPublicaciones() List~PublicacionDto~
    }
    class RetrofitClient {
        <<object>>
        +dummyJson: DummyJsonApiService
        +frankfurter: FrankfurterApiService
        +jsonPlaceholder: JsonPlaceholderApiService
    }
    RetrofitClient ..> DummyJsonApiService : crea
    RetrofitClient ..> FrankfurterApiService : crea
    RetrofitClient ..> JsonPlaceholderApiService : crea

    %% ===================== DATASOURCES (uno por API: SRP) =====================
    class ProductosRemoteDataSource {
        +obtenerTodos() List~ProductoDto~
        +obtenerResumen(cantidad: Int) List~ProductoDto~
    }
    class TasasCambioRemoteDataSource {
        +obtenerTasasUsd() List~TasaCambioDto~
    }
    class PublicacionesRemoteDataSource {
        +obtenerPublicaciones() List~PublicacionDto~
    }
    ProductosRemoteDataSource --> DummyJsonApiService
    TasasCambioRemoteDataSource --> FrankfurterApiService
    PublicacionesRemoteDataSource --> JsonPlaceholderApiService

    %% ===================== MAPPERS =====================
    class ProductoMapper {
        <<mapper>>
        +unirProductosConTasas(List~ProductoDto~, List~TasaCambioDto~) List~Producto~
        +ProductoDto.aProducto(TasasCambio) Producto
        +Producto.aEntidadCache() ProductoCacheEntity
        +ProductoCacheEntity.aProducto() Producto
    }
    class PublicacionMapper {
        <<mapper>>
        +unirPublicacionesConProductos(List~PublicacionDto~, List~ProductoDto~) List~Publicacion~
        +Publicacion.aEntidadCache() PublicacionCacheEntity
        +PublicacionCacheEntity.aPublicacion() Publicacion
    }
    class FavoritoMapper {
        <<mapper>>
        +Producto.aFavoritoEntity() FavoritoEntity
        +FavoritoEntity.aFavorito() Favorito
    }
    ProductoMapper ..> ProductoDto
    ProductoMapper ..> TasaCambioDto
    ProductoMapper ..> Producto : crea
    PublicacionMapper ..> PublicacionDto
    PublicacionMapper ..> ProductoDto
    PublicacionMapper ..> Publicacion : crea
    FavoritoMapper ..> Favorito : crea

    %% ===================== REPOSITORIOS (interfaces + implementaciones: OCP / LSP / DIP) =====================
    class ProductoRepository {
        <<interface>>
        +observarProductos() Flow~List~Producto~~
        +observarProducto(id: Int) Flow~Producto?~
        +observarTasas() Flow~TasasCambio?~
        +hayDatosGuardados() Boolean
        +refrescar() Resultado~Unit~
    }
    class ProductoRepositoryImpl {
        -productosRemoto: ProductosRemoteDataSource
        -tasasRemoto: TasasCambioRemoteDataSource
        -productoDao: ProductoCacheDao
        -tasaDao: TasaCambioDao
    }
    class PublicacionRepository {
        <<interface>>
        +observarPublicaciones() Flow~List~Publicacion~~
        +hayDatosGuardados() Boolean
        +refrescar() Resultado~Unit~
    }
    class PublicacionRepositoryImpl {
        -publicacionesRemoto: PublicacionesRemoteDataSource
        -productosRemoto: ProductosRemoteDataSource
        -publicacionDao: PublicacionCacheDao
    }
    class FavoritosRepository {
        <<interface>>
        +observarFavoritos() Flow~List~Favorito~~
        +observarIds() Flow~Set~Int~~
        +agregar(producto: Producto)
        +actualizarNota(productoId: Int, nota: String)
        +quitar(productoId: Int)
    }
    class FavoritosRepositoryImpl {
        -dao: FavoritoDao
    }
    class Resultado~T~ {
        <<sealed>>
    }
    class Exito~T~ {
        +datos: T
    }
    class Error {
        +mensaje: String
    }
    Resultado <|-- Exito
    Resultado <|-- Error

    ProductoRepository <|.. ProductoRepositoryImpl
    PublicacionRepository <|.. PublicacionRepositoryImpl
    FavoritosRepository <|.. FavoritosRepositoryImpl
    ProductoRepositoryImpl --> ProductosRemoteDataSource : API 1
    ProductoRepositoryImpl --> TasasCambioRemoteDataSource : API 2
    ProductoRepositoryImpl ..> ProductoMapper
    PublicacionRepositoryImpl --> PublicacionesRemoteDataSource : API 1
    PublicacionRepositoryImpl --> ProductosRemoteDataSource : API 2
    PublicacionRepositoryImpl ..> PublicacionMapper
    FavoritosRepositoryImpl ..> FavoritoMapper
    ProductoRepositoryImpl ..> Resultado
    PublicacionRepositoryImpl ..> Resultado

    %% ===================== ROOM =====================
    class ProductoCacheEntity {
        <<Entity productos_cache>>
    }
    class TasaCambioEntity {
        <<Entity tasas_cambio>>
    }
    class PublicacionCacheEntity {
        <<Entity publicaciones_cache>>
    }
    class FavoritoEntity {
        <<Entity favoritos>>
    }
    class ProductoCacheDao {
        <<Dao>>
        +observarTodos() Flow~List~ProductoCacheEntity~~
        +observarPorId(id) Flow~ProductoCacheEntity?~
        +contar() Int
        +reemplazarTodos(List~ProductoCacheEntity~)
    }
    class TasaCambioDao {
        <<Dao>>
        +observarTodas() Flow~List~TasaCambioEntity~~
        +reemplazarTodas(List~TasaCambioEntity~)
    }
    class PublicacionCacheDao {
        <<Dao>>
        +observarTodas() Flow~List~PublicacionCacheEntity~~
        +contar() Int
        +reemplazarTodas(List~PublicacionCacheEntity~)
    }
    class FavoritoDao {
        <<Dao>>
        +observarFavoritos() Flow~List~FavoritoEntity~~
        +observarIdsFavoritos() Flow~List~Int~~
        +insertar(FavoritoEntity)
        +actualizarNota(productoId, nota)
        +eliminarPorId(productoId)
    }
    class MercadoDatabase {
        <<Database v2>>
        +productoCacheDao() ProductoCacheDao
        +tasaCambioDao() TasaCambioDao
        +publicacionCacheDao() PublicacionCacheDao
        +favoritoDao() FavoritoDao
        +obtener(context) MercadoDatabase$
    }
    MercadoDatabase *-- ProductoCacheDao
    MercadoDatabase *-- TasaCambioDao
    MercadoDatabase *-- PublicacionCacheDao
    MercadoDatabase *-- FavoritoDao
    ProductoCacheDao ..> ProductoCacheEntity
    TasaCambioDao ..> TasaCambioEntity
    PublicacionCacheDao ..> PublicacionCacheEntity
    FavoritoDao ..> FavoritoEntity
    ProductoRepositoryImpl --> ProductoCacheDao
    ProductoRepositoryImpl --> TasaCambioDao
    PublicacionRepositoryImpl --> PublicacionCacheDao
    FavoritosRepositoryImpl --> FavoritoDao

    %% ===================== MVVM: ViewModels + UiState =====================
    class ProductosViewModel {
        +uiState: StateFlow~ProductosUiState~
        +buscar(texto: String)
        +seleccionarCategoria(categoria: String?)
        +refrescar()
        +alternarFavorito(producto: Producto)
    }
    class ProductosUiState {
        +productos: List~Producto~
        +categorias: List~String~
        +tasas: TasasCambio?
        +favoritosIds: Set~Int~
        +cargando: Boolean
        +refrescando: Boolean
        +error: String?
        +aviso: String?
    }
    class DetalleProductoViewModel {
        +uiState: StateFlow~DetalleProductoUiState~
        +reintentar()
        +alternarFavorito()
    }
    class DetalleProductoUiState {
        +producto: Producto?
        +esFavorito: Boolean
        +cargando: Boolean
        +error: String?
    }
    class PublicacionesViewModel {
        +uiState: StateFlow~PublicacionesUiState~
        +refrescar()
    }
    class PublicacionesUiState {
        +publicaciones: List~Publicacion~
        +cargando: Boolean
        +refrescando: Boolean
        +error: String?
        +aviso: String?
    }
    class FavoritosViewModel {
        +uiState: StateFlow~FavoritosUiState~
        +guardarNota(productoId: Int, nota: String)
        +quitar(productoId: Int)
    }
    class FavoritosUiState {
        +favoritos: List~Favorito~
        +tasas: TasasCambio?
        +cargando: Boolean
    }
    class AppContainer {
        +productoRepository: ProductoRepository
        +publicacionRepository: PublicacionRepository
        +favoritosRepository: FavoritosRepository
    }

    ProductosViewModel --> ProductoRepository
    ProductosViewModel --> FavoritosRepository
    ProductosViewModel ..> ProductosUiState : emite
    DetalleProductoViewModel --> ProductoRepository
    DetalleProductoViewModel --> FavoritosRepository
    DetalleProductoViewModel ..> DetalleProductoUiState : emite
    PublicacionesViewModel --> PublicacionRepository
    PublicacionesViewModel ..> PublicacionesUiState : emite
    FavoritosViewModel --> FavoritosRepository
    FavoritosViewModel --> ProductoRepository
    FavoritosViewModel ..> FavoritosUiState : emite
    AppContainer ..> ProductoRepositoryImpl : crea
    AppContainer ..> PublicacionRepositoryImpl : crea
    AppContainer ..> FavoritosRepositoryImpl : crea
    AppContainer ..> MercadoDatabase : usa
```

### Diseño de la base de datos (Room)

![Diagrama de base de datos](docs/diagrama-bd.png)

```mermaid
%% Diseño de la base de datos Room "mercado.db" (version 2)
erDiagram
    productos_cache {
        INTEGER id PK "id de DummyJSON"
        TEXT titulo
        TEXT descripcion
        TEXT categoria
        TEXT marca "nullable"
        REAL precioUsd "API 1 (DummyJSON)"
        REAL precioBob "precioUsd x tasa BOB (API 2)"
        REAL precioEur "precioUsd x tasa EUR (API 2)"
        REAL descuento
        REAL rating
        INTEGER stock
        TEXT miniaturaUrl
        TEXT imagenes "URLs separadas por |"
        TEXT fechaTasa "fecha de la tasa usada"
    }
    tasas_cambio {
        TEXT moneda PK "BOB o EUR"
        TEXT base "USD"
        REAL tasa
        TEXT fecha
    }
    publicaciones_cache {
        INTEGER id PK "id del post"
        INTEGER usuarioId
        TEXT titulo
        TEXT contenido
        INTEGER productoId "regla: = post.id"
        TEXT productoTitulo
        TEXT productoMiniaturaUrl
        REAL productoPrecioUsd
    }
    favoritos {
        INTEGER productoId PK
        TEXT titulo
        TEXT categoria
        TEXT miniaturaUrl
        REAL precioUsd
        TEXT nota "editable (v2, migracion 1 a 2)"
        INTEGER agregadoEn "timestamp"
    }

    tasas_cambio ||--o{ productos_cache : "convierte precios de"
    productos_cache ||--o{ publicaciones_cache : "ligado por productoId"
    productos_cache ||--o| favoritos : "marcado como"
```
