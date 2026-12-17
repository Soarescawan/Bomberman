import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

class PainelTabuleiro extends JPanel {
    private static final BufferedImage SPRITE_JOGADOR = carregarSprite("jogador.png");
    private static final BufferedImage SPRITE_COMUM =
            carregarSprite("inimigo-comum.png");
    private static final BufferedImage SPRITE_RASTREADOR =
            carregarSprite("inimigo-rastreador.png");
    private static final BufferedImage SPRITE_SABOTADOR =
            carregarSprite("inimigo-sabotador.png");

    private final Jogo jogo;

    PainelTabuleiro(Jogo jogo) {
        this.jogo = jogo;
        setPreferredSize(new Dimension(600, 600));
        setBackground(Color.DARK_GRAY);
    }

    private static BufferedImage carregarSprite(String arquivo) {
        try {
            BufferedImage imagem = ImageIO.read(Path.of("imagens", arquivo).toFile());
            if (imagem == null) {
                return null;
            }

            int esquerda = imagem.getWidth();
            int topo = imagem.getHeight();
            int direita = -1;
            int base = -1;
            for (int y = 0; y < imagem.getHeight(); y++) {
                for (int x = 0; x < imagem.getWidth(); x++) {
                    if ((imagem.getRGB(x, y) >>> 24) > 32) {
                        esquerda = Math.min(esquerda, x);
                        topo = Math.min(topo, y);
                        direita = Math.max(direita, x);
                        base = Math.max(base, y);
                    }
                }
            }

            if (direita < esquerda) {
                return null;
            }
            return imagem.getSubimage(esquerda, topo, direita - esquerda + 1, base - topo + 1);
        } catch (IOException e) {
            return null;
        }
    }

    private static void desenharSprite(Graphics2D g, BufferedImage sprite, int x, int y, int celula) {
        int limite = Math.max(1, celula - 4);
        double escala = (double) limite / Math.max(sprite.getWidth(), sprite.getHeight());
        int larguraSprite = Math.max(1, (int) Math.round(sprite.getWidth() * escala));
        int alturaSprite = Math.max(1, (int) Math.round(sprite.getHeight() * escala));
        g.drawImage(sprite, x + (celula - larguraSprite) / 2,
                y + (celula - alturaSprite) / 2, larguraSprite, alturaSprite, null);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Tabuleiro tabuleiro = jogo.getTabuleiro();
        int tamanho = tabuleiro.getTamanho();
        int largura = getWidth();
        int altura = getHeight();
        int celula = Math.min(largura / tamanho, altura / tamanho);
        if (celula == 0) {
            g.dispose();
            return;
        }
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int inicioX = (largura - celula * tamanho) / 2;
        int inicioY = (altura - celula * tamanho) / 2;
        char[][] matriz = tabuleiro.paraMatriz(jogo.getDepuracao());

        for (int linha = 0; linha < tamanho; linha++) {
            for (int coluna = 0; coluna < tamanho; coluna++) {
                int x = inicioX + coluna * celula;
                int y = inicioY + linha * celula;
                char simbolo = matriz[linha][coluna];
                Color fundo = switch (simbolo) {
                    case 'X' -> new Color(55, 55, 65);
                    case '#' -> new Color(150, 105, 55);
                    default -> new Color(175, 205, 145);
                };
                g.setColor(fundo);
                g.fillRect(x, y, celula, celula);
                g.setColor(new Color(80, 100, 70));
                g.drawRect(x, y, celula - 1, celula - 1);

                if (simbolo == 'X') {
                    g.setColor(new Color(35, 35, 40));
                    g.fillRoundRect(x + 5, y + 5, celula - 10, celula - 10, 8, 8);
                } else if (simbolo == '#') {
                    g.setColor(new Color(110, 75, 35));
                    g.fillRoundRect(x + 4, y + 4, celula - 8, celula - 8, 7, 7);
                } else if (simbolo == 'O') {
                    g.setColor(new Color(80, 50, 180));
                    g.fillOval(x + 8, y + 8, celula - 16, celula - 16);
                } else if (simbolo == '*') {
                    g.setColor(new Color(255, 215, 0));
                    g.fillOval(x + 8, y + 8, celula - 16, celula - 16);
                }
            }
        }

        for (Bomba bomba : jogo.getBombas()) {
            Posicao p = bomba.getPosicao();
            int x = inicioX + p.getColuna() * celula;
            int y = inicioY + p.getLinha() * celula;
            g.setColor(bomba.getCamuflada() ? new Color(150, 105, 55) : Color.BLACK);
            g.fillOval(x + 7, y + 7, celula - 14, celula - 14);
            g.setColor(Color.RED);
            g.fillOval(x + celula / 2 - 3, y + 8, 6, 6);
        }

        for (Chama chama : jogo.getChamas()) {
            Posicao p = chama.getPosicao();
            int x = inicioX + p.getColuna() * celula;
            int y = inicioY + p.getLinha() * celula;
            g.setColor(new Color(255, 80, 20));
            g.fillOval(x + 5, y + 5, celula - 10, celula - 10);
            g.setColor(Color.YELLOW);
            g.fillOval(x + 12, y + 12, celula - 24, celula - 24);
        }

        for (Inimigo inimigo : jogo.getInimigos()) {
            Posicao p = inimigo.getPosicao();
            int x = inicioX + p.getColuna() * celula;
            int y = inicioY + p.getLinha() * celula;
            BufferedImage sprite = inimigo instanceof InimigoRastreador ? SPRITE_RASTREADOR
                    : inimigo instanceof InimigoSabotador ? SPRITE_SABOTADOR : SPRITE_COMUM;
            if (sprite != null) {
                desenharSprite(g, sprite, x, y, celula);
                continue;
            }
            g.setColor(inimigo instanceof InimigoRastreador ? new Color(180, 40, 160)
                    : inimigo instanceof InimigoSabotador ? new Color(90, 60, 190)
                    : new Color(220, 50, 50));
            g.fillOval(x + 6, y + 6, celula - 12, celula - 12);
            g.setColor(Color.WHITE);
            g.setFont(g.getFont().deriveFont(Font.BOLD, celula * 0.42f));
            g.drawString(String.valueOf(inimigo.getSimbolo()),
                    x + celula / 2 - 7, y + celula / 2 + 7);
        }

        Posicao jogadorPosicao = jogo.getJogador().getPosicao();
        int jogadorX = inicioX + jogadorPosicao.getColuna() * celula;
        int jogadorY = inicioY + jogadorPosicao.getLinha() * celula;
        if (SPRITE_JOGADOR != null) {
            desenharSprite(g, SPRITE_JOGADOR, jogadorX, jogadorY, celula);
        } else {
            g.setColor(new Color(30, 120, 230));
            g.fillRoundRect(jogadorX + 5, jogadorY + 5, celula - 10, celula - 10, 12, 12);
            g.setColor(Color.WHITE);
            g.fillOval(jogadorX + celula / 2 - 4, jogadorY + 10, 8, 8);
        }

        g.dispose();
    }
}
