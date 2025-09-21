package org.ordercheckout.enums;

public enum Categoria {

    ELETRONICO(1),
    MODA(2),
    SAUDE(3),
    LIVRO(4),
    OUTROS(5);

    private final int codigo; // 1. Campo para armazenar o valor

    /**
     * 2. Construtor que recebe um inteiro.
     * Construtores de enum são sempre privados (private).
     */
    Categoria(int codigo) {
        this.codigo = codigo;
    }

    /**
     * 3. (Opcional) Método para acessar o código da categoria.
     */
    public int getCodigo() {
        return this.codigo;
    }
}