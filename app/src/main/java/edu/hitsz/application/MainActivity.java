package edu.hitsz.application;

import android.app.Activity;
import android.os.Bundle;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        ImageManager.load(getResources());
        setContentView(new GameSurface(this, new EasyGame()));
    }
}
