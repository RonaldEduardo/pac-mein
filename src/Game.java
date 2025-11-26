package src;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class Game extends JFrame implements Runnable, KeyListener {

    private static final int BASE_SPEED = 150;
    private static final boolean RUNNING = true;
    public double playerX = 40;
    public double playerY = 40;

    public double velX = 0;
    public double velY = 0;

    TelaDeJogo tela;
    Thread gameThread;

    public Game() {
        this.setTitle("Pac-Man"); // tittulo
        this.setResizable(false); // se pode ajustar o tamanho da tela
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // matar o processo ao fechar o programa

        this.addKeyListener(this);

        tela = new TelaDeJogo(this);
        this.add(tela);
        this.pack();
        this.setLocationRelativeTo(null); // centraliza a tela do pc
        this.setVisible(true);

        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        this.requestFocus();

        long lastTime = System.nanoTime();

        // Variável para converter nanossegundos para segundos (matemática simples)
        final double nsPerSecond = 1_000_000_000.0;

        while (RUNNING) {
            // 2. Pega o tempo AGORA, no início do frame
            long now = System.nanoTime();

            // 3. Calcula a diferença (Delta) em Nanossegundos
            long nanoDelta = now - lastTime;

            // 4. Atualiza o lastTime para o próximo ciclo
            lastTime = now;

            // 5. Converte para Segundos (Double) para usar na física
            // Ex: Se o jogo rodou a 60FPS, dt será aprox 0.016
            double dt = nanoDelta / nsPerSecond;

            update(dt);
            tela.repaint();// "atualizando"
        }
    }

    public void update(Double deltaTime) {// basicamente toda a logaica ta aqui, gira em torno do player
        double pixelMovimentoX = (velX * deltaTime);
        double pixelMovimentoY = (velY * deltaTime);

        int proximoX = (int) (playerX + pixelMovimentoX);
        int proximoY = (int) (playerY + pixelMovimentoY);

        int atualX = (int) playerY;
        int atualY = (int) playerX;

        if (!colidiu(proximoX, (int) playerY)) {
            playerX += pixelMovimentoX; // Atualiza a posição real (Double)
        }

        // Se NÃO colidir na nova posição Y, permitimos o movimento
        if (!colidiu((int) playerX, proximoY)) {
            playerY += pixelMovimentoY; // Atualiza a posição real (Double)
        }
    }

    public boolean colidiu(int nextX, int nextY) {
        int tamanho = 35; // tamanho do pia, menor que um pixe em tese
        int margem = 5;
        int colunaEsquerda = (nextX) / tela.BLOCK_SIZE;
        int colunaDireita = (nextX + tamanho) / tela.BLOCK_SIZE;
        int linhaTopo = (nextY) / tela.BLOCK_SIZE;
        int linhaBaixo = (nextY + tamanho) / tela.BLOCK_SIZE;

        // Acessamos o mapa da TelaDeJogo
        // Cuidado: Precisamos tratar limites para não crashar se sair da tela
        if (colunaEsquerda < 0 || colunaDireita >= 20 || linhaTopo < 0 || linhaBaixo >= 15) {
            return true; // Saiu do mapa = colisão (ou teletransporte, veremos depois)
        }

        // Se qualquer uma das pontas tocar numa parede (1), retorna TRUE (Colidiu)
        if (tela.mapa[linhaTopo][colunaEsquerda] == 1 ||
                tela.mapa[linhaTopo][colunaDireita] == 1 ||
                tela.mapa[linhaBaixo][colunaEsquerda] == 1 ||
                tela.mapa[linhaBaixo][colunaDireita] == 1) {
            return true;
        }

        return false;
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_RIGHT) {
            velX = BASE_SPEED; // Positivo anda para direita
            velY = 0;
        }
        if (code == KeyEvent.VK_LEFT) {
            velX = -BASE_SPEED; // Negativo anda para esquerda
            velY = 0;
        }
        if (code == KeyEvent.VK_UP) {
            velY = -BASE_SPEED; // Negativo sobe!
            velX = 0;
        }
        if (code == KeyEvent.VK_DOWN) {
            velY = BASE_SPEED; // Positivo desce
            velX = 0;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // QUANDO SOLTA
        // No Pacman original, ele continua andando até bater na parede.
        // Mas se você quiser que ele pare ao soltar, descomente as linhas abaixo:

        // velX = 0;
        // velY = 0;
    }
}

class TelaDeJogo extends JPanel {
    Game game;
    public final int BLOCK_SIZE = 40; // pixels 40x40

    // 1 = parede, 0 - chao
    public int[][] mapa = {
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 },
            { 1, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1 },
            { 1, 0, 1, 1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 0, 1 },
            { 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1 },
            { 1, 0, 1, 1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 0, 1 },
            { 1, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1 },
            { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 },
    };

    public TelaDeJogo(Game game) {
        this.game = game;
        this.setPreferredSize(new Dimension(800, 600));
        this.setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // mapa
        for (int row = 0; row < mapa.length; row++) {
            for (int col = 0; col < mapa[0].length; col++) {

                int tipoBloco = mapa[row][col];

                if (tipoBloco == 1) {
                    g.setColor(Color.BLUE);

                    g.fillRect(col * BLOCK_SIZE, row * BLOCK_SIZE, BLOCK_SIZE, BLOCK_SIZE);

                    // Um contorno preto para separar os blocos
                    g.setColor(Color.BLACK);
                    g.drawRect(col * BLOCK_SIZE, row * BLOCK_SIZE, BLOCK_SIZE, BLOCK_SIZE);
                }

            }
        }

        g.setColor(Color.YELLOW);

        g.fillOval((int) game.playerX, (int) game.playerY, 30, 30);

        g.setColor(Color.WHITE);
        g.drawString("Posicao x: " + game.playerX, 10, 20);

    }

}