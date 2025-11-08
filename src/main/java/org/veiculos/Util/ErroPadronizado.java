package org.veiculos.Util;

public class ErroPadronizado {
    private String codigo;
    private String mensagem;

    public ErroPadronizado(String codigo, String mensagem) {
        this.codigo = codigo;
        this.mensagem = mensagem;
    }

    public String getCodigo() { return codigo; }
    public String getMensagem() { return mensagem; }
}
