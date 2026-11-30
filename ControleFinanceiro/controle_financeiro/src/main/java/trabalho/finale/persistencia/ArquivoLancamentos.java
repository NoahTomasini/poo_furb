
//Coded by Noah Augusto Tomasini do Nascimento :P
package trabalho.finale.persistencia;

import trabalho.finale.negocio.*;
import java.io.BufferedReader;
//Lê linha a linha
import java.io.File;
//Representa o arquivo ou diretório
import java.io.FileReader;
//Abre o arquivo para leitura
import java.io.IOException;
//Tratamento de erros da persistência
import java.io.PrintWriter;
//Escreve o texto no arquivo
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Responsável pela persistência dos lançamentos financeiros em um arquivo CSV.
 *
 * Permite salvar os lançamentos do sistema e recuperar os dados armazenados,
 * mantendo também o último ID utilizado pelo gerenciador.
 *
 * @author Noah Augusto Tomasini do Nascimento
 */
public class ArquivoLancamentos {

    /**
     * Arquivo CSV utilizado para armazenar os lançamentos financeiros.
     */
    private File arquivo;

    /**
     * Inicializa o arquivo de persistência no caminho padrão do projeto.
     */
    public ArquivoLancamentos() {
    //define onde o arquivo vai ser criado
    arquivo = new File("ControleFinanceiro/controle_financeiro/src/main/java/trabalho/finale/dados/lancamentos.csv");
    }

    /**
     * Inicializa a persistência utilizando um arquivo específico.
     * Construtor utilizado para testes.
     *
     * @param arquivo arquivo que será utilizado para armazenar os dados
     */
    //permite definir um arquivo específico para testes
    ArquivoLancamentos(File arquivo) {
        this.arquivo = arquivo;
    }

    /**
     * Salva os lançamentos do gerenciador no arquivo CSV.
     *
     * A gravação utiliza arquivos temporários e de backup para preservar
     * a versão anterior caso ocorra uma falha durante a atualização.
     *
     * @param gerenciador gerenciador que fornece os lançamentos e o último ID
     * @throws IOException caso ocorra algum erro durante a gravação ou atualização do arquivo
     */
    public void salvar(GerenciadorLancamentos gerenciador) throws IOException {
        File pasta = arquivo.getParentFile();
        //retorna a pasta dados pelo pathname acima
        //representada pelo atributo
        if (!pasta.exists()) {
            //se a pasta não existe no projeto, cria ela
            pasta.mkdirs();
        }
        //recebe a nova gravação antes de substituir o CSV principal
        File temporario = new File(arquivo.getParentFile(), "lancamentos.tmp");
        //preserva temporariamente a versão anterior do CSV
        File backup = new File(arquivo.getParentFile(), "lancamentos.bak");
        try {
            PrintWriter escritor = new PrintWriter(temporario);
            //escreve no arquivo temporario
            escritor.println("ULTIMO_ID;" + gerenciador.getUltimoId());
            //mantém definido o último id
            escritor.println("TIPO;ID;DATA;DESCRICAO;VALOR;CATEGORIA");
            //descreve a estrutura que os dados estão salvos

            for (Lancamento lancamento : gerenciador.listarTodos()) {
                String tipo;
                String categoria;

                if (lancamento instanceof Receita receita) {
                    tipo = "RECEITA";
                    categoria = receita.getCategoria().toString();
                //define os tipos
                } else if (lancamento instanceof Despesa despesa) {
                    tipo = "DESPESA";
                    categoria = despesa.getCategoria().toString();
                } else {
                    escritor.close();
                    throw new IOException("Tipo de lançamento desconhecido.");
                }
                String descricao = lancamento.getDescricao();

                if (descricao == null) {
                    descricao = "";
                }

                //substitui caracteres especiais por códigos para preservar o CSV
                descricao = descricao
                    .replace("%", "%25")
                    .replace(";", "%3B")
                    .replace("\n", "%0A")
                    .replace("\r", "%0D");
                //garante que a descrição não utiliza do separador
                escritor.println(
                    tipo + ";"
                    + lancamento.getId() + ";"
                    + lancamento.getData() + ";"
                    + descricao + ";"
                    + lancamento.getValor().toPlainString() + ";"
                    + categoria
                );
                //junta todos os atributos em uma string
            }
            escritor.close();
            if (escritor.checkError()) {
                throw new IOException("Erro ao escrever o arquivo.");
            }
            //deleta o backup antigo
            if (backup.exists()) {
                backup.delete();
            }
            //verifica se já existe um CSV e renomeia o arquivo antigo para Backup
            if (arquivo.exists() && !arquivo.renameTo(backup)) {
                throw new IOException("Não foi possível salvar o arquivo anterior.");
            //se não consegue renomear, lança erro
            }
            //tenta renomear o temp para csv principal
            if (!temporario.renameTo(arquivo)) {
            //se não consegue, usa de novo o backup como principal
                if (backup.exists()) {
                    backup.renameTo(arquivo);
                }
                throw new IOException("Não foi possível atualizar o arquivo.");
            }
            //deleta o backup
            if (backup.exists()) {
                backup.delete();
            }
        } catch (IOException e) {
            temporario.delete();
            throw e;
        //lança os erros e exclui o temp
        }
    }

