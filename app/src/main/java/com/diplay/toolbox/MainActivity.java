package com.diplay.toolbox;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    static final int PICK_APK = 1;
    TextView status, chosen;
    EditText address, port, shell;
    int dp(float n){ return (int)(n*getResources().getDisplayMetrics().density+.5f); }
    TextView label(String s,int size,int color){ TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t; }
    Button btn(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);return b;}
    void msg(String s){status.setText(s);}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(0xffffffff);getWindow().setNavigationBarColor(0xffeef4fc);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(12),dp(20),dp(18));root.setBackgroundColor(0xffeef4fc);
        TextView title=label("DiPlay 工具箱",25,0xff17212b);title.setGravity(Gravity.CENTER);title.setTypeface(null,Typeface.BOLD);title.setPadding(0,dp(12),0,dp(18));root.addView(title);
        status=label("● 未连接车机",16,0xff68727d);status.setPadding(0,dp(10),0,dp(20));root.addView(status);
        TextView heading=label("直装",26,0xff17212b);heading.setTypeface(null,Typeface.BOLD);root.addView(heading);
        root.addView(label("本地 APK 直装与车机连接",15,0xff89939e));
        LinearLayout row=new LinearLayout(this);row.setOrientation(0);
        Button wireless=btn("开启无线 ADB"),manual=btn("手动连接");
        row.addView(wireless,new LinearLayout.LayoutParams(0,dp(56),1));
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,dp(56),1);rp.leftMargin=dp(8);row.addView(manual,rp);root.addView(row);
        LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(18),dp(18),dp(18),dp(18));card.setBackgroundColor(0xffffffff);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(20);root.addView(card,cp);
        TextView h=label("安装本地 APK",22,0xff17212b);h.setTypeface(null,Typeface.BOLD);card.addView(h);
        card.addView(label("从手机存储选择 APK 并准备发送到车机",14,0xff929ba5));
        address=new EditText(this);address.setSingleLine(true);address.setHint("车机 IP 地址");card.addView(address);
        port=new EditText(this);port.setSingleLine(true);port.setInputType(2);port.setText("5555");port.setHint("ADB 端口");card.addView(port);
        shell=new EditText(this);shell.setSingleLine(true);shell.setHint("车机 Shell 密码（如设备要求）");card.addView(shell);
        Button pick=btn("选择 APK");card.addView(pick);
        chosen=label("尚未选择 APK",13,0xff929ba5);card.addView(chosen);
        Button connect=btn("测试连接");card.addView(connect);
        TextView foot=label("开发预览版：当前提供界面与云端构建验证。ADB USB/无线连接、文件推送和安装模块尚未接入，不能用于实际安装。",12,0xff8d98a3);foot.setPadding(0,dp(16),0,0);root.addView(foot);
        pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/vnd.android.package-archive");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK_APK);});
        manual.setOnClickListener(v->{address.requestFocus();msg("填写车机 IP 和端口；连接功能尚在开发。");});
        wireless.setOnClickListener(v->msg("请先在车机设置中开启无线调试；无线 ADB 模块尚未接入。"));
        connect.setOnClickListener(v->Toast.makeText(this,"当前预览版尚不能建立 ADB 连接或安装 APK",Toast.LENGTH_LONG).show());
        setContentView(root);
    }
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==PICK_APK&&c==RESULT_OK&&d!=null&&d.getData()!=null){Uri u=d.getData();chosen.setText(u.getLastPathSegment());msg("已选择文件；ADB 推送功能尚未接入。");}}
}
