import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MoneyChangerFrame extends JFrame {
    private static final String NAME = "정하윤";
    private static final String STUDENT_ID = "25010557";

    public MoneyChangerFrame() {
        setTitle("Money Changer - " + NAME + " " + STUDENT_ID); // title에 이름, 학번 표시
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new MyPanel());

        setSize(660, 360);
        setResizable(false);
        setVisible(true);
    }

    class MyPanel extends JPanel {
        private int [] unit = {50000, 10000, 1000, 500, 100, 50, 10, 1}; // 환산할 돈의 종류
        private String [] text = {"오만원", "만원", "천원", "500원", "100원", "50원", "10원", "1원"}; // 환산할 돈의 이름. 레이블로 출력됨
        private JTextField source; // 사용자로부터 금액이 입력될 텍스트 필드
        private JTextField [] tf = new JTextField [8]; // 환산된 돈의 개수가 출력될 텍스트필드

        //추가 기능에 사용되는 컴포넌트 
        private JCheckBox [] useCb = new JCheckBox[8];  // 화폐 단위 사용 여부
        private JLabel summaryLabel;                    // 지폐/동전 요약
        private JLabel remainLabel;                     // 교환 불가 잔액
        private JTextArea historyArea;                  // 계산 기록
        private int historyCount = 0;                   // 기록 번호

        private final DecimalFormat comma = new DecimalFormat("#,###");
        private static final String HISTORY_FILE = "exchange_history.txt";

        public MyPanel() {
            setBackground(Color.YELLOW); // 패널의 배경색 설정 (노란색 혹은 각자 원하는 색)
            setLayout(null);             // 패널의 배치관리자 제거

            // 금액 레이블
            JLabel la = new JLabel("금액");
            la.setHorizontalAlignment(JLabel.RIGHT);
            la.setSize(50, 20);
            la.setLocation(20, 20);
            add(la); // 레이블 la를 패널에 추가하기

            // 금액을 입력하는 JTextField
            source = new JTextField(30);
            source.setSize(100, 20);
            source.setLocation(100, 20);
            add(source);

            // 계산 버튼
            JButton calcBtn = new JButton("계산");
            calcBtn.setSize(70, 20);
            calcBtn.setLocation(210, 20);
            add(calcBtn);

            // [추가 1] 초기화 버튼
            JButton resetBtn = new JButton("초기화");
            resetBtn.setSize(80, 20);
            resetBtn.setLocation(285, 20);
            resetBtn.setMargin(new Insets(0, 0, 0, 0));
            add(resetBtn);

            // [추가 2] "사용" 열 제목
            JLabel useTitle = new JLabel("사용");
            useTitle.setSize(40, 20);
            useTitle.setLocation(205, 45);
            add(useTitle);

            // 계산된 액수별 돈의 갯수
            for(int i=0; i<text.length; i++) {
                la = new JLabel(text[i]);
                la.setHorizontalAlignment(JLabel.RIGHT);
                la.setSize(50, 20);
                la.setLocation(50, 65+i*22);
                add(la);
                tf[i] = new JTextField(30);
                tf[i].setHorizontalAlignment(JTextField.CENTER);
                tf[i].setSize(70, 20);
                tf[i].setLocation(120, 65+i*22);
                tf[i].setEditable(false); // 결과는 사용자가 수정하지 못하게
                tf[i].setBackground(Color.WHITE);
                add(tf[i]);

                // [추가 2] 화폐 단위별 사용 여부 체크박스 
                useCb[i] = new JCheckBox("", true);
                useCb[i].setOpaque(false);
                useCb[i].setSize(25, 20);
                useCb[i].setLocation(208, 65+i*22);
                add(useCb[i]);
            }

            // [추가 2] 요약 레이블
            summaryLabel = new JLabel("지폐 0장 / 동전 0개");
            summaryLabel.setSize(330, 20);
            summaryLabel.setLocation(30, 250);
            add(summaryLabel);

            remainLabel = new JLabel(" ");
            remainLabel.setForeground(Color.RED);
            remainLabel.setSize(330, 20);
            remainLabel.setLocation(30, 272);
            add(remainLabel);

            // [추가 3] 계산 기록 영역
            JLabel histTitle = new JLabel("계산 기록");
            histTitle.setSize(100, 20);
            histTitle.setLocation(380, 20);
            add(histTitle);

            historyArea = new JTextArea();
            historyArea.setEditable(false);
            historyArea.setLineWrap(true);       // 긴 기록은 자동 줄바꿈
            historyArea.setWrapStyleWord(true);
            historyArea.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
            JScrollPane sp = new JScrollPane(historyArea);
            sp.setSize(250, 200);
            sp.setLocation(380, 45);
            add(sp);

            JButton saveBtn = new JButton("기록 저장");
            saveBtn.setSize(120, 22);
            saveBtn.setLocation(380, 252);
            add(saveBtn);

            JButton clearBtn = new JButton("기록 지우기");
            clearBtn.setSize(120, 22);
            clearBtn.setLocation(510, 252);
            add(clearBtn);

            // 계산 버튼의 Action 리스너
            ActionListener calcListener = new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String str = source.getText(); // 텍스트 필드 source에 입력된 금액 문자열 가지고 오기
                    if(str.length() == 0) return; // 입력된 금액이 없음

                    int money = parseMoney(str); // 입력된 금액 문자열 str을 정수로 변환 (추가 1: 검증 포함)
                    if(money < 0) return;        // 잘못된 입력 -> 경고창을 띄우고 종료

                    int input = money;   // 기록용 원래 금액
                    int res;
                    int bills = 0, coins = 0;
                    StringBuilder detail = new StringBuilder();

                    for(int i=0; i<unit.length; i++) {
                        if(!useCb[i].isSelected()) { // [추가 2] 사용하지 않는 화폐는 건너뜀
                            tf[i].setText("-");
                            continue;
                        }
                        res = money/unit[i]; // unit[i]의 개수 계산
                        tf[i].setText(Integer.toString(res)); // 정수 res를 문자열로 바꾸기
                        if(res > 0) {
                            money = money%unit[i]; // money 갱신
                            if(unit[i] >= 1000) bills += res; else coins += res;
                            detail.append(text[i]).append(" ").append(res).append(", ");
                        }
                    }

                    // [추가 2] 요약 출력
                    summaryLabel.setText("지폐 " + bills + "장 / 동전 " + coins + "개 (총 "
                            + (bills + coins) + "개)");
                    if(money > 0)
                        remainLabel.setText("교환할 수 없는 잔액: " + comma.format(money) + "원");
                    else
                        remainLabel.setText(" ");

                    // [추가 1] 입력값을 보기 좋게 콤마 형식으로 다시 표시
                    source.setText(comma.format(input));

                    // [추가 3] 기록 남기기
                    addHistory(input, detail, money);
                }
            };
            calcBtn.addActionListener(calcListener);
            source.addActionListener(calcListener); // [추가 1] 텍스트 필드에서 Enter 키로도 계산

            // [추가 1] 초기화 버튼 : 입력과 결과를 모두 지움
            resetBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    source.setText("");
                    for(int i=0; i<tf.length; i++) {
                        tf[i].setText("");
                        useCb[i].setSelected(true);
                    }
                    summaryLabel.setText("지폐 0장 / 동전 0개");
                    remainLabel.setText(" ");
                    source.requestFocus();
                }
            });

            // [추가 3] 기록 저장 버튼
            saveBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    saveHistory();
                }
            });

            // [추가 3] 기록 지우기 버튼
            clearBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    historyArea.setText("");
                    historyCount = 0;
                }
            });
        }

        private int parseMoney(String str) {
            String s = str.replace(",", "").replace(" ", "").trim();
            if(s.endsWith("원")) s = s.substring(0, s.length() - 1);

            if(!s.matches("[0-9]+")) {
                showError("금액은 0~9 숫자로만 입력하세요.\n(예: 65381, 65,381, 65381원)");
                return -1;
            }
            long value;
            try {
                value = Long.parseLong(s);
            } catch(NumberFormatException ex) { // 자릿수가 너무 긴 경우
                value = Long.MAX_VALUE;
            }
            if(value == 0) {
                showError("1원 이상의 금액을 입력하세요.");
                return -1;
            }
            if(value > Integer.MAX_VALUE) {
                showError("입력 가능한 최대 금액은 " + comma.format(Integer.MAX_VALUE) + "원입니다.");
                return -1;
            }
            return (int) value;
        }

        private void showError(String msg) {
            JOptionPane.showMessageDialog(this, msg, "입력 오류", JOptionPane.WARNING_MESSAGE);
            source.selectAll();
            source.requestFocus();
        }

        /** [추가 3] 계산 결과 한 건을 기록 창에 추가한다. */
        private void addHistory(int input, StringBuilder detail, int remain) {
            historyCount++;
            String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
            if(detail.length() >= 2) detail.setLength(detail.length() - 2); // 마지막 ", " 제거

            StringBuilder line = new StringBuilder();
            line.append("[").append(historyCount).append("] ").append(time)
                .append("  ").append(comma.format(input)).append("원\n")
                .append("   ").append(detail);
            if(remain > 0) line.append(" (잔액 ").append(comma.format(remain)).append("원)");
            line.append("\n");

            historyArea.append(line.toString());
            historyArea.setCaretPosition(historyArea.getDocument().getLength()); // 최신 기록으로 스크롤
        }

        /** [추가 3] 기록 창의 내용을 텍스트 파일로 저장한다. (기존 파일 뒤에 이어서 저장) */
        private void saveHistory() {
            if(historyArea.getText().length() == 0) {
                JOptionPane.showMessageDialog(this, "저장할 기록이 없습니다.", "기록 저장",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            File file = new File(HISTORY_FILE);
            try(BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(file, true), StandardCharsets.UTF_8))) {
                String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                bw.write("===== 저장 시각: " + date + " (" + NAME + " " + STUDENT_ID + ") =====");
                bw.newLine();
                bw.write(historyArea.getText());
                bw.newLine();
                JOptionPane.showMessageDialog(this,
                        historyCount + "건의 기록을 저장했습니다.\n" + file.getAbsolutePath(),
                        "기록 저장", JOptionPane.INFORMATION_MESSAGE);
            } catch(IOException ex) {
                JOptionPane.showMessageDialog(this, "파일 저장 실패: " + ex.getMessage(),
                        "기록 저장", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        new MoneyChangerFrame();
    }
}
