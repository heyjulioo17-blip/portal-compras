import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Portal de Compras Simples com Interface Gráfica (Swing).
 *
 * O código está consolidado em uma única classe 'App' para ser
 * colado e executado diretamente em App.java.
 */
public class App extends JFrame {

    // --- 1. MODELO DE DADOS (Classes internas) ---

    static class Produto {
        private int id;
        private String nome;
        private double preco;

        public Produto(int id, String nome, double preco) {
            this.id = id;
            this.nome = nome;
            this.preco = preco;
        }

        public int getId() { return id; }
        public String getNome() { return nome; }
        public double getPreco() { return preco; }
    }

    static class Carrinho {
        private List<Produto> itens;

        public Carrinho() {
            this.itens = new ArrayList<>();
        }

        public void adicionarItem(Produto produto) {
            this.itens.add(produto);
        }
        
        // Novo método para remover item
        public void removerItem(Produto produto) {
            this.itens.remove(produto);
        }

        public double calcularTotal() {
            double total = 0.0;
            for (Produto p : itens) {
                total += p.getPreco();
            }
            return total;
        }

        public List<Produto> getItens() {
            return itens;
        }
    }

    // --- 2. COMPONENTES DA INTERFACE (Membros da classe) ---

    private final Carrinho carrinho = new Carrinho();
    private final List<Produto> catalogo;
    private final JList<String> carrinhoList = new JList<>(); // Usando JList para melhor visualização
    private final DefaultListModel<String> carrinhoListModel = new DefaultListModel<>();
    private final JLabel totalLabel = new JLabel("Total: R$ 0.00");

    // --- 3. CONSTRUTOR DA INTERFACE ---

    public App() {
        // Configurações básicas da Janela (JFrame)
        super("Portal de Compras Java Swing");
        this.catalogo = inicializarCatalogo();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 600);
        setLayout(new BorderLayout(15, 15)); // Layout principal

        // Configura o painel do Catálogo de Produtos
        JScrollPane catalogoScroll = criarPainelCatalogo();
        add(catalogoScroll, BorderLayout.CENTER);

        // Configura o painel do Carrinho
        JPanel carrinhoPanel = criarPainelCarrinho();
        add(carrinhoPanel, BorderLayout.EAST);

        // Configurações finais
        carrinhoList.setModel(carrinhoListModel);
        atualizarCarrinhoDisplay();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // --- 4. MÉTODOS DE SUPORTE ---

    private List<Produto> inicializarCatalogo() {
        List<Produto> produtos = new ArrayList<>();
        produtos.add(new Produto(1, "Mouse Gamer", 129.90));
        produtos.add(new Produto(2, "Teclado Mecânico", 350.00));
        produtos.add(new Produto(3, "Monitor LED 27\"", 1250.50));
        produtos.add(new Produto(4, "Headset Pro", 199.90));
        return produtos;
    }

    private JScrollPane criarPainelCatalogo() {
        JPanel painelProdutos = new JPanel();
        // Usamos um layout mais robusto para a lista de produtos
        painelProdutos.setLayout(new GridLayout(0, 1, 10, 10)); 
        painelProdutos.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10), "CATÁLOGO DE PRODUTOS"));
        
        for (Produto p : catalogo) {
            JPanel itemPanel = new JPanel(new BorderLayout(20, 0));
            
            JLabel produtoLabel = new JLabel(String.format("  [%d] %s (R$ %.2f)", p.getId(), p.getNome(), p.getPreco()));
            produtoLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

            JButton addButton = new JButton("Adicionar");
            addButton.addActionListener(e -> adicionarAoCarrinho(p)); // Uso de Lambda (mais moderno)

            itemPanel.add(produtoLabel, BorderLayout.CENTER);
            itemPanel.add(addButton, BorderLayout.EAST);
            painelProdutos.add(itemPanel);
        }

        JScrollPane scroll = new JScrollPane(painelProdutos);
        scroll.setBorder(null); // Remove a borda padrão do scroll
        return scroll;
    }

    private JPanel criarPainelCarrinho() {
        JPanel carrinhoPanel = new JPanel(new BorderLayout(5, 5));
        carrinhoPanel.setBorder(BorderFactory.createTitledBorder("SEU CARRINHO"));
        
        // JList para exibir os itens
        carrinhoList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(carrinhoList);
        
        // Painel de Ações do Carrinho
        JPanel acoesPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        JButton removerButton = new JButton("Remover Selecionado");
        removerButton.setBackground(Color.LIGHT_GRAY);
        removerButton.addActionListener(e -> removerItemSelecionado());
        
        JButton finalizarButton = new JButton("Finalizar Compra");
        finalizarButton.setBackground(new Color(50, 200, 50)); // Verde
        finalizarButton.setForeground(Color.WHITE);
        finalizarButton.addActionListener(e -> finalizarCompra());

        acoesPanel.add(removerButton);
        acoesPanel.add(finalizarButton);
        
        // Painel inferior com Total e Ações
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        totalLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        bottomPanel.add(totalLabel, BorderLayout.NORTH);
        bottomPanel.add(acoesPanel, BorderLayout.SOUTH);

        carrinhoPanel.add(scrollPane, BorderLayout.CENTER);
        carrinhoPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        return carrinhoPanel;
    }

    private void adicionarAoCarrinho(Produto produto) {
        carrinho.adicionarItem(produto);
        atualizarCarrinhoDisplay();
    }
    
    private void removerItemSelecionado() {
        int indiceSelecionado = carrinhoList.getSelectedIndex();
        if (indiceSelecionado != -1) {
            // O item na JList corresponde ao item no carrinho.
            Produto produtoParaRemover = carrinho.getItens().get(indiceSelecionado);
            carrinho.removerItem(produtoParaRemover);
            atualizarCarrinhoDisplay();
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um item para remover.", "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void atualizarCarrinhoDisplay() {
        carrinhoListModel.clear();
        
        // Preenche o JList com os itens do carrinho
        carrinho.getItens().stream()
                .map(p -> String.format("%s (R$ %.2f)", p.getNome(), p.getPreco()))
                .forEach(carrinhoListModel::addElement);

        // Atualiza o total
        totalLabel.setText(String.format("Total: R$ %.2f", carrinho.calcularTotal()));
    }
    
    private void finalizarCompra() {
        if (carrinho.getItens().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seu carrinho está vazio. Adicione produtos antes de finalizar.", "Erro", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        double total = carrinho.calcularTotal();
        JOptionPane.showMessageDialog(this, 
            String.format("Compra finalizada com sucesso!\nTotal a Pagar: R$ %.2f\nObrigado por comprar!", total), 
            "Checkout", JOptionPane.INFORMATION_MESSAGE);
        
        // Limpa o carrinho
        carrinho.getItens().clear();
        atualizarCarrinhoDisplay();
    }


    // --- 5. PONTO DE ENTRADA (main) ---

    public static void main(String[] args) {
        
    }
}