package view;

import java.awt.EventQueue;
import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.BorderLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.border.*;
import java.util.*;

public class TelaCacaPalavra extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JPanel pnLetras;
    private JPanel pnPonteiro;
    private JPanel pnMao;

    private List<JLabel> quadrados;
    private JLabel ponteiro;
    private JLabel lblMao; // mostra qual letra está sendo segurada

    private int posicaoAtual = 0;
    private String letraSegurada = null;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                TelaCacaPalavra frame = new TelaCacaPalavra();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public TelaCacaPalavra() {
        setTitle("Caça Palavras");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 500, 350);

        contentPane = new JPanel(new BorderLayout(0, 0));
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);

        // Painel das letras
        pnLetras = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        contentPane.add(pnLetras, BorderLayout.NORTH);

        // Painel do ponteiro
        pnPonteiro = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        ponteiro = new JLabel("🔽", SwingConstants.CENTER);
        ponteiro.setFont(new Font("Arial", Font.PLAIN, 24));
        pnPonteiro.add(ponteiro);
        contentPane.add(pnPonteiro, BorderLayout.CENTER);

        // Painel da "mão" (letra que está sendo segurada)
        pnMao = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        lblMao = new JLabel("Mão: (vazia)");
        lblMao.setFont(new Font("Arial", Font.BOLD, 18));
        lblMao.setForeground(Color.DARK_GRAY);
        pnMao.add(lblMao);
        contentPane.add(pnMao, BorderLayout.SOUTH);

        // Criar letras iniciais
        String palavra = "JAVA";
        quadrados = new ArrayList<>();

        for (int i = 0; i < palavra.length(); i++) {
            JLabel lbl = new JLabel(String.valueOf(palavra.charAt(i)), SwingConstants.CENTER);
            lbl.setPreferredSize(new Dimension(60, 60));
            lbl.setOpaque(true);
            lbl.setBackground(new Color(0, 0, 160));
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("Arial", Font.BOLD, 20));
            lbl.setBorder(new LineBorder(Color.BLACK, 2));
            quadrados.add(lbl);
            pnLetras.add(lbl);
        }

        // Destacar o primeiro quadrado
        quadrados.get(posicaoAtual).setBorder(new LineBorder(Color.YELLOW, 3));

        // Listener de teclado
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        moverPonteiro(-1);
                        break;
                    case KeyEvent.VK_RIGHT:
                        moverPonteiro(1);
                        break;
                    case KeyEvent.VK_SPACE:
                        if (letraSegurada == null)
                            puxarLetra();
                        else
                            inserirLetra();
                        break;
                }
            }
        });

        setFocusable(true);
        requestFocusInWindow();
    }

    // Move o ponteiro
    private void moverPonteiro(int direcao) {
        if (quadrados.isEmpty()) return;

        quadrados.get(posicaoAtual).setBorder(new LineBorder(Color.BLACK, 2));

        posicaoAtual += direcao;
        if (posicaoAtual < 0) posicaoAtual = quadrados.size() - 1;
        if (posicaoAtual >= quadrados.size()) posicaoAtual = 0;

        quadrados.get(posicaoAtual).setBorder(new LineBorder(Color.YELLOW, 3));
    }

    // Remove uma letra da lista e guarda
    private void puxarLetra() {
        if (quadrados.isEmpty()) return;

        JLabel letraRemovida = quadrados.get(posicaoAtual);
        letraSegurada = letraRemovida.getText();

        // Remove da lista e do painel
        quadrados.remove(posicaoAtual);
        pnLetras.remove(letraRemovida);

        // Atualiza label da mão
        lblMao.setText("Mão: " + letraSegurada);
        lblMao.setForeground(Color.BLUE);

        // Reajusta posição
        if (posicaoAtual >= quadrados.size() && posicaoAtual > 0) posicaoAtual--;

        atualizarPainel();
    }

    // Insere a letra segurada logo após a posição atual
    private void inserirLetra() {
        if (letraSegurada == null) return;

        JLabel lbl = new JLabel(letraSegurada, SwingConstants.CENTER);
        lbl.setPreferredSize(new Dimension(60, 60));
        lbl.setOpaque(true);
        lbl.setBackground(new Color(0, 0, 160));
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Arial", Font.BOLD, 20));
        lbl.setBorder(new LineBorder(Color.BLACK, 2));

        // 🟢 Agora insere na posição atual, não depois dela
        int posInserir = 0;
        
        if(posicaoAtual == quadrados.size() - 1) {
        	posInserir = quadrados.size();
        }else {
        	posInserir = posicaoAtual;	
        }
        

        // Se a lista estiver vazia, adiciona normalmente
        if (quadrados.isEmpty()) {
            quadrados.add(lbl);
            pnLetras.add(lbl);
            posicaoAtual = 0;
        } else {
            quadrados.add(posInserir, lbl);
            pnLetras.add(lbl, posInserir);
        }

        letraSegurada = null;
        lblMao.setText("Mão: (vazia)");
        lblMao.setForeground(Color.DARK_GRAY);

        atualizarPainel();
    }


    // Atualiza visualmente o painel
    private void atualizarPainel() {
        pnLetras.revalidate();
        pnLetras.repaint();

        if (!quadrados.isEmpty()) {
            for (JLabel lbl : quadrados) lbl.setBorder(new LineBorder(Color.BLACK, 2));
            quadrados.get(posicaoAtual).setBorder(new LineBorder(Color.YELLOW, 3));
        }
    }
}
