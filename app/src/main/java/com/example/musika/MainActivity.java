package com.example.musika;

import androidx.appcompat.app.AppCompatActivity;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private ImageButton btnPlayPause, btnNext, btnPrev, btnStop;
    private CheckBox chkLoop;
    private TextView txtStatus, txtTime;
    private SeekBar seekBar;
    private ImageView albumCover;

    private MediaPlayer mediaPlayer;
    private Handler handler = new Handler();
    private int[] tracks = {R.raw.music1, R.raw.music2, R.raw.music3};
    private int[] covers = {R.drawable.cover1, R.drawable.cover2, R.drawable.cover3};
    private int currentTrack = 0;
    private boolean isPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);
        btnStop = findViewById(R.id.btnStop);
        chkLoop = findViewById(R.id.chkLoop);
        txtStatus = findViewById(R.id.txtStatus);
        txtTime = findViewById(R.id.txtTime);
        seekBar = findViewById(R.id.seekBar);
        albumCover = findViewById(R.id.albumCover);

        initPlayer();

        btnPlayPause.setOnClickListener(v -> togglePlayPause());
        btnNext.setOnClickListener(v -> nextTrack());
        btnPrev.setOnClickListener(v -> prevTrack());
        btnStop.setOnClickListener(v -> stopTrack());

        chkLoop.setOnCheckedChangeListener((b, checked) -> {
            if (mediaPlayer != null) mediaPlayer.setLooping(checked);
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) mediaPlayer.seekTo(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void initPlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = MediaPlayer.create(this, tracks[currentTrack]);
        if (mediaPlayer == null) return;

        albumCover.setImageResource(covers[currentTrack]);
        txtStatus.setText("Paused");
        seekBar.setMax(mediaPlayer.getDuration());
        mediaPlayer.setLooping(chkLoop.isChecked());

        mediaPlayer.setOnCompletionListener(mp -> {
            if (!chkLoop.isChecked()) nextTrack();
        });

        updateSeekBar();
    }

    private void togglePlayPause() {
        if (mediaPlayer == null) return;

        if (isPlaying) {
            mediaPlayer.pause();
            txtStatus.setText("Paused");
            btnPlayPause.setImageResource(R.drawable.resume);
        } else {
            mediaPlayer.start();
            txtStatus.setText("Playing");
            btnPlayPause.setImageResource(R.drawable.pause);
        }
        isPlaying = !isPlaying;
    }

    private void stopTrack() {
        if (mediaPlayer != null && isPlaying) {
            mediaPlayer.pause();
            mediaPlayer.seekTo(0);
            txtStatus.setText("Paused");
            btnPlayPause.setImageResource(R.drawable.resume);
            isPlaying = false;
        }
    }

    private void nextTrack() {
        currentTrack = (currentTrack + 1) % tracks.length;
        initPlayer();
        if (isPlaying) mediaPlayer.start();
    }

    private void prevTrack() {
        currentTrack = (currentTrack - 1 + tracks.length) % tracks.length;
        initPlayer();
        if (isPlaying) mediaPlayer.start();
    }

    private void updateSeekBar() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && isPlaying) {
                    int currentPosition = mediaPlayer.getCurrentPosition();
                    seekBar.setProgress(currentPosition);
                    txtTime.setText(formatTime(currentPosition) + " / " + formatTime(mediaPlayer.getDuration()));
                }
                handler.postDelayed(this, 1000);
            }
        }, 1000);
    }

    private String formatTime(int ms) {
        int totalSeconds = ms / 1000;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            handler.removeCallbacksAndMessages(null);
            mediaPlayer.release();
        }
    }
}
