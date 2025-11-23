// File: PipePuzzleGame.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Pipe Puzzle - simple implementation using Java Swing
 * - Klik tile untuk memutar 90 derajat
 * - Auto-check koneksi dari source ke target
 * - Ada Reset dan Next Level
 */
public class Pipepuzzle {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameFrame().setVisible(true));
    }
}

/* ----------------------------- Model ------------------------------ */
enum TileType {
    EMPTY, STRAIGHT, CURVE, TJUNCTION, CROSS, SOURCE, TARGET
}

enum Dir { N, E, S, W }

class Tile {
    TileType type;
    int rotation; // 0,90,180,270

    Tile(TileType type, int rotation) {
        this.type = type;
        this.rotation = rotation % 360;
    }

    void rotateCW() {
        rotation = (rotation + 90) % 360;
    }

    // return set of open directions for this tile based on type+rotation
    EnumSet<Dir> openDirs() {
        EnumSet<Dir> s = EnumSet.noneOf(Dir.class);
        switch (type) {
            case EMPTY: break;
            case STRAIGHT:
                if (rotation % 180 == 0) { s.add(Dir.N); s.add(Dir.S); }
                else { s.add(Dir.E); s.add(Dir.W); }
                break;
            case CURVE:
                // rotation 0 => N,E ; 90 => E,S ; 180 => S,W ; 270 => W,N
                if (rotation == 0) { s.add(Dir.N); s.add(Dir.E); }
                else if (rotation == 90) { s.add(Dir.E); s.add(Dir.S); }
                else if (rotation == 180) { s.add(Dir.S); s.add(Dir.W); }
                else { s.add(Dir.W); s.add(Dir.N); }
                break;
            case TJUNCTION:
                // rotation 0 => N,E,W (missing S)
                if (rotation == 0) { s.add(Dir.N); s.add(Dir.E); s.add(Dir.W);}
                else if (rotation == 90) { s.add(Dir.N); s.add(Dir.E); s.add(Dir.S);}
                else if (rotation == 180) { s.add(Dir.E); s.add(Dir.S); s.add(Dir.W);}
                else { s.add(Dir.N); s.add(Dir.S); s.add(Dir.W);}
                break;
            case CROSS:
                s.addAll(EnumSet.allOf(Dir.class));
                break;
            case SOURCE:
            case TARGET:
                // treat as single-direction connector according to rotation
                if (rotation == 0) s.add(Dir.N);
                else if (rotation == 90) s.add(Dir.E);
                else if (rotation == 180) s.add(Dir.S);
                else s.add(Dir.W);
                break;
        }
        return s;
    }
}

/* ----------------------------- UI / Controller ------------------------------ */
class GameFrame extends JFrame {
    private Level[] levels;
    private int currentLevelIndex = 0;
    private Level currentLevel;
    private JPanel gridPanel;
    private JLabel statusLabel;
    private JButton resetBtn, nextBtn;

    GameFrame() {
        setTitle("Pipe Puzzle - Simple");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 700);
        setLocationRelativeTo(null);

        levels = createLevels();
        currentLevel = levels[currentLevelIndex];

        initUI();
        renderLevel();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel("Level 1");
        top.add(statusLabel);

        resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> {
            currentLevel.reset();
            renderLevel();
        });
        top.add(resetBtn);

        nextBtn = new JButton("Next Level");
        nextBtn.setEnabled(false);
        nextBtn.addActionListener(e -> {
            if (currentLevelIndex < levels.length - 1) {
                currentLevelIndex++;
                currentLevel = levels[currentLevelIndex];
                statusLabel.setText("Level " + (currentLevelIndex + 1));
                nextBtn.setEnabled(false);
                renderLevel();
            } else {
                JOptionPane.showMessageDialog(this, "Semua level selesai! Selamat!");
            }
        });
        top.add(nextBtn);

        add(top, BorderLayout.NORTH);

        gridPanel = new JPanel();
        add(gridPanel, BorderLayout.CENTER);
    }

    private void renderLevel() {
        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(currentLevel.rows, currentLevel.cols));
        for (int r = 0; r < currentLevel.rows; r++) {
            for (int c = 0; c < currentLevel.cols; c++) {
                Tile tile = currentLevel.getTile(r, c);
                TileView tv = new TileView(tile, r, c, this::onTileClicked);
                gridPanel.add(tv);
            }
        }
        revalidate();
        repaint();
        checkWinState();
    }

    private void onTileClicked(int row, int col) {
        Tile t = currentLevel.getTile(row, col);
        if (t.type != TileType.EMPTY) {
            t.rotateCW();
            renderLevel();
        }
    }

    void checkWinState() {
        boolean win = currentLevel.checkSolved();
        nextBtn.setEnabled(win);
        if (win) {
            statusLabel.setText("Level " + (currentLevelIndex + 1) + " - Completed!");
            // show dialog
            JOptionPane.showMessageDialog(this, "Level completed!");
        } else {
            statusLabel.setText("Level " + (currentLevelIndex + 1));
        }
    }

    // Levels hard-coded here
    private Level[] createLevels() {
        List<Level> L = new ArrayList<>();

        // Level 1 - 3x3 simple vertical
        Level lvl1 = new Level(3,3);
        lvl1.setTile(0,1, new Tile(TileType.SOURCE, 180)); // source facing down
        lvl1.setTile(1,1, new Tile(TileType.STRAIGHT, 0)); // vertical
        lvl1.setTile(2,1, new Tile(TileType.TARGET, 0)); // target facing up
        L.add(lvl1);

        // Level 2 - 4x4 zigzag
        Level lvl2 = new Level(4,4);
        lvl2.setTile(0,0, new Tile(TileType.SOURCE, 90)); // source -> right
        lvl2.setTile(0,1, new Tile(TileType.CURVE, 90));  // needs rotate maybe
        lvl2.setTile(1,1, new Tile(TileType.CURVE, 90));
        lvl2.setTile(1,2, new Tile(TileType.CURVE, 180));
        lvl2.setTile(2,2, new Tile(TileType.STRAIGHT, 0));
        lvl2.setTile(3,2, new Tile(TileType.CURVE, 270));
        lvl2.setTile(3,3, new Tile(TileType.TARGET, 270)); // target facing left
        L.add(lvl2);

        // Level 3 - 5x5 T-junction trick
        Level lvl3 = new Level(5,5);
        lvl3.setTile(0,2, new Tile(TileType.SOURCE, 180));
        lvl3.setTile(1,2, new Tile(TileType.CURVE, 90));
        lvl3.setTile(1,3, new Tile(TileType.STRAIGHT, 90));
        lvl3.setTile(2,3, new Tile(TileType.CURVE, 180));
        lvl3.setTile(2,2, new Tile(TileType.TJUNCTION, 0)); // can distract
        lvl3.setTile(3,2, new Tile(TileType.STRAIGHT, 0));
        lvl3.setTile(4,2, new Tile(TileType.TARGET, 0));
        L.add(lvl3);

        // Level 4 - 5x5 more turns
        Level lvl4 = new Level(5,5);
        lvl4.setTile(1,0, new Tile(TileType.SOURCE, 90));
        lvl4.setTile(1,1, new Tile(TileType.CURVE, 0));
        lvl4.setTile(2,1, new Tile(TileType.STRAIGHT, 0));
        lvl4.setTile(3,1, new Tile(TileType.CURVE, 90));
        lvl4.setTile(3,2, new Tile(TileType.STRAIGHT, 90));
        lvl4.setTile(3,3, new Tile(TileType.CURVE, 180));
        lvl4.setTile(4,3, new Tile(TileType.TARGET, 0));
        L.add(lvl4);

        // Level 5 - 6x6 challenge
        Level lvl5 = new Level(6,6);
        lvl5.setTile(0,3, new Tile(TileType.SOURCE, 180));
        lvl5.setTile(1,3, new Tile(TileType.STRAIGHT, 0));
        lvl5.setTile(2,3, new Tile(TileType.CURVE, 90));
        lvl5.setTile(2,4, new Tile(TileType.TJUNCTION, 180));
        lvl5.setTile(3,4, new Tile(TileType.STRAIGHT, 90));
        lvl5.setTile(4,4, new Tile(TileType.CURVE, 180));
        lvl5.setTile(5,2, new Tile(TileType.TARGET, 90));
        // add some distractors
        lvl5.setTile(3,2, new Tile(TileType.CURVE, 0));
        lvl5.setTile(2,2, new Tile(TileType.EMPTY, 0));
        L.add(lvl5);

        return L.toArray(new Level[0]);
    }
}

/* ----------------------------- Level and checking logic ------------------------------ */
class Level {
    final int rows, cols;
    private Tile[][] tiles;
    private Tile[][] initialCopy;
    private Point sourcePos = null;
    private Point targetPos = null;

    Level(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        tiles = new Tile[rows][cols];
        // default empty tiles
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) tiles[r][c] = new Tile(TileType.EMPTY, 0);
    }

    void setTile(int r, int c, Tile t) {
        tiles[r][c] = t;
        if (t.type == TileType.SOURCE) sourcePos = new Point(r,c);
        if (t.type == TileType.TARGET) targetPos = new Point(r,c);
        saveInitial();
    }

    Tile getTile(int r, int c) {
        return tiles[r][c];
    }

    void saveInitial() {
        // store snapshot
        initialCopy = new Tile[rows][cols];
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            Tile t = tiles[r][c];
            initialCopy[r][c] = (t == null) ? new Tile(TileType.EMPTY,0) : new Tile(t.type, t.rotation);
        }
    }

    void reset() {
        if (initialCopy == null) return;
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            Tile t = initialCopy[r][c];
            tiles[r][c] = new Tile(t.type, t.rotation);
            if (t.type == TileType.SOURCE) sourcePos = new Point(r,c);
            if (t.type == TileType.TARGET) targetPos = new Point(r,c);
        }
    }

    boolean checkSolved() {
        if (sourcePos == null || targetPos == null) return false;
        boolean[][] visited = new boolean[rows][cols];
        Deque<Point> dq = new ArrayDeque<>();
        dq.add(sourcePos);
        visited[sourcePos.x][sourcePos.y] = true;

        while(!dq.isEmpty()) {
            Point p = dq.poll();
            Tile t = getTile(p.x, p.y);
            EnumSet<Dir> opens = t.openDirs();
            for (Dir d : opens) {
                int nr = p.x + dr(d);
                int nc = p.y + dc(d);
                if (!inBounds(nr,nc)) continue;
                Tile nt = getTile(nr, nc);
                if (nt.type == TileType.EMPTY) continue;
                // check neighbor has opposite open
                Dir opp = opposite(d);
                if (!nt.openDirs().contains(opp)) continue;
                if (!visited[nr][nc]) {
                    visited[nr][nc] = true;
                    dq.add(new Point(nr,nc));
                }
            }
        }
        return visited[targetPos.x][targetPos.y];
    }

    private boolean inBounds(int r, int c) { return r>=0 && r<rows && c>=0 && c<cols; }
    private int dr(Dir d) { switch(d){case N:return -1;case S:return 1;default:return 0;} }
    private int dc(Dir d) { switch(d){case W:return -1;case E:return 1;default:return 0;} }
    private Dir opposite(Dir d) { switch(d){case N:return Dir.S;case S:return Dir.N;case E:return Dir.W;default:return Dir.E;} }
}

/* ----------------------------- TileView (painting & interaction) ------------------------------ */
class TileView extends JPanel {
    private Tile tile;
    private final int row, col;
    private final BiConsumerInt clickCallback;

    TileView(Tile tile, int row, int col, BiConsumerInt clickCallback) {
        this.tile = tile;
        this.row = row;
        this.col = col;
        this.clickCallback = clickCallback;
        setPreferredSize(new Dimension(80,80));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (tile.type != TileType.EMPTY) {
                    clickCallback.accept(row, col);
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        // background
        g.setColor(new Color(240,240,240));
        g.fillRect(0,0,w,h);

        // draw grid boundary
        g.setColor(Color.GRAY);
        g.drawRect(0,0,w-1,h-1);

        // center coordinates
        int cx = w/2, cy = h/2;
        int len = Math.min(w,h)/2 - 12;
        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // decide color based on tile type
        Color pipeColor = new Color(80,120,160);
        if (tile.type == TileType.SOURCE) pipeColor = new Color(50,180,80);
        if (tile.type == TileType.TARGET) pipeColor = new Color(200,50,50);

        g.setColor(pipeColor);

        // compute open directions for drawing
        EnumSet<Dir> opens = tile.openDirs();

        // draw center circle for cross/junction base
        if (tile.type != TileType.EMPTY) {
            g.fillOval(cx-8, cy-8, 16, 16);
        }

        // draw arms for each open direction
        if (opens.contains(Dir.N)) g.drawLine(cx, cy-8, cx, cy - len);
        if (opens.contains(Dir.S)) g.drawLine(cx, cy+8, cx, cy + len);
        if (opens.contains(Dir.E)) g.drawLine(cx+8, cy, cx + len, cy);
        if (opens.contains(Dir.W)) g.drawLine(cx-8, cy, cx - len, cy);

        // draw small rotation indicator (degree)
        g.setStroke(old);
        g.setColor(Color.DARK_GRAY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g.drawString(tile.type.toString().charAt(0) + " " + tile.rotation + "°", 6, h-6);

        g.dispose();
    }
}

/* ----------------------------- small util ------------------------------ */
interface BiConsumerInt {
    void accept(int a, int b);
}
