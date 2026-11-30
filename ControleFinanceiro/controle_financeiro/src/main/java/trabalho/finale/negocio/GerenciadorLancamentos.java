
//Coded by Noah Augusto Tomasini do Nascimento :P
package trabalho.finale.negocio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Gerencia os lançamentos financeiros do sistema, incluindo receitas e despesas.
 * 
 * Centraliza operações de cadastro, edição, remoção, consulta,
 * cálculo de saldos e geração de extratos.
 *
 * @author Noah Augusto Tomasini do Nascimento
 */
public class GerenciadorLancamentos {
    /**
     * Lista que armazena todos os lançamentos financeiros do sistema.
     */
    private ArrayList<Lancamento> lancamentos;

    /**
     * Armazena o último ID utilizado para identificar os lançamentos.
     * IDs removidos não são reutilizados.
     */
    private int idsLancamentos = 0;

    /**
     * Inicializa o gerenciador com uma lista vazia de lançamentos.
     */
    public GerenciadorLancamentos() {
        lancamentos = new ArrayList<>();
    }

    /**
     * Restaura os lançamentos e o último ID utilizado a partir dos dados salvos.
     *
     * @param dados lista de lançamentos recuperados
     * @param ultimoId último ID registrado na persistência
     * @throws IllegalArgumentException caso a lista seja nula ou contenha
     * lançamentos inválidos
     */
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

    /**
     * Retorna uma cópia da lista completa de lançamentos.
     *
     * @return nova lista contendo todos os lançamentos
     */
    public ArrayList<Lancamento> listarTodos() {
        return new ArrayList<>(lancamentos);
    }//lançamentos para a persistência

    /**
     * Retorna o último ID utilizado pelo gerenciador.
     *
     * @return último ID registrado
     */
    public int getUltimoId() {
        return idsLancamentos;
    }//contagem de ids para a persistência

    /**
     * Gera um novo ID sequencial para um lançamento.
     *
     * @return novo ID gerado
     */
    private int gerarID() {
        idsLancamentos += 1;
        int idLancamento = idsLancamentos;
        return idLancamento;
    }

    /**
     * Cria e adiciona uma nova receita ao gerenciador.
     *
     * @param data data da receita
     * @param descricao descrição da receita
     * @param valor valor da receita
     * @param categoria categoria da receita
     */
    public void gerarReceita(LocalDate data, String descricao, BigDecimal valor, CategoriaReceita categoria) {
        Receita receita = new Receita(0, data, descricao, valor, categoria);
        //id temporário para validação dos demais dados.
        receita.setId(gerarID());
        adicionarLancamento(receita);
    }

    /**
     * Cria e adiciona uma nova despesa ao gerenciador.
     *
     * @param data data da despesa
     * @param descricao descrição da despesa
     * @param valor valor da despesa
     * @param categoria categoria da despesa
     */
    public void gerarDespesa(LocalDate data, String descricao, BigDecimal valor, CategoriaDespesa categoria) {
        Despesa despesa = new Despesa(0, data, descricao, valor, categoria);
        //id temporário para validação dos demais dados.
        despesa.setId(gerarID());
        adicionarLancamento(despesa);
    }

    /**
     * Adiciona um lançamento à lista interna do gerenciador.
     *
     * @param lancamento lançamento que será adicionado
     * @throws IllegalArgumentException caso o lançamento seja nulo
     */
    private void adicionarLancamento(Lancamento lancamento){
        if (lancamento == null){
            throw new IllegalArgumentException("Lançamento inválido.");
        }
        lancamentos.add(lancamento);
    }

    /**
     * Remove um lançamento com base no ID informado.
     *
     * @param id identificador do lançamento que será removido
     * @throws IllegalArgumentException caso não exista lançamento com o ID informado
     */
    public void removerLancamento(int id){
        for (int iterado = 0; iterado < lancamentos.size(); iterado++) {
            if (lancamentos.get(iterado).getId() == id) {
                lancamentos.remove(iterado);
                return;
            }
        }
        throw new IllegalArgumentException("Lançamento não encontrado.");
    }

    /**
     * Atualiza os dados de um lançamento existente, preservando seu ID e tipo.
     *
     * @param id identificador do lançamento que será editado
     * @param data nova data do lançamento
     * @param descricao nova descrição do lançamento
     * @param valor novo valor do lançamento
     * @param categoria nova categoria do lançamento
     * @throws IllegalArgumentException caso o lançamento não seja encontrado
     * ou algum dado informado seja inválido
     */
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

    /**
     * Calcula o saldo considerando somente lançamentos realizados até a data atual.
     *
     * @return saldo acumulado até hoje
     */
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

    /**
     * Calcula o saldo considerando todos os lançamentos, inclusive os futuros.
     *
     * @return saldo geral de todos os lançamentos
     */
    public BigDecimal calcularSaldoGeral() {
        BigDecimal saldo = BigDecimal.ZERO;
        for (Lancamento lancamento : lancamentos) {
            saldo = saldo.add(lancamento.getImpactoNoSaldo());
        //mesmo que o de cima, sem a validação da data
        }
        return saldo;
    }

    /**
     * Retorna uma lista contendo somente os lançamentos do tipo Receita.
     *
     * @return lista de receitas
     */
    public ArrayList<Lancamento> listarReceitas() {
        ArrayList<Lancamento> receitas = new ArrayList<>();
        for (Lancamento lancamento : lancamentos) {
            if (lancamento instanceof Receita) {
                receitas.add(lancamento);
            }
        }
        return receitas;
    }

    /**
     * Retorna uma lista contendo somente os lançamentos do tipo Despesa.
     *
     * @return lista de despesas
     */
    public ArrayList<Lancamento> listarDespesas() {
        ArrayList<Lancamento> despesas = new ArrayList<>();
        for (Lancamento lancamento : lancamentos) {
            if (lancamento instanceof Despesa) {
                despesas.add(lancamento);
            }
        }
        return despesas;
    }

    /**
     * Gera uma cópia dos lançamentos ordenada para apresentação do extrato.
     *
     * A ordenação considera data crescente, receitas antes de despesas
     * em datas iguais, valor crescente e ID crescente.
     *
     * @return lista ordenada de lançamentos
     */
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

    /**
     * Busca um lançamento pelo seu identificador.
     *
     * @param id identificador do lançamento procurado
     * @return lançamento correspondente ao ID informado
     * @throws IllegalArgumentException caso não exista lançamento com o ID informado
     */
    public Lancamento buscarLancamento(int id) {
        for (Lancamento lancamento : lancamentos) {
            if (lancamento.getId() == id) {
                return lancamento;
            }
        }
        throw new IllegalArgumentException("Lançamento não encontrado.");
    }
}
