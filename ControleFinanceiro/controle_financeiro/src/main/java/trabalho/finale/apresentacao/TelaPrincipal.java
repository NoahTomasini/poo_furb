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
import java.awt.geom.*;
import java.awt.*;
/**
 * Representa a interface principal do sistema Controle Financeiro.
 *
 * Responsável pela interação com o usuário e pela comunicação
 * entre as operações financeiras e a camada de persistência.
 *
 * @author Noah Augusto Tomasini do Nascimento
 */
public class TelaPrincipal extends JFrame {

    // cria painéis com cantos arredondados
    private class PainelArredondado extends JPanel {
        private int raio;

        @Override
        protected void paintChildren(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.clip(new RoundRectangle2D.Double(
                    0, 0, getWidth(), getHeight(), 18, 18));

            super.paintChildren(g2);

            g2.dispose();
        }

        public PainelArredondado(Color fundo, int raio) {
            this.raio = raio;
            setBackground(fundo);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();

            // suaviza as bordas do painel
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(), raio, raio);

            g2.dispose();
            super.paintComponent(grafico);
        }
    }

    // cria botões com cantos arredondados
    private class BotaoArredondado extends JButton {
        private int raio = 14;

        public BotaoArredondado(String texto) {
            super(texto);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
        }

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g2 = (Graphics2D) grafico.create();

            // suaviza as bordas do botão
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(), raio, raio);

            g2.dispose();
            super.paintComponent(grafico);
        }
    }

    private GerenciadorLancamentos gerenciador;
    private ArquivoLancamentos arquivo;

    // define as cores utilizadas na interface
    private final Color AZUL_FUNDO = new Color(16, 24, 39);
    private final Color AZUL_PAINEL = new Color(29, 43, 69);
    private final Color AZUL_DESTAQUE = new Color(59, 130, 246);
    private final Color AMARELO = new Color(250, 204, 21);
    private final Color AMARELO_CLARO = new Color(250, 204, 60);
    private final Color VERDE = new Color(34, 197, 94);
    private final Color VERMELHO = new Color(239, 68, 68);
    private final Color TEXTO = new Color(226, 232, 240);
    private final Color TEXTO_SECUNDARIO = new Color(148, 163, 184);
    private final Color DIVISORIA = new Color(16, 24, 39);
    // exibem os saldos calculados pelo gerenciador
    private JLabel saldoHoje;
    private JLabel saldoGeral;

    // representa a tabela onde serão exibidos os lançamentos
    private JTable tabela;
/**
 * Inicializa a janela principal e seus componentes.
 *
 * Recebe o gerenciador de lançamentos e o arquivo de persistência
 * utilizados durante a execução do sistema.
 *
 * @param gerenciador responsável pelas operações financeiras
 * @param arquivo responsável pelo armazenamento dos lançamentos
 */
    public TelaPrincipal(GerenciadorLancamentos gerenciador, ArquivoLancamentos arquivo) {
        this.gerenciador = gerenciador;
        this.arquivo = arquivo;

        setTitle("Controle Financeiro");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // define as regiões da janela
        getContentPane().setBackground(AZUL_FUNDO);
        setLayout(new BorderLayout(0, 15));

        criarCabecalho();
        criarTabela();
        criarBotoes();

        // atualiza as informações assim que a janela é criada
        atualizarTela();
    }

    private void criarCabecalho() {
        // organiza o título e os cartões de saldo
        JPanel painel = new JPanel(new BorderLayout(20, 0));
        painel.setBackground(AZUL_FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(20, 25, 5, 25));

        // apresenta o nome e a identificação do sistema
        JPanel identificacao = new JPanel();
        identificacao.setLayout(new BoxLayout(identificacao, BoxLayout.Y_AXIS));
        identificacao.setBackground(AZUL_FUNDO);

        JLabel titulo = new JLabel("Controle Financeiro");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(TEXTO);

        JLabel subtitulo = new JLabel("Organize suas movimentações financeiras");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(TEXTO_SECUNDARIO);

        identificacao.add(titulo);
        identificacao.add(Box.createVerticalStrut(5));
        identificacao.add(subtitulo);

        // cria os cartões que apresentam os saldos
        JPanel cartoes = new JPanel(new GridLayout(1, 2, 12, 0));
        cartoes.setBackground(AZUL_FUNDO);

        saldoHoje = new JLabel();
        saldoGeral = new JLabel();

        cartoes.add(criarCartaoSaldo("SALDO ATÉ HOJE", saldoHoje, AZUL_DESTAQUE));
        cartoes.add(criarCartaoSaldo("SALDO GERAL", saldoGeral, AMARELO));

        painel.add(identificacao, BorderLayout.WEST);
        painel.add(cartoes, BorderLayout.EAST);

        add(painel, BorderLayout.NORTH);
    }

    // monta um cartão para apresentar um dos saldos
    private JPanel criarCartaoSaldo(String titulo, JLabel valor, Color cor) {
        // cria um cartão com cantos arredondados
        JPanel cartao = new PainelArredondado(AZUL_PAINEL, 18);
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel textoTitulo = new JLabel(titulo);
        textoTitulo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        textoTitulo.setForeground(TEXTO_SECUNDARIO);

        valor.setFont(new Font("Segoe UI", Font.BOLD, 21));
        valor.setForeground(cor);

        cartao.add(textoTitulo);
        cartao.add(Box.createVerticalStrut(8));
        cartao.add(valor);

        return cartao;
    }

    private void criarTabela() {
        String[] colunas = {
                "Data", "Tipo", "Descrição", "Valor", "Categoria", "Saldo acumulado"
        };

        // inicia a tabela sem lançamentos
        Object[][] dados = {};

        tabela = new JTable(dados, colunas) {

            @Override
            protected void paintComponent(Graphics grafico) {

                Graphics2D g2 = (Graphics2D) grafico.create();

                int alturaLinha = getRowHeight();

                // pinta o fundo de toda a tabela com linhas alternadas
                for (int y = 0, linha = 0; y < getHeight(); y += alturaLinha, linha++) {

                    g2.setColor(linha % 2 == 0
                            ? AZUL_PAINEL
                            : new Color(25, 38, 59));

                    g2.fillRect(0, y, getWidth(), alturaLinha);
                }

                g2.dispose();

                super.paintComponent(grafico);
            }
        };

        // configura a aparência e o comportamento da tabela
        tabela.setOpaque(false);
        tabela.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabela.setForeground(TEXTO);
        tabela.setBackground(AZUL_PAINEL);
        tabela.setRowHeight(38);
        tabela.setShowGrid(false);
        tabela.setIntercellSpacing(new Dimension(0, 0));
        tabela.setSelectionBackground(new Color(49, 76, 116));
        tabela.setSelectionForeground(Color.WHITE);
        tabela.setFillsViewportHeight(true);
        // ajusta as colunas para ocupar toda a largura disponível
        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabela.setFocusable(false);
        tabela.setShowVerticalLines(false);

        // personaliza o cabeçalho da tabela
        tabela.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabela.getTableHeader().setBackground(AZUL_PAINEL);
        tabela.getTableHeader().setForeground(TEXTO);
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 42));
        tabela.getTableHeader().setReorderingAllowed(true);

        // personaliza a aparência dos títulos das colunas
        tabela.getTableHeader().setDefaultRenderer(
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable tabela, Object valor, boolean selecionada,
                            boolean foco, int linha, int coluna) {

                        JLabel titulo = (JLabel) super.getTableCellRendererComponent(
                                tabela, valor, selecionada, foco, linha, coluna);

                        titulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
                        titulo.setForeground(TEXTO);
                        titulo.setBackground(AZUL_PAINEL);
                        titulo.setOpaque(true);
                        titulo.setHorizontalAlignment(SwingConstants.LEFT);

                        // mantém apenas o espaçamento interno dos títulos
                        titulo.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

                        return titulo;
                    }
                });

        // desenha as divisórias internas entre os títulos
        tabela.getTableHeader().setUI(
                new javax.swing.plaf.basic.BasicTableHeaderUI() {
                    @Override
                    public void paint(Graphics grafico, JComponent componente) {
                        super.paint(grafico, componente);

                        Graphics2D g2 = (Graphics2D) grafico.create();

                        g2.setColor(DIVISORIA);

                        int x = 0;

                        for (int i = 0; i < tabela.getColumnModel().getColumnCount() - 1; i++) {
                            x += tabela.getColumnModel().getColumn(i).getWidth();

                            g2.drawLine(x, 0, x, componente.getHeight());
                        }
                        // separa o cabeçalho da área dos lançamentos
                        g2.drawLine(0, componente.getHeight() - 1,
                                componente.getWidth(), componente.getHeight() - 1);
                        g2.dispose();
                    }
                });

        // permite visualizar os lançamentos mesmo quando não couberem na janela
        JScrollPane rolagem = new JScrollPane(tabela);

        // desenha as divisórias verticais por toda a área visível da tabela
        JViewport visualizacao = new JViewport() {
            @Override
            protected void paintChildren(Graphics grafico) {
                super.paintChildren(grafico);

                Graphics2D g2 = (Graphics2D) grafico.create();

                g2.setColor(DIVISORIA);

                int x = -getViewPosition().x;

                for (int i = 0; i < tabela.getColumnModel().getColumnCount() - 1; i++) {
                    x += tabela.getColumnModel().getColumn(i).getWidth();

                    if (x >= 0 && x <= getWidth()) {
                        g2.drawLine(x, 0, x, getHeight());
                    }
                }

                g2.dispose();
            }
        };

        visualizacao.setView(tabela);
        visualizacao.setBackground(AZUL_PAINEL);
        visualizacao.setOpaque(false);

        rolagem.setViewport(visualizacao);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getViewport().setBackground(AZUL_PAINEL);

        // painel externo responsável pelo espaçamento
        JPanel painelExterno = new JPanel(new BorderLayout());
        painelExterno.setBackground(AZUL_FUNDO);
        painelExterno.setBorder(
                BorderFactory.createEmptyBorder(5, 25, 5, 25));

        // painel central com cantos arredondados
        PainelArredondado painelTabela = new PainelArredondado(AZUL_PAINEL, 18);

        painelTabela.setLayout(new BorderLayout());

        // pequeno espaçamento para preservar os cantos arredondados
        painelTabela.setBorder(
                BorderFactory.createEmptyBorder(3, 3, 3, 3));

        painelTabela.add(rolagem, BorderLayout.CENTER);

        painelExterno.add(painelTabela, BorderLayout.CENTER);

        add(painelExterno, BorderLayout.CENTER);
    }

    private void criarBotoes() {
        // organiza os botões horizontalmente
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
        painel.setBackground(AZUL_PAINEL);
        painel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JButton botaoReceita = new BotaoArredondado(" + Nova receita");
        JButton botaoDespesa = new BotaoArredondado(" - Nova despesa");
        JButton botaoEditar = new BotaoArredondado("Editar");
        JButton botaoExcluir = new BotaoArredondado("Excluir");

        // define a aparência dos botões
        configurarBotao(botaoReceita, VERDE, Color.WHITE);
        configurarBotao(botaoDespesa, VERMELHO, Color.WHITE);
        configurarBotao(botaoEditar, AZUL_DESTAQUE, Color.WHITE);
        configurarBotao(botaoExcluir, AMARELO_CLARO, Color.WHITE);

        // define a ação executada ao clicar nos botões
        botaoReceita.addActionListener(e -> cadastrarReceita());
        botaoDespesa.addActionListener(e -> cadastrarDespesa());
        botaoExcluir.addActionListener(e -> excluirLancamento());
        botaoEditar.addActionListener(e -> editarLancamento());

        painel.add(botaoReceita);
        painel.add(botaoDespesa);
        painel.add(botaoEditar);
        painel.add(botaoExcluir);

        add(painel, BorderLayout.SOUTH);
    }

    // configura as cores e a tipografia de um botão
    // configura as cores e a tipografia de um botão
    private void configurarBotao(JButton botao, Color fundo, Color texto) {
        botao.setFont(new Font("Segoe UI", Font.BOLD, 13));
        botao.setForeground(Color.WHITE);
        botao.setBackground(fundo);
        botao.setFocusPainted(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        botao.setPreferredSize(new Dimension(145, 42));
    }
/**
 * Atualiza os saldos financeiros e os lançamentos apresentados na tabela.
 *
 * Calcula o saldo acumulado e organiza os dados conforme o extrato
 * fornecido pelo gerenciador.
 */
    private void atualizarTela() {
        saldoHoje.setText("R$ " + gerenciador.calcularSaldoAteHoje()
                .setScale(2, RoundingMode.HALF_UP).toPlainString());

        saldoGeral.setText("R$ " + gerenciador.calcularSaldoGeral()
                .setScale(2, RoundingMode.HALF_UP).toPlainString());

        // obtém os lançamentos já organizados pela regra do extrato
        ArrayList<Lancamento> lancamentos = gerenciador.gerarExtrato();

        String[] colunas = {
                "Data", "Tipo", "Descrição", "Valor", "Categoria", "Saldo acumulado"
        };

        // cria uma matriz para armazenar os dados da tabela
        Object[][] dados = new Object[lancamentos.size()][6];

        // define o formato brasileiro para exibição das datas
        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // inicia o saldo acumulado em zero
        BigDecimal saldoAcumulado = BigDecimal.ZERO;

        for (int i = 0; i < lancamentos.size(); i++) {
            Lancamento lancamento = lancamentos.get(i);
            String tipo;
            String categoria;
            String valor;

            // verifica se o lançamento é uma receita ou uma despesa
            if (lancamento instanceof Receita receita) {
                tipo = "Receita";
                categoria = receita.getCategoria().toString();
                valor = "+ " + receita.getValor()
                        .setScale(2, RoundingMode.HALF_UP).toPlainString();
            } else {
                Despesa despesa = (Despesa) lancamento;
                tipo = "Despesa";
                categoria = despesa.getCategoria().toString();
                valor = "- " + despesa.getValor()
                        .setScale(2, RoundingMode.HALF_UP).toPlainString();
            }

            // atualiza o saldo acumulado com o impacto do lançamento
            saldoAcumulado = saldoAcumulado.add(lancamento.getImpactoNoSaldo());

            // preenche cada coluna com os dados do lançamento
            dados[i][0] = lancamento.getData().format(formatoData);
            dados[i][1] = tipo;
            dados[i][2] = lancamento.getDescricao();
            dados[i][3] = valor;
            dados[i][4] = categoria;
            dados[i][5] = saldoAcumulado.setScale(2, RoundingMode.HALF_UP).toPlainString();
        }

        // substitui os dados anteriores pelos lançamentos atualizados
        tabela.setModel(new javax.swing.table.DefaultTableModel(dados, colunas) {
            // impede que o usuário altere diretamente os dados pela tabela
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        });

        // aplica novamente os estilos após atualizar o modelo
        estilizarColunas();
    }

    // personaliza as cores e o alinhamento das células da tabela
    private void estilizarColunas() {
        for (int coluna = 0; coluna < tabela.getColumnCount(); coluna++) {

            DefaultTableCellRenderer renderizador = new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable tabela, Object valor, boolean selecionada,
                        boolean foco, int linha, int coluna) {
                    JLabel celula = (JLabel) super.getTableCellRendererComponent(
                            tabela, valor, selecionada, foco, linha, coluna);

                    // converte a posição visual para a posição original da coluna
                    int colunaModelo = tabela.convertColumnIndexToModel(coluna);

                    // obtém o tipo do lançamento diretamente do modelo
                    int linhaModelo = tabela.convertRowIndexToModel(linha);
                    String tipo = tabela.getModel()
                            .getValueAt(linhaModelo, 1).toString();

                    // define o fundo alternado das linhas
                    if (selecionada) {
                        if (tipo.equals("Receita")) {
                            celula.setBackground(new Color(20, 75, 48));
                        } else {
                            celula.setBackground(new Color(90, 35, 42));
                        }

                        celula.setForeground(Color.WHITE);
                    } else {
                        celula.setBackground(linha % 2 == 0
                                ? AZUL_PAINEL
                                : new Color(25, 38, 59));

                        celula.setForeground(TEXTO);

                        // destaca receitas e despesas com suas respectivas cores
                        if (colunaModelo == 1 || colunaModelo == 3) {
                            celula.setForeground(tipo.equals("Receita")
                                    ? VERDE
                                    : VERMELHO);
                        }
                    }

                    // alinha valores e categorias à direita
                    if (colunaModelo >= 3) {
                        celula.setHorizontalAlignment(SwingConstants.RIGHT);
                    } else {
                        celula.setHorizontalAlignment(SwingConstants.LEFT);
                    }
                    celula.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                    return celula;
                }
            };

            tabela.getColumnModel().getColumn(coluna)
                    .setCellRenderer(renderizador);
        }

        // ajusta a largura das colunas
        tabela.getColumnModel().getColumn(0).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(85);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(300);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(160);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(150);
    }

