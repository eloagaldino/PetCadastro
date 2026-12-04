# Sistema de Cadastro de Clientes e Animais (Java + MySQL)

Projeto desktop (Swing) com JDBC/MySQL. Pacotes: `factory`, `modelo`, `dao`, `gui`.

## Como rodar (3 passos)

1. **Extraia o zip em uma pasta NOVA e vazia** (não extraia por cima de uma versão antiga).
2. **Deixe o MySQL ligado.**
3. Abra o **terminal do sistema** (Ctrl+Alt+T), entre na pasta e rode:

```
cd ~/Downloads/PetCadastro
sh rodar.sh
```

Pronto. Na primeira vez o sistema:
- baixa o JDK 17 e o driver oficial do MySQL sozinho, se não encontrar (precisa de internet; só acontece uma vez);
- abre uma janelinha pedindo **usuário e senha do MySQL** se não conseguir conectar (marque "Lembrar" para não pedir de novo);
- **cria o banco `petshop`, as tabelas e os dados de exemplo automaticamente.**

No Windows, dê dois cliques em `rodar.bat` (precisa de Java 11+ instalado).

## Conteúdo

```
PetCadastro/
├── rodar.sh / rodar.bat   executa o sistema
├── PetCadastro.jar        sistema compilado (Java 11+)
├── src/                   código-fonte (factory, modelo, dao, gui) - classe principal: gui.MainFrame
├── lib/                   drivers JDBC
├── sql/script.sql         script SQL (criação das tabelas + dados iniciais) - entrega do trabalho
├── docs/                  manual do usuário e diagramas (UML, conceitual, lógico)
├── relatorios/            exemplos de relatórios .txt
└── build.sh               recompila o código e gera o PetCadastro.jar
```

Observação: o `sql/script.sql` é a entrega pedida na especificação. O sistema já cria tudo sozinho,
então você só precisa executá-lo se quiser **zerar o banco** (ele apaga e recria as tabelas).

## VS Code
O sistema tem janelas (Swing), então rode pelo `rodar.sh` no terminal do sistema. Se quiser editar no VS Code,
abra a pasta `PetCadastro` (Open Folder) e instale o Extension Pack for Java. O botão Run só abre a janela se o
VS Code tiver acesso à tela (o VS Code instalado via Flatpak não tem).
