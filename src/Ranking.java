import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

class Ranking {
    private static final Path CAMINHO_RANKING = Path.of("dados", "ranking.txt");

    public static void registrar(String nome, int pontos) {
        List<Entrada> entradas = carregar();
        entradas.add(new Entrada(nome == null || nome.trim().isEmpty() ? "Jogador" : nome.trim(), pontos));
        entradas.sort(Comparator.comparingInt(Entrada::getPontos).reversed()
                .thenComparing(Entrada::getNome, String.CASE_INSENSITIVE_ORDER));

        try {
            Files.createDirectories(CAMINHO_RANKING.getParent());
            try (BufferedWriter escritor = Files.newBufferedWriter(CAMINHO_RANKING)) {
                int limite = Math.min(10, entradas.size());
                for (int indice = 0; indice < limite; indice++) {
                    Entrada entrada = entradas.get(indice);
                    escritor.write(entrada.getNome() + ";" + entrada.getPontos());
                    escritor.newLine();
                }
            }
        } catch (IOException excecao) {
            System.out.println("Nao foi possivel salvar o ranking.");
        }
    }

    public static void exibir() {
        List<Entrada> entradas = carregar();
        System.out.println();
        System.out.println("========== RANKING ==========");

        if (entradas.isEmpty()) {
            System.out.println("Nenhuma pontuacao registrada.");
            return;
        }

        for (int indice = 0; indice < entradas.size(); indice++) {
            Entrada entrada = entradas.get(indice);
            System.out.printf("%2d. %-20s %d pontos%n", indice + 1,
                    entrada.getNome(), entrada.getPontos());
        }
    }

    private static List<Entrada> carregar() {
        List<Entrada> entradas = new ArrayList<>();

        if (!Files.exists(CAMINHO_RANKING)) {
            return entradas;
        }

        try (BufferedReader leitor = Files.newBufferedReader(CAMINHO_RANKING)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                String[] partes = linha.split(";", -1);
                if (partes.length == 2) {
                    try {
                        entradas.add(new Entrada(partes[0].trim(), Integer.parseInt(partes[1].trim())));
                    } catch (NumberFormatException ignorada) {
                        // Ignora linhas invalidas no arquivo de ranking.
                    }
                }
            }
        } catch (IOException excecao) {
            System.out.println("Nao foi possivel ler o ranking.");
        }

        entradas.sort(Comparator.comparingInt(Entrada::getPontos).reversed()
                .thenComparing(Entrada::getNome, String.CASE_INSENSITIVE_ORDER));
        return entradas;
    }

    private static class Entrada {
        private final String nome;
        private final int pontos;

        private Entrada(String nome, int pontos) {
            this.nome = nome;
            this.pontos = pontos;
        }

        private String getNome() {
            return nome;
        }

        private int getPontos() {
            return pontos;
        }
    }
}
