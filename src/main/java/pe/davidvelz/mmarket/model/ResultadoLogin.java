package pe.davidvelz.mmarket.model;

public class ResultadoLogin {

    private final EstadoLogin estado;
    private final Usuario usuario;
    private final int intentosRestantes;

    public ResultadoLogin(EstadoLogin estado, Usuario usuario, int intentosRestantes) {
        this.estado = estado;
        this.usuario = usuario;
        this.intentosRestantes = intentosRestantes;
    }

    public EstadoLogin getEstado() { return estado; }
    public Usuario getUsuario() { return usuario; }
    public int getIntentosRestantes() { return intentosRestantes; }
    public boolean esValido() { return estado == EstadoLogin.OK; }
}
