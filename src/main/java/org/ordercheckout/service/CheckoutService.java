package org.ordercheckout.service;

import org.ordercheckout.enums.Categoria;
import org.ordercheckout.enums.RegiaoDeEntrega;
import org.ordercheckout.enums.Status;
import org.ordercheckout.exception.EstoqueInsuficienteException;
import org.ordercheckout.exception.ProdutoInativoException;
import org.ordercheckout.exception.ValorMinimoPedidoException;
import org.ordercheckout.model.*;

import java.time.LocalDate;

public class CheckoutService {

    public ResultadoCheckout processarPedido(Pedido pedido){
        validarEstoque(pedido);
        validarProdutosAtivos(pedido);

        ResultadoCheckout resultado = new ResultadoCheckout();

        //processamento do valor subtotal
        double somaSubtotal = 0;
        for (ItemPedido itemPedido : pedido.getItens()) {
            somaSubtotal += itemPedido.getTotal();
        }

        resultado.setSubtotal(somaSubtotal);

        //processamento do cupom
        double valorDesconto = 0.0;
        Cupom cupom = pedido.getCupom();

        if(cupom != null && cupom.getDataExpiracao().isAfter(LocalDate.now())){
            // 1. Calcula o desconto baseado no percentual
            double descontoCalculado = somaSubtotal * (cupom.getValorPorcento() / 100.0);

            // 2. Garante que o desconto não passe do teto (lido do cupom)
            valorDesconto = Math.min(descontoCalculado, cupom.getTetoDesconto());
        }

        resultado.setValorDesconto(valorDesconto);

        // processamento do ICMS

        double valorImposto = 0.0;

        for (ItemPedido itemPedido : pedido.getItens()) {
            Produto produto = itemPedido.getProduto();

            if(produto.getCategoria() == Categoria.ELETRONICO){
                valorImposto += itemPedido.getTotal() * 0.18;
            }
        }

        resultado.setValorImposto(valorImposto);

        // processamento do frete

        double valorFrete = 0.0;

        if(somaSubtotal < 200 && pedido.getRegiaoDeEntrega() == RegiaoDeEntrega.INTERIOR){
            valorFrete = 30;
        }else if(somaSubtotal < 200){
            valorFrete = 20;
        }

        resultado.setValorFrete(valorFrete);

        // processamento do cashback

        double valorCashback = 0.0;
        if(valorDesconto == 0.0){
            valorCashback += somaSubtotal * 0.01;
        }

        resultado.setValorCashback(valorCashback);

        // processamento do valor total

        double valorTotal = 0.0;

        valorTotal += valorImposto + valorFrete + somaSubtotal;
        valorTotal -= valorDesconto;

        resultado.setValorTotal(valorTotal);

        if (valorTotal < 10.0){
            throw new ValorMinimoPedidoException(
                    "O valor total do pedido deve ser no mínimo R$ 10,00!"
            );
        }

        return resultado;
    }

    private void validarEstoque(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            Produto produto = item.getProduto();

            if (item.getQuantidade() > produto.getQuantidade()) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente do produto: " + produto.getNome()
                );
            }
        }
    }

    private void validarProdutosAtivos(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            Produto produto = item.getProduto();

            if(produto.getStatus() == Status.INATIVO) {
                throw new ProdutoInativoException(
                        "O produto " + produto.getNome() + " está inativo!"
                );
            }
        }
    }
}