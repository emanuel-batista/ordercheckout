package org.ordercheckout.enums;

public enum RegiaoDeEntrega {
    CAPITAL(1),
    INTERIOR(2);

    private final int codigo;

    RegiaoDeEntrega(int codigo) {
        this.codigo = codigo;
    }

    public int getCodigo() {
        return this.codigo;
    }
}
