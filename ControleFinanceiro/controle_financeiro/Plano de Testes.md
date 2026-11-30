# Plano de Testes — Controle Financeiro

**Projeto:** Controle Financeiro  
**Desenvolvedor:** Noah Augusto Tomasini do Nascimento  
**Linguagem:** Java  
**Interface:** Java Swing  
**Persistência:** Arquivo CSV  
**Framework de testes:** JUnit 5

## 1. Objetivo

Verificar o funcionamento das funcionalidades do sistema Controle Financeiro, incluindo o cadastro, edição, exclusão, cálculo de saldos, organização dos lançamentos, validação de dados e persistência das informações.

## 2. Testes automatizados

Os testes automatizados foram implementados utilizando JUnit 5, contemplando os métodos e regras de negócio do sistema, além dos mecanismos de salvamento e recuperação dos dados.

### 2.1. Gerenciador de lançamentos

Foram implementados 16 testes para verificar as operações e regras de negócio relacionadas aos lançamentos financeiros.

| Teste | Descrição |
| :--- | :--- |
| Cadastro de receita | Verifica se uma receita é criada corretamente, com seus dados e categoria |
| Cadastro de despesa | Verifica se uma despesa é criada corretamente, com seus dados e categoria |
| Geração de IDs | Verifica se os identificadores são gerados de forma sequencial |
| Busca por ID inexistente | Verifica o comportamento da busca quando não existe lançamento com o identificador informado |
| Remoção | Verifica se um lançamento pode ser removido corretamente |
| Cálculo de saldo | Verifica o cálculo dos saldos, considerando receitas, despesas e lançamentos futuros |
| Listagem de receitas | Verifica se o sistema retorna corretamente os lançamentos do tipo receita |
| Listagem de despesas | Verifica se o sistema retorna corretamente os lançamentos do tipo despesa |
| Edição de lançamento | Verifica se os dados de um lançamento podem ser alterados corretamente |
| Edição com categoria inválida | Verifica se uma categoria inválida é rejeitada e se os dados originais são preservados |
| Ordenação do extrato | Verifica se os lançamentos são organizados conforme os critérios de ordenação definidos |
| Cadastro com data nula | Verifica se o sistema impede o cadastro de um lançamento sem data |
| Cadastro com valor zero | Verifica se o sistema rejeita lançamentos com valor igual a zero |
| Cadastro com valor negativo | Verifica se o sistema rejeita lançamentos com valor negativo |
| Cadastro com categoria nula | Verifica se o sistema impede o cadastro sem uma categoria válida |
| Desempate do extrato por ID | Verifica se lançamentos com os mesmos critérios anteriores são ordenados pelo identificador, em ordem crescente |

**Quantidade: 16 testes.**

### 2.2. Persistência dos dados

Foram implementados 5 testes para verificar o funcionamento do salvamento e da recuperação dos lançamentos por meio de arquivos CSV.

| Teste | Descrição |
| :--- | :--- |
| Salvamento e carregamento | Verifica se receitas e despesas são salvas e recuperadas corretamente, preservando seus dados |
| Manutenção dos IDs | Verifica se o último identificador é preservado após a exclusão de um lançamento e o carregamento dos dados, evitando a reutilização de IDs |
| Arquivo vazio ou inexistente | Verifica se o sistema consegue lidar corretamente com a ausência de dados ou de um arquivo salvo |
| Arquivo inválido | Verifica se um arquivo com estrutura incorreta gera um erro de leitura, sem substituir os dados que já estavam carregados |
| Descrição com caracteres especiais | Verifica se descrições contendo ponto e vírgula e quebras de linha são preservadas durante o salvamento e o carregamento |

**Quantidade: 5 testes.**

### 2.3. Resumo dos testes automatizados

| Área | Quantidade |
| :--- | ---: |
| Gerenciador de lançamentos | 16 |
| Persistência | 5 |
| **Total** | **21** |

Todos os 21 testes automatizados foram executados com sucesso.

## 3. Testes manuais

Os testes manuais foram realizados diretamente pela interface gráfica do sistema, verificando o comportamento das funcionalidades durante a utilização.

| Código | Cenário testado | Resultado esperado | Resultado obtido |
| :--- | :--- | :--- | :--- |
| M01 | Cadastro de uma receita | A receita deve ser cadastrada e apresentada na tabela | Aprovado |
| M02 | Cadastro de uma despesa | A despesa deve ser cadastrada e apresentada na tabela | Aprovado |
| M03 | Apresentação dos lançamentos | Os dados devem ser apresentados corretamente, com alinhamento e formatação dos valores | Aprovado |
| M04 | Atualização dos saldos | Os saldos devem ser atualizados de acordo com os lançamentos cadastrados | Aprovado |
| M05 | Edição de um lançamento | Os dados devem ser atualizados, mantendo o identificador do lançamento | Aprovado |
| M06 | Exclusão de um lançamento | O lançamento deve ser removido e os saldos recalculados | Aprovado |
| M07 | Persistência dos dados | Os lançamentos devem ser recuperados corretamente após fechar e reabrir o sistema | Aprovado |
| M08 | Edição ou exclusão sem selecionar um lançamento | O sistema deve informar que é necessário selecionar um lançamento antes de realizar a operação | Aprovado |
| M09 | Validação durante a edição | O sistema deve impedir valores inválidos e preservar os dados originais do lançamento | Aprovado |
| M10 | Cancelamento de cadastro e edição | As operações canceladas não devem salvar novos dados nem alterações | Aprovado |
| M11 | Cancelamento da exclusão | Ao negar a confirmação, o lançamento deve permanecer na tabela | Aprovado |
| M12 | Confirmação da exclusão | Ao confirmar a operação, o lançamento deve ser removido e os saldos atualizados | Aprovado |

## 4. Resultados

Todos os 12 testes manuais foram concluídos com sucesso, atendendo aos resultados esperados.

Durante a validação, foram verificadas as operações de cadastro, edição e exclusão, assim como as mensagens de orientação e confirmação apresentadas ao usuário. Também foram testadas as validações de dados, o cancelamento de operações e a recuperação das informações após o encerramento e a reabertura do sistema.

Somando os testes automatizados e manuais, foram realizados **33 testes**, todos com resultados satisfatórios.