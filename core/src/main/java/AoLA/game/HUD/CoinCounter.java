package AoLA.game.HUD;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Tracks and displays collected coins and their score. */
public class CoinCounter {
    private int coins=0;
    private Texture coinTexture;
    private BitmapFont font;
    /**
     * Creates the counter using the shared font.
     * @param font shared font used to draw text
     */
    public CoinCounter(BitmapFont font){
        coinTexture = new  Texture(Gdx.files.internal("coin.png"));
        this.font = font;
    }
    /**
     * Adds one coin.
     */
    public void addCoin(){
        coins++;
    }
    /** Restores the collected coin count, clamping negative values to zero.
     * @param value saved coin count
     */
    public void setCoins(int value) { coins = Math.max(0, value); }

    /** Returns the collected coin count.
     * @return current number of coins
     */
    public int getCoins(){
        return coins;
    }
    /**
     * Returns the score represented by collected coins.
     * @return current coin score
     */
    public int getScore(){
        return coins;
    }
    /**
     * Draws the coin icon and count.
     * @param batch sprite batch used for drawing
     * @param x horizontal position
     * @param y vertical position
     * @param width available width
     * @param height available height
     */
    public void render(SpriteBatch batch,float x,float y,float width,float height){
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        batch.draw(coinTexture,x,y,width,height);
        font.getData().setScale(0.85f);
        font.draw(batch,String.valueOf(coins),x+width+10,y+height/2f+font.getCapHeight()/2f);
        font.getData().setScale(oldScaleX, oldScaleY);
    }
    /**
     * Disposes the coin texture.
     */
    public void dispose(){
        coinTexture.dispose();
    }
}
