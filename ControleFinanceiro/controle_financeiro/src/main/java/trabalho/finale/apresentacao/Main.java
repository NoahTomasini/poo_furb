//Coded by Noah Augusto Tomasini do Nascimento :P
package trabalho.finale.apresentacao;

import java.io.IOException;

import trabalho.finale.negocio.GerenciadorLancamentos;
import trabalho.finale.persistencia.ArquivoLancamentos;

public class Main {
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
