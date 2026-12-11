# Fiscaliza

Aplicativo Android que mostra os gastos da cota parlamentar (CEAP) dos deputados federais, com dados da API pública de Dados Abertos da Câmara dos Deputados.

## Telas

1. **Deputados**: lista com foto, partido e UF, busca por nome e filtro por estado.
2. **Perfil**: dados do deputado, total das despesas recentes do ano e gastos por categoria.
3. **Despesas**: lista de gastos com tipo, fornecedor, data, valor e link para a nota fiscal, com filtro por tipo.

## Requisitos atendidos

| Requisito | Onde está |
| --- | --- |
| 3 telas em Jetpack Compose, sem XML | `ui/composables/`: `DeputadoLIstPage`, `DeputadoDetailPage`, `DespesaListPage` |
| `LazyColumn` / `LazyRow` | Listas de deputados e despesas; chips de UF e de tipo |
| ViewModel | `viewmodel/`: um por tela, com estado e ações do usuário |
| Coroutines | `viewModelScope.launch` + funções `suspend` do Retrofit |
| Feedback de estados | `SuspendState` (`Loading`, `Empty`, `Error`, `Success`) + `StateView.kt` |
| Navigation 3 em uma Activity | `MainActivity.kt`: `AppRoute` + `NavDisplay` |
| Valores opcionais | `String?` / `Int?` com `?:`, `?.let` e `= null` em `camara/Camara.kt` e nas telas |
| kotlinx.serialization | Classes `@Serializable` em `camara/Camara.kt` + conversor do Retrofit |
| Dados sensíveis fora do Git | A API não usa chave; `.gitignore` bloqueia `local.properties`, `.env`, keystores e afins |
| Dados sensíveis fora do Logcat | Sem `Log`, `println` ou interceptor de log; CPF de pessoa física é mascarado |

## Tecnologias

Kotlin, Jetpack Compose (Material 3), Navigation 3, ViewModel, Coroutines, Retrofit + OkHttp, kotlinx.serialization e Coil. As versões estão na seção Bibliotecas.

## Estrutura

```
app/src/main/java/com/example/fiscaliza/
├── MainActivity.kt     rotas e navegação
├── SuspendState.kt     estados das operações assíncronas
├── camara/             modelos @Serializable e cliente Retrofit
├── viewmodel/          ViewModels das três telas
└── ui/
    ├── composables/    telas e componentes de estado
    └── theme/          cores e tipografia
```

## Ambiente de build

| Item | Versão | Onde está definido |
| --- | --- | --- |
| Android Studio | Versão recente com suporte ao AGP 9.5 | — |
| Android Gradle Plugin (AGP) | 9.5.3 | `gradle/libs.versions.toml` |
| Gradle (wrapper) | 9.6.0 | `gradle/wrapper/gradle-wrapper.properties` |
| JDK do Gradle (daemon) | 25 (baixado automaticamente pelo Gradle se não existir) | `gradle/gradle-daemon-jvm.properties` |
| JDK mínimo exigido pelo AGP 9.5 | 17 | — |
| Java alvo do código (source/target) | 11 | `app/build.gradle.kts` |
| Kotlin | 2.4.21 | `gradle/libs.versions.toml` |
| Android SDK Platform | API 37 | `compileSdk` em `app/build.gradle.kts` |
| Android SDK Build-Tools | 36.0.0 ou superior | instalado pelo SDK Manager |
| `minSdk` / `targetSdk` | 24 (Android 7.0) / 37 | `app/build.gradle.kts` |

## Bibliotecas

| Biblioteca | Versão |
| --- | --- |
| Compose BOM | 2026.02.01 |
| Material Icons Core | 1.7.8 |
| Activity Compose | 1.13.0 |
| Core KTX | 1.19.1 |
| Lifecycle (runtime, viewmodel-compose, viewmodel-navigation3) | 2.11.0 |
| Navigation 3 (runtime, ui) | 1.2.1 |
| kotlinx.serialization JSON | 1.11.0 |
| Retrofit + converter kotlinx.serialization | 3.0.0 |
| OkHttp | 5.5.1 |
| Coil (compose, network-okhttp) | 3.5.0 |
| JUnit / AndroidX JUnit / Espresso (testes) | 4.13.2 / 1.3.0 / 3.7.0 |

Plugins Gradle: `com.android.application` (AGP), `org.jetbrains.kotlin.plugin.compose` e `org.jetbrains.kotlin.plugin.serialization` (Kotlin 2.4.21).

## Como executar

1. Abrir o projeto no Android Studio e aguardar o Gradle Sync (o Gradle 9.6.0 e o JDK 25 do daemon são baixados automaticamente, se necessário).
2. Instalar o Android SDK Platform 37 pelo SDK Manager, se o Sync pedir.
3. Rodar em emulador ou celular com Android 7.0 (API 24) ou superior.

Pelo terminal:

```bash
./gradlew assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

Não há chave de API nem configuração extra.

## API

Base: `https://dadosabertos.camara.leg.br/api/v2/`

| Tela | Endpoint |
| --- | --- |
| Deputados | `GET deputados?siglaUf={UF}&ordem=ASC&ordenarPor=nome` |
| Perfil | `GET deputados/{id}` |
| Perfil e Despesas | `GET deputados/{id}/despesas?ano={ano}&itens=100` |

## Observações

- O total do perfil soma as 100 despesas mais recentes do ano.
- Valores negativos são estornos publicados pela Câmara e entram descontados no total.

Fonte dos dados: Câmara dos Deputados – Dados Abertos.
