import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.Random;

public class Game2048 extends JPanel implements KeyListener, MouseListener, ActionListener {

    int size = 4;
    int width = 520;
    int height = 720;
    int boardSize = 452;
    int gap = 12;
    int cell = 98;
    int boardX = 34;
    int boardY = 206;

    int[][] grid = new int[4][4];
    int[][] popType = new int[4][4];
    int[][] newGrid = new int[4][4];
    boolean[][] mergedCells = new boolean[4][4];
    int[][] undoGrid = null;
    int undoScore = 0;

    int score = 0;
    int best = 0;
    boolean gameOver = false;
    boolean win = false;
    boolean alreadyWon = false;

    boolean sliding = false;
    boolean popping = false;
    long slideStart = 0;
    long popStart = 0;
    long plusStart = 0;
    boolean showPlus = false;
    int pending = -1;

    ArrayList<int[]> moves = new ArrayList<int[]>();

    Rectangle newButton = new Rectangle(34, 134, 130, 44);
    Rectangle undoButton = new Rectangle(176, 134, 130, 44);
    Rectangle okButton = new Rectangle(180, 432, 160, 48);

    Random random = new Random();
    Timer timer;

    public Game2048() {
        setPreferredSize(new Dimension(width, height));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        newGame();
        timer = new Timer(10, this);
        timer.start();
    }

    void newGame() {
        grid = new int[4][4];
        popType = new int[4][4];
        score = 0;
        gameOver = false;
        win = false;
        alreadyWon = false;
        sliding = false;
        pending = -1;
        undoGrid = null;
        showPlus = false;
        addNumber();
        addNumber();
        popping = true;
        popStart = System.currentTimeMillis();
    }

    void undo() {
        if (undoGrid == null || sliding) {
            return;
        }
        grid = undoGrid;
        score = undoScore;
        undoGrid = null;
        gameOver = false;
        win = false;
        popping = false;
        popType = new int[4][4];
    }

