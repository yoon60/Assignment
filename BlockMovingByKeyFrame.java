import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class BlockMovingByKeyFrame extends JFrame {
    // [추가 기능] 하단 상태 표시줄 (이동 횟수, 점수)
    private JLabel statusLabel = new JLabel("이동: 0  |  점수: 0  |  R: 다시 시작");

    public BlockMovingByKeyFrame() {
        super("상하좌우 키로 블록 ... - 정하윤 25010557"); 
        setSize(300, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Container c = getContentPane();
        c.add(new JLabel("상하좌우 키로 블록이 이동시킬 수 있습니다."), BorderLayout.NORTH);
        MyPanel gridPanel = new MyPanel(statusLabel);
        c.add(gridPanel, BorderLayout.CENTER);
        c.add(statusLabel, BorderLayout.SOUTH); // [추가 기능]
        setVisible(true);

        gridPanel.setFocusable(true);
        gridPanel.requestFocus();
    }

    static class MyPanel extends JPanel {
        private final static int ROWS = 5, COLS = 5; // 5x5 그리드
        private JLabel labels[][] = new JLabel[ROWS][COLS];
                                    // 각 그리드 셀에 배치된 JLabel 컴포넌트
        private int curCol = 0, curRow = 0; // 현재 선택된 블록의 위치
        private final static Color BLOCKCOLOR = Color.BLUE; // 선택된 블록의 배경색
        private final static Color LINECOLOR = Color.PINK;
                                    // 그리드 선을 표현할 색, 이 패널의 배경색
        private final static Color BASECOLOR = Color.WHITE; // 선택 안 된 블록들의 배경색

        // ===== [추가 기능] 목표 블록 잡기 게임 =====
        private final static Color TARGETCOLOR = Color.RED; // 목표 블록 색
        private int targetRow, targetCol;   // 목표 블록 위치
        private int moveCount = 0;          // 총 이동 횟수
        private int score = 0;              // 잡은 목표 개수
        private Random rand = new Random();
        private JLabel statusLabel;         // 프레임 하단 상태 표시 레이블

        public MyPanel(JLabel statusLabel) {
            this.statusLabel = statusLabel;
            setLayout(new GridLayout(ROWS, COLS, 1, 1)); // 상하 좌우 셀의 간격 1픽셀
            setBackground(LINECOLOR); // 배경색을 입히고, 블록을 출력하면
                                      // 배경색이 1픽셀만 보이게 되어, 그리드 선처럼 보이게 됨
            for (int i = 0; i < labels.length; i++) {
                for (int j = 0; j < labels[i].length; j++) {
                    labels[i][j] = new JLabel();
                    labels[i][j].setOpaque(true); // 배경색 불투명
                    labels[i][j].setBackground(BASECOLOR);
                    add(labels[i][j]);
                }
            }

            labels[curRow][curCol].setBackground(BLOCKCOLOR);
                                    // 현재 선택된 셀(블록)에 배경색 칠함
            placeTarget(); // [추가 기능] 첫 목표 배치

            // key 이벤트 리스너
            this.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    int key = e.getKeyCode();
                    switch (key) {
                        case KeyEvent.VK_LEFT:
                            if (curCol == 0) // 맨 왼쪽이면 멈춤
                                break;
                            labels[curRow][curCol].setBackground(BASECOLOR);
                            curCol--;
                            moveCount++;
                            break;
                        case KeyEvent.VK_RIGHT:
                            if (curCol == COLS - 1) // 맨 오른쪽이면 멈춤
                                break;
                            labels[curRow][curCol].setBackground(BASECOLOR);
                            curCol++;
                            moveCount++;
                            break;
                        case KeyEvent.VK_UP:
                            if (curRow == 0)
                                break;
                            labels[curRow][curCol].setBackground(BASECOLOR);
                            curRow--;
                            moveCount++;
                            break;
                        case KeyEvent.VK_DOWN:
                            if (curRow == ROWS - 1)
                                break;
                            labels[curRow][curCol].setBackground(BASECOLOR);
                            curRow++;
                            moveCount++;
                            break;
                        case KeyEvent.VK_R: // [추가 기능] 게임 초기화
                            resetGame();
                            break;
                        default:
                            return;
                    }

                    // [추가 기능] 목표 블록에 도달하면 점수 +1, 새 목표 배치
                    if (curRow == targetRow && curCol == targetCol) {
                        score++;
                        placeTarget();
                    }

                    labels[curRow][curCol].setBackground(BLOCKCOLOR);
                    updateStatus();
                    ((Component) e.getSource()).repaint(); // 블록의 배경색에 변화가 발생하였기
                                                           // 때문에 다시 그리기 호출
                }
            });
        }

        // [추가 기능] 파란 블록과 겹치지 않는 임의의 칸에 목표 블록 배치
        private void placeTarget() {
            int idx;
            do {
                idx = rand.nextInt(ROWS * COLS);
            } while (idx == getArrayIndex(curCol, curRow));
            targetRow = idx / COLS;
            targetCol = idx % COLS;
            labels[targetRow][targetCol].setBackground(TARGETCOLOR);
        }

        // [추가 기능] 모든 칸을 초기 상태로 되돌림
        private void resetGame() {
            for (int i = 0; i < ROWS; i++)
                for (int j = 0; j < COLS; j++)
                    labels[i][j].setBackground(BASECOLOR);
            curRow = 0;
            curCol = 0;
            moveCount = 0;
            score = 0;
            placeTarget();
        }

        // [추가 기능] 하단 상태 표시 갱신
        private void updateStatus() {
            statusLabel.setText("이동: " + moveCount + "  |  점수: " + score + "  |  R: 다시 시작");
        }

        private int getArrayIndex(int x, int y) {
            return COLS * y + x;
        }
    }

    public static void main(String[] args) {
        new BlockMovingByKeyFrame();
    }
}