package com.hallowedblades.screens;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class GameScreen extends ScreenAdapter{
    private boolean paused = false;

    @Override
    public void render(float delta){
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)){
            paused =! paused;
            Gdx.app.log("GameScreen", "Pause:" + paused);

        }

        if(!paused){
            update(delta);
        }

        draw();
    }
    private void update(float delta){

    }

    private void draw(){
        ScreenUtils.clear(0.1f, 0.05f, 0.15f, 1f);
    }

}