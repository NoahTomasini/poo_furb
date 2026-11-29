//Coded by Noah Augusto Tomasini do Nascimento :P
package trabalho.finale.apresentacao;
import trabalho.finale.negocio.*;
import trabalho.finale.persistencia.ArquivoLancamentos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import java.io.IOException;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;

import java.awt.*;

//extends JFrame transforma a classe em uma janela
public class TelaPrincipal extends JFrame {
    private GerenciadorLancamentos gerenciador;
    private ArquivoLancamentos arquivo;

    //exibem os saldos calculados pelo gerenciador
    private JLabel saldoHoje;
    private JLabel saldoGeral;

    //representa a tabela onde serão exibidos os lançamentos
    private JTable tabela;
    public TelaPrincipal (GerenciadorLancamentos gerenciador, ArquivoLancamentos arquivo) {
        this.gerenciador = gerenciador;
        this.arquivo = arquivo;
        setTitle("Controle Financeiro");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        //define as regiões da janela
        setLayout(new BorderLayout());
        criarCabecalho();
        criarTabela();
        criarBotoes();
        //atualiza as informações assim que a janela é criada
        atualizarTela();
    }
    private void criarCabecalho() {
        //organiza os componentes em uma grade com uma linha e duas colunas
        JPanel painel = new JPanel(new GridLayout(1, 2));
        saldoHoje = new JLabel("Saldo até hoje: R$ 0,00");
        saldoGeral = new JLabel("Saldo geral: R$ 0,00");
        painel.add(saldoHoje);
        painel.add(saldoGeral);
        add(painel, BorderLayout.NORTH);
    }
    private void criarTabela() {
        String[] colunas = {
            "Data", "Tipo", "Descrição", "Valor", "Categoria"
        };
        //inicia a tabela sem lançamentos
        Object[][] dados = {};
        tabela = new JTable(dados, colunas);
        //permite visualizar os lançamentos mesmo quando não couberem na janela
        JScrollPane rolagem = new JScrollPane(tabela);
        add(rolagem, BorderLayout.CENTER);
    }
    private void criarBotoes() {
        //organiza os botões horizontalmente
        JPanel painel = new JPanel(new FlowLayout());

        JButton botaoReceita = new JButton("Nova receita");
        JButton botaoDespesa = new JButton("Nova despesa");
        JButton botaoEditar = new JButton("Editar");
        JButton botaoExcluir = new JButton("Excluir");
        //define a ação executada ao clicar no botão de receita
        botaoReceita.addActionListener(e -> cadastrarReceita());
        //define a ação executada ao clicar no botão de despesa
        botaoDespesa.addActionListener(e -> cadastrarDespesa());
        //define a ação executada ao clicar no botão de exclusão
        botaoExcluir.addActionListener(e -> excluirLancamento());
        //define a ação executada ao clicar no botão de edição
        botaoEditar.addActionListener(e -> editarLancamento());
        painel.add(botaoReceita);
        painel.add(botaoDespesa);
        painel.add(botaoEditar);
        painel.add(botaoExcluir);
        add(painel, BorderLayout.SOUTH);
    }
    //atualiza os saldos e os lançamentos exibidos na tela
    private void atualizarTela() {
        saldoHoje.setText("Saldo até hoje: R$ " + gerenciador.calcularSaldoAteHoje().toPlainString());
        saldoGeral.setText("Saldo geral: R$ " + gerenciador.calcularSaldoGeral().toPlainString());

        //obtém os lançamentos já organizados pela regra do extrato
        ArrayList<Lancamento> lancamentos = gerenciador.gerarExtrato();

        String[] colunas = {"Data", "Tipo", "Descrição", "Valor", "Categoria", "Saldo acumulado"};

        //cria uma matriz para armazenar os dados da tabela
        Object[][] dados = new Object[lancamentos.size()][6];

        //define o formato brasileiro para exibição das datas
        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        //inicia o saldo acumulado em zero
        BigDecimal saldoAcumulado = BigDecimal.ZERO;

        for (int i = 0; i < lancamentos.size(); i++) {
            Lancamento lancamento = lancamentos.get(i);
            String tipo;
            String categoria;
            String valor;

            //verifica se o lançamento é uma receita ou uma despesa
            if (lancamento instanceof Receita receita) {
                tipo = "Receita";
                categoria = receita.getCategoria().toString();
                valor = "+ " + receita.getValor().setScale(2, RoundingMode.HALF_UP).toPlainString();
            }
            else {
                Despesa despesa = (Despesa) lancamento;
                tipo = "Despesa";
                categoria = despesa.getCategoria().toString();
                valor = "- " + despesa.getValor().setScale(2, RoundingMode.HALF_UP).toPlainString();}

            //atualiza o saldo acumulado com o impacto do lançamento
            saldoAcumulado = saldoAcumulado.add(lancamento.getImpactoNoSaldo());

            //preenche cada coluna com os dados do lançamento
            dados[i][0] = lancamento.getData().format(formatoData);
            dados[i][1] = tipo;
            dados[i][2] = lancamento.getDescricao();
            dados[i][3] = valor;
            dados[i][4] = categoria;
            dados[i][5] = dados[i][5] = saldoAcumulado.setScale(2, RoundingMode.HALF_UP).toPlainString();
        }

        //substitui os dados anteriores pelos lançamentos atualizados
        tabela.setModel(new javax.swing.table.DefaultTableModel(dados, colunas) {
            //impede que o usuário altere diretamente os dados pela tabela
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        });
        //alinha os valores e as categorias à direita
        DefaultTableCellRenderer alinhamentoDireita = new DefaultTableCellRenderer();
        alinhamentoDireita.setHorizontalAlignment(SwingConstants.RIGHT);
        tabela.getColumnModel().getColumn(3).setCellRenderer(alinhamentoDireita);
        tabela.getColumnModel().getColumn(4).setCellRenderer(alinhamentoDireita);
        tabela.getColumnModel().getColumn(5).setCellRenderer(alinhamentoDireita);
        }
    //realiza o cadastro de uma nova receita
    private void cadastrarReceita() {
        //solicita a data da receita no formato brasileiro
        String dataTexto = JOptionPane.showInputDialog(
            this, "Informe a data (dd/MM/aaaa):"
        );
        if (dataTexto == null) {
            return;
        }
        //solicita a descrição da receita
        String descricao = JOptionPane.showInputDialog(
            this, "Informe a descrição da receita:"
        );
        if (descricao == null) {
            return;
        }
        //solicita o valor da receita
        String valorTexto = JOptionPane.showInputDialog(
            this, "Informe o valor da receita:"
        );
        if (valorTexto == null) {
            return;
        }
        //apresenta as categorias disponíveis para receitas
        CategoriaReceita[] categorias = CategoriaReceita.values();
        CategoriaReceita categoria = (CategoriaReceita)
            JOptionPane.showInputDialog(
                this,
                "Selecione a categoria da receita:",
                "Categoria",
                JOptionPane.QUESTION_MESSAGE,
                null,
                categorias,
                categorias[0]
            );
        if (categoria == null) {
            return;
        }
        try {
            //converte os textos informados para os tipos utilizados pelo gerenciador
            DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate data = LocalDate.parse(dataTexto, formatoData);
            BigDecimal valor = new BigDecimal(
                valorTexto.trim().replace(",", ".")
            );
            //cadastra a receita utilizando as regras da camada de negócio
            gerenciador.gerarReceita(data, descricao, valor, categoria);
            try {
                //salva os lançamentos atualizados no arquivo CSV
                arquivo.salvar(gerenciador);
            }
            catch (IOException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "A receita foi cadastrada, mas não foi possível salvar os dados: "
                    + e.getMessage(),
                    "Erro ao salvar",
                    JOptionPane.ERROR_MESSAGE
                );
                atualizarTela();
                return;
            }
            //atualiza os saldos e a tabela após o cadastro
            atualizarTela();
            JOptionPane.showMessageDialog(
                this,
                "Receita cadastrada com sucesso!"
            );
        }
        catch (DateTimeParseException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this,
                "Data ou valor inválido. Verifique os dados informados.",
                "Erro no cadastro",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    //realiza o cadastro de uma nova despesa
    private void cadastrarDespesa() {
        //solicita a data da despesa no formato brasileiro
        String dataTexto = JOptionPane.showInputDialog(
            this, "Informe a data (dd/MM/aaaa):"
        );
        if (dataTexto == null) {
            return;
        }
        //solicita a descrição da despesa
        String descricao = JOptionPane.showInputDialog(
            this, "Informe a descrição da despesa:"
        );
        if (descricao == null) {
            return;
        }
        //solicita o valor da despesa
        String valorTexto = JOptionPane.showInputDialog(
            this, "Informe o valor da despesa:"
        );
        if (valorTexto == null) {
            return;
        }
        //apresenta as categorias disponíveis para despesas
        CategoriaDespesa[] categorias = CategoriaDespesa.values();
        CategoriaDespesa categoria = (CategoriaDespesa)
            JOptionPane.showInputDialog(
                this,
                "Selecione a categoria da despesa:",
                "Categoria",
                JOptionPane.QUESTION_MESSAGE,
                null,
                categorias,
                categorias[0]
            );
        if (categoria == null) {
            return;
        }
        try {
            //converte os textos informados para os tipos utilizados pelo gerenciador
            DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate data = LocalDate.parse(dataTexto, formatoData);
            BigDecimal valor = new BigDecimal(valorTexto.trim().replace(",", "."));
            //cadastra a despesa utilizando as regras da camada de negócio
            gerenciador.gerarDespesa(data, descricao, valor, categoria);
            try {
                //salva os lançamentos atualizados no arquivo CSV
                arquivo.salvar(gerenciador);
            }
            catch (IOException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "A despesa foi cadastrada, mas não foi possível salvar os dados: "
                    + e.getMessage(),
                    "Erro ao salvar",
                    JOptionPane.ERROR_MESSAGE
                );
                atualizarTela();
                return;
            }
            //atualiza os saldos e a tabela após o cadastro
            atualizarTela();
            JOptionPane.showMessageDialog(
                this,
                "Despesa cadastrada com sucesso!"
            );
        } catch (DateTimeParseException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this,
                "Data ou valor inválido. Verifique os dados informados.",
                "Erro no cadastro",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    //realiza a exclusão de um lançamento
    private void excluirLancamento() {
        //obtém a linha selecionada pelo usuário
        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um lançamento para excluir.");
            return;
        }
        //obtém o lançamento correspondente à linha selecionada
        Lancamento lancamento = gerenciador.gerarExtrato().get(linhaSelecionada);
        //solicita a confirmação antes de excluir
        String[] opcoes = {"Sim", "Não"};
        int confirmacao = JOptionPane.showOptionDialog(
            this, "Deseja realmente excluir este lançamento?",
            "Confirmar exclusão", JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[1]
        );

        if (confirmacao != 0) return;
        //remove o lançamento utilizando seu identificador
        gerenciador.removerLancamento(lancamento.getId());
        try {
            //salva os lançamentos atualizados no arquivo CSV
            arquivo.salvar(gerenciador);
        }
        catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "O lançamento foi excluído, mas não foi possível salvar: " + e.getMessage(),
                "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
        }
        //atualiza os saldos e a tabela após a exclusão
        atualizarTela();
    }
    //realiza a edição de um lançamento
    private void editarLancamento() {
        //obtém a linha selecionada pelo usuário
        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um lançamento para editar.");
            return;
        }
        //obtém o lançamento correspondente à linha selecionada
        Lancamento lancamento = gerenciador.gerarExtrato().get(linhaSelecionada);
        //solicita os novos dados utilizando os valores atuais como padrão
        String dataTexto = JOptionPane.showInputDialog(
            this, "Informe a data (dd/MM/aaaa):",
            lancamento.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        );
        if (dataTexto == null) return;
        String descricao = JOptionPane.showInputDialog(
            this, "Informe a descrição:", lancamento.getDescricao()
        );
        if (descricao == null) return;
        String valorTexto = JOptionPane.showInputDialog(
            this, "Informe o valor:", lancamento.getValor().toPlainString()
        );
        if (valorTexto == null) return;
        
