package seedlens;

import java.awt.*;
import java.awt.image.BufferedImage;

final class Theme {
 static final int PLUM=0xff412044,INK=0xff2e1837,ORANGE=0xffff892e,PAPER=0xfff3f6fa,SOFT=0xffe6edf4;
 static BufferedImage symbol(int i){
  BufferedImage im=new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
  Graphics2D g=im.createGraphics();
  g.setColor(new Color(INK));g.fillRoundRect(0,0,32,32,9,9);
  g.setColor(new Color(0xffbb60));g.fillRoundRect(2,2,28,28,8,8);
  g.setColor(new Color(INK));
  switch(i){
   case 5:
    g.fillPolygon(new int[]{4,16,28},new int[]{15,5,15},3);
    g.fillRect(8,15,16,11);g.setColor(new Color(ORANGE));g.fillRect(14,18,5,8);break;
   case 11:case 12:case 21:
    g.fillRect(8,5,16,22);g.setColor(new Color(0xbc78fc));g.fillRect(12,9,8,14);break;
   case 7:
    g.fillPolygon(new int[]{4,28,23,10},new int[]{19,19,26,26},4);g.fillRect(14,5,3,14);
    g.fillPolygon(new int[]{18,26,18},new int[]{6,16,16},3);break;
   case 1:case 2:case 8:
    for(int k=0;k<4;k++)g.fillRect(4+k*3,21-k*5,24-k*6,5);
    g.setColor(new Color(ORANGE));g.fillRect(14,20,4,6);break;
   default:
    String[] codes={"","P","J","W","I","V","R","S","M","H","O","P","N","A","T","X","D","G","F","B","E","G","I","R","C","S"};
    g.setFont(new Font("Dialog",Font.BOLD,22));String t=codes[i];
    g.drawString(t,(32-g.getFontMetrics().stringWidth(t))/2,24);
  }
  g.dispose();return im;
 }
}
