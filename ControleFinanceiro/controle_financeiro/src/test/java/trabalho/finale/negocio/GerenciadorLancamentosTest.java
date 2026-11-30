//Coded by Noah Augusto Tomasini do Nascimento :P

package trabalho.finale.negocio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class GerenciadorLancamentosTest {

    private GerenciadorLancamentos gerenciador;

    @BeforeEach
    public void preparar() {
        gerenciador = new GerenciadorLancamentos();
    }

    @Test
    public void testarCadastroReceita() {
        gerenciador.gerarReceita(
            LocalDate.of(2026, 11, 28),
            "Salário",
            new BigDecimal("3000.00"),
            CategoriaReceita.SALARIO
        );

        Lancamento lancamento = gerenciador.buscarLancamento(1);

        assertTrue(lancamento instanceof Receita);
        assertEquals(new BigDecimal("3000.00"), lancamento.getValor());
    }

    @Test
    public void testarCadastroDespesa() {
        gerenciador.gerarDespesa(
            LocalDate.of(2026, 11, 28),
            "Alimentação",
            new BigDecimal("200.00"),
            CategoriaDespesa.ALIMENTACAO
        );

        Lancamento lancamento = gerenciador.buscarLancamento(1);

        assertTrue(lancamento instanceof Despesa);
        assertEquals(new BigDecimal("-200.00"),
                     lancamento.getImpactoNoSaldo());
    }

    @Test
    public void testarGeracaoDeIds() {
        gerenciador.gerarReceita(
            LocalDate.now(), "Salário",
            new BigDecimal("3000"),
            CategoriaReceita.SALARIO
        );

        gerenciador.gerarDespesa(
            LocalDate.now(), "Alimentação",
            new BigDecimal("100"),
            CategoriaDespesa.ALIMENTACAO
        );

        assertEquals(1, gerenciador.buscarLancamento(1).getId());
        assertEquals(2, gerenciador.buscarLancamento(2).getId());
    }

    @Test
    public void testarBuscaPorIdInexistente() {
        assertThrows(IllegalArgumentException.class, () -> {
            gerenciador.buscarLancamento(99);
        });
    }

    @Test
    public void testarRemocao() {
        gerenciador.gerarReceita(
            LocalDate.now(), "Salário",
            new BigDecimal("3000"),
            CategoriaReceita.SALARIO
        );

        gerenciador.removerLancamento(1);

        assertThrows(IllegalArgumentException.class, () -> {
            gerenciador.buscarLancamento(1);
        });
    }

    @Test
    public void testarCalculoDeSaldo() {
        gerenciador.gerarReceita(
            LocalDate.now().minusDays(2), "Salário",
            new BigDecimal("3000.00"),
            CategoriaReceita.SALARIO
        );

        gerenciador.gerarDespesa(
            LocalDate.now().minusDays(1), "Alimentação",
            new BigDecimal("500.00"),
            CategoriaDespesa.ALIMENTACAO
        );

        gerenciador.gerarReceita(
            LocalDate.now().plusDays(2), "Férias",
            new BigDecimal("1000.00"),
            CategoriaReceita.FERIAS
        );

        assertEquals(new BigDecimal("2500.00"),
                     gerenciador.calcularSaldoAteHoje());

        assertEquals(new BigDecimal("3500.00"),
                     gerenciador.calcularSaldoGeral());
    }
    
    @Test
    public void testarListarReceitas() {
        gerenciador.gerarReceita(LocalDate.now(), "Salário",
            new BigDecimal("3000.00"), CategoriaReceita.SALARIO);

        gerenciador.gerarDespesa(LocalDate.now(), "Alimentação",
            new BigDecimal("200.00"), CategoriaDespesa.ALIMENTACAO);

        ArrayList<Lancamento> receitas = gerenciador.listarReceitas();

        assertEquals(1, receitas.size());
        assertTrue(receitas.get(0) instanceof Receita);
    }

    @Test
    public void testarListarDespesas() {
        gerenciador.gerarReceita(LocalDate.now(), "Salário",
            new BigDecimal("3000.00"), CategoriaReceita.SALARIO);

        gerenciador.gerarDespesa(LocalDate.now(), "Alimentação",
            new BigDecimal("200.00"), CategoriaDespesa.ALIMENTACAO);

        ArrayList<Lancamento> despesas = gerenciador.listarDespesas();

        assertEquals(1, despesas.size());
        assertTrue(despesas.get(0) instanceof Despesa);
    }

    @Test
    public void testarEdicaoLancamento() {
        gerenciador.gerarReceita(LocalDate.now(), "Salário",
            new BigDecimal("3000.00"), CategoriaReceita.SALARIO);

        gerenciador.editarLancamento(1, LocalDate.now(), "Novo salário",
            new BigDecimal("4000.00"), CategoriaReceita.FERIAS);

        Lancamento lancamento = gerenciador.buscarLancamento(1);

        assertEquals("Novo salário", lancamento.getDescricao());
        assertEquals(new BigDecimal("4000.00"), lancamento.getValor());
        assertEquals(CategoriaReceita.FERIAS,
            ((Receita) lancamento).getCategoria());
        assertEquals(1, lancamento.getId());
    }

    @Test
    public void testarEdicaoComCategoriaInvalida() {
        gerenciador.gerarReceita(LocalDate.now(), "Salário",
            new BigDecimal("3000.00"), CategoriaReceita.SALARIO);

        assertThrows(IllegalArgumentException.class, () ->
            gerenciador.editarLancamento(1, LocalDate.now(), "Alterado",
                new BigDecimal("4000.00"), CategoriaDespesa.ALIMENTACAO)
        );

        Lancamento lancamento = gerenciador.buscarLancamento(1);

        assertEquals("Salário", lancamento.getDescricao());
        assertEquals(new BigDecimal("3000.00"), lancamento.getValor());
    }

    @Test
    public void testarOrdenacaoExtrato() {
        LocalDate data = LocalDate.of(2026, 11, 28);

        gerenciador.gerarDespesa(data, "Despesa maior",
            new BigDecimal("200.00"), CategoriaDespesa.ALIMENTACAO);

        gerenciador.gerarReceita(data, "Receita maior",
            new BigDecimal("300.00"), CategoriaReceita.SALARIO);

        gerenciador.gerarDespesa(data, "Despesa menor",
            new BigDecimal("50.00"), CategoriaDespesa.TRANSPORTE);

        gerenciador.gerarReceita(data, "Receita menor",
            new BigDecimal("100.00"), CategoriaReceita.FERIAS);

        ArrayList<Lancamento> extrato = gerenciador.gerarExtrato();

        assertEquals(4, extrato.size());

        assertEquals(4, extrato.get(0).getId());
        assertEquals(2, extrato.get(1).getId());
        assertEquals(3, extrato.get(2).getId());
        assertEquals(1, extrato.get(3).getId());
    }

    @Test
    public void testarCadastroComDataNula() {
        assertThrows(IllegalArgumentException.class, () ->
            gerenciador.gerarReceita(null, "Salário",
                new BigDecimal("3000.00"), CategoriaReceita.SALARIO)
        );
    }

    @Test
    public void testarCadastroComValorZero() {
        assertThrows(IllegalArgumentException.class, () ->
            gerenciador.gerarReceita(LocalDate.now(), "Salário",
                BigDecimal.ZERO, CategoriaReceita.SALARIO)
        );
    }

    @Test
    public void testarCadastroComValorNegativo() {
        assertThrows(IllegalArgumentException.class, () ->
            gerenciador.gerarDespesa(LocalDate.now(), "Alimentação",
                new BigDecimal("-50.00"), CategoriaDespesa.ALIMENTACAO)
        );
    }

    @Test
    public void testarCadastroComCategoriaNula() {
        assertThrows(IllegalArgumentException.class, () ->
            gerenciador.gerarReceita(LocalDate.now(), "Salário",
                new BigDecimal("3000.00"), null)
        );
    }
    @Test
    public void testarDesempateExtratoPorId() {
        LocalDate data = LocalDate.of(2026, 11, 28);

        gerenciador.gerarReceita(data, "Receita 1",
            new BigDecimal("100.00"), CategoriaReceita.SALARIO);

        gerenciador.gerarReceita(data, "Receita 2",
            new BigDecimal("100.00"), CategoriaReceita.FERIAS);

        gerenciador.gerarReceita(data, "Receita 3",
            new BigDecimal("100.00"), CategoriaReceita.OUTRAS_RECEITAS);

        ArrayList<Lancamento> extrato = gerenciador.gerarExtrato();

        assertEquals(1, extrato.get(0).getId());
        assertEquals(2, extrato.get(1).getId());
        assertEquals(3, extrato.get(2).getId());
    }
}
