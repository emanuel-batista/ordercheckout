package org.ordercheckout.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.ordercheckout.enums.Categoria;
import org.ordercheckout.enums.RegiaoDeEntrega;
import org.ordercheckout.enums.Status;
import org.ordercheckout.exception.EstoqueInsuficienteException;
import org.ordercheckout.exception.ProdutoInativoException;
import org.ordercheckout.model.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CheckoutServiceTest {

    private CheckoutService checkoutService;

    // Produtos reutilizáveis para os testes
    private Produto livro;
    private Produto celular;
    private Produto camiseta;

    @BeforeEach
    void setUp() {
        // Este método é executado antes de cada @Test
        this.checkoutService = new CheckoutService();

        // Inicializa produtos comuns para manter os testes limpos
        livro = new Produto(1, "O Senhor dos Anéis", "Livro", Categoria.LIVRO, 80.00, 10, Status.ATIVO);
        celular = new Produto(2, "Smartphone Top", "Celular", Categoria.ELETRONICO, 1500.00, 5, Status.ATIVO);
        camiseta = new Produto(3, "Camiseta Básica", "Roupa", Categoria.MODA, 40.00, 20, Status.ATIVO);
    }

    @Test
    @DisplayName("Deve calcular corretamente um pedido simples com frete e cashback")
    void deveCalcularPedidoSimplesCorretamente() {
        // Arrange
        Pedido pedido = new Pedido();
        pedido.setItens(List.of(new ItemPedido(livro, 1)));
        pedido.setRegiaoDeEntrega(RegiaoDeEntrega.CAPITAL);

        // Act
        ResultadoCheckout resultado = checkoutService.processarPedido(pedido);

        // Assert
        assertEquals(80.00, resultado.getSubtotal());
        assertEquals(0.0, resultado.getValorImposto());
        assertEquals(20.0, resultado.getValorFrete());
        assertEquals(0.0, resultado.getValorDesconto());
        assertEquals(0.80, resultado.getValorCashback()); // 1% de 80.00
        assertEquals(100.00, resultado.getValorTotal()); // 80 (subtotal) + 20 (frete)
    }

    @Test
    @DisplayName("Deve aplicar frete grátis para subtotais de R$ 200 ou mais")
    void deveAplicarFreteGratisParaSubtotalAcimaDe200() {
        // Arrange
        Pedido pedido = new Pedido();
        pedido.setItens(List.of(new ItemPedido(livro, 3))); // 3 * 80 = 240.00
        pedido.setRegiaoDeEntrega(RegiaoDeEntrega.CAPITAL);

        // Act
        ResultadoCheckout resultado = checkoutService.processarPedido(pedido);

        // Assert
        assertEquals(240.00, resultado.getSubtotal());
        assertEquals(0.0, resultado.getValorFrete(), "O frete deveria ser grátis.");
        assertEquals(2.40, resultado.getValorCashback());
        assertEquals(240.00, resultado.getValorTotal()); // 240 (subtotal) + 2.40 (cashback não entra na soma final, é um benefício)
    }

    @Test
    @DisplayName("Deve aplicar frete de R$ 30 para região INTERIOR com subtotal abaixo de R$ 200")
    void deveAplicarFreteDeInteriorParaSubtotalAbaixoDe200() {
        // Arrange
        Pedido pedido = new Pedido();
        pedido.setItens(List.of(new ItemPedido(camiseta, 2))); // 2 * 40 = 80.00
        pedido.setRegiaoDeEntrega(RegiaoDeEntrega.INTERIOR);

        // Act
        ResultadoCheckout resultado = checkoutService.processarPedido(pedido);

        // Assert
        assertEquals(80.00, resultado.getSubtotal());
        assertEquals(30.0, resultado.getValorFrete(), "O frete para interior deveria ser R$ 30.");
        assertEquals(110.00, resultado.getValorTotal()); // 80 (subtotal) + 30 (frete)
    }

    @Test
    @DisplayName("Deve aplicar cupom de desconto válido")
    void deveAplicarCupomDeDescontoValido() {
        // Arrange
        Cupom cupom10pct = new Cupom(1, 10, 50.0, LocalDate.now().plusDays(1)); // 10% de desconto, teto de 50
        Pedido pedido = new Pedido();
        pedido.setItens(List.of(new ItemPedido(livro, 2))); // Subtotal = 160.00
        pedido.setCupom(cupom10pct);
        pedido.setRegiaoDeEntrega(RegiaoDeEntrega.CAPITAL);

        // Act
        ResultadoCheckout resultado = checkoutService.processarPedido(pedido);

        // Assert
        assertEquals(16.0, resultado.getValorDesconto(), "O desconto de 10% sobre 160 deveria ser 16.");
        assertEquals(0.0, resultado.getValorCashback(), "Não deve haver cashback com cupom.");
        assertEquals(164.00, resultado.getValorTotal()); // 160 (subtotal) - 16 (desconto) + 20 (frete)
    }

    @Test
    @DisplayName("Deve respeitar o teto do cupom de desconto")
    void deveRespeitarTetoDoCupomDeDesconto() {
        // Arrange
        Cupom cupom20pct = new Cupom(1, 20, 30.0, LocalDate.now().plusDays(1)); // 20% de desconto, teto de 30
        Pedido pedido = new Pedido();
        pedido.setItens(List.of(new ItemPedido(livro, 3))); // Subtotal = 240.00
        pedido.setCupom(cupom20pct);
        pedido.setRegiaoDeEntrega(RegiaoDeEntrega.CAPITAL);
        // 20% de 240 = 48, que é maior que o teto de 30

        // Act
        ResultadoCheckout resultado = checkoutService.processarPedido(pedido);

        // Assert
        assertEquals(30.0, resultado.getValorDesconto(), "O desconto deveria ser limitado pelo teto de R$ 30.");
        assertEquals(0.0, resultado.getValorFrete(), "O frete é grátis pois subtotal > 200.");
        assertEquals(210.00, resultado.getValorTotal()); // 240 (subtotal) - 30 (desconto)
    }

    @Test
    @DisplayName("Não deve aplicar cupom expirado")
    void naoDeveAplicarCupomExpirado() {
        // Arrange
        Cupom cupomExpirado = new Cupom(1, 20, 50.0, LocalDate.now().minusDays(1)); // Expirou ontem
        Pedido pedido = new Pedido();
        pedido.setItens(List.of(new ItemPedido(livro, 2))); // Subtotal = 160.00
        pedido.setCupom(cupomExpirado);
        pedido.setRegiaoDeEntrega(RegiaoDeEntrega.CAPITAL);

        // Act
        ResultadoCheckout resultado = checkoutService.processarPedido(pedido);

        // Assert
        assertEquals(0.0, resultado.getValorDesconto(), "Cupom expirado não deve conceder desconto.");
        assertEquals(1.60, resultado.getValorCashback(), "Cashback deve ser aplicado se o cupom for inválido.");
        assertEquals(180.00, resultado.getValorTotal()); // 160 (subtotal) + 20 (frete)
    }

    @Test
    @DisplayName("Deve calcular imposto ICMS de 18% apenas para produtos eletrônicos")
    void deveCalcularImpostoApenasParaEletronicos() {
        // Arrange
        Pedido pedido = new Pedido();
        // Um item eletrônico e um item de outra categoria
        pedido.setItens(List.of(
                new ItemPedido(celular, 1), // 1500.00
                new ItemPedido(camiseta, 1)  // 40.00
        ));
        pedido.setRegiaoDeEntrega(RegiaoDeEntrega.CAPITAL);
        // Subtotal = 1540.00

        // Act
        ResultadoCheckout resultado = checkoutService.processarPedido(pedido);

        // Assert
        // Imposto é 18% sobre o valor do celular: 1500 * 0.18 = 270.00
        assertEquals(270.00, resultado.getValorImposto(), "O imposto deve ser calculado apenas sobre o eletrônico.");
        assertEquals(0.0, resultado.getValorFrete(), "Frete grátis pois subtotal > 200.");
        assertEquals(15.40, resultado.getValorCashback());
        assertEquals(1810.00, resultado.getValorTotal()); // 1540 (subtotal) + 270 (imposto)
    }

    @Test
    @DisplayName("Deve lançar EstoqueInsuficienteException ao tentar comprar mais do que o estoque")
    void deveLancarExcecaoParaEstoqueInsuficiente() {
        // Arrange
        Pedido pedido = new Pedido();
        // Quer comprar 11, mas só tem 10 no estoque
        pedido.setItens(List.of(new ItemPedido(livro, 11)));

        // Act & Assert
        // Verifica se a exceção correta é lançada
        assertThrows(EstoqueInsuficienteException.class, () -> {
            checkoutService.processarPedido(pedido);
        });
    }

    @Test
    @DisplayName("Deve lançar ProdutoInativoException ao tentar comprar um produto inativo")
    void deveLancarExcecaoParaProdutoInativo() {
        // Arrange
        Produto produtoInativo = new Produto(4, "Produto Quebrado", "Item", Categoria.OUTROS, 50.0, 20, Status.INATIVO);
        Pedido pedido = new Pedido();
        pedido.setItens(List.of(new ItemPedido(produtoInativo, 1)));

        // Act & Assert
        assertThrows(ProdutoInativoException.class, () -> {
            checkoutService.processarPedido(pedido);
        });
    }

    @Test
    @DisplayName("Deve lançar exceção quando o total final for menor que R$ 10")
    void deveLancarExcecaoParaTotalFinalMenorQueDez() {
        // Arrange
        Produto produtoBarato = new Produto(5, "Chiclete", "Doce", Categoria.OUTROS, 0.50, 100, Status.ATIVO);
        // O frete de 20.00 faria o total passar, então precisamos de um cupom forte.
        Cupom cupomForte = new Cupom(1, 90, 100.0, LocalDate.now().plusDays(1)); // 90%

        Pedido pedido = new Pedido();
        pedido.setItens(List.of(new ItemPedido(produtoBarato, 10))); // Subtotal = 5.00
        pedido.setCupom(cupomForte);
        pedido.setRegiaoDeEntrega(RegiaoDeEntrega.CAPITAL);
        // Total = 5 (sub) - 4.5 (desc) + 20 (frete) = 20.50. Cenário não funciona.

        // Novo cenário: Subtotal alto, com desconto que o derruba pra menos de 10
        Produto produtoMedio = new Produto(6, "Caneta", "Item", Categoria.OUTROS, 25.0, 10, Status.ATIVO);
        pedido.setItens(List.of(new ItemPedido(produtoMedio, 1)));
        // Total = 25 (sub) - 22.5 (desc) + 20 (frete) = 22.5. Ainda não.

        // Cenário correto: um produto barato com frete grátis e desconto
        Produto produto250 = new Produto(7, "Produto Caro", "Item", Categoria.OUTROS, 250.0, 1, Status.ATIVO);
        Cupom cupom98pct = new Cupom(2, 98, 300.0, LocalDate.now().plusDays(1)); // 98%

        Pedido pedidoFinal = new Pedido();
        pedidoFinal.setItens(List.of(new ItemPedido(produto250, 1)));
        pedidoFinal.setCupom(cupom98pct);
        pedidoFinal.setRegiaoDeEntrega(RegiaoDeEntrega.CAPITAL);
        // Subtotal = 250. Frete = 0. Desconto 98% de 250 = 245. Total = 250 - 245 = 5.00

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            checkoutService.processarPedido(pedidoFinal);
        });
    }
}
