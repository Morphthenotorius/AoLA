import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Derives a modular wall kit from one generated corner, with exact seam checks. */
public class CreateLobbyWalls {
    static final int N=32;
    static final String[] NAMES={"top","right","bottom","left","top-left","top-right","bottom-left","bottom-right"};
    static BufferedImage turn(BufferedImage input,int turns) {
        BufferedImage out=input;
        for(int i=0;i<turns;i++) {
            BufferedImage next=new BufferedImage(N,N,BufferedImage.TYPE_INT_ARGB);
            for(int y=0;y<N;y++)for(int x=0;x<N;x++)next.setRGB(N-1-y,x,out.getRGB(x,y));
            out=next;
        }
        return out;
    }
    static BufferedImage scale(BufferedImage input,int w,int h) {
        BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(input,0,0,w,h,null);g.dispose();return out;
    }
    static void seam(BufferedImage a,BufferedImage b,boolean horizontal) {
        for(int i=0;i<N;i++) {
            int first=horizontal?a.getRGB(N-1,i):a.getRGB(i,N-1);
            int second=horizontal?b.getRGB(0,i):b.getRGB(i,0);
            if(first!=second)throw new IllegalStateException("Broken tile seam at pixel "+i);
        }
    }
    public static void main(String[] args)throws Exception {
        System.setProperty("java.awt.headless","true");
        if(args.length!=1)throw new IllegalArgumentException("Usage: java tools/CreateLobbyWalls.java <generated-corner.png>");
        Path output=Paths.get("output/imagegen/main-lobby-walls");Files.createDirectories(output);
        Files.copy(Paths.get(args[0]),output.resolve("corner-source.png"),StandardCopyOption.REPLACE_EXISTING);
        BufferedImage source=ImageIO.read(Paths.get(args[0]).toFile());
        BufferedImage corner=scale(source,N,N);
        int[] profile=new int[N];
        for(int y=0;y<N;y++)profile[y]=corner.getRGB(N-1,y)|0xff000000;
        int cyan=0xff00dce8,best=-1;
        for(int y=0;y<source.getHeight();y++)for(int x=0;x<source.getWidth();x++) {
            Color c=new Color(source.getRGB(x,y));int score=c.getGreen()+c.getBlue()-2*c.getRed();
            if(score>best){best=score;cyan=c.getRGB();}
        }
        // Thin generated lights can fall between resampling points. Keep the
        // source cyan as an exact two-pixel rail, including every corner turn.
        profile[12]=cyan;profile[13]=cyan;
        for(int y=0;y<N;y++)for(int x=0;x<N;x++)corner.setRGB(x,y,profile[Math.min(x,y)]);
        // Both legs share the exact same cross-section at every joining edge.
        for(int y=0;y<N;y++)for(int x=0;x<N;x++) {
            if(x>=N-3)corner.setRGB(x,y,profile[y]);
            if(y>=N-3)corner.setRGB(x,y,profile[x]);
        }
        for(int i=0;i<N;i++){corner.setRGB(N-1,i,profile[i]);corner.setRGB(i,N-1,profile[i]);}
        BufferedImage top=new BufferedImage(N,N,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<N;y++)for(int x=0;x<N;x++)top.setRGB(x,y,profile[y]);
        // A subtle panel seam stays away from the connector pixels.
        for(int y=5;y<10;y++)for(int x=15;x<17;x++) {
            Color c=new Color(profile[y]);
            top.setRGB(x,y,new Color(Math.max(0,c.getRed()-18),Math.max(0,c.getGreen()-18),Math.max(0,c.getBlue()-18)).getRGB());
        }
        BufferedImage[] tiles={top,turn(top,1),turn(top,2),turn(top,3),corner,turn(corner,1),turn(corner,3),turn(corner,2)};
        int[][] sample={{4,0,0,0,0,0,0,5},{3,-1,-1,-1,-1,-1,-1,1},{3,-1,-1,-1,-1,-1,-1,1},{3,-1,-1,-1,-1,-1,-1,1},{3,-1,-1,-1,-1,-1,-1,1},{6,2,2,2,2,2,2,7}};
        int checks=0;
        for(int y=0;y<sample.length;y++)for(int x=0;x<sample[y].length;x++)if(sample[y][x]>=0) {
            if(x+1<sample[y].length&&sample[y][x+1]>=0){seam(tiles[sample[y][x]],tiles[sample[y][x+1]],true);checks++;}
            if(y+1<sample.length&&sample[y+1][x]>=0){seam(tiles[sample[y][x]],tiles[sample[y+1][x]],false);checks++;}
        }
        Path assets=Paths.get("assets/maps/space"),individual=assets.resolve("main-lobby-walls");Files.createDirectories(individual);
        BufferedImage strip=new BufferedImage(8*N,N,BufferedImage.TYPE_INT_ARGB);Graphics2D g=strip.createGraphics();
        StringBuilder tsx=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<tileset version=\"1.10\" name=\"Main Lobby Connected Walls\" tilewidth=\"32\" tileheight=\"32\" tilecount=\"8\" columns=\"8\">\n <image source=\"main-lobby-walls.png\" width=\"256\" height=\"32\"/>\n");
        for(int i=0;i<tiles.length;i++) {
            g.drawImage(tiles[i],i*N,0,null);ImageIO.write(tiles[i],"png",individual.resolve(NAMES[i]+".png").toFile());
            tsx.append(" <tile id=\"").append(i).append("\"><properties><property name=\"wallPart\" value=\"").append(NAMES[i]).append("\"/></properties></tile>\n");
        }
        g.dispose();tsx.append("</tileset>\n");
        ImageIO.write(strip,"png",assets.resolve("main-lobby-walls.png").toFile());
        Files.write(assets.resolve("main-lobby-walls.tsx"),tsx.toString().getBytes(StandardCharsets.UTF_8));
        updateExistingTileset(assets,output,tiles);
        BufferedImage floor=ImageIO.read(assets.resolve("main-lobby-tiles.png").toFile()).getSubimage(0,0,N,N);
        BufferedImage room=new BufferedImage(8*N,6*N,BufferedImage.TYPE_INT_ARGB);g=room.createGraphics();
        for(int y=0;y<sample.length;y++)for(int x=0;x<sample[y].length;x++)g.drawImage(sample[y][x]>=0?tiles[sample[y][x]]:floor,x*N,y*N,null);
        g.dispose();
        BufferedImage preview=new BufferedImage(1024,1040,BufferedImage.TYPE_INT_RGB);g=preview.createGraphics();g.setColor(new Color(18,24,40));g.fillRect(0,0,1024,1040);
        g.setFont(new Font("SansSerif",Font.BOLD,17));g.setColor(Color.WHITE);
        String[] labels={"0 TOP","1 RIGHT","2 BOTTOM","3 LEFT","4 TOP-LEFT","5 TOP-RIGHT","6 BOT-LEFT","7 BOT-RIGHT"};
        for(int i=0;i<8;i++)g.drawString(labels[i],i*128+4,26);
        g.drawImage(scale(strip,1024,128),0,42,null);g.drawString("CONNECTED WALLS — CORNER AND REPEAT SEAMS VERIFIED",20,210);
        g.drawImage(scale(room,1024,768),0,240,null);g.dispose();
        ImageIO.write(preview,"png",output.resolve("connected-walls-preview.png").toFile());
        System.out.println("8 individual 32x32 wall tiles in one strip; "+checks+" sample joins checked pixel by pixel.");
        expandPassages(assets,output);
    }

    /** Preserve all 16 local tile IDs so existing map and statue GIDs stay valid. */
    static void updateExistingTileset(Path assets,Path output,BufferedImage[] walls)throws Exception {
        Path imagePath=assets.resolve("main-lobby-tiles.png");
        BufferedImage old=ImageIO.read(imagePath.toFile());int columns=old.getWidth()/N;
        Path backup=output.resolve("main-lobby-tiles-before-update.png");
        if(!Files.exists(backup))Files.copy(imagePath,backup);
        BufferedImage combined=new BufferedImage(16*N,N,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=combined.createGraphics();
        for(int id=0;id<16;id++) {
            BufferedImage tile=id>=4&&id<12?walls[id-4]:old.getSubimage(id%columns*N,id/columns*N,N,N);
            g.drawImage(tile,id*N,0,null);
        }
        g.dispose();
        for(int id:new int[]{0,1,2,3,12,13,14,15})for(int y=0;y<N;y++)for(int x=0;x<N;x++)
            if(old.getRGB(id%columns*N+x,id/columns*N+y)!=combined.getRGB(id*N+x,y))
                throw new IllegalStateException("Floor/decor tile changed: "+id);
        ImageIO.write(combined,"png",imagePath.toFile());
        StringBuilder xml=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<tileset version=\"1.10\" name=\"Main Lobby Silver Space\" tilewidth=\"32\" tileheight=\"32\" tilecount=\"16\" columns=\"16\">\n <image source=\"main-lobby-tiles.png\" width=\"512\" height=\"32\"/>\n");
        for(int i=0;i<walls.length;i++)xml.append(" <tile id=\"").append(4+i).append("\"><properties><property name=\"wallPart\" value=\"").append(NAMES[i]).append("\"/></properties></tile>\n");
        xml.append("</tileset>\n");Files.write(assets.resolve("main-lobby-tiles.tsx"),xml.toString().getBytes(StandardCharsets.UTF_8));
        ImageIO.write(scale(combined,2048,128),"png",output.resolve("existing-tileset-updated.png").toFile());
        System.out.println("Existing main-lobby-tiles updated: 16 tile IDs retained; wall IDs 4-11 consecutive; all 8 floor/decor tiles unchanged.");
    }

    /** Adds concave corners, border joins and every four-direction wall shape. */
    static void expandPassages(Path assets,Path output)throws Exception {
        Path imagePath=assets.resolve("main-lobby-tiles.png");
        BufferedImage old=ImageIO.read(imagePath.toFile());int columns=old.getWidth()/N;
        BufferedImage[] tiles=new BufferedImage[40];String[] names=new String[40];
        for(int id=0;id<16;id++) {
            tiles[id]=old.getSubimage(id%columns*N,id/columns*N,N,N);
            names[id]=id>=4&&id<12?NAMES[id-4]:"floor-decor-"+id;
        }
        int[] profile=new int[N];for(int y=0;y<N;y++)profile[y]=tiles[4].getRGB(0,y);
        BufferedImage inner=new BufferedImage(N,N,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<N;y++)for(int x=0;x<N;x++)inner.setRGB(x,y,profile[Math.max(x,y)]);
        tiles[16]=inner;tiles[17]=turn(inner,1);tiles[18]=turn(inner,3);tiles[19]=turn(inner,2);
        names[16]="inner-top-left";names[17]="inner-top-right";names[18]="inner-bottom-left";names[19]="inner-bottom-right";
        BufferedImage[] network=new BufferedImage[16];
        for(int mask=0;mask<16;mask++) {
            BufferedImage tile=new BufferedImage(N,N,BufferedImage.TYPE_INT_ARGB);
            for(int y=0;y<N;y++)for(int x=0;x<N;x++) {
                double dx=Math.abs(x-15.5),dy=Math.abs(y-15.5);
                double distance=Math.max(dx,dy);
                if((mask&1)!=0)distance=Math.min(distance,Math.max(dx,Math.max(0,y-15.5)));
                if((mask&2)!=0)distance=Math.min(distance,Math.max(dy,Math.max(0,15.5-x)));
                if((mask&4)!=0)distance=Math.min(distance,Math.max(dx,Math.max(0,15.5-y)));
                if((mask&8)!=0)distance=Math.min(distance,Math.max(dy,Math.max(0,x-15.5)));
                int color=profile[31];
                if(distance<7)color=distance>=6?profile[12]:distance>=5?profile[3]:distance>=3?profile[5]:profile[8];
                tile.setRGB(x,y,color);
            }
            network[mask]=tile;tiles[24+mask]=tile;
            String directions=((mask&1)!=0?"N":"")+((mask&2)!=0?"E":"")+((mask&4)!=0?"S":"")+((mask&8)!=0?"W":"");
            names[24+mask]=mask==0?"pillar":"wall-"+directions;
        }
        BufferedImage join=new BufferedImage(N,N,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<N;y++)for(int x=0;x<N;x++) {
            int color=tiles[4].getRGB(x,y);
            // Join the interior stem into the outer metal face; do not leave
            // the cyan end cap of a standalone interior wall across the join.
            if(y>=14&&network[4].getRGB(x,y)!=profile[31])color=network[4].getRGB(x,y);
            else if(y>=9&&x>=9&&x<=22) {
                if(y>=12&&(x==9||x==22))color=profile[12];
                else color=x==10||x==21?profile[3]:x<=12||x>=19?profile[5]:profile[8];
            }
            join.setRGB(x,y,color);
        }
        for(int i=0;i<4;i++){tiles[20+i]=turn(join,i);names[20+i]="border-join-"+NAMES[i];}
        // Keep the original outside walls and corners. Only IDs 20-23 bridge
        // their edge-aligned faces to the centred interior wall connectors.
        int checks=0;
        // Each centred connector must fit every compatible neighbour, including
        // corners, T junctions, caps, four-way crossings and straight segments.
        for(int a=0;a<16;a++)for(int b=0;b<16;b++) {
            if((a&2)!=0&&(b&8)!=0){seam(network[a],network[b],true);checks++;}
            if((a&4)!=0&&(b&1)!=0){seam(network[a],network[b],false);checks++;}
        }
        for(int b=0;b<16;b++)if((b&1)!=0){seam(tiles[20],network[b],false);checks++;}
        for(int i=0;i<4;i++) {
            BufferedImage border=turn(tiles[4],i),connection=tiles[20+i];
            if(i%2==0){seam(border,connection,true);seam(connection,border,true);}
            else {seam(border,connection,false);seam(connection,border,false);}
            checks+=2;
        }
        sameBasicSeams(tiles);
        BufferedImage combined=new BufferedImage(8*N,5*N,BufferedImage.TYPE_INT_ARGB);Graphics2D g=combined.createGraphics();
        StringBuilder xml=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<tileset version=\"1.10\" name=\"Main Lobby Silver Space\" tilewidth=\"32\" tileheight=\"32\" tilecount=\"40\" columns=\"8\">\n <image source=\"main-lobby-tiles.png\" width=\"256\" height=\"160\"/>\n");
        for(int id=0;id<tiles.length;id++) {
            g.drawImage(tiles[id],id%8*N,id/8*N,null);
            if(id>=4&&id<12||id>=16)xml.append(" <tile id=\"").append(id).append("\"><properties><property name=\"wallPart\" value=\"").append(names[id]).append("\"/></properties></tile>\n");
        }
        g.dispose();xml.append("</tileset>\n");
        for(int id:new int[]{0,1,2,3,12,13,14,15})for(int y=0;y<N;y++)for(int x=0;x<N;x++)
            if(old.getRGB(id%columns*N+x,id/columns*N+y)!=combined.getRGB(id%8*N+x,id/8*N+y))
                throw new IllegalStateException("Existing tile changed: "+id);
        ImageIO.write(combined,"png",imagePath.toFile());
        Files.write(assets.resolve("main-lobby-tiles.tsx"),xml.toString().getBytes(StandardCharsets.UTF_8));
        BufferedImage preview=new BufferedImage(1280,1220,BufferedImage.TYPE_INT_RGB);g=preview.createGraphics();
        g.setColor(new Color(18,24,40));g.fillRect(0,0,preview.getWidth(),preview.getHeight());
        g.setFont(new Font("SansSerif",Font.BOLD,16));
        for(int id=0;id<tiles.length;id++) {
            int x=(id%8)*160,y=(id/8)*180;
            String label=names[id];
            if(id>=16&&id<24)label=new String[]{"INNER TL","INNER TR","INNER BL","INNER BR","TOP JOIN","RIGHT JOIN","BOTTOM JOIN","LEFT JOIN"}[id-16];
            g.setColor(Color.WHITE);g.drawString(id+" "+label,x+3,y+21);
            g.drawImage(scale(tiles[id],128,128),x+16,y+35,null);
        }
        // Demonstrate all centred turns and intersections in a small wall plan.
        int[][] sample={{6,10,14,10,12,-1,4},{5,-1,5,-1,5,-1,5},{3,10,15,10,11,10,9},{-1,-1,5,-1,-1,-1,-1},{2,10,13,-1,2,10,8},{-1,-1,1,-1,-1,-1,-1}};
        for(int y=0;y<sample.length;y++)for(int x=0;x<sample[y].length;x++)
            if(sample[y][x]>=0)g.drawImage(scale(network[sample[y][x]],48,48),x*48+470,y*48+920,null);
        g.setColor(Color.WHITE);g.drawString("N = UP / E = RIGHT / S = DOWN / W = LEFT",20,930);
        g.dispose();ImageIO.write(preview,"png",output.resolve("passage-tiles-preview.png").toFile());
        repairPreview(tiles,output);
        System.out.println("Original outer walls/corners restored; IDs 20-23 join outer to inner walls; "+checks+" passage seams plus outer frame checks passed.");
    }

    static void sameBasicSeams(BufferedImage[] tiles) {
        int[][] frame={{8,4,4,20,4,9},{7,-1,-1,29,-1,5},{7,-1,-1,29,-1,5},{10,6,6,22,6,11}};
        for(int y=0;y<frame.length;y++)for(int x=0;x<frame[y].length;x++)if(frame[y][x]>=0) {
            if(x+1<frame[y].length&&frame[y][x+1]>=0)seam(tiles[frame[y][x]],tiles[frame[y][x+1]],true);
            if(y+1<frame.length&&frame[y+1][x]>=0)seam(tiles[frame[y][x]],tiles[frame[y+1][x]],false);
        }
    }
    static void repairPreview(BufferedImage[] tiles,Path output)throws Exception {
        int[][] frame={{8,4,4,20,4,4,9},{7,-1,-1,29,-1,-1,5},{7,-1,-1,29,-1,-1,5},{7,-1,-1,31,34,36,5},{7,-1,-1,29,-1,29,5},{10,6,6,22,6,22,11}};
        BufferedImage image=new BufferedImage(896,850,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();
        g.setColor(new Color(18,24,40));g.fillRect(0,0,image.getWidth(),image.getHeight());
        g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,22));g.drawString("ORIGINAL OUTER WALLS + INTERIOR WALL CONNECTIONS",15,32);
        for(int y=0;y<frame.length;y++)for(int x=0;x<frame[y].length;x++) {
            int id=frame[y][x];g.drawImage(scale(tiles[id>=0?id:0],128,128),x*128,y*128+60,null);
        }
        g.dispose();ImageIO.write(image,"png",output.resolve("repaired-walls-preview.png").toFile());
    }
}