/**
 * Realiza o cadastro de uma nova receita.
 *
 * Obtém os dados informados pelo usuário, valida suas conversões,
 * solicita o cadastro ao gerenciador e salva as alterações.
 */    private void cadastrarReceita() {
        String dataTexto = JOptionPane.showInputDialog(
                this, "Informe a data (dd/MM/aaaa):");
        if (dataTexto == null)
            return;

        String descricao = JOptionPane.showInputDialog(
                this, "Informe a descrição da receita:");
        if (descricao == null)
            return;

        String valorTexto = JOptionPane.showInputDialog(
                this, "Informe o valor da receita:");
        if (valorTexto == null)
            return;

        CategoriaReceita[] categorias = CategoriaReceita.values();
        CategoriaReceita categoria = (CategoriaReceita) JOptionPane.showInputDialog(
                this, "Selecione a categoria da receita:",
                "Categoria", JOptionPane.QUESTION_MESSAGE,
                null, categorias, categorias[0]);

        if (categoria == null)
            return;

        try {
            // converte os textos informados para os tipos utilizados pelo gerenciador
            DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate data = LocalDate.parse(dataTexto, formatoData);
            BigDecimal valor = new BigDecimal(
                    valorTexto.trim().replace(",", "."));

            // cadastra a receita utilizando as regras da camada de negócio
            gerenciador.gerarReceita(data, descricao, valor, categoria);

            try {
                // salva os lançamentos atualizados no arquivo CSV
                arquivo.salvar(gerenciador);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "A receita foi cadastrada, mas não foi possível salvar os dados: "
                                + e.getMessage(),
                        "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
                atualizarTela();
                return;
            }

            // atualiza os saldos e a tabela após o cadastro
            atualizarTela();

            JOptionPane.showMessageDialog(
                    this, "Receita cadastrada com sucesso!");
        } catch (DateTimeParseException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Data ou valor inválido. Verifique os dados informados.",
                    "Erro no cadastro", JOptionPane.ERROR_MESSAGE);
        }
    }

