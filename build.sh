#!/bin/bash
# 안드로이드 SDK의 build-tools 35와 platform 35가 필요합니다.
set -e; cd "$(dirname "$0")"
BT=${BT:-/home/claude/sdk/android-15}; PF=${PF:-/home/claude/sdk/android-35/android.jar}; VC=${VC:-1}; VN=${VN:-0.1.0}
rm -rf out/b && mkdir -p out/b/gen out/b/cls out/b/dex
$BT/aapt2 compile --dir res -o out/b/res.zip
$BT/aapt2 link -o out/b/base.apk -I $PF --manifest AndroidManifest.xml --java out/b/gen -A assets --min-sdk-version 26 --target-sdk-version 33 --version-code $VC --version-name $VN out/b/res.zip
javac -encoding UTF-8 -Xlint:-options -source 11 -target 11 -classpath $PF -d out/b/cls out/b/gen/kr/autofarm/card/R.java src/kr/autofarm/card/*.java
$BT/d8 --release --min-api 26 --lib $PF --output out/b/dex $(find out/b/cls -name '*.class')
cp out/b/base.apk out/b/u.apk; (cd out/b/dex && zip -q -j ../u.apk classes.dex)
$BT/zipalign -f -p 4 out/b/u.apk out/b/a.apk
# 서명 키(key.jks)와 비밀번호(key.pass)는 저장소에 올리지 않는다. 같은 키로 서명해야 기존 앱 위에 설치된다.
[ -f key.jks ] && [ -f key.pass ] || { echo "key.jks와 key.pass가 필요합니다"; exit 1; }
$BT/apksigner sign --ks key.jks --ks-pass file:key.pass --out "out/AutoFarmCard_v$VN.apk" out/b/a.apk
$BT/apksigner verify --print-certs "out/AutoFarmCard_v$VN.apk" | head -2; ls -la out/*.apk
