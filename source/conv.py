# adds the f suffix Java wants on decimal numbers, leaving strings, comments and 1.5d doubles alone
import re,glob,os
os.chdir(os.path.dirname(os.path.abspath(__file__)))
for d in('game','shell'):
    os.makedirs(f'gen/{d}',exist_ok=True)
    for p in glob.glob(f'src/{d}/*.java.in'):
        out=[]
        for part in re.split(r'("(?:\\.|[^"\\])*"|//[^\n]*|/\*.*?\*/)',open(p).read(),flags=re.S):
            out.append(part if part[:1]=='"' or part[:2] in('//','/*') else re.sub(r'(?<![\w.])(\d*\.\d+)(?![\w.])',r'\1f',part))
        open(f'gen/{d}/'+os.path.basename(p)[:-3],'w').write(''.join(out))
