"""Lists the classes of Townsfolk that show text, and writes the language file. Usage: python -I gen.py townsfolk.jar AR_zh_tw.zip"""
import zipfile,sys,json,os
os.chdir(os.path.dirname(os.path.abspath(__file__)))
z=zipfile.ZipFile(sys.argv[1]); common=[];client=[]
for n in z.namelist():
    if not n.endswith('.class'): continue
    b=z.read(n); shows=b'net/minecraft/network/chat/Component' in b and (b'\x07literal' in b or b'\x0ctranslatable' in b) or (b'net/minecraft/client/gui/Font' in b and b'drawString' in b)
    if shows or n.endswith(('/TalkReplyPayload.class','/LedgerReport.class','/MissionBoardBlock.class','/MissionDataPayload.class')):
        (client if '/client/' in n else common).append(n[:-6].replace('/','.'))
def w(name,l):
    open(f'java/local/townsfolkzhtw/mixin/{name}.java','w',encoding='utf8',newline='\n').write('package local.townsfolkzhtw.mixin;\n\nimport org.spongepowered.asm.mixin.Mixin;\nimport org.spongepowered.asm.mixin.Pseudo;\n\n/** Empty: it only has these classes pass through Rewire. Written by gen.py. */\n@Pseudo\n@Mixin(remap = false, targets = {\n'+',\n'.join(f'        "{x}"' for x in sorted(l))+'\n})\nabstract class '+name+' {}\n')
w('ShownMixin',common); w('ScreensMixin',client)
json.dump({"required":False,"package":"local.townsfolkzhtw.mixin","plugin":"local.townsfolkzhtw.mixin.Rewire","compatibilityLevel":"JAVA_21","minVersion":"0.8","mixins":["ShownMixin","ServerEntityMixin"],"client":["ScreensMixin"]},open('res/townsfolkzhtw.mixins.json','w'),indent=2)
t=json.loads(zipfile.ZipFile(sys.argv[2]).read('assets/townsfolk/lang/zh_tw.json'))
t['lore.townsfolk.village_made']='村莊製造'; t['message.townsfolk.settings.saved']='已儲存%s的政策：稅金 %s，工時 %s 到 %s。'
json.dump(t,open('res/assets/townsfolk/lang/zh_tw.json','w',encoding='utf8',newline='\n'),ensure_ascii=False,indent=2); print(len(common),len(client),common,client)
