from PIL import Image,ImageDraw,ImageFilter,ImageTk
def icon(i,size):
 a=Image.new('RGBA',(18,18));d=ImageDraw.Draw(a)
 def box(x,y,r,b,c):d.rectangle((x,y,r,b),fill=c)
 dark='#202030';wood='#b96339';gold='#ffcd54';mint='#53eec7';stone='#99a7b3';violet='#ad66fe'
 if i==5:
  box(3,2,14,14,'#dc9562');box(3,2,14,4,'#fbb975');box(3,6,14,7,'#4e302a')
  for x in (4,10):box(x,8,x+3,9,'white');box(x+1,8,x+2,9,'#16753d')
  box(7,9,10,15,'#91482f');box(7,9,9,13,'#c57345')
 elif i in (11,12,21):
  box(3,1,14,16,dark);box(5,3,12,14,mint if i==21 else violet);box(7,5,11,12,'#582c92')
  box(4,2,7,3,gold if i==12 else stone);box(10,9,12,10,'white')
 elif i in (1,2,8):
  for j in range(4):box(1+j*2,12-j*3,16-j*2,14-j*3,{1:gold,2:'#78ac58',8:mint}[i])
  box(7,10,10,14,dark);box(7,4,10,6,'#ef652f' if i==1 else 'white')
 elif i in (3,9,16):
  box(3,7,14,14,wood);box(6,9,10,14,'#55bef9' if i==16 else dark)
  d.polygon([(1,7),(8,1),(16,7)],fill={3:violet,9:'#693830',16:gold}[i])
  if i==9:box(3,2,5,6,stone);box(11,2,13,6,stone)
 elif i==4:
  d.pieslice((1,3,16,19),180,360,fill='white');box(1,11,16,14,'#ace7fe');box(6,10,10,14,dark)
 elif i==7:
  d.polygon([(1,11),(16,11),(13,15),(4,15)],fill=wood);box(7,1,8,11,gold);box(9,3,14,9,'white');box(2,5,5,9,'#ffe0af')
 elif i==14:
  box(2,4,15,14,wood);box(2,4,15,6,gold);box(2,8,15,9,dark);box(7,8,10,11,'white')
 elif i==15:
  d.line((4,15,13,3),fill=wood,width=3);d.line([(4,2),(11,3),(15,9)],fill=mint,width=3)
 elif i in (17,23):
  for j,h in enumerate((6,2,8)):box(2+j*5,h,5+j*5,14,(violet if i==17 else '#e47845'));box(2+j*5,h,3+j*5,11,'#fbdaba')
 elif i==25:
  d.polygon([(1,8),(6,3),(12,3),(16,8),(12,13),(6,13)],fill=mint);box(6,5,11,11,'#197363');box(8,6,9,10,dark)
 else:
  c={6:'#4ac1df',10:wood,13:'#188592',18:'#a33444',19:'#554952',20:'#db96f5',24:'#e78c52'}.get(i,stone)
  box(3,6,14,15,c)
  for j in (2,7,12):box(j,2 if i!=6 else 5,j+3,7,c)
  box(7,10,10,15,dark);box(5,7,12,8,{13:mint,18:'orange',19:gold,20:'white',24:mint}.get(i,'#fadca8'))
  if i==10:box(7,1,10,5,'#ebe2cc')
 b=Image.new('RGBA',a.size,dark);b.putalpha(a.getchannel('A').filter(ImageFilter.MaxFilter(3)));b.alpha_composite(a)
 return b


if __name__ == '__main__':
 from pathlib import Path
 dest=Path('resources/seedlens')
 for n in range(1,26):
  icon(n,18).save(dest/(str(n)+'.png'))
