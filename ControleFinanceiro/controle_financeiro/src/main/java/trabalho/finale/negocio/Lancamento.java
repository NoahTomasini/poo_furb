//Coded by Noah Augusto Tomasini do Nascimento :P
package trabalho.finale.negocio;
import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Lancamento {
    private int id;
    private LocalDate data;
    private String descricao;
    private BigDecimal valor;
    //Esse tipo de variável funciona melhor com funções
    //financeiras pois respeita uma quantidade maior de casas
    public Lancamento(int id, LocalDate data, String descricao, BigDecimal valor) {
        setData(data);
        setDescricao(descricao);
        setValor(valor);
        this.id = id;
    }
    public void setData(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("Data deve ser informada.");
        }
        this.data = data;
    }
    public LocalDate getData() {
        return data;
    }
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    public String getDescricao() {
        return descricao;
    }
    public void setValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do lançamento deve ser maior que zero.");
        }
        //compareTo BigDecimal.ZERO retorna 3 valores, 1 se é maior que zero,
        //0 se é igual a zero e -1 se for menor que zero
        this.valor = valor;
    }
    public BigDecimal getValor() {
        return valor;
    }
    void setId(int id) {
        this.id = id;
        //validado em gerenciador lançamentos
    }
    public int getId() {
        return id;
    }
    public abstract BigDecimal getImpactoNoSaldo();
    //método necessário para retornar valor do saldo
    //total ou acumulado, positivo ou negativo
}
