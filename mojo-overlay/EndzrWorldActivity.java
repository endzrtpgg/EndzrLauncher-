package git.artdeell.mojo;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** First integrated Endzr Rust Edition screen, opened from Mojo's native menu. */
public class EndzrWorldActivity extends BaseActivity {
    static { System.loadLibrary("endzr_rust"); }
    private native int nativeHeight(long seed, int x, int z);
    private native int nativeBlock(long seed, int x, int y, int z);

    private static final long WORLD_SEED = 20261205L;
    private int playerX = 0, playerZ = 0;
    private TextView coordinates;
    private WorldView world;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(18, 24, 34));
        getWindow().setNavigationBarColor(Color.rgb(18, 24, 34));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.rgb(18, 24, 34));
        int pad = dp(12);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("ENDZR RUST EDITION");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(48)));

        coordinates = new TextView(this);
        coordinates.setTextColor(Color.LTGRAY);
        coordinates.setGravity(Gravity.CENTER);
        updateCoordinates();
        root.addView(coordinates, new LinearLayout.LayoutParams(-1, dp(32)));

        world = new WorldView();
        LinearLayout.LayoutParams worldParams = new LinearLayout.LayoutParams(-1, 0, 1f);
        worldParams.setMargins(0, dp(8), 0, dp(8));
        root.addView(world, worldParams);

        TextView hint = new TextView(this);
        hint.setText("Rust-Voxel-Welt • Bewegung mit den Pfeiltasten");
        hint.setTextColor(Color.LTGRAY);
        hint.setGravity(Gravity.CENTER);
        root.addView(hint, new LinearLayout.LayoutParams(-1, dp(28)));

        LinearLayout row1 = new LinearLayout(this);
        row1.setGravity(Gravity.CENTER);
        row1.addView(control("↑", 0, -1));
        root.addView(row1);
        LinearLayout row2 = new LinearLayout(this);
        row2.setGravity(Gravity.CENTER);
        row2.addView(control("←", -1, 0));
        row2.addView(control("↓", 0, 1));
        row2.addView(control("→", 1, 0));
        root.addView(row2);

        Button back = new Button(this);
        back.setText("Zurück zu Endzr Launcher");
        back.setAllCaps(false);
        back.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(-1, dp(48));
        backParams.topMargin = dp(8);
        root.addView(back, backParams);

        setContentView(root);
    }

    private Button control(String label, int dx, int dz) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(v -> {
            playerX += dx; playerZ += dz;
            updateCoordinates();
            world.invalidate();
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(76), dp(54));
        p.setMargins(dp(4), dp(2), dp(4), dp(2));
        b.setLayoutParams(p);
        return b;
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void updateCoordinates() {
        coordinates.setText("Position: " + playerX + ", " + playerZ
            + "   •   Höhe: " + nativeHeight(WORLD_SEED, playerX, playerZ));
    }

    private final class WorldView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        WorldView() { super(EndzrWorldActivity.this); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.rgb(112, 169, 211));
            float tileW = Math.max(dp(18), getWidth() / 18f);
            float tileH = tileW * 0.48f;
            float cx = getWidth() / 2f, cy = getHeight() * 0.48f;
            for (int z = -8; z <= 8; z++) {
                for (int x = -8; x <= 8; x++) {
                    int wx = playerX + x, wz = playerZ + z;
                    int h = nativeHeight(WORLD_SEED, wx, wz);
                    float sx = cx + (x - z) * tileW * 0.5f;
                    float sy = cy + (x + z) * tileH * 0.5f - (h - 25) * dp(2.2f);
                    Path diamond = new Path();
                    diamond.moveTo(sx, sy - tileH * 0.5f);
                    diamond.lineTo(sx + tileW * 0.5f, sy);
                    diamond.lineTo(sx, sy + tileH * 0.5f);
                    diamond.lineTo(sx - tileW * 0.5f, sy);
                    diamond.close();
                    int block = nativeBlock(WORLD_SEED, wx, h, wz);
                    if (block == 1) paint.setColor(Color.rgb(82 + ((wx * 13 + wz * 7) & 15), 154, 72));
                    else if (block == 2) paint.setColor(Color.rgb(126, 91, 58));
                    else if (block == 3) paint.setColor(Color.rgb(112, 119, 128));
                    else paint.setColor(Color.rgb(60, 125, 185));
                    canvas.drawPath(diamond, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1f);
                    paint.setColor(0x55000000);
                    canvas.drawPath(diamond, paint);
                    paint.setStyle(Paint.Style.FILL);
                }
            }
            paint.setColor(Color.WHITE);
            canvas.drawCircle(cx, cy, dp(9), paint);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(dp(11));
            canvas.drawText("Du", cx, cy + dp(25), paint);
        }
    }
}
