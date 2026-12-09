package com.example.viclient;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class MainActivity extends Activity {
  TextView tv_client_data;
  Thread backgroundThread;
  Socket socket;
  String data;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);
    tv_client_data = findViewById(R.id.tv_client_data);
    checkAndRequestStoragePermission();
    data = dataToBeSend();
    tv_client_data.setText(data);
    tv_client_data.append("Above Data To Be Send\n");
    backgroundThread = new Thread(new Runnable() {
      @Override
      public void run() {
        Client client = new Client();
        client.connectToServer();
      }
    });
    backgroundThread.start();
  }

  public void checkAndRequestStoragePermission() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      if (!Environment.isExternalStorageManager()) {
        try {
          Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
          intent.setData(Uri.parse("package:" + getPackageName()));
          startActivity(intent);
        } catch (Exception e) {
          Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
          startActivity(intent);
        }
      }
    }
  }

  public String dataToBeSend() {

    StringBuilder sb = null;
    try {
      BufferedReader br = new BufferedReader(
          new FileReader(Environment.getExternalStorageDirectory() + "/Vision_Data/vision2.json"));
      String line;
      sb = new StringBuilder();
      while ((line = br.readLine()) != null) {
        sb.append(line);
      }
      sb.append("\n");
    } catch (Exception e) {
      tv_client_data.setText(e.getLocalizedMessage());
    }
    return sb.toString();
  }

  class Client {

    public void connectToServer() {
      String host = "192.0.0.4";
      int port = 8889;
      try {
        try {
          socket = new Socket(host, port);
          PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
          BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
          if (data != null)
            out.println(data);
          String response = in.readLine();
          runOnUiThread(new Runnable() {
            @Override
            public void run() {
              tv_client_data.setText("Server replies: " + response);
            }
          });
        } catch (IOException e) {
          runOnUiThread(new Runnable() {
            @Override
            public void run() {
              tv_client_data.setText(e.getLocalizedMessage());
            }
          });
          e.printStackTrace();
        } finally {
          if (socket != null) {
            try {
              socket.close();
            } catch (IOException e) {
              runOnUiThread(new Runnable() {
                @Override
                public void run() {
                  tv_client_data.setText(e.getLocalizedMessage());
                }
              });
            }
          }
        }
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }
}
