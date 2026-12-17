# Bomberman

Jogo de labirinto em Java com interface Swing. Use bombas para abrir caminho entre os blocos, desvie das explosões e dos inimigos e encontre a saída.

## O que o jogo oferece

- Três níveis de dificuldade: fácil, normal e difícil.
- Inimigos comuns, rastreadores e sabotadores.
- Poderes escondidos em blocos destrutíveis.
- Salvamento de partida e ranking local.

## Como jogar

Com o **JDK 21** instalado, abra um terminal na raiz do projeto e execute:

```sh
javac -encoding UTF-8 -d out src/*.java
java -cp out Principal
```

Execute os dois comandos na raiz do projeto para que o jogo encontre os sprites. No menu, selecione **Novo jogo**, informe seu nome e escolha a dificuldade.

| Controle | Ação |
| --- | --- |
| Setas ou W, A, S, D | Mover |
| B | Plantar uma bomba |
| Espaço | Esperar um turno |
| Dica | Ver se há um poder escondido por perto |
| Salvar | Guardar a partida para continuar depois |

Para retomar a partida, selecione **Carregar jogo salvo** no menu principal. O jogo cria a pasta `dados/` conforme precisa gravar arquivos locais.

## Estrutura do projeto

- `src/` reúne as regras do jogo, a interface Swing e a persistência.
- `imagens/` contém os sprites usados no tabuleiro.
- `docs/` reúne a documentação de classes. [Ver diagrama de classes](docs/diagrama_bomberman-Diagrama_de_Classes___Bomberman.png)
