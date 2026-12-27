"""Names of the game's items and creatures, which a dedicated server only has in English. Usage: python -I items.py <launcher's assets folder>"""
import json,sys,glob,os,re
os.chdir(os.path.dirname(os.path.abspath(__file__)))
a=sys.argv[1]; h=json.load(open(a+'/indexes/17.json'))['objects']['minecraft/lang/zh_tw.json']['hash']
t=json.load(open(f'{a}/objects/{h[:2]}/{h}',encoding='utf8'))
t={k:v for k,v in t.items() if re.fullmatch(r'(item|block|entity)\.minecraft\.\w+',k)}
json.dump(t,open('res/townsfolkzhtw/items.json','w',encoding='utf8',newline='\n'),ensure_ascii=False,indent=0); print(len(t),t['item.minecraft.bone'])
