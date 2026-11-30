
//Coded by Noah Augusto Tomasini do Nascimento :P
package trabalho.finale.apresentacao;

import java.io.IOException;

import trabalho.finale.negocio.GerenciadorLancamentos;
import trabalho.finale.persistencia.ArquivoLancamentos;

/**
 * Classe responsável por iniciar a aplicação Controle Financeiro.
 *
 * Inicializa o gerenciador de lançamentos, recupera os dados salvos
 * e abre a tela principal do sistema.
 *
 * @author Noah Augusto Tomasini do Nascimento
 */
public class Main {

    /**
     * Ponto de entrada da aplicação.
     *
     * Carrega os lançamentos armazenados e inicia a interface gráfica.
     * Caso ocorra um erro durante o carregamento, informa o problema
     * e encerra a inicialização.
     *
     * @param args argumentos recebidos na inicialização do programa
     */
    public static void main(String[] args) {
        GerenciadorLancamentos gerenciador = new GerenciadorLancamentos();
        ArquivoLancamentos arquivo = new ArquivoLancamentos();
        try {
            arquivo.carregar(gerenciador);
        }
        catch (IOException e) {
            System.out.println("Erro ao carregar os lançamentos: " + e.getMessage());
            return;
        }
        TelaPrincipal tela = new TelaPrincipal(gerenciador, arquivo);
        tela.setVisible(true);
    }
}