    void addNumber() {
        ArrayList<int[]> empty = new ArrayList<int[]>();
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (grid[r][c] == 0) {
                    int[] pos = new int[2];
                    pos[0] = r;
                    pos[1] = c;
                    empty.add(pos);
                }
            }
        }
        if (empty.size() == 0) {
            return;
        }
        int[] pick = empty.get(random.nextInt(empty.size()));
        if (random.nextInt(10) == 0) {
            grid[pick[0]][pick[1]] = 4;
        } else {
            grid[pick[0]][pick[1]] = 2;
        }
        popType[pick[0]][pick[1]] = 1;
    }

    int getRow(int dir, int i, int j) {
        if (dir == 0) {
            return i;
        }
        if (dir == 1) {
            return i;
        }
        if (dir == 2) {
            return j;
        }
        return 3 - j;
    }

    int getCol(int dir, int i, int j) {
        if (dir == 0) {
            return j;
        }
        if (dir == 1) {
            return 3 - j;
        }
        return i;
    }

    void move(int dir) {
        if (gameOver || win) {
            return;
        }
        if (sliding) {
            pending = dir;
            return;
        }

        int[][] result = new int[4][4];
        boolean[][] merged = new boolean[4][4];
        ArrayList<int[]> list = new ArrayList<int[]>();
        int mergeCount = 0;
        boolean changed = false;

        for (int i = 0; i < 4; i++) {
            int count = 0;
            boolean canMerge = false;
            for (int j = 0; j < 4; j++) {
                int r = getRow(dir, i, j);
                int c = getCol(dir, i, j);
                int v = grid[r][c];
                if (v == 0) {
                    continue;
                }
                int toR;
                int toC;
                if (count > 0 && canMerge && result[getRow(dir, i, count - 1)][getCol(dir, i, count - 1)] == v) {
                    toR = getRow(dir, i, count - 1);
                    toC = getCol(dir, i, count - 1);
                    result[toR][toC] = v * 2;
                    merged[toR][toC] = true;
                    mergeCount = mergeCount + 1;
                    canMerge = false;
                } else {
                    toR = getRow(dir, i, count);
                    toC = getCol(dir, i, count);
                    result[toR][toC] = v;
                    count = count + 1;
                    canMerge = true;
                }
                if (toR != r || toC != c) {
                    changed = true;
                }
                int[] m = new int[5];
                m[0] = r;
                m[1] = c;
                m[2] = toR;
                m[3] = toC;
                m[4] = v;
                list.add(m);
            }
        }

        if (!changed) {
            return;
        }

        undoGrid = new int[4][4];
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                undoGrid[r][c] = grid[r][c];
            }
        }
        undoScore = score;

        if (mergeCount > 0) {
            score = score + 1;
            if (score > best) {
                best = score;
            }
            showPlus = true;
            plusStart = System.currentTimeMillis();
        }

        moves = list;
        newGrid = result;
        mergedCells = merged;
        popping = false;
        popType = new int[4][4];
        sliding = true;
        slideStart = System.currentTimeMillis();
    }

    void finishSlide() {
        sliding = false;
        grid = newGrid;
        popType = new int[4][4];
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (mergedCells[r][c]) {
                    popType[r][c] = 2;
                }
            }
        }
        addNumber();
        popping = true;
        popStart = System.currentTimeMillis();

        if (alreadyWon == false) {
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    if (grid[r][c] >= 2048) {
                        alreadyWon = true;
                        win = true;
                    }
                }
            }
        }

        if (canMove() == false) {
            gameOver = true;
        }

        if (pending != -1) {
            int p = pending;
            pending = -1;
            move(p);
        }
    }

    boolean canMove() {
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (grid[r][c] == 0) {
                    return true;
                }
                if (c < 3 && grid[r][c] == grid[r][c + 1]) {
                    return true;
                }
                if (r < 3 && grid[r][c] == grid[r + 1][c]) {
                    return true;
                }
            }
        }
        return false;
    }

    public void actionPerformed(ActionEvent e) {
        long now = System.currentTimeMillis();
        if (sliding && now - slideStart >= 130) {
            finishSlide();
        }
        if (popping && now - popStart >= 230) {
            popping = false;
            popType = new int[4][4];
        }
        if (showPlus && now - plusStart > 800) {
            showPlus = false;
        }
        repaint();
    }

    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            move(0);
        }
        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            move(1);
        }
        if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
            move(2);
        }
        if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
            move(3);
        }
        if (key == KeyEvent.VK_R) {
            newGame();
        }
        if (key == KeyEvent.VK_Z) {
            undo();
        }
        if (key == KeyEvent.VK_ENTER || key == KeyEvent.VK_SPACE) {
            okPressed();
        }
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    void okPressed() {
        if (gameOver) {
            newGame();
        } else if (win) {
            win = false;
        }
    }

    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        Point p = e.getPoint();
        if ((gameOver || win) && okButton.contains(p)) {
            okPressed();
        } else if (newButton.contains(p)) {
            newGame();
        } else if (undoButton.contains(p)) {
            undo();
        }
    }

    public void mouseClicked(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }

    Color tileColor(int v) {
        if (v == 2) return new Color(0xe2e8f0);
        if (v == 4) return new Color(0xcbd5e1);
        if (v == 8) return new Color(0xfdba74);
        if (v == 16) return new Color(0xfb923c);
        if (v == 32) return new Color(0xf97316);
        if (v == 64) return new Color(0xef4444);
        if (v == 128) return new Color(0xfacc15);
        if (v == 256) return new Color(0xa3e635);
        if (v == 512) return new Color(0x34d399);
        if (v == 1024) return new Color(0x22d3ee);
        if (v == 2048) return new Color(0x8b5cf6);
        return new Color(0xec4899);
    }

    double cellX(int c) {
        return boardX + gap + c * (cell + gap);
    }

    double cellY(int r) {
        return boardY + gap + r * (cell + gap);
    }

    double easeOut(double t) {
        double u = 1 - t;
        return 1 - u * u * u;
    }

    double easeBack(double t) {
        double c1 = 1.70158;
        double c3 = c1 + 1;
        double u = t - 1;
        return 1 + c3 * u * u * u + c1 * u * u;
    }

    void drawCenter(Graphics2D g, String text, double cx, double cy) {
        FontMetrics fm = g.getFontMetrics();
        float x = (float) (cx - fm.stringWidth(text) / 2.0);
        float y = (float) (cy + (fm.getAscent() - fm.getDescent()) / 2.0);
        g.drawString(text, x, y);
    }

    Font makeFont(int style, float s) {
        return new Font(Font.SANS_SERIF, style, 12).deriveFont(style, s);
    }

    void drawButton(Graphics2D g, Rectangle r, String text, Color c1, Color c2) {
        RoundRectangle2D shape = new RoundRectangle2D.Double(r.x, r.y, r.width, r.height, 14, 14);
        g.setPaint(new GradientPaint(r.x, r.y, c1, r.x + r.width, r.y + r.height, c2));
        g.fill(shape);
        g.setFont(makeFont(Font.BOLD, 15f));
        g.setColor(Color.WHITE);
        drawCenter(g, text, r.getCenterX(), r.getCenterY());
    }

    void drawScoreBox(Graphics2D g, int x, int y, String label, int value) {
        RoundRectangle2D box = new RoundRectangle2D.Double(x, y, 110, 62, 16, 16);
        g.setColor(new Color(0x1e293b));
        g.fill(box);
        g.setFont(makeFont(Font.BOLD, 11f));
        g.setColor(new Color(0x94a3b8));
        drawCenter(g, label, x + 55, y + 18);
        g.setFont(makeFont(Font.BOLD, 24f));
        g.setColor(Color.WHITE);
        drawCenter(g, "" + value, x + 55, y + 42);
    }

    void drawTile(Graphics2D g, double x, double y, int v, double scale) {
        Color base = tileColor(v);
        double s = cell * scale;
        double cx = x + cell / 2.0;
        double cy = y + cell / 2.0;
        double left = cx - s / 2;
        double top = cy - s / 2;
        double arc = 16 * scale;

        if (v >= 128) {
            for (int i = 3; i >= 1; i--) {
                g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 22));
                double e = i * 4 * scale;
                g.fill(new RoundRectangle2D.Double(left - e, top - e, s + 2 * e, s + 2 * e, arc + e, arc + e));
            }
        }

        g.setColor(new Color(0, 0, 0, 55));
        g.fill(new RoundRectangle2D.Double(left, top + 4 * scale, s, s, arc, arc));

        Color light = new Color((base.getRed() + 255) / 2, (base.getGreen() + 255) / 2, (base.getBlue() + 255) / 2);
        g.setPaint(new GradientPaint((float) left, (float) top, light, (float) left, (float) (top + s), base));
        g.fill(new RoundRectangle2D.Double(left, top, s, s, arc, arc));

        String text = "" + v;
        float fontSize = 44f;
        if (text.length() == 3) fontSize = 38f;
        if (text.length() == 4) fontSize = 31f;
        if (text.length() >= 5) fontSize = 25f;
        g.setFont(makeFont(Font.BOLD, (float) (fontSize * scale)));
        if (v <= 4 || v == 128 || v == 256) {
            g.setColor(new Color(0x1e293b));
        } else {
            g.setColor(Color.WHITE);
        }
        drawCenter(g, text, cx, cy);
    }

    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setPaint(new GradientPaint(0, 0, new Color(0x0f172a), width, height, new Color(0x1e1b4b)));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setFont(makeFont(Font.BOLD, 68f));
        g.setPaint(new GradientPaint(34, 40, new Color(0x818cf8), 190, 100, new Color(0xc084fc)));
        g.drawString("2048", 32, 92);
        g.setFont(makeFont(Font.PLAIN, 14f));
        g.setColor(new Color(0x94a3b8));
        g.drawString("타일을 합쳐 2048을 만들어 보세요", 36, 116);

        drawScoreBox(g, 254, 36, "SCORE", score);
        drawScoreBox(g, 376, 36, "BEST", best);

        if (showPlus) {
            double t = (System.currentTimeMillis() - plusStart) / 800.0;
            if (t > 1) t = 1;
            int a = (int) (255 * (1 - t * t));
            g.setFont(makeFont(Font.BOLD, 20f));
            g.setColor(new Color(134, 239, 172, a));
            drawCenter(g, "+1", 309, 46 - 38 * easeOut(t));
        }

        drawButton(g, newButton, "새 게임", new Color(0x818cf8), new Color(0xc084fc));
        drawButton(g, undoButton, "되돌리기", new Color(0x475569), new Color(0x334155));

        g.setColor(new Color(0, 0, 0, 70));
        g.fill(new RoundRectangle2D.Double(boardX, boardY + 8, boardSize, boardSize, 26, 26));
        g.setColor(new Color(0x1e293b));
        g.fill(new RoundRectangle2D.Double(boardX, boardY, boardSize, boardSize, 26, 26));

        g.setColor(new Color(0x334155));
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                g.fill(new RoundRectangle2D.Double(cellX(c), cellY(r), cell, cell, 16, 16));
            }
        }

        if (sliding) {
            double t = (System.currentTimeMillis() - slideStart) / 130.0;
            if (t > 1) t = 1;
            t = easeOut(t);
            for (int i = 0; i < moves.size(); i++) {
                int[] m = moves.get(i);
                double x = cellX(m[1]) + (cellX(m[3]) - cellX(m[1])) * t;
                double y = cellY(m[0]) + (cellY(m[2]) - cellY(m[0])) * t;
                drawTile(g, x, y, m[4], 1.0);
            }
        } else {
            double t = 1;
            if (popping) {
                t = (System.currentTimeMillis() - popStart) / 230.0;
                if (t > 1) t = 1;
            }
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    if (grid[r][c] == 0) {
                        continue;
                    }
                    double s = 1;
                    if (popType[r][c] == 1) {
                        s = easeBack(t);
                    }
                    if (popType[r][c] == 2) {
                        s = 1 + 0.2 * Math.sin(Math.PI * t);
                    }
                    if (s < 0.01) s = 0.01;
                    drawTile(g, cellX(c), cellY(r), grid[r][c], s);
                }
            }
        }

        if (gameOver || win) {
            if (gameOver) {
                g.setColor(new Color(15, 23, 42, 215));
            } else {
                g.setColor(new Color(76, 29, 149, 205));
            }
            g.fill(new RoundRectangle2D.Double(boardX, boardY, boardSize, boardSize, 26, 26));

            g.setFont(makeFont(Font.BOLD, 46f));
            g.setColor(Color.WHITE);
            if (gameOver) {
                drawCenter(g, "게임 오버", width / 2.0, boardY + boardSize / 2.0 - 40);
            } else {
                drawCenter(g, "2048 달성!", width / 2.0, boardY + boardSize / 2.0 - 40);
            }
            g.setFont(makeFont(Font.PLAIN, 17f));
            g.setColor(new Color(0xcbd5e1));
            if (gameOver) {
                drawCenter(g, "최종 점수 " + score, width / 2.0, boardY + boardSize / 2.0 + 2);
                drawButton(g, okButton, "다시 하기", new Color(0x818cf8), new Color(0xc084fc));
            } else {
                drawCenter(g, "계속해서 더 높은 점수에 도전하세요", width / 2.0, boardY + boardSize / 2.0 + 2);
                drawButton(g, okButton, "계속하기", new Color(0x818cf8), new Color(0xc084fc));
            }
        }

        g.setFont(makeFont(Font.PLAIN, 13f));
        g.setColor(new Color(0x94a3b8));
        drawCenter(g, "← ↑ ↓ → / WASD 이동   ·   R 새 게임   ·   Z 되돌리기", width / 2.0, boardY + boardSize + 30);
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("2048");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Game2048 game = new Game2048();
        frame.setContentPane(game);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        game.requestFocusInWindow();
    }
}
