
//Coded by Noah Augusto Tomasini do Nascimento :P
package trabalho.finale.negocio;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa um lançamento financeiro, servindo como classe base
 * para os diferentes tipos de lançamentos do sistema.
 *
 * <p>
 * Armazena informações como identificador, data, descrição e valor.
 * É uma classe abstrata, portanto não pode ser instanciada diretamente.
 * Suas subclasses devem implementar o cálculo do impacto no saldo.
 * </p>
 *
 * @author Noah Augusto Tomasini do Nascimento
 */
public abstract class Lancamento {

    /** Identificador único do lançamento. */
    private int id;

    /** Data em que o lançamento foi realizado. */
    private LocalDate data;

    /** Descrição opcional do lançamento. */
    private String descricao;

    /** Valor monetário do lançamento. */
    private BigDecimal valor;

    // Esse tipo de variável funciona melhor com funções
    // financeiras pois respeita uma quantidade maior de casas

    /**
     * Constrói um lançamento financeiro com os dados informados.
     *
     * @param id        identificador do lançamento
     * @param data      data do lançamento
     * @param descricao descrição do lançamento
     * @param valor     valor monetário do lançamento
     * @throws IllegalArgumentException caso a data seja nula ou
     *                                  o valor seja nulo, zero ou negativo
     */
    public Lancamento(int id, LocalDate data, String descricao, BigDecimal valor) {
        setData(data);
        setDescricao(descricao);
        setValor(valor);
        this.id = id;
    }

    /**
     * Define a data do lançamento.
     *
     * @param data nova data do lançamento
     * @throws IllegalArgumentException caso a data seja nula
     */
    public void setData(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("Data deve ser informada.");
        }
        this.data = data;
    }

    /**
     * Retorna a data do lançamento.
     *
     * @return data do lançamento
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * Define a descrição do lançamento.
     *
     * @param descricao nova descrição do lançamento
     */
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna a descrição do lançamento.
     *
     * @return descrição do lançamento
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Define o valor monetário do lançamento.
     *
     * @param valor novo valor do lançamento
     * @throws IllegalArgumentException caso o valor seja nulo,
     *                                  zero ou negativo
     */
    public void setValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do lançamento deve ser maior que zero.");
        }
        // compareTo BigDecimal.ZERO retorna 3 valores, 1 se é maior que zero,
        // 0 se é igual a zero e -1 se for menor que zero
        this.valor = valor;
    }

    /**
     * Retorna o valor monetário do lançamento.
     *
     * @return valor do lançamento
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
     * Define o identificador do lançamento.
     *
     * @param id novo identificador do lançamento
     */
    void setId(int id) {
        this.id = id;
        // validado em gerenciador lançamentos
    }

    /**
     * Retorna o identificador do lançamento.
     *
     * @return identificador do lançamento
     */
    public int getId() {
        return id;
    }

    /**
     * Calcula o impacto financeiro do lançamento no saldo.
     *
     * <p>
     * O resultado depende do tipo de lançamento: receitas possuem
     * impacto positivo e despesas possuem impacto negativo.
     * </p>
     *
     * @return impacto do lançamento no saldo
     */
    public abstract BigDecimal getImpactoNoSaldo();

    // método necessário para retornar valor do saldo
    // total ou acumulado, positivo ou negativo
}
