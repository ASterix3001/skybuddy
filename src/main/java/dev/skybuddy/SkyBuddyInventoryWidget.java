package dev.skybuddy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;

/** Pixel robot companion and radial shortcuts beside the inventory. */
public final class SkyBuddyInventoryWidget {
    private static final String[] LABELS = {"Backpack", "Bazaar", "Auction House", "Wardrobe", "Collection", "Pets", "Skills", "Fast Travel"};
    private static final String[] COMMANDS = {"storage", "bz", "ah", "wardrobe", "collection", "pets", "skills", "warp"};
    private static boolean menuOpen;
    private static final int PANEL_W = 184, PANEL_H = 190;
    private SkyBuddyInventoryWidget() {}

    public static boolean supports(Screen screen) { return screen instanceof InventoryScreen; }
    private static int panelX(Screen screen) { return Math.max(4, Math.min(screen.width - PANEL_W - 4, screen.width / 2 + 96)); }
    private static int panelY(Screen screen) { return Math.max(4, Math.min(screen.height - PANEL_H - 4, screen.height / 2 - PANEL_H / 2)); }

    public static void render(Screen screen, GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        if (!supports(screen)) return;
        int x=panelX(screen), y=panelY(screen), cx=x+PANEL_W/2, cy=y+96;
        g.fill(x-2,y-2,x+PANEL_W+2,y+PANEL_H+2,0xFF42C9F5);
        g.fill(x,y,x+PANEL_W,y+PANEL_H,0xF20A1728);
        g.text(Minecraft.getInstance().font,"SKYBUDDY  //  ROBOT",x+10,y+8,0xFF8FE5FF);
        g.text(Minecraft.getInstance().font,menuOpen?"CHOOSE A SHORTCUT":"CLICK YOUR ROBOT",x+10,y+20,0xFFB8D7E8);

        if(menuOpen) {
            for(int i=0;i<LABELS.length;i++) {
                double a=-Math.PI/2.0+i*Math.PI/4.0;
                int bx=cx+(int)(Math.cos(a)*62)-37, by=cy+(int)(Math.sin(a)*62)-9;
                boolean hover=mouseX>=bx&&mouseX<=bx+74&&mouseY>=by&&mouseY<=by+18;
                g.fill(bx,by,bx+74,by+18,hover?0xFF397DA0:0xFF193A55);
                g.fill(bx,by,bx+74,by+1,0xFF73DDFB);
                String label=LABELS[i];
                int tx=bx+Math.max(3,(74-Minecraft.getInstance().font.width(label))/2);
                g.text(Minecraft.getInstance().font,label,tx,by+5,0xFFF2FAFF);
            }
        }
        drawRobot(g,cx,cy);
        g.text(Minecraft.getInstance().font,menuOpen?"CLICK ROBOT TO CLOSE":"FLOATING COMPANION",x+34,y+174,0xFF8FAFC5);
    }

    private static void drawRobot(GuiGraphicsExtractor g,int cx,int cy) {
        // Deliberately chunky pixel-art silhouette, facing the player.
        g.fill(cx-17,cy-27,cx+17,cy+3,0xFF91A9B8);
        g.fill(cx-13,cy-23,cx+13,cy-1,0xFFCEDDE5);
        g.fill(cx-10,cy-18,cx-3,cy-11,0xFF35E5FF);
        g.fill(cx+3,cy-18,cx+10,cy-11,0xFF35E5FF);
        g.fill(cx-7,cy-6,cx+7,cy-3,0xFF536B7B);
        g.fill(cx-21,cy-21,cx-17,cy-9,0xFF4F7188);
        g.fill(cx+17,cy-21,cx+21,cy-9,0xFF4F7188);
        g.fill(cx-13,cy+5,cx+13,cy+26,0xFF4B86A8);
        g.fill(cx-9,cy+8,cx+9,cy+22,0xFF79C7E5);
        g.fill(cx-4,cy+11,cx+4,cy+17,0xFFFFD66E);
        g.fill(cx-22,cy+7,cx-13,cy+19,0xFF91A9B8);
        g.fill(cx+13,cy+7,cx+22,cy+19,0xFF91A9B8);
        g.fill(cx-11,cy+27,cx-3,cy+33,0xFF91A9B8);
        g.fill(cx+3,cy+27,cx+11,cy+33,0xFF91A9B8);
        g.fill(cx-9,cy+35,cx+9,cy+37,0xFF35DDF5);
    }

    /** Return false to consume clicks inside our panel. */
    public static boolean click(Screen screen, MouseButtonEvent event) {
        if(!supports(screen)||event.button()!=0) return true;
        int x=panelX(screen),y=panelY(screen),mx=(int)event.x(),my=(int)event.y();
        if(mx<x-2||mx>x+PANEL_W+2||my<y-2||my>y+PANEL_H+2) return true;
        int cx=x+PANEL_W/2,cy=y+96;
        if(mx>=cx-25&&mx<=cx+25&&my>=cy-30&&my<=cy+40){menuOpen=!menuOpen;return false;}
        if(menuOpen){
            for(int i=0;i<LABELS.length;i++){
                double a=-Math.PI/2.0+i*Math.PI/4.0;
                int bx=cx+(int)(Math.cos(a)*62)-37,by=cy+(int)(Math.sin(a)*62)-9;
                if(mx>=bx&&mx<=bx+74&&my>=by&&my<=by+18){
                    if(i==0&&!SkyBuddyConfig.backpackShortcut){Minecraft.getInstance().gui.setScreen(null);return false;}
                    if(Minecraft.getInstance().player!=null){
                        Minecraft.getInstance().player.connection.sendCommand(COMMANDS[i]);
                        Minecraft.getInstance().gui.setScreen(null);
                    }
                    menuOpen=false;return false;
                }
            }
        }
        return false;
    }
}
