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

public class ArquivoLancamentos {
    private File arquivo;
    public ArquivoLancamentos() {
    //define onde o arquivo vai ser criado
    arquivo = new File("ControleFinanceiro/controle_financeiro/src/main/java/trabalho/finale/dados/lancamentos.csv");
    }
    //permite definir um arquivo específico para testes
    ArquivoLancamentos(File arquivo) {
        this.arquivo = arquivo;
    }
    public void salvar(GerenciadorLancamentos gerenciador) throws IOException {
        File pasta = arquivo.getParentFile();
        //retorna a pasta dados pelo pathname acima
        //representada pelo atributo
        if (!pasta.exists()) {
            //se a pasta não existe no projeto, cria ela
            pasta.mkdirs();
        }
        File temporario = new File("ControleFinanceiro/controle_financeiro/src/main/java/trabalho/finale/dados/lancamentos.tmp");
        //recebe a nova gravação antes de substituir o CSV principal
        File backup = new File("ControleFinanceiro/controle_financeiro/src/main/java/trabalho/finale/dados/lancamentos.bak");        //preserva temporariamente a versão anterior do CSV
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
                descricao = descricao
                .replace(";", ",")
                .replace("\n", " ")
                .replace("\r", " ");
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
                String descricao = campos[3];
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