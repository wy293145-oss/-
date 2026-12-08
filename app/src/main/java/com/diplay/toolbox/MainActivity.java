package com.diplay.toolbox;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.*;
import android.hardware.usb.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Typeface;
import java.util.List;

public class MainActivity extends Activity {
    static final int PICK_APK = 1;
    static final String USB_PERMISSION = "com.diplay.toolbox.USB_PERMISSION";
    TextView status, chosen;
    EditText address, port, shell;
    UsbManager usbManager;
    UsbDevice pendingDevice;
    BroadcastReceiver usbReceiver;

    int dp(float n){ return (int)(n*getResources().getDisplayMetrics().density+.5f); }
    TextView label(String s,int size,int color){ TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t; }
    Button btn(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);return b;}
    void msg(String s){status.setText(s);}

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        usbManager=(UsbManager)getSystemService(USB_SERVICE);
        usbReceiver=new BroadcastReceiver(){
            @Override public void onReceive(Context context, Intent intent){
                if(USB_PERMISSION.equals(intent.getAction())){
                    UsbDevice device=intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                    boolean granted=intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED,false);
                    if(granted && device!=null){
                        msg("USB 权限已允许，正在验证 ADB...");
                        UsbAdbBridge.probe(MainActivity.this,device,result->runOnUiThread(()->msg(result)));
                    }else msg("未获得 USB 权限。请重新连接并允许授权。");
                } else if(UsbManager.ACTION_USB_DEVICE_DETACHED.equals(intent.getAction())){
                    msg("车机 USB 已断开");
                }
            }
        };
        registerReceiver(usbReceiver,new IntentFilter(USB_PERMISSION));
        registerReceiver(usbReceiver,new IntentFilter(UsbManager.ACTION_USB_DEVICE_DETACHED));

        getWindow().setStatusBarColor(0xffffffff);getWindow().setNavigationBarColor(0xffeef4fc);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(12),dp(20),dp(18));root.setBackgroundColor(0xffeef4fc);
        TextView title=label("DiPlay 工具箱",25,0xff17212b);title.setGravity(Gravity.CENTER);title.setTypeface(null,Typeface.BOLD);title.setPadding(0,dp(12),0,dp(18));root.addView(title);
        status=label("● 未连接车机",16,0xff68727d);status.setPadding(0,dp(10),0,dp(20));root.addView(status);
        TextView heading=label("直装",26,0xff17212b);heading.setTypeface(null,Typeface.BOLD);root.addView(heading);
        root.addView(label("本地 APK 直装与 USB OTG / ADB 连接",15,0xff89939e));
        Button scan=btn("扫描 USB OTG 车机");root.addView(scan);
        LinearLayout row=new LinearLayout(this);row.setOrientation(0);
        Button wireless=btn("开启无线 ADB"),manual=btn("手动连接");
        row.addView(wireless,new LinearLayout.LayoutParams(0,dp(56),1));
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,dp(56),1);rp.leftMargin=dp(8);row.addView(manual,rp);root.addView(row);
        LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(18),dp(18),dp(18),dp(18));card.setBackgroundColor(0xffffffff);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(20);root.addView(card,cp);
        TextView h=label("安装本地 APK",22,0xff17212b);h.setTypeface(null,Typeface.BOLD);card.addView(h);
        card.addView(label("选择手机里的 APK，连接车机后执行安装",14,0xff929ba5));
        address=new EditText(this);address.setSingleLine(true);address.setHint("车机 IP 地址（无线 ADB）");card.addView(address);
        port=new EditText(this);port.setSingleLine(true);port.setInputType(2);port.setText("5555");port.setHint("ADB 端口");card.addView(port);
        shell=new EditText(this);shell.setSingleLine(true);shell.setHint("Shell 密码（如设备要求）");card.addView(shell);
        Button pick=btn("选择 APK");card.addView(pick);
        chosen=label("尚未选择 APK",13,0xff929ba5);card.addView(chosen);
        TextView foot=label("USB OTG 扫描与设备授权正在接入。ADB 认证成功后才能进行推送安装；车机需开启 USB 调试并在屏幕上允许此电脑/设备。",12,0xff8d98a3);foot.setPadding(0,dp(16),0,0);root.addView(foot);
        scan.setOnClickListener(v->scanUsb());
        pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/vnd.android.package-archive");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK_APK);});
        manual.setOnClickListener(v->{address.requestFocus();msg("无线 ADB 连接入口已保留，连接模块后续接入。");});
        wireless.setOnClickListener(v->msg("无线 ADB 需车机开启 TCP 调试；此版先验证 USB OTG 识别。"));
        setContentView(root);
    }

    private void scanUsb(){
        List<UsbDevice> devices=UsbAdbBridge.findDevices(this);
        if(devices.isEmpty()){msg("未发现 ADB 接口。请确认车机已开启 USB 调试，并使用支持数据传输的 OTG 线。");return;}
        pendingDevice=devices.get(0);
        msg("发现 ADB 设备，正在申请 USB 权限...");
        Intent intent=new Intent(USB_PERMISSION);
        PendingIntent pi=PendingIntent.getBroadcast(this,0,intent,PendingIntent.FLAG_UPDATE_CURRENT);
        usbManager.requestPermission(pendingDevice,pi);
    }

    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==PICK_APK&&c==RESULT_OK&&d!=null&&d.getData()!=null){Uri u=d.getData();chosen.setText(u.getLastPathSegment());msg("已选择 APK；连接成功后接入安装。");}}
    @Override protected void onDestroy(){super.onDestroy();if(usbReceiver!=null)unregisterReceiver(usbReceiver);}
}
