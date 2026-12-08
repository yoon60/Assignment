# 자바 Swing 실습 프로젝트

2026-2학기 자바 프로그래밍 수업에서 기본 실습을 구현하고, 기능을 직접 추가해 확장한 프로그램 모음입니다.

| 파일 | 프로그램 |
|---|---|
| `MoneyChangerFrame.java` | 금액 환산기 (Money Changer) |
| `BlockMovingByKeyFrame.java` | 방향키 블록 이동 + 목표 잡기 게임 |

## 실행 방법
```bash
javac -encoding UTF-8 MoneyChangerFrame.java
java MoneyChangerFrame

javac -encoding UTF-8 BlockMovingByKeyFrame.java
java BlockMovingByKeyFrame
```

---

## 1. Money Changer (금액 환산기)

입력한 금액을 오만원권부터 1원까지 화폐 단위별 개수로 바꿔 보여주는 프로그램입니다.

### 기본 기능
- 금액을 입력하고 계산 버튼(또는 Enter)을 누르면 화폐 단위별 개수 표시

### 추가한 기능
1. **입력 검증과 편의 기능**: `65,381`이나 `65381원`처럼 입력해도 계산, 숫자가 아니거나 0원, 너무 큰 금액이면 경고창 표시, 결과 후 금액을 콤마 형식으로 다시 표시, 초기화 버튼
2. **화폐 단위 선택**: 체크박스로 쓰지 않을 화폐 단위를 빼고 계산, 지폐·동전 개수 요약과 교환할 수 없는 잔액 표시
3. **계산 기록**: 계산할 때마다 시각과 결과를 기록 창에 남기고, `exchange_history.txt` 파일로 저장(이어 쓰기)하거나 지울 수 있음

### 사용한 내용
| 수업 내용 | 적용한 곳 |
|---|---|
| Swing 컴포넌트 | `JTextField`, `JCheckBox`, `JTextArea`, `JScrollPane`, `JOptionPane` |
| 이벤트 처리 | 버튼과 Enter 키 `ActionListener` (익명 클래스) |
| 예외 처리 | 숫자 변환 오류 `NumberFormatException`, 파일 저장 오류 `IOException` |
| 파일 입출력 | `BufferedWriter`로 계산 기록을 텍스트 파일에 이어서 저장 |
| 클래스 | `JFrame` 상속, 내부 클래스 `MyPanel` |

---

## 2. Block Moving by Key (방향키 블록 이동 게임)

5x5 격자에서 방향키로 파란 블록을 움직이는 프로그램에 목표 잡기 게임을 추가했습니다.

### 기본 기능
- 방향키(↑ ↓ ← →)로 파란 블록 이동, 격자 끝에서는 더 나가지 않음

### 추가한 기능
1. **목표 블록 잡기**: 빨간 목표 블록이 파란 블록과 겹치지 않는 임의의 칸에 나타나고, 도달하면 점수 +1과 함께 새 위치에 다시 나타남
2. **상태 표시줄**: 화면 아래에 이동 횟수와 점수 표시
3. **다시 시작**: R 키를 누르면 블록 위치, 이동 횟수, 점수를 처음 상태로 초기화

### 사용한 내용
| 수업 내용 | 적용한 곳 |
|---|---|
| 키 이벤트 처리 | `KeyAdapter`의 `keyPressed`로 방향키와 R 키 처리 |
| 배치관리자 | `GridLayout`으로 5x5 격자, `BorderLayout`으로 상단 안내·하단 상태줄 배치 |
| Swing 컴포넌트 | 2차원 `JLabel` 배열로 칸 표현, 배경색으로 블록 표시 |
| 기본 패키지 | `Random`으로 목표 위치 생성 |
| 클래스 | `JFrame` 상속, static 내부 클래스 `MyPanel` |