        //define as categorias disponíveis conforme o tipo do lançamento
        Object[] categorias;
        if (lancamento instanceof Receita) {
            categorias = CategoriaReceita.values();
        }
        else {
            categorias = CategoriaDespesa.values();
        }
        //obtém a categoria atual conforme o tipo do lançamento
        CategoriaLancamento categoriaAtual;
        if (lancamento instanceof Receita receita) {
            categoriaAtual = receita.getCategoria();
        } else {
            Despesa despesa = (Despesa) lancamento;
            categoriaAtual = despesa.getCategoria();
        }
        //permite selecionar uma categoria mantendo a atual como padrão
        CategoriaLancamento categoria = (CategoriaLancamento)
            JOptionPane.showInputDialog(
                this, "Selecione a categoria:",
                "Categoria", JOptionPane.QUESTION_MESSAGE,
                null, categorias, categoriaAtual);
        if (categoria == null) return;
        try {
            //converte os textos informados para os tipos utilizados pelo gerenciador
            LocalDate data = LocalDate.parse(
                dataTexto, DateTimeFormatter.ofPattern("dd/MM/yyyy")
            );
            BigDecimal valor = new BigDecimal(valorTexto.trim().replace(",", "."));
            //altera os dados utilizando o identificador original
            gerenciador.editarLancamento(
                lancamento.getId(), data, descricao, valor, categoria
            );
            try {
                //salva os lançamentos atualizados no arquivo CSV
                arquivo.salvar(gerenciador);
            }
            catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                    "A edição foi realizada, mas não foi possível salvar: " + e.getMessage(),
                    "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
                atualizarTela();
                return;
            }
            //atualiza os saldos e a tabela após a edição
            atualizarTela();
            JOptionPane.showMessageDialog(this, "Lançamento editado com sucesso!");
        } catch (DateTimeParseException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                "Data ou valor inválido. Verifique os dados informados.",
                "Erro na edição", JOptionPane.ERROR_MESSAGE);
        }
    }
}
