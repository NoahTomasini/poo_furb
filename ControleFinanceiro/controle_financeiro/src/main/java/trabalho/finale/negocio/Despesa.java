//Coded by Noah Augusto Tomasini do Nascimento :P
package trabalho.finale.negocio;
import java.time.LocalDate;
import java.math.BigDecimal;

public class Despesa extends Lancamento {
    private CategoriaLancamento categoria;

    public Despesa(int id, LocalDate data, String descricao, BigDecimal valor, CategoriaLancamento categoria) {
        super(id, data, descricao, valor);
        setCategoria(categoria);
    }
    public void setCategoria(CategoriaLancamento categoria) {
        if (!(categoria instanceof CategoriaDespesa)) {
            throw new IllegalArgumentException("Categoria inválida para despesa.");
        }
        this.categoria = categoria;
    }
    
    public CategoriaLancamento getCategoria() {
        return categoria;
    }
    @Override
    public BigDecimal getImpactoNoSaldo() {
        return getValor().negate();
    }
}