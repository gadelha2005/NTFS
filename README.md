# Mini Sistema de Arquivos NTFS

Simulação educacional de um sistema de arquivos NTFS implementada em Java, desenvolvida como trabalho da disciplina de **Programação Funcional**. O projeto reproduz os principais conceitos do sistema de arquivos NTFS do Windows — MFT, fluxos de dados alternos, soft delete e journal de transações — em um ambiente de linha de comando interativo, com espelhamento das operações no disco via `java.nio.file`.

---

## Estrutura do Projeto

```
SistemaNTFS/
├── src/
│   ├── Main.java               # Ponto de entrada — menu interativo CLI
│   ├── SistemaArquivosNTFS.java # Gerenciador central do sistema de arquivos
│   ├── EntradaMFT.java         # Modelo de uma entrada na Master File Table
│   └── Journal.java            # Log de transações ($UsnJrnl / $LogFile)
├── bin/                        # Bytecode compilado (gerado automaticamente)
└── .vscode/
    └── settings.json           # Configurações do VS Code
```

---

## Como Executar

### Pré-requisitos

- Java 16 ou superior (o projeto usa `record`, introduzido no Java 14 como feature estável)
- VS Code com o **Extension Pack for Java** (recomendado) ou qualquer JDK instalado
- Permissão de escrita no diretório onde os arquivos e pastas serão criados

### Pelo VS Code

1. Abra a pasta `SistemaNTFS/` no VS Code
2. Abra `src/Main.java`
3. Clique em **Run** (botão de play) ou pressione `F5`

### Pelo Terminal

```bash
# Compilar
javac -d bin src/*.java

# Executar
java -cp bin Main
```

---

## Funcionalidades

Ao iniciar, o programa exibe um menu com as seguintes operações:

| Opção | Operação                       |
| ----- | ------------------------------ |
| 1     | Criar arquivo                  |
| 2     | Criar diretório                |
| 3     | Escrever/sobrescrever conteúdo |
| 4     | Anexar ao conteúdo existente   |
| 5     | Ler arquivo                    |
| 6     | Renomear arquivo/diretório     |
| 7     | Mover arquivo/diretório        |
| 8     | Deletar arquivo/diretório      |
| 9     | Listar MFT                     |
| 10    | Exibir Journal                 |
| 0     | Sair                           |

As operações de criar, escrever, anexar, deletar, renomear e mover são refletidas no sistema de arquivos real do computador usando a API `java.nio.file`. A MFT e o journal continuam existindo em memória durante a execução do programa.

---

## Exemplo de Uso

```
=== Mini Sistema de Arquivos NTFS ===

1.  Criar arquivo
...
Opção: 1
Caminho do arquivo (ex: /documentos/texto.txt): /docs/relatorio.txt
Arquivo criado: /docs/relatorio.txt

Opção: 3
Caminho do arquivo: /docs/relatorio.txt
Conteudo: Conteúdo do relatório final.
Conteúdo escrito em: /docs/relatorio.txt

Opção: 9
Master File Table (MFT)
  [DIR] /                                    |     0 bytes | modificado: 02/06/2026 10:00:00
  [ARQ] /docs/relatorio.txt                  |    31 bytes | modificado: 02/06/2026 10:00:05
```

---

## Conceitos NTFS Implementados

- **MFT (Master File Table):** tabela central que indexa todos os arquivos e diretórios, implementada como `LinkedHashMap`
- **Fluxos de Dados Alternos (ADS):** cada entrada pode ter múltiplos fluxos nomeados; o fluxo principal é chamado `$DADOS`
- **Soft Delete:** arquivos deletados são marcados com `deletado = true` na MFT e removidos do disco quando possível
- **Journal ($UsnJrnl / $LogFile):** registro imutável de todas as operações realizadas no sistema de arquivos
- **Timestamps:** cada entrada guarda `criadoEm` e `modificadoEm` com precisão de segundos

---

## Classes

| Classe                | Responsabilidade                                    |
| --------------------- | --------------------------------------------------- |
| `Main`                | Interface CLI — lê entradas do usuário e despacha   |
| `SistemaArquivosNTFS` | Lógica central — gerencia a MFT e chama o Journal   |
| `EntradaMFT`          | Modelo de dado — representa um arquivo ou diretório |
| `Journal`             | Log — registra e exibe o histórico de operações     |

---

## Tecnologias

- **Java 16+**
- Sem dependências externas
- `java.util.LinkedHashMap` — MFT com ordem de inserção preservada
- `java.nio.file` — criação, escrita, movimentação e remoção de arquivos e diretórios no disco
- `java.time.LocalDateTime` — timestamps precisos
- `record` (Java 16) — `RegistroDiario` imutável no Journal
