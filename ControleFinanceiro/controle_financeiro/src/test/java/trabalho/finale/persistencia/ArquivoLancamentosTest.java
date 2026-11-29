
package trabalho.finale.persistencia;

import trabalho.finale.negocio.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class ArquivoLancamentosTest {
        @TempDir
        Path pastaTemporaria;

        @Test
        void deveSalvarECarregarLancamentos() throws IOException {
            //cria um arquivo temporário para o teste
            File arquivoCSV = pastaTemporaria.resolve("lancamentos.csv").toFile();

            //cria um gerenciador e adiciona uma receita e uma despesa
            GerenciadorLancamentos gerenciador = new GerenciadorLancamentos();

            gerenciador.gerarReceita(
                LocalDate.of(2026, 11, 20),
                "Salário",
                new BigDecimal("2500.00"),
                CategoriaReceita.SALARIO
            );

            gerenciador.gerarDespesa(
                LocalDate.of(2026, 11, 21),
                "Alimentação",
                new BigDecimal("150.50"),
                CategoriaDespesa.ALIMENTACAO
            );

            //salva os lançamentos no arquivo CSV
            ArquivoLancamentos arquivo = new ArquivoLancamentos(arquivoCSV);
            arquivo.salvar(gerenciador);

            //cria outro gerenciador e recupera os dados salvos
            GerenciadorLancamentos recuperado = new GerenciadorLancamentos();
            arquivo.carregar(recuperado);

            //confirma que os lançamentos foram recuperados corretamente
            assertEquals(2, recuperado.listarTodos().size());
            assertEquals(2, recuperado.getUltimoId());

            Lancamento receita = recuperado.buscarLancamento(1);
            Lancamento despesa = recuperado.buscarLancamento(2);
            assertNotNull(receita);
            assertNotNull(despesa);

            assertInstanceOf(Receita.class, receita);
            assertInstanceOf(Despesa.class, despesa);

            assertEquals("Salário", receita.getDescricao());
            assertEquals(new BigDecimal("2500.00"), receita.getValor());

            assertEquals("Alimentação", despesa.getDescricao());
            assertEquals(new BigDecimal("150.50"), despesa.getValor());
        }
    }
