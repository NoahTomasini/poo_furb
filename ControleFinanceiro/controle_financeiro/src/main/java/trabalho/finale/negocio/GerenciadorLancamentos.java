//Coded by Noah Augusto Tomasini do Nascimento :P
package trabalho.finale.negocio;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
//regra ids: se excluir um lançamento, o id
//não é mais válido para novos lançamentos
public class GerenciadorLancamentos {
    private ArrayList<Lancamento> lancamentos;
        private int idsLancamentos = 0;
        public GerenciadorLancamentos() {
            lancamentos = new ArrayList<>();
        }
    public void restaurarDados(ArrayList<Lancamento> dados, int ultimoId) {
        if (dados == null) {
            throw new IllegalArgumentException("Dados inválidos, esse arquivo não possui nenhum lançamento.");
        }
        for (Lancamento lancamento : dados) {
            if (lancamento == null || lancamento.getId() <= 0 || lancamento.getId() > ultimoId) {
            //verifica se existe lançamento nulo, se algum id não é válido e se o último id registrado está correto    
                throw new IllegalArgumentException("Existem lançamentos corrompidos nesse arquivo.");
            }
        }
        this.lancamentos = new ArrayList<>(dados);//cria uma cópia dos dados salvos
        //e substitui a lista de lançamentos pela cópia
        this.idsLancamentos = ultimoId;//cria uma cópia do último id informado
        //e substitui a contagem de ids pela cópia
    }
    public ArrayList<Lancamento> listarTodos() {
        return new ArrayList<>(lancamentos);
    }//lançamentos para a persistência
    public int getUltimoId() {
        return idsLancamentos;
    }//contagem de ids para a persistência
    private int gerarID() {
        idsLancamentos += 1;
        int idLancamento = idsLancamentos;
        return idLancamento;
    }
    public void gerarReceita(LocalDate data, String descricao, BigDecimal valor, CategoriaReceita categoria) {
        Receita receita = new Receita(0, data, descricao, valor, categoria);
        //id temporário para validação dos demais dados.
        receita.setId(gerarID());
        adicionarLancamento(receita);
    }
    public void gerarDespesa(LocalDate data, String descricao, BigDecimal valor, CategoriaDespesa categoria) {
        Despesa despesa = new Despesa(0, data, descricao, valor, categoria);
        //id temporário para validação dos demais dados.
        despesa.setId(gerarID());
        adicionarLancamento(despesa);
    }
    private void adicionarLancamento(Lancamento lancamento){
        if (lancamento == null){
            throw new IllegalArgumentException("Lançamento inválido.");
        }
        lancamentos.add(lancamento);
    }
    public void removerLancamento(int id){
        for (int iterado = 0; iterado < lancamentos.size(); iterado++) {
            if (lancamentos.get(iterado).getId() == id) {
                lancamentos.remove(iterado);
                return;
            }
        }
        throw new IllegalArgumentException("Lançamento não encontrado.");
    }
    public void editarLancamento(int id, LocalDate data, String descricao, BigDecimal valor, CategoriaLancamento categoria) {
        Lancamento atual = buscarLancamento(id);
        Lancamento atualizado;
        if (atual instanceof Receita) {
            atualizado = new Receita(id, data, descricao, valor, categoria);
        } else {
            atualizado = new Despesa(id, data, descricao, valor, categoria);
        }
        lancamentos.set(lancamentos.indexOf(atual), atualizado);
    }
    public BigDecimal calcularSaldoAteHoje() {
        BigDecimal saldo = BigDecimal.ZERO;
        //seta o valor em zero
        for (Lancamento lancamento : lancamentos) {
            if (!lancamento.getData().isAfter(LocalDate.now())) {
        //confirma que a data não é futura 
                saldo = saldo.add(lancamento.getImpactoNoSaldo());
        //utiliza do método que define se o valor é negativo ou
        //positivo no saldo.    
            }
        }
        return saldo;
    }
    public BigDecimal calcularSaldoGeral() {
        BigDecimal saldo = BigDecimal.ZERO;
        for (Lancamento lancamento : lancamentos) {
            saldo = saldo.add(lancamento.getImpactoNoSaldo());
        //mesmo que o de cima, sem a validação da data
        }
        return saldo;
    }
    public ArrayList<Lancamento> listarReceitas() {
        ArrayList<Lancamento> receitas = new ArrayList<>();
        for (Lancamento lancamento : lancamentos) {
            if (lancamento instanceof Receita) {
                receitas.add(lancamento);
            }
        }
        return receitas;
    }
    public ArrayList<Lancamento> listarDespesas() {
        ArrayList<Lancamento> despesas = new ArrayList<>();
        for (Lancamento lancamento : lancamentos) {
            if (lancamento instanceof Despesa) {
                despesas.add(lancamento);
            }
        }
        return despesas;
    }
    public ArrayList<Lancamento> gerarExtrato() {
        //pega a lista de lançamentos
        ArrayList<Lancamento> extrato = new ArrayList<>(lancamentos);
        //collections = biblioteca do java para 'coleções'
        //como listas, com métodos gerenciadores
        Collections.sort(extrato, Comparator
        //Comparator = define os critérios de arranjo
            .comparing(Lancamento::getData)
            //compara por data (mais antigas primeiro)
            .thenComparing(lancamento -> lancamento instanceof Despesa)
            //se necessário, entre as datas iguais, coloca primeiro 
            //as receitas
            .thenComparing(Lancamento::getValor)
            //se o tipo não desempatar, ele separa por valor
            //(menores primeiro)
            .thenComparing(Lancamento::getId));
            //por último, caso tenhamos dois lancamentos visualmente iguais
            //ele separa por id
        return extrato;
    }
    public Lancamento buscarLancamento(int id) {
        for (Lancamento lancamento : lancamentos) {
            if (lancamento.getId() == id) {
                return lancamento;
            }
        }
        throw new IllegalArgumentException("Lançamento não encontrado.");
    }
}