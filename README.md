# Money Changer (Java Swing)

입력한 금액을 오만원권부터 1원까지 화폐 단위별 개수로 바꿔 보여주는 자바 Swing 프로그램입니다.
2026-2학기 자바 프로그래밍 수업 실습에서 기본 기능을 구현하고, 기능을 추가로 확장했습니다.

## 기본 기능
- 금액을 입력하고 계산 버튼(또는 Enter)을 누르면 화폐 단위별 개수 표시

## 추가한 기능
1. **입력 검증과 편의 기능**: `65,381`이나 `65381원`처럼 입력해도 계산, 숫자가 아니거나 0원, 너무 큰 금액이면 경고창 표시, 결과 후 금액을 콤마 형식으로 다시 표시, 초기화 버튼
2. **화폐 단위 선택**: 체크박스로 쓰지 않을 화폐 단위를 빼고 계산, 지폐·동전 개수 요약과 교환할 수 없는 잔액 표시
3. **계산 기록**: 계산할 때마다 시각과 결과를 기록 창에 남기고, `exchange_history.txt` 파일로 저장(이어 쓰기)하거나 지울 수 있음

## 실행 방법
```bash
javac -encoding UTF-8 MoneyChangerFrame.java
java MoneyChangerFrame
```

## 사용한 내용
| 수업 내용 | 적용한 곳 |
|---|---|
| Swing 컴포넌트 | `JTextField`, `JCheckBox`, `JTextArea`, `JScrollPane`, `JOptionPane` |
| 이벤트 처리 | 버튼과 Enter 키 `ActionListener` (익명 클래스) |
| 예외 처리 | 숫자 변환 오류 `NumberFormatException`, 파일 저장 오류 `IOException` |
| 파일 입출력 | `BufferedWriter`로 계산 기록을 텍스트 파일에 이어서 저장 |
| 클래스 | `JFrame` 상속, 내부 클래스 `MyPanel` |
