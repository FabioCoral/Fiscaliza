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

Kotlin, Jetpack Compose (Material 3), Navigation 3, ViewModel, Coroutines, Retrofit + OkHttp, kotlinx.serialization e Coil.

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

## Como executar

1. Abrir o projeto no Android Studio e aguardar o Gradle Sync.
2. Rodar em emulador ou celular com Android 7.0 (API 24) ou superior.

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
