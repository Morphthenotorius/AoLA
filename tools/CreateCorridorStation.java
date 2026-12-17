import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Generates the corridor stage reached after the first spacecraft. */
public class CreateCorridorStation {
    static final int W = 31, H = 23, T = 32;
    static final boolean[][] floor = new boolean[H][W];
    static final long[][] ground = new long[H][W], walls = new long[H][W];
    static final long[][] decor = new long[H][W], doors = new long[H][W];
    static final int[][] keys = new int[3][], gates = new int[3][];
    static final int[][] enemies = new int[2][], traps = new int[4][];
    static final int COLS=7, ROWS=5;
    static ArrayList<Integer>[] graph;
    static ArrayList<Integer> route;
    static int nextId = 1;

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        designMaze();
        for (int y=0;y<H;y++) for (int x=0;x<W;x++) {
            if (floor[y][x]) ground[y][x] = 1;
            else {
                boolean vertical = open(x-1,y) || open(x+1,y);
                boolean horizontal = open(x,y-1) || open(x,y+1);
                walls[y][x] = vertical ? 6 : horizontal ? 5 : 16;
            }
        }
        // All three doors use the same blue steel artwork. Rotation keeps the
        // two vertical doors compatible with the existing door animation.
        for (int g=0;g<gates.length;g++) {
            int[] gate=gates[g];
            for (int i=0;i<3;i++)
                if (gate[2]==1) doors[gate[1]+i][gate[0]]=0xA0000000L | (33+i);
                else doors[gate[1]][gate[0]+i]=33+i;
        }
        // Distinct entry/exit floor markings. The coordinates stay on the border.
        ground[3][0]=8; ground[19][30]=12;
        validate();
        StringBuilder xml=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<map version=\"1.10\" tiledversion=\"1.12.2\" orientation=\"orthogonal\" renderorder=\"right-down\" width=\"31\" height=\"23\" tilewidth=\"32\" tileheight=\"32\" infinite=\"0\" nextlayerid=\"11\" nextobjectid=\"20\">\n");
        xml.append(" <properties><property name=\"randomCoinCount\" type=\"int\" value=\"5\"/></properties>\n");
        tileset(xml,1,"orbital-station");
        tileset(xml,17,"station-windows-and-corners");
        tileset(xml,33,"station-reactor-door");
        tileset(xml,36,"station-reactor-key");
        tileset(xml,37,"station-room-decor");
        tileset(xml,55,"station-room-doors");
        tileset(xml,76,"station-reactor-door-opening");
        tileset(xml,100,"station-room-keycards");
        tileset(xml,107,"station-traps");
        layer(xml,1,"ground",ground); layer(xml,2,"Decor",decor);
        layer(xml,3,"Walls",walls); layer(xml,4,"Doors",doors);
        xml.append(" <objectgroup id=\"5\" name=\"spawnsObjects\">\n");
        tileObject(xml,"PlayerSpawn",1,0,3,0); xml.append(" </objectgroup>\n");
        xml.append(" <objectgroup id=\"6\" name=\"triggersObjects\">\n");
        rectangle(xml,"Exit",30,19,1,1,null);
        for (int i=0;i<keys.length;i++) tileObject(xml,"RoomKey"+(i+1),102,keys[i][0],keys[i][1],i+1);
        xml.append(" </objectgroup>\n <objectgroup id=\"7\" name=\"doorsObjects\">\n");
        for (int i=0;i<gates.length;i++) {
            int[] gate=gates[i];
            rectangle(xml,"RoomDoor"+(i+1),gate[0],gate[1],gate[2],gate[3],"keyId\" type=\"int\" value=\""+(i+1));
        }
        xml.append(" </objectgroup>\n <objectgroup id=\"8\" name=\"trapsObjects\">\n");
        for (int[] p:traps) rectangle(xml,"Trap",p[0],p[1],p[2],p[3],"damage\" type=\"int\" value=\"10");
        xml.append(" </objectgroup>\n <objectgroup id=\"9\" name=\"enemiesObjects\">\n");
        for (int[] p:enemies) tileObject(xml,"EnemySpawn",1,p[0],p[1],0);
        xml.append(" </objectgroup>\n</map>\n");
        Path map=Paths.get("assets/maps/station-corridors.tmx");
        Files.write(map,xml.toString().getBytes(StandardCharsets.UTF_8));
        StringBuilder properties=new StringBuilder("# Station labyrinth: 31x23; origin top-left.\n# 0 free, 1 wall, 2 entry, 3 exit, 4 trap, 5 enemy.\n# Keys and doors remain in the TMX; this is a layout export.\n");
        for (int y=0;y<H;y++) for (int x=0;x<W;x++) {
            int value=floor[y][x]?0:1;
            for (int[] p:traps) if(x>=p[0]&&x<p[0]+p[2]&&y>=p[1]&&y<p[1]+p[3]) value=4;
            for (int[] p:enemies) if(p[0]==x&&p[1]==y) value=5;
            if(x==0&&y==3)value=2; if(x==30&&y==19)value=3;
            properties.append(x).append(',').append(y).append('=').append(value).append('\n');
        }
        Files.write(Paths.get("assets/maps/station-corridors.properties"),properties.toString().getBytes(StandardCharsets.UTF_8));
        preview();
        System.out.println("31x23 branching labyrinth, 3 side-branch keys, 3 sequential gates, 4 full-width traps; progression verified.");
    }

    /** Choose a repeatable tree with dead ends holding the keys in each stage. */
    @SuppressWarnings("unchecked")
    static void designMaze() {
        for(int seed=0;seed<10000;seed++) {
            graph=new ArrayList[COLS*ROWS];
            for(int i=0;i<graph.length;i++)graph[i]=new ArrayList<>();
            carveTree(0,new boolean[graph.length],new Random(seed));
            int[] parents=new int[graph.length];Arrays.fill(parents,-1);
            visitParents(0,0,parents);
            route=new ArrayList<>();
            for(int n=graph.length-1;;n=parents[n]){route.add(n);if(n==0)break;}
            Collections.reverse(route);
            if(route.size()<17||route.size()>27)continue;
            int deadEnds=0;for(ArrayList<Integer> edges:graph)if(edges.size()==1)deadEnds++;
            if(deadEnds<6)continue;
            int[] cuts={route.size()/4,route.size()/2,route.size()*3/4};
            boolean fits=true;
            for(int stage=0;stage<3;stage++) {
                int chosen=-1,bestDepth=-1;
                for(int n=1;n<graph.length-1;n++) {
                    if(graph[n].size()!=1||route.contains(n))continue;
                    int anchor=n,depth=0;
                    while(!route.contains(anchor)){anchor=parents[anchor];depth++;}
                    int index=route.indexOf(anchor),start=stage==0?0:cuts[stage-1];
                    if(index>=start&&index<cuts[stage]&&depth>bestDepth){chosen=n;bestDepth=depth;}
                }
                if(chosen<0){fits=false;break;}
                keys[stage]=centre(chosen);
                gates[stage]=edgeBounds(route.get(cuts[stage]-1),route.get(cuts[stage]));
            }
            if(!fits)continue;
            int trapIndex=0;
            for(int edge=2;edge<route.size()-1&&trapIndex<traps.length;edge++) {
                boolean nearGate=false;
                for(int cut:cuts)if(Math.abs(edge-cut)<=1)nearGate=true;
                if(!nearGate&&(trapIndex==0||edge>route.size()*trapIndex/4))
                    traps[trapIndex++]=edgeBounds(route.get(edge-1),route.get(edge));
            }
            if(trapIndex!=4)continue;
            enemies[0]=centre(route.get(cuts[0]+1));enemies[1]=centre(route.get(cuts[1]+1));
            for(int n=0;n<graph.length;n++) {
                int[] p=centre(n);room(p[0]-1,p[1]-1,p[0]+1,p[1]+1);
                for(int neighbour:graph[n])if(neighbour>n) {
                    int[] q=centre(neighbour);
                    room(Math.min(p[0],q[0])-1,Math.min(p[1],q[1])-1,Math.max(p[0],q[0])+1,Math.max(p[1],q[1])+1);
                }
            }
            room(0,2,3,4);room(27,18,30,20);
            System.out.println("Layout seed "+seed+": "+deadEnds+" dead ends; "+(route.size()-1)+" main-route turns/segments.");
            return;
        }
        throw new IllegalStateException("No maze met the progression constraints");
    }
    static void carveTree(int n,boolean[] seen,Random random) {
        seen[n]=true;ArrayList<Integer> neighbours=new ArrayList<>();
        int x=n%COLS,y=n/COLS;
        if(x>0)neighbours.add(n-1);if(x<COLS-1)neighbours.add(n+1);
        if(y>0)neighbours.add(n-COLS);if(y<ROWS-1)neighbours.add(n+COLS);
        Collections.shuffle(neighbours,random);
        for(int next:neighbours)if(!seen[next]){graph[n].add(next);graph[next].add(n);carveTree(next,seen,random);}
    }
    static void visitParents(int n,int parent,int[] parents) {
        parents[n]=parent;for(int next:graph[n])if(next!=parent)visitParents(next,n,parents);
    }
    static int[] centre(int n){return new int[]{3+4*(n%COLS),3+4*(n/COLS)};}
    static int[] edgeBounds(int a,int b) {
        int[] p=centre(a),q=centre(b);int x=(p[0]+q[0])/2,y=(p[1]+q[1])/2;
        return p[0]==q[0]?new int[]{x-1,y,3,1}:new int[]{x,y-1,1,3};
    }

    static void room(int x0,int y0,int x1,int y1) {
        for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++)floor[y][x]=true;
    }
    static boolean open(int x,int y) { return x>=0&&x<W&&y>=0&&y<H&&floor[y][x]; }
    static void tileset(StringBuilder s,int gid,String name) {
        s.append(" <tileset firstgid=\"").append(gid).append("\" source=\"space/").append(name).append(".tsx\"/>\n");
    }
    static void layer(StringBuilder s,int id,String name,long[][] grid) {
        s.append(" <layer id=\"").append(id).append("\" name=\"").append(name).append("\" width=\"31\" height=\"23\"><data encoding=\"csv\">\n");
        for(int y=0;y<H;y++)for(int x=0;x<W;x++)s.append(grid[y][x]).append(y==H-1&&x==W-1?'\n':',');
        s.append(" </data></layer>\n");
    }
    static void tileObject(StringBuilder s,String name,int gid,int x,int y,int key) {
        s.append("  <object id=\"").append(nextId++).append("\" name=\"").append(name).append("\" gid=\"").append(gid).append("\" x=\"").append(x*T).append("\" y=\"").append((y+1)*T).append("\" width=\"32\" height=\"32\">");
        if(key>0)s.append("<properties><property name=\"keyId\" type=\"int\" value=\"").append(key).append("\"/></properties>");
        s.append("</object>\n");
    }
    static void rectangle(StringBuilder s,String name,int x,int y,int w,int h,String property) {
        s.append("  <object id=\"").append(nextId++).append("\" name=\"").append(name).append("\" x=\"").append(x*T).append("\" y=\"").append(y*T).append("\" width=\"").append(w*T).append("\" height=\"").append(h*T).append("\">");
        if(property!=null)s.append("<properties><property name=\"").append(property).append("\"/></properties>");
        s.append("</object>\n");
    }
    static void validate() {
        for(int mask:new int[]{0,1,3,7}) {
            boolean[][] seen=new boolean[H][W];
            ArrayDeque<int[]> queue=new ArrayDeque<>(); queue.add(new int[]{0,3});seen[3][0]=true;
            while(!queue.isEmpty()) {
                int[] p=queue.remove();
                for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                    int x=p[0]+d[0],y=p[1]+d[1];
                    if(!open(x,y)||seen[y][x])continue;
                    boolean locked=false;
                    for(int i=0;i<gates.length;i++) {
                        int[] g=gates[i];
                        if((mask&(1<<i))==0&&x>=g[0]&&x<g[0]+g[2]&&y>=g[1]&&y<g[1]+g[3])locked=true;
                    }
                    if(!locked){seen[y][x]=true;queue.add(new int[]{x,y});}
                }
            }
            for(int i=0;i<keys.length;i++)
                if(seen[keys[i][1]][keys[i][0]]!=(mask>=((1<<i)-1)))throw new IllegalStateException("Incorrect key progression");
            if(seen[19][30]!=(mask==7))throw new IllegalStateException("Exit can be bypassed or is unreachable");
        }
    }
    static void preview() throws Exception {
        BufferedImage atlas=ImageIO.read(Paths.get("assets/maps/space/orbital-station.png").toFile());
        BufferedImage room=ImageIO.read(Paths.get("assets/maps/space/station-room-decor.png").toFile());
        BufferedImage door=ImageIO.read(Paths.get("assets/maps/space/station-reactor-door.png").toFile());
        BufferedImage cards=ImageIO.read(Paths.get("assets/maps/space/station-room-keycards.png").toFile());
        BufferedImage image=new BufferedImage(W*T,H*T,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();
        g.setColor(new Color(12,19,32));g.fillRect(0,0,W*T,H*T);
        for(int y=0;y<H;y++)for(int x=0;x<W;x++) {
            for(long[][] layer:new long[][][]{ground,decor,walls,doors}) {
                long raw=layer[y][x];if(raw==0)continue;
                int id=(int)(raw&0x1fffffffL),i;BufferedImage sheet;
                if(id<17){sheet=atlas;i=id-1;}else if(id<36){sheet=door;i=id-33;}else if(id<55){sheet=room;i=id-37;}else continue;
                int columns=sheet.getWidth()/T;
                BufferedImage tile=sheet.getSubimage((i%columns)*T,(i/columns)*T,T,T);
                if((raw&0xA0000000L)!=0) {
                    g.translate(x*T+16,y*T+16);g.rotate(Math.PI/2);g.drawImage(tile,-16,-16,null);g.rotate(-Math.PI/2);g.translate(-x*T-16,-y*T-16);
                }else g.drawImage(tile,x*T,y*T,null);
            }
        }
        for(int[] p:keys)g.drawImage(cards.getSubimage(64,0,32,32),p[0]*T,p[1]*T,null);
        BufferedImage trap=ImageIO.read(Paths.get("assets/maps/space/station-traps.png").toFile());
        for(int[] p:traps)for(int y=p[1];y<p[1]+p[3];y++)for(int x=p[0];x<p[0]+p[2];x++)
            g.drawImage(trap.getSubimage(0,0,32,32),x*T,y*T,null);
        g.setFont(new Font("SansSerif",Font.BOLD,18));
        for(int i=0;i<gates.length;i++) {
            int[] gate=gates[i];String label="D"+(i+1);int x=gate[0]*T,y=gate[1]*T;
            g.setColor(new Color(0,0,0,190));g.fillRect(x,y,29,22);
            g.setColor(Color.WHITE);g.drawString(label,x+2,y+17);
        }
        for(int i=0;i<keys.length;i++) {
            g.setColor(Color.YELLOW);g.drawString("K"+(i+1),keys[i][0]*T,keys[i][1]*T-3);
        }
        for(Object[] label:new Object[][]{{"TEMP ENTRY",0,1},{"EXIT",28,22}}) {
            g.setColor(new Color(0,0,0,180));int x=(int)label[1]*T,y=(int)label[2]*T;
            g.fillRect(x-4,y-20,g.getFontMetrics().stringWidth((String)label[0])+8,26);
            g.setColor(Color.WHITE);g.drawString((String)label[0],x,y);
        }
        g.dispose();Path out=Paths.get("output/maps/station-corridors-preview.png");Files.createDirectories(out.getParent());ImageIO.write(image,"png",out.toFile());
    }
}
