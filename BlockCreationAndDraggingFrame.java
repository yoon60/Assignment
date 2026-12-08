import java.awt.Color;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

//25010557 정하윤
public class BlockCreationAndDraggingFrame extends JFrame {

    public BlockCreationAndDraggingFrame() {
        super("블록 생성 및 드래깅 배치");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        MyPanel contentPane = new MyPanel();
        setContentPane(contentPane);
        setVisible(true);

        contentPane.setFocusable(true);
        contentPane.requestFocus();
    }

    class MyPanel extends JPanel {
        private MyMouse ml = new MyMouse();
        private JLabel selected = null;   // [추가] 현재 선택된 블록
        private int count = 0;            // [추가] 지금까지 생성한 블록 번호

        public MyPanel() {
            setLayout(null);

            this.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    // [추가] Delete / Backspace 키 -> 선택된 블록 삭제
                    if (e.getKeyCode() == KeyEvent.VK_DELETE || e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                        deleteSelected();
                        return;
                    }

                    if (e.getKeyChar() != 'm') // m이 아닌 다른 키가 눌러진 경우
                        return;

                    JLabel la = new JLabel();           // 라벨 la를 생성한다.
                    la.setSize(80, 80);                 // 라벨 la 크기를 (80, 80)으로 설정한다.
                    la.setLocation(100, 100);           // 라벨 la 생성 위치를 (100, 100)으로 설정한다.
                    la.setOpaque(true);                 // 라벨 la를 불투명하게 한다.

                    int r = (int) (Math.random() * 256);
                    int g = (int) (Math.random() * 256);
                    int b = (int) (Math.random() * 256);
                    la.setBackground(new Color(r, g, b));

                    la.addMouseListener(ml);            // 라벨 la에 마우스 리스너를 단다.
                    la.addMouseMotionListener(ml);      // 라벨 la에 마우스 모션 리스너를 단다.

                    // [추가] 블록 번호 표시 + 배경 밝기에 따라 글자색 자동 결정
                    count++;
                    la.setText(String.valueOf(count));
                    la.setHorizontalAlignment(SwingConstants.CENTER);
                    la.setFont(new Font("SansSerif", Font.BOLD, 20));
                    int brightness = (r * 299 + g * 587 + b * 114) / 1000;
                    la.setForeground(brightness > 128 ? Color.BLACK : Color.WHITE);

                    MyPanel.this.add(la);               // 현재 패널에 레이블 부착
                    select(la);                         // [추가] 새 블록을 선택 + 맨 앞으로
                    MyPanel.this.repaint();             // 패널 다시 그리기
                }
            });

            // [추가] 패널의 빈 곳을 클릭하면 선택 해제
            this.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    select(null);
                    requestFocus();
                }
            });
        }

        // [추가] 블록 선택 : 이전 선택 해제, 새 블록에 테두리 표시 후 맨 앞으로 이동
        private void select(JLabel la) {
            if (selected != null)
                selected.setBorder(null);
            selected = la;
            if (la != null) {
                la.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
                setComponentZOrder(la, 0); // z-order 0 = 가장 위에 그려짐
            }
            updateTitle();
            repaint();
        }

        // [추가] 선택된 블록 삭제
        private void deleteSelected() {
            if (selected == null)
                return;
            remove(selected);
            selected = null;
            updateTitle();
            revalidate();
            repaint();
        }

        // [추가] 창 제목에 블록 개수 표시
        private void updateTitle() {
            setTitle("블록 생성 및 드래깅 배치 (블록 " + getComponentCount() + "개)");
        }

        class MyMouse extends MouseAdapter { // 마우스 리스너
            private Point pressedP = null;

            @Override
            public void mousePressed(MouseEvent e) {
                pressedP = e.getPoint(); // 마우스가 눌러진 위치 저장
                select((JLabel) e.getSource()); // [추가] 클릭한 블록 선택 + 맨 앞으로
                MyPanel.this.requestFocus();    // 키 입력이 계속 패널로 가도록
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                Point draggedP = e.getPoint();
                int distX = draggedP.x - pressedP.x; // 마우스 드래그된 거리 x
                int distY = draggedP.y - pressedP.y; // 마우스 드래그된 거리 y
                JLabel la = (JLabel) e.getSource();   // 마우스가 드래그된 JLabel 컴포넌트

                int newX = la.getX() + distX;
                int newY = la.getY() + distY;

                // [추가] 블록이 패널 밖으로 나가지 않도록 위치 제한
                newX = Math.max(0, Math.min(newX, MyPanel.this.getWidth() - la.getWidth()));
                newY = Math.max(0, Math.min(newY, MyPanel.this.getHeight() - la.getHeight()));

                la.setLocation(newX, newY); // 마우스가 드래그되는 거리만큼 la 이동
            }
        }
    }

    public static void main(String[] args) {
        new BlockCreationAndDraggingFrame();
    }
}
