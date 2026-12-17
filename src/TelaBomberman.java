import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.*;

public class TelaBomberman {
    public static void iniciar() {
        JFrame menu = new JFrame("Bomberman POO");
        menu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        menu.setSize(520, 420);
        menu.setLocationRelativeTo(null);

        JPanel painel = new JPanel(new BorderLayout(12, 12));
        painel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel titulo = new JLabel("BOMBERMAN", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 34));
        titulo.setForeground(new Color(220, 70, 40));
        painel.add(titulo, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(4, 1, 10, 10));
        JButton novo = new JButton("Novo jogo");
        JButton carregar = new JButton("Carregar jogo salvo");
        JButton ranking = new JButton("Ranking");
        JButton sair = new JButton("Sair");

        novo.addActionListener(e -> iniciarNovoJogo(menu));
        carregar.addActionListener(e -> {
            Jogo jogo = SalvamentoJogo.carregar(Path.of("dados", "jogo_salvo.txt"));
            if (jogo == null) {
                JOptionPane.showMessageDialog(menu, "Nenhum jogo salvo valido encontrado.");
            } else {
                menu.setVisible(false);
                abrirPartida(jogo);
            }
        });
        ranking.addActionListener(e -> mostrarRanking(menu));
        sair.addActionListener(e -> menu.dispose());

        botoes.add(novo);
        botoes.add(carregar);
        botoes.add(ranking);
        botoes.add(sair);
        painel.add(botoes, BorderLayout.CENTER);
        menu.setContentPane(painel);
        menu.setVisible(true);
    }

    private static void iniciarNovoJogo(JFrame menu) {
        JTextField campoNome = new JTextField("Jogador");
        JComboBox<String> dificuldade = new JComboBox<>(new String[]{"Facil", "Normal", "Dificil"});
        JPanel formulario = new JPanel(new GridLayout(2, 2, 8, 8));
        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Dificuldade:"));
        formulario.add(dificuldade);

        int opcao = JOptionPane.showConfirmDialog(menu, formulario, "Nova partida",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }

        String nome = campoNome.getText().trim();
        if (nome.isEmpty()) {
            nome = "Jogador";
        }
        Dificuldade nivel = switch (dificuldade.getSelectedIndex()) {
            case 0 -> Dificuldade.FACIL;
            case 2 -> Dificuldade.DIFICIL;
            default -> Dificuldade.NORMAL;
        };

        menu.setVisible(false);
        abrirPartida(Jogo.novoJogo(nome, nivel));
    }

    private static void mostrarRanking(JFrame menu) {
        String texto = "Nenhuma pontuacao registrada.";
        Path caminho = Path.of("dados", "ranking.txt");
        if (Files.exists(caminho)) {
            try {
                java.util.List<String> linhas = Files.readAllLines(caminho, StandardCharsets.UTF_8);
                if (!linhas.isEmpty()) {
                    StringBuilder ranking = new StringBuilder();
                    for (int i = 0; i < linhas.size(); i++) {
                        String[] partes = linhas.get(i).split(";", -1);
                        if (partes.length == 2) {
                            ranking.append(String.format("%2d. %-20s %s pontos%n",
                                    i + 1, partes[0], partes[1]));
                        }
                    }
                    if (ranking.length() > 0) {
                        texto = ranking.toString();
                    }
                }
            } catch (Exception ignorada) {
            }
        }
        JOptionPane.showMessageDialog(menu, texto, "Ranking", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void abrirPartida(Jogo jogo) {
        JFrame janela = new JFrame("Bomberman - " + jogo.getJogador().getNome());
        janela.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        PainelTabuleiro painelTabuleiro = new PainelTabuleiro(jogo);
        JLabel status = new JLabel();
        status.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton salvar = new JButton("Salvar");
        JButton dica = new JButton("Dica");
        JButton depuracao = new JButton("Depuracao");

        salvar.addActionListener(e -> {
            SalvamentoJogo.salvar(jogo, Path.of("dados", "jogo_salvo.txt"));
            status.setText("Jogo salvo em dados/jogo_salvo.txt");
        });
        dica.addActionListener(e -> {
            jogo.executarAcaoGrafica("H");
            atualizarStatus(status, jogo);
        });
        depuracao.addActionListener(e -> {
            jogo.executarAcaoGrafica("DEPURACAO");
            atualizarStatus(status, jogo);
        });

        botoes.add(salvar);
        botoes.add(dica);
        botoes.add(depuracao);

        JPanel inferior = new JPanel(new BorderLayout());
        inferior.add(status, BorderLayout.NORTH);
        inferior.add(botoes, BorderLayout.SOUTH);

        janela.setLayout(new BorderLayout());
        janela.add(painelTabuleiro, BorderLayout.CENTER);
        janela.add(inferior, BorderLayout.SOUTH);

        configurarTeclado(janela, painelTabuleiro, status, jogo);
        jogo.iniciarThreadsInimigos();

        Timer timerTurnos = new Timer(900, e -> {
            jogo.avancarTurnoGrafico();
            painelTabuleiro.repaint();
            atualizarStatus(status, jogo);
        });
        timerTurnos.start();

        Timer timerDesenho = new Timer(80, e -> painelTabuleiro.repaint());
        timerDesenho.start();

        janela.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent evento) {
                timerTurnos.stop();
                timerDesenho.stop();
                jogo.pararThreadsInimigos();
                janela.dispose();
                iniciar();
            }
        });

        janela.pack();
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
        atualizarStatus(status, jogo);

        Timer finalizador = new Timer(100, e -> {
            if (jogo.getFinalizado()) {
                timerTurnos.stop();
                timerDesenho.stop();
                jogo.pararThreadsInimigos();
                ((Timer) e.getSource()).stop();
                finalizarPartida(janela, jogo);
            }
        });
        finalizador.start();
    }

    private static void configurarTeclado(JFrame janela, PainelTabuleiro painel,
                                         JLabel status, Jogo jogo) {
        JComponent raiz = janela.getRootPane();
        java.util.Map<String, String> teclas = new java.util.LinkedHashMap<>();
        teclas.put("UP", "W");
        teclas.put("W", "W");
        teclas.put("DOWN", "S");
        teclas.put("S", "S");
        teclas.put("LEFT", "A");
        teclas.put("A", "A");
        teclas.put("RIGHT", "D");
        teclas.put("D", "D");
        teclas.put("B", "B");
        teclas.put("SPACE", "E");

        for (java.util.Map.Entry<String, String> tecla : teclas.entrySet()) {
            raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                    KeyStroke.getKeyStroke(tecla.getKey()), tecla.getKey());
            raiz.getActionMap().put(tecla.getKey(), new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent evento) {
                    if (!jogo.getFinalizado()) {
                        boolean passou = jogo.executarAcaoGrafica(tecla.getValue());
                        if (passou) {
                            jogo.avancarTurnoGrafico();
                        }
                        painel.repaint();
                        atualizarStatus(status, jogo);
                    }
                }
            });
        }
    }

    private static void atualizarStatus(JLabel status, Jogo jogo) {
        Jogador jogador = jogo.getJogador();
        status.setText("Jogador: " + jogador.getNome()
                + "  |  Vidas: " + jogador.getVidas()
                + "  |  Bombas: " + jogo.getBombas().size() + "/" + jogador.getLimiteBombas()
                + "  |  Raio: " + jogador.getRaioExplosao()
                + "  |  Pontos: " + jogador.getPontos()
                + "  |  Turno: " + jogo.getTurno()
                + "  |  " + jogo.getMensagem());
    }

    private static void finalizarPartida(JFrame janela, Jogo jogo) {
        boolean venceu = jogo.getVenceu();
        int pontos;
        if (venceu) {
            jogo.getJogador().adicionarPontos(500);
            pontos = jogo.getJogador().getPontos() + jogo.getJogador().getVidas() * 100;
        } else {
            pontos = jogo.getJogador().getPontos();
        }
        Ranking.registrar(jogo.getJogador().getNome(), pontos);

        int opcao = JOptionPane.showConfirmDialog(janela,
                (venceu ? "Voce venceu!" : "Fim de jogo.") + "\nPontuacao: " + pontos
                        + "\nDeseja jogar novamente?",
                "Fim da partida", JOptionPane.YES_NO_OPTION);
        janela.dispose();
        if (opcao == JOptionPane.YES_OPTION) {
            abrirPartida(Jogo.novoJogo(jogo.getJogador().getNome(), jogo.getDificuldade()));
        } else {
            iniciar();
        }
    }
}