/**
 * Realiza o cadastro de uma nova despesa.
 *
 * Obtém os dados informados pelo usuário, valida suas conversões,
 * solicita o cadastro ao gerenciador e salva as alterações.
 */    
    private void cadastrarDespesa() {
        String dataTexto = JOptionPane.showInputDialog(
                this, "Informe a data (dd/MM/aaaa):");
        if (dataTexto == null)
            return;

        String descricao = JOptionPane.showInputDialog(
                this, "Informe a descrição da despesa:");
        if (descricao == null)
            return;

        String valorTexto = JOptionPane.showInputDialog(
                this, "Informe o valor da despesa:");
        if (valorTexto == null)
            return;

        CategoriaDespesa[] categorias = CategoriaDespesa.values();
        CategoriaDespesa categoria = (CategoriaDespesa) JOptionPane.showInputDialog(
                this, "Selecione a categoria da despesa:",
                "Categoria", JOptionPane.QUESTION_MESSAGE,
                null, categorias, categorias[0]);

        if (categoria == null)
            return;

        try {
            // converte os textos informados para os tipos utilizados pelo gerenciador
            DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate data = LocalDate.parse(dataTexto, formatoData);
            BigDecimal valor = new BigDecimal(
                    valorTexto.trim().replace(",", "."));

            // cadastra a despesa utilizando as regras da camada de negócio
            gerenciador.gerarDespesa(data, descricao, valor, categoria);

            try {
                // salva os lançamentos atualizados no arquivo CSV
                arquivo.salvar(gerenciador);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "A despesa foi cadastrada, mas não foi possível salvar os dados: "
                                + e.getMessage(),
                        "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
                atualizarTela();
                return;
            }

            // atualiza os saldos e a tabela após o cadastro
            atualizarTela();

            JOptionPane.showMessageDialog(
                    this, "Despesa cadastrada com sucesso!");
        } catch (DateTimeParseException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Data ou valor inválido. Verifique os dados informados.",
                    "Erro no cadastro", JOptionPane.ERROR_MESSAGE);
        }
    }

/**
 * Realiza a exclusão do lançamento selecionado na tabela.
 *
 * Solicita a confirmação do usuário, remove o lançamento pelo
 * identificador e tenta salvar os dados atualizados.
 */    private void excluirLancamento() {
        int linhaSelecionada = tabela.getSelectedRow();

        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(
                    this, "Selecione um lançamento para excluir.");
            return;
        }

        // obtém o lançamento correspondente à linha selecionada
        Lancamento lancamento = gerenciador.gerarExtrato().get(linhaSelecionada);

        String[] opcoes = { "Sim", "Não" };
        int confirmacao = JOptionPane.showOptionDialog(
                this, "Deseja realmente excluir este lançamento?",
                "Confirmar exclusão", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[1]);

        if (confirmacao != 0)
            return;

        // remove o lançamento utilizando seu identificador
        gerenciador.removerLancamento(lancamento.getId());

        try {
            // salva os lançamentos atualizados no arquivo CSV
            arquivo.salvar(gerenciador);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "O lançamento foi excluído, mas não foi possível salvar: "
                            + e.getMessage(),
                    "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
        }

        // atualiza os saldos e a tabela após a exclusão
        atualizarTela();
    }

/**
 * Realiza a edição do lançamento selecionado na tabela.
 *
 * Recupera os dados atuais, permite informar novos valores,
 * solicita a atualização ao gerenciador e salva as alterações.
 */    private void editarLancamento() {
        int linhaSelecionada = tabela.getSelectedRow();

        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(
                    this, "Selecione um lançamento para editar.");
            return;
        }

        // obtém o lançamento correspondente à linha selecionada
        Lancamento lancamento = gerenciador.gerarExtrato().get(linhaSelecionada);

        String dataTexto = JOptionPane.showInputDialog(
                this, "Informe a data (dd/MM/aaaa):",
                lancamento.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        if (dataTexto == null)
            return;

        String descricao = JOptionPane.showInputDialog(
                this, "Informe a descrição:", lancamento.getDescricao());
        if (descricao == null)
            return;

        String valorTexto = JOptionPane.showInputDialog(
                this, "Informe o valor:", lancamento.getValor().toPlainString());
        if (valorTexto == null)
            return;

        // define as categorias disponíveis conforme o tipo do lançamento
        Object[] categorias;

        if (lancamento instanceof Receita) {
            categorias = CategoriaReceita.values();
        } else {
            categorias = CategoriaDespesa.values();
        }

        // obtém a categoria atual conforme o tipo do lançamento
        CategoriaLancamento categoriaAtual;

        if (lancamento instanceof Receita receita) {
            categoriaAtual = receita.getCategoria();
        } else {
            Despesa despesa = (Despesa) lancamento;
            categoriaAtual = despesa.getCategoria();
        }

        CategoriaLancamento categoria = (CategoriaLancamento) JOptionPane.showInputDialog(
                this, "Selecione a categoria:",
                "Categoria", JOptionPane.QUESTION_MESSAGE,
                null, categorias, categoriaAtual);

        if (categoria == null)
            return;

        try {
            // converte os textos informados para os tipos utilizados pelo gerenciador
            LocalDate data = LocalDate.parse(
                    dataTexto, DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            BigDecimal valor = new BigDecimal(
                    valorTexto.trim().replace(",", "."));

            // altera os dados utilizando o identificador original
            gerenciador.editarLancamento(
                    lancamento.getId(), data, descricao, valor, categoria);

            try {
                // salva os lançamentos atualizados no arquivo CSV
                arquivo.salvar(gerenciador);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "A edição foi realizada, mas não foi possível salvar: "
                                + e.getMessage(),
                        "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
                atualizarTela();
                return;
            }

            // atualiza os saldos e a tabela após a edição
            atualizarTela();

            JOptionPane.showMessageDialog(
                    this, "Lançamento editado com sucesso!");
        } catch (DateTimeParseException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Data ou valor inválido. Verifique os dados informados.",
                    "Erro na edição", JOptionPane.ERROR_MESSAGE);
        }
    }
}
