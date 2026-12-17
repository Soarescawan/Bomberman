import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

class SalvamentoJogo {
    public static void salvar(Jogo jogo, Path caminho) {
        if (jogo == null) {
            System.out.println("Nao existe jogo para salvar.");
            return;
        }

        try {
            Files.createDirectories(caminho.getParent());
            try (ObjectOutputStream saida = new ObjectOutputStream(
                    Files.newOutputStream(caminho))) {
                saida.writeObject(jogo);
                saida.flush();
            }
            System.out.println("Jogo salvo em " + caminho + ".");
        } catch (IOException excecao) {
            System.out.println("Nao foi possivel salvar o jogo.");
        }
    }

    public static Jogo carregar(Path caminho) {
        if (!Files.exists(caminho)) {
            return null;
        }

        try (ObjectInputStream entrada = new ObjectInputStream(
                Files.newInputStream(caminho))) {
            Object objeto = entrada.readObject();
            if (objeto instanceof Jogo) {
                return (Jogo) objeto;
            }
        } catch (IOException | ClassNotFoundException | ClassCastException excecao) {
            return null;
        }
        return null;
    }
}