    /**
     * Carrega os lançamentos armazenados no arquivo CSV e os restaura
     * no gerenciador informado.
     *
     * Valida a estrutura do arquivo, interpreta os dados e reconstrói
     * os objetos de receita e despesa.
     *
     * @param gerenciador gerenciador que receberá os lançamentos recuperados
     * @throws IOException caso o arquivo possua estrutura inválida,
     * dados corrompidos ou ocorra algum erro durante a leitura
     */
    //método que lança os dados que deram certo
    public void carregar(GerenciadorLancamentos gerenciador) throws IOException {
        //verifica o caminho utilizado para localizar o arquivo
        if (!arquivo.exists()) {
            return;//primeira execução
        }
        ArrayList<Lancamento> dados = new ArrayList<>();
        //fecha o buffer mesmo se alguma exceção é lançada
        try (BufferedReader buffer = new BufferedReader(new FileReader(arquivo))) {
            //último ID
            String controle = buffer.readLine();
            //estrutura de salvamento
            String cabecalho = buffer.readLine();
            if (controle == null || cabecalho == null) {
                throw new IOException("Arquivo CSV vazio ou incompleto.");
            }
            String[] camposControle = controle.split(";", -1);
            //verifica se a estrutura está como deveria
            if (camposControle.length != 2
                    || !camposControle[0].equals("ULTIMO_ID")
                    || !cabecalho.equals("TIPO;ID;DATA;DESCRICAO;VALOR;CATEGORIA")) {
                throw new IOException("Estrutura do arquivo inválida.");
            }
            //salva o id como int
            int ultimoId = Integer.parseInt(camposControle[1]);
            //instância da leitura
            String linha;
            //começa em dois pelo controle e cabeçalho
            int numeroLinha = 2;
            //roda enquanto tem o que ler
            while ((linha = buffer.readLine()) != null) {
                //atualiza a linha lida para manter controle de erro
                numeroLinha++;
                //separa os campos
                String[] campos = linha.split(";", -1);
                if (campos.length != 6) {
                    throw new IOException("Erro na linha " + numeroLinha);
                }
                //corresponde dados para lancamentos
                String tipo = campos[0];
                int id = Integer.parseInt(campos[1]);
                LocalDate data = LocalDate.parse(campos[2]);
                //recupera os caracteres originais da descrição
                String descricao = campos[3]
                    .replace("%0D", "\r")
                    .replace("%0A", "\n")
                    .replace("%3B", ";")
                    .replace("%25", "%");
                BigDecimal valor = new BigDecimal(campos[4]);
                String categoria = campos[5];
                if (tipo.equals("RECEITA")) {
                    Receita receita = new Receita(
                        id, data, descricao, valor,
                        CategoriaReceita.valueOf(categoria)
                    );
                    dados.add(receita);
                } else if (tipo.equals("DESPESA")) {

                    Despesa despesa = new Despesa(
                        id, data, descricao, valor,
                        CategoriaDespesa.valueOf(categoria)
                    );
                    dados.add(despesa);
                } else {
                    throw new IOException("Tipo desconhecido na linha " + numeroLinha);
                }
            }
            gerenciador.restaurarDados(dados, ultimoId);
        } catch (IllegalArgumentException e) {
            throw new IOException("O arquivo contém dados inválidos ou corrompidos.", e);
        }
    }
}
