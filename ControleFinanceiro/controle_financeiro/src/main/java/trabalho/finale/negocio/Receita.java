//Coded by Noah Augusto Tomasini do Nascimento :P
package trabalho.finale.negocio;
import java.time.LocalDate;
import java.math.BigDecimal;

public class Receita extends Lancamento {
    private CategoriaLancamento categoria;

    public Receita(int id, LocalDate data, String descricao, BigDecimal valor, CategoriaLancamento categoria) {
        super(id, data, descricao, valor);
        setCategoria(categoria);
    }
    public void setCategoria(CategoriaLancamento categoria) {
        if (!(categoria instanceof CategoriaReceita)) {
            throw new IllegalArgumentException("Categoria inválida para receita.");
        }
        this.categoria = categoria;
    }
    public CategoriaLancamento getCategoria() {
        return categoria;
    }
    @Override
    public BigDecimal getImpactoNoSaldo() {
        return getValor();
    }
}