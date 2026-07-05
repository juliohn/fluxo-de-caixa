# Fluxo de Caixa

Aplicativo Android para controle de fluxo de caixa pessoal, desenvolvido como projeto acadêmico.

**Instituição:** UTFPR — Universidade Tecnológica Federal do Paraná  
**Autor:** [julioneto](https://github.com/julioneto)

## Sobre o projeto

O app permite registrar receitas e despesas, persistir os dados localmente e consultar o histórico de lançamentos com o saldo total em caixa.

## Funcionalidades

- Formulário de lançamento com **Tipo** (RECEITA/DESPESA), **Valor**, **Data** e **Descrição**
- Campos obrigatórios marcados com `*`; botão **Lançar** desabilitado até o formulário estar completo
- Persistência local com **SQLite** nativo
- Listagem de lançamentos ordenada do mais recente ao mais antigo
- Mensagem **"sem lançamentos"** quando não há registros
- **Total em caixa** calculado automaticamente (RECEITA − DESPESA)
- Navegação entre tela de formulário e tela de lançamentos
- Toast de confirmação após inserir um lançamento

## Tecnologias

- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- SQLite (API nativa Android)
- MVVM com `CashFloViewModel`
- `androidx.lifecycle:lifecycle-viewmodel-compose`

## Arquitetura

```mermaid
flowchart LR
    view["View (Compose)"]
    vm["CashFloViewModel"]
    db["SQLite"]
    view --> vm --> db
```

| Camada | Responsabilidade |
|--------|------------------|
| **View** | `CashFlow`, `LaunchDetailsScreen`, componentes Compose |
| **ViewModel** | Estado do formulário, validação, insert, listagem, saldo |
| **Model** | `Entry` — representação de um lançamento |

## Estrutura do projeto

```
app/src/main/java/com/devj/cash_flow/
├── MainActivity.kt              # UI Compose e navegação
├── model/
│   └── CashFloViewModel.kt      # Lógica, banco de dados e estado
└── ui/theme/                    # Tema Material 3

app/src/main/res/values/
└── strings.xml                  # Textos da interface (português)
```

## Como executar

1. Clone o repositório
2. Abra o projeto no **Android Studio**
3. Sincronize o Gradle (**File → Sync Project with Gradle Files**)
4. Execute em emulador ou dispositivo físico (minSdk **24**)

## Convenções

- **Código** (variáveis, funções, classes): inglês
- **Interface** (labels, botões, mensagens): português via `strings.xml`

## Licença

Projeto acadêmico — UTFPR.
