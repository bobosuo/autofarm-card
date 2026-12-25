오토팜 카드 소스
- build.sh : 빌드와 서명 (안드로이드 build-tools 35, platform 35 필요)
- key.jks : 업데이트 설치에 필요한 서명 키. 남에게 주지 마세요. 잃어버리면 기존 앱을 지우고 새로 깔아야 합니다.
- src/Reader : 카드 이름 판독, Brain : 카드 선택 판단, Scene : 창 인식, Flow : 자동 진행, Svc : 접근성·터치, Cap : 화면 공유, Store : 설정·기록, Main : 화면
- test/T.java : 영상 판독 시험, test/B.java : 가짜 게임으로 선택 흐름 시험, rt : 안드로이드 모의 실행 시험
- assets/atlas.bin, cards.txt 의 점수 : 오토팜 v2.1.54에서 가져옴
