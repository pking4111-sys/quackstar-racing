import sys
s=open('/home/claude/quackstar/index.html').read()
three=open('/home/claude/quackstar/package/build/three.min.js').read()
peer=open('/home/claude/peertest/node_modules/peerjs/dist/peerjs.min.js').read()
import json as _j,os as _o
cfgp='/home/claude/quackstar/supa.json'
supa=''
if _o.path.exists(cfgp):
    cfg=_j.load(open(cfgp))
    supa='<script src="supabase.js"></script>\n<script>window.QS_SUPA='+_j.dumps({'url':cfg['url'],'key':cfg['key']})+';</script>\n'
tag='<script src="https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js"></script>'
assert tag in s
s=s.replace(tag,'<script>'+three+'</script>\n<script>'+peer.replace('</script','<\\/script')+'</script>\n'+supa)
import time
ver=time.strftime('%Y%m%d%H%M%S')
head='<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover,user-scalable=no"><meta name="theme-color" content="#1b1035"><link rel="manifest" href="manifest.json"><link rel="icon" href="icon-192.png"><script>window.QS_VERSION='+repr(ver)+';</script>'
i=s.index('<div id="game"></div>')
s=head+s[:i]+'</head><body>\n'+s[i:]+'</body></html>'
out=sys.argv[1] if len(sys.argv)>1 else '/home/claude/quackstar/dist/index.html'
import os,json;os.makedirs(os.path.dirname(out),exist_ok=True);open(out,'w').write(s);json.dump({'version':ver},open(os.path.join(os.path.dirname(out),'version.json'),'w'))
import shutil
if supa:
    for f in ('supabase.js','591.supabase.js'): shutil.copy('/home/claude/peertest/node_modules/@supabase/supabase-js/dist/umd/'+f,os.path.join(os.path.dirname(out),f))
print(out,len(s),ver)
