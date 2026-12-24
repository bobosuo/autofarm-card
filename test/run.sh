cd /home/claude/app; javac -encoding UTF-8 -d out/t src/kr/autofarm/card/Reader.java test/T.java 2>&1 | grep -v Picked
run(){ for v in 27448 27449 27450 27451 27452; do ffmpeg -v error -i /mnt/user-data/uploads/*$v.mp4 -vf "fps=5$3" -f rawvideo -pix_fmt rgb24 - | java -Dstdout.encoding=UTF-8 -cp out/t T $1 $2 assets/atlas.bin assets/cards.txt 2>/dev/null > out/$4_$v.txt; done; }
run 1080 2408 "" p; run 720 1280 ",scale=580:1294:flags=area,crop=580:1280:0:14,pad=720:1280:70:0" c
python3 - <<'P'
import re,collections
E={'27448':['행운의 여신','영혼 흡취','광역 회수'],'27449':['호응','묵직한 일격','강적 방패'],'27450':['탐욕의 발놀림','강타','가벼운 발'],'27451':['초전박살','마나 포식','황금의 심판'],'27452':['마력의 샘','끈질긴 칼끝','첫 번째 일격']}
for s in 'pc':
    ok=bad=0;F2=collections.Counter();ms=[];C=collections.Counter();F=collections.Counter()
    for v,e in E.items():
        for l in open(f'out/{s}_{v}.txt'):
            p=l.rstrip('\n').split('\t'); fr=p.pop(); F2[(v,fr.split()[2])]+=1; ms.append(int(p[1]))
            for i,c in enumerate(p[3:]):
                m=re.match(r'([*~-])(.*) ([\d.]+)/([\d.]+) (.) g(-?\d) @',c); n=m[2]
                good=len(p)==6 and (n==e[i] or (v=='27452' and i==1 and n=='일격필살'))
                if m[1]=='*':
                    ok+=good; bad+=not good; C[n]+=1
                    if not good: print('WRONG',s,v,p[0],n,c)
                if m[1]=='~' : F[(n,good)]+=1
    print(s,'strong ok',ok,'wrong',bad,'ms',sorted(ms)[len(ms)//2],max(ms)); print(' ',dict(C)); print('  fair',dict(F)); print('  무료',dict(F2))
P
