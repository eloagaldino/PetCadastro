# Manual do Usuário — Sistema de Cadastro de Clientes e Animais

Sistema desktop (Java Swing + MySQL) para cadastrar clientes, raças e animais (cachorros e gatos),
consultar, alterar, desativar registros (exclusão lógica) e gerar relatórios `.txt`.

## 1. Como iniciar

1. Extraia o zip em uma pasta nova e deixe o **MySQL ligado**.
2. No terminal do sistema, entre na pasta do projeto e execute `sh rodar.sh` (no Windows, dê dois cliques em `rodar.bat`).
3. Se o sistema não conseguir conectar, aparece a janela **"Conectar ao MySQL"**: informe servidor, porta, usuário e senha
   e clique em **OK** (a opção "Lembrar neste computador" grava os dados em `config.properties`).

Na primeira execução o banco `petshop`, as tabelas e alguns dados de exemplo são criados automaticamente.
O script `sql/script.sql` equivale a essa criação e pode ser usado para zerar o banco.

A janela principal possui cinco abas: **Clientes**, **Raças**, **Animais**, **Consultar Animais por Cliente** e **Relatórios**.

## 2. Clientes

![Tela de clientes](img/01_clientes.png)

- **Cadastrar:** preencha os campos (Nome e CPF são obrigatórios) e clique em **Salvar**.
- **Alterar:** clique em uma linha da tabela, edite os dados e clique em **Salvar**. O ID não pode ser alterado.
- **Desativar / Reativar:** selecione o cliente e clique em **Desativar** (ou **Reativar** se ele estiver inativo).
  Nada é apagado do banco; apenas o status muda.
- **Mostrar inativos:** marque a opção para listar também os registros inativos.
- **Novo / Limpar:** limpa o formulário para um novo cadastro.
- Regras: o CPF é validado (dígitos verificadores) e não pode se repetir; o status padrão é *Ativo*.
  A data deve ser digitada como `dd/mm/aaaa`.

## 3. Raças

![Tela de raças](img/02_racas.png)

Informe o nome da raça e o tipo (**Cachorro** ou **Gato**) e clique em **Salvar**.
Não é permitido repetir a mesma raça para o mesmo tipo de animal (a mesma raça pode existir para tipos diferentes, ex.: "Vira-lata").
Alterar e desativar funcionam como na tela de clientes.

## 4. Animais

![Tela de animais](img/03_animais.png)

Todo animal precisa de um **cliente (tutor)** e de uma **raça** já cadastrados; eles são escolhidos nas listas
(somente clientes e raças ativos aparecem). Informe também nome, sexo (M/F) e, opcionalmente, nascimento, cor e observações.
A coluna **Idade** é calculada automaticamente a partir da data de nascimento.

## 5. Consultar animais por cliente

![Tela de consulta](img/04_consulta.png)

Digite o **nome do cliente** (busca parcial) e/ou o **CPF** e clique em **Consultar**.
São exibidos: cliente, nome do animal, raça, idade, sexo e status. Registros inativos só aparecem se **Incluir inativos** estiver marcado.

## 6. Relatórios

![Tela de relatórios](img/05_relatorios.png)

Os relatórios são gravados na pasta `relatorios/` (criada automaticamente) e exibidos na própria tela:

| Botão | Arquivo gerado | Conteúdo |
|---|---|---|
| Todos os clientes e seus animais | `todos_clientes_animais.txt` | Nome e CPF do cliente; nome, raça e nascimento de cada animal |
| Animais aniversariantes do mês | `animais_aniversariantes_mesN.txt` | Nome do animal, nome e telefone do cliente, data de nascimento |
| Clientes aniversariantes do mês | `clientes_aniversariantes_mesN.txt` | Nome, CPF, data de nascimento e telefone |

Para os dois últimos, escolha o **mês** na lista antes de clicar. Apenas registros ativos entram nos relatórios.
Exemplos de saída estão na pasta `relatorios/`.

## 7. Mensagens do sistema

Operações bem-sucedidas (cadastro, alteração, desativação/reativação, relatório) mostram uma mensagem de confirmação.
Desativar/reativar pede confirmação antes. Erros de validação (CPF inválido ou duplicado, nome vazio, raça duplicada,
data inválida) são exibidos em uma janela de aviso.
