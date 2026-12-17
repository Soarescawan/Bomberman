import java.io.Serializable;

abstract class Entidade implements Destrutivel, Serializable {
    private static final long serialVersionUID = 1L;
    private Posicao posicao;

    protected Entidade(Posicao posicao) {
        this.posicao = posicao;
    }

    public Posicao getPosicao() {
        return posicao;
    }

    public void setPosicao(Posicao posicao) {
        this.posicao = posicao;
    }

    @Override
    public abstract void receberExplosao(Jogo jogo);
}
