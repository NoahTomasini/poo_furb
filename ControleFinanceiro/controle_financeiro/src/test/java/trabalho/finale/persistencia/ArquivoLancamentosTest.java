//Coded by Noah Augusto Tomasini do Nascimento :P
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
        //confirma que as datas e categorias também foram recuperadas
        assertEquals(LocalDate.of(2026, 11, 20), receita.getData());
        assertEquals(CategoriaReceita.SALARIO, ((Receita) receita).getCategoria());

        assertEquals(LocalDate.of(2026, 11, 21), despesa.getData());
        assertEquals(CategoriaDespesa.ALIMENTACAO, ((Despesa) despesa).getCategoria());
    }
    @Test
    void deveManterUltimoIdAposExclusaoESalvamento() throws IOException {
        //cria um arquivo temporário para o teste
        File arquivoCSV = pastaTemporaria.resolve("ids.csv").toFile();

        //cria um gerenciador e adiciona dois lançamentos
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
            new BigDecimal("150.00"),
            CategoriaDespesa.ALIMENTACAO
        );

        //exclui o lançamento de ID 2
        gerenciador.removerLancamento(2);

        //salva os dados após a exclusão
        ArquivoLancamentos arquivo = new ArquivoLancamentos(arquivoCSV);
        arquivo.salvar(gerenciador);

        //recupera os dados em um novo gerenciador
        GerenciadorLancamentos recuperado = new GerenciadorLancamentos();
        arquivo.carregar(recuperado);

        //confirma que o último ID continua sendo 2
        assertEquals(2, recuperado.getUltimoId());

        //adiciona uma nova receita após a recuperação
        recuperado.gerarReceita(
            LocalDate.of(2026, 11, 22),
            "Décimo terceiro",
            new BigDecimal("1000.00"),
            CategoriaReceita.DECIMO_TERCEIRO
        );

        //confirma que o novo lançamento recebeu o ID 3
        assertNotNull(recuperado.buscarLancamento(3));
        assertEquals(3, recuperado.buscarLancamento(3).getId());
    }
    @Test
    void deveIniciarSemArquivoCSV() throws IOException {
        //cria um caminho para um arquivo que ainda não existe
        File arquivoCSV = pastaTemporaria.resolve("inexistente.csv").toFile();

        //cria um gerenciador vazio
        GerenciadorLancamentos gerenciador = new GerenciadorLancamentos();

        //tenta carregar os dados do arquivo inexistente
        ArquivoLancamentos arquivo = new ArquivoLancamentos(arquivoCSV);
        arquivo.carregar(gerenciador);

        //confirma que o gerenciador continua vazio
        assertTrue(gerenciador.listarTodos().isEmpty());
        assertEquals(0, gerenciador.getUltimoId());
    }
    @Test
    void deveRejeitarArquivoCSVInvalido() throws IOException {
        //cria um arquivo temporário com conteúdo inválido
        File arquivoCSV = pastaTemporaria.resolve("corrompido.csv").toFile();
        java.nio.file.Files.writeString(
            arquivoCSV.toPath(), "conteudo invalido"
        );

        //cria um gerenciador com um lançamento já cadastrado
        GerenciadorLancamentos gerenciador = new GerenciadorLancamentos();

        gerenciador.gerarReceita(
            LocalDate.of(2026, 11, 20),
            "Salário",
            new BigDecimal("2500.00"),
            CategoriaReceita.SALARIO
        );

        //tenta carregar o arquivo inválido e verifica se ocorre um erro
        ArquivoLancamentos arquivo = new ArquivoLancamentos(arquivoCSV);

        assertThrows(IOException.class, () -> arquivo.carregar(gerenciador));

        //confirma que os dados anteriores continuam preservados
        assertEquals(1, gerenciador.listarTodos().size());
        assertEquals(1, gerenciador.getUltimoId());
        assertEquals("Salário", gerenciador.buscarLancamento(1).getDescricao());
    }

    @Test
    void devePreservarDescricaoComCaracteresEspeciais() throws IOException {
        //cria um arquivo temporário para o teste
        File arquivoCSV = pastaTemporaria.resolve("descricao.csv").toFile();

        //define uma descrição com ponto e vírgula e quebra de linha
        String descricao = "Compra de materiais; papelaria\nCaderno e canetas";

        //cria um gerenciador e adiciona um lançamento
        GerenciadorLancamentos gerenciador = new GerenciadorLancamentos();

        gerenciador.gerarDespesa(
            LocalDate.of(2026, 11, 22),
            descricao,
            new BigDecimal("85.90"),
            CategoriaDespesa.EDUCACAO
        );

        //salva os dados no arquivo CSV
        ArquivoLancamentos arquivo = new ArquivoLancamentos(arquivoCSV);
        arquivo.salvar(gerenciador);

        //recupera os dados em outro gerenciador
        GerenciadorLancamentos recuperado = new GerenciadorLancamentos();
        arquivo.carregar(recuperado);

        //confirma que a descrição foi preservada integralmente
        assertEquals(descricao, recuperado.buscarLancamento(1).getDescricao());
    }
}
