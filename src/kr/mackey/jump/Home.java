package kr.mackey.jump;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.*;
import static android.view.ViewGroup.LayoutParams.*;

public final class Home extends Activity {
    private static final int INK = 0xff142d28, GREEN = 0xff105b4c, SUB = 0xff506760;
    private SharedPreferences prefs;
    private LinearLayout root;
    private TextView status, info, detail;
    private Button open, toggle, test;
    private Switch direct;
    private Switch fast;
    private Switch host;
    private Button mouse;
    private boolean mxSetup;
    private TextView languageLabel;
    private boolean settingsTrip;
    private AlertDialog testDialog;

    private int dp(int units) { return Math.round(units * getResources().getDisplayMetrics().density); }

    private GradientDrawable fill(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(radius));
        d.setColor(color);
        return d;
    }

    private LinearLayout box(boolean row) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(row ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private void add(View view, LinearLayout to, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        p.topMargin = dp(top);
        to.addView(view, p);
    }

    private TextView label(String value, int size, int color, boolean strong) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextColor(color);
        v.setTextSize(size);
        v.setLineSpacing(dp(1),1);
        if (strong) v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return v;
    }

    private Button button(String value, boolean primary) {
        Button b = new Button(this);
        b.setText(value);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTextColor(primary ? Color.WHITE : GREEN);
        b.setMinHeight(dp(primary ? 54 : 48));
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x22000000),
            fill(primary ? GREEN : 0xffe1eee7, 14), null));
        b.setStateListAnimator(null);
        return b;
    }

    private void mapping(LinearLayout card, String key, String effect) {
        LinearLayout row = box(true);
        TextView from = label(key,15,INK,true);
        from.setGravity(Gravity.CENTER);
        from.setBackground(fill(0xffedf1ec, 8));
        from.setPadding(dp(6),dp(7),dp(6),dp(7));
        row.addView(from,dp(132),WRAP_CONTENT);
        TextView arrow = label("→",19,SUB,false);
        arrow.setGravity(Gravity.CENTER);
        row.addView(arrow,dp(32),WRAP_CONTENT);
        row.addView(label(effect,16,GREEN,true));
        add(row,card,12);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("settings",MODE_PRIVATE);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setOnApplyWindowInsetsListener((v,i) -> {
            android.graphics.Insets inset = i.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            v.setPadding(inset.left,inset.top,inset.right,inset.bottom);
            return i;
        });
        root = box(false);
        root.setPadding(dp(22),dp(22),dp(22),dp(28));
        FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(
            Math.min(dp(620),getResources().getDisplayMetrics().widthPixels),WRAP_CONTENT,Gravity.CENTER_HORIZONTAL);
        scroll.addView(root,layout);
        setContentView(scroll);
        LinearLayout header = box(true);
        ImageView icon = new ImageView(this);
        icon.setImageResource(getApplicationInfo().icon);
        header.addView(icon,dp(44),dp(44));
        TextView title = label("  MacKey",26,INK,true);
        header.addView(title,new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        status = label("",14,GREEN,true);
        status.setBackground(fill(0xffdcedd8,18));
        status.setPadding(dp(14),dp(7),dp(14),dp(7));
        header.addView(status);
        add(header,root,0);

        add(label("Jump Desktop 전용 맥 키보드",22,INK,true),root,22);
        info = label("",15,SUB,false);
        add(info,root,7);
        open = button("",true);
        add(open,root,16);
        open.setOnClickListener(v -> {
            if (MacService.live == null) {
                settingsTrip = true;
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } else {
                setActive(true);
                launch();
            }
        });

        LinearLayout card = box(false);
        card.setPadding(dp(20),dp(16),dp(20),dp(18));
        card.setBackground(fill(Color.WHITE,20));
        add(label("외장 키보드  →  Mac",14,SUB,true),card,0);
        mapping(card,"왼쪽 Alt","⌘  Command");
        mapping(card,"왼쪽 Alt + C / V","복사 / 붙여넣기");
        mapping(card,"Windows","⌥  Option");
        mapping(card,"Win + Backspace","이전 단어 삭제");
        mapping(card,"Caps Lock · 한/영","한글  ↔  ABC");
        mapping(card,"Shift + Caps Lock","태블릿 한글로 전환");
        mapping(card,"Ctrl + Caps Lock","맥 조합 ↔ 태블릿 조합");
        mapping(card,"마우스 옆 버튼","뒤로 ⌘ [  ·  앞으로 ⌘ ]");
        add(card,root,16);

        direct = new Switch(this);
        direct.setText("MacKey로 외장 키보드 입력");
        direct.setTextSize(16);
        direct.setTextColor(INK);
        direct.setMinHeight(dp(46));
        direct.setChecked(prefs.getBoolean(MacService.LOCAL,true));
        direct.setOnCheckedChangeListener((view, checked) -> {
            if (MacService.live != null) MacService.live.releaseKeys();
            prefs.edit().putBoolean(MacService.LOCAL,checked).apply();
            render();
        });
        add(direct,root,6);
        languageLabel = label("",14,SUB,false);
        add(languageLabel,root,0);
        add(label("Jump에서 선택한 조합 방식을 유지합니다. 입력 중인 글자는 별도 창에 표시하지 않습니다.",14,SUB,false),root,6);
        fast = new Switch(this);
        fast.setText("한글 조합 대기 단축  ·  최소 320ms");
        fast.setTextSize(15);
        fast.setMinHeight(dp(48));
        fast.setTextColor(INK);
        fast.setChecked(prefs.getBoolean(MacService.FAST,true));
        fast.setOnCheckedChangeListener((view, checked) -> {
            prefs.edit().putBoolean(MacService.FAST,checked).apply();
            render();
        });
        add(fast,root,2);
        host = new Switch(this);
        host.setText("맥 조합 시험 모드  ·  영어만 입력될 수 있음");
        host.setTextSize(15);
        host.setMinHeight(dp(48));
        host.setTextColor(INK);
        host.setChecked(prefs.getBoolean(MacService.HOST,false));
        host.setOnCheckedChangeListener((view, checked) -> {
            prefs.edit().putBoolean(MacService.HOST,checked).apply();
            render();
        });
        add(host,root,0);
        mouse = button("",false);
        mouse.setOnClickListener(v -> configureMouse());
        add(mouse,root,12);
        add(label("외장 마우스 옆 버튼으로 Jump가 닫히면 호환 모드를 켜세요. MacKey 외장 키보드 입력을 켜야 합니다.",14,SUB,false),root,6);

        LinearLayout actions = box(true);
        toggle = button("",false);
        test = button("키 테스트",false);
        actions.addView(test,new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        actions.addView(new Space(this),dp(10),1);
        actions.addView(toggle,new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        add(actions,root,12);
        toggle.setOnClickListener(v -> setActive(!active()));
        test.setOnClickListener(v -> showTest());
        detail = label("",14,SUB,false);
        add(detail,root,14);
        add(label("접근성 서비스가 물리 키 입력을 감지합니다. Jump Desktop과 직접 연 키 테스트에서만 키를 변환합니다. 입력 내용을 저장하거나 네트워크로 보내지 않습니다.",13,SUB,false),root,14);
        TextView settings = label("접근성 설정 열기",14,GREEN,true);
        settings.setMinHeight(dp(46));
        settings.setGravity(Gravity.CENTER_VERTICAL);
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        add(settings,root,0);
    }

    private boolean active() { return prefs.getBoolean("active",true); }

    private void configureMouse() {
        if (prefs.getBoolean(MouseIme.OPT_IN,false) && MouseIme.available(this)) {
            prefs.edit().putBoolean(MouseIme.OPT_IN,false).apply();
            if (MacService.live != null) MacService.live.restoreIme();
            render();
            return;
        }
        boolean available = MouseIme.available(this);
        new AlertDialog.Builder(this).setTitle("마우스 호환 모드")
                .setMessage("Jump의 입력창과 키 테스트에서만 키보드를 MacKey Mouse로 자동 전환하고, 나가면 이전 키보드로 복귀합니다. 이 모드는 외장 키보드 전용이며 화면 키보드가 없습니다.\n\n입력기는 키 입력을 받을 수 있습니다. MacKey는 입력을 기록하거나 네트워크로 전송하지 않습니다."
                    + (available ? "" : "\n\n설정에서 MacKey Mouse를 켠 뒤 뒤로 가면 이 모드가 켜집니다. 기본 키보드는 바꾸지 마세요."))
                .setPositiveButton(available ? "자동 전환 켜기" : "키보드 설정 열기",(d,w) -> {
                    if (available) {
                        prefs.edit().putBoolean(MouseIme.OPT_IN,true).apply();
                        render();
                    } else {
                        mxSetup = true;
                        startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
                    }
                }).setNegativeButton("취소",null).show();
    }

    private void setActive(boolean value) {
        if (!value && MacService.live != null) MacService.live.releaseKeys();
        prefs.edit().putBoolean("active",value).apply();
        render();
    }

    private void render() {
        boolean ready = MacService.live != null;
        boolean on = ready && active();
        boolean mx = prefs.getBoolean(MouseIme.OPT_IN,false) && MouseIme.available(this);
        mouse.setText(mx ? "마우스 호환 모드 끄기" : "마우스 호환 모드 설정");
        mouse.setEnabled(mx || (on && direct.isChecked()));
        mouse.setAlpha(mouse.isEnabled() ? 1 : 0.45f);
        host.setChecked(prefs.getBoolean(MacService.HOST,false));
        fast.setVisibility(direct.isChecked() && !host.isChecked() ? View.VISIBLE : View.GONE);
        host.setVisibility(direct.isChecked() ? View.VISIBLE : View.GONE);
        fast.setText("한글 조합 대기 단축  ·  최소 320ms");
        String lang = prefs.getBoolean(MacService.KOREAN,true) ? "한글" : "ABC";
        languageLabel.setText(direct.isChecked() && host.isChecked()
                ? "한글 조합을 기다리지 않고 키를 바로 보냅니다. 맥의 입력 메뉴에서 두벌식을 확인하세요. Caps Lock은 맥에 Control + Space를 보냅니다."
                : direct.isChecked() ? "현재 " + lang + "  ·  맥의 입력 소스를 ABC로 두세요. Caps Lock을 누르면 태블릿에 현재 언어가 표시됩니다."
                : "태블릿 입력기를 사용합니다. Caps Lock과 한/영 키는 맥에 Control + Space를 보냅니다.");
        status.setText(!ready ? "설정 필요" : on ? "사용 중" : "일시 정지");
        info.setText(!ready ? "처음 한 번만 접근성의 설치된 앱에서 MacKey를 켜고 돌아오세요."
            : on ? "원격 화면 아래의 키보드 버튼을 눌러 입력을 시작하세요. 다른 앱에서는 원래 키로 돌아갑니다."
            : "키 변환을 멈췄습니다. 다시 켜면 Jump Desktop에서 바로 적용됩니다.");
        open.setText(!ready ? "접근성 설정에서 시작하기" : on ? "Jump Desktop 열기" : "켜고 Jump Desktop 열기");
        test.setEnabled(on);
        test.setAlpha(on ? 1 : 0.45f);
        toggle.setText(on ? "일시 정지" : "다시 켜기");
        toggle.setEnabled(ready);
        toggle.setAlpha(ready ? 1 : 0.45f);
        detail.setText(!ready ? "설정이 잠겨 있으면 설정 → 애플리케이션 → MacKey → ⋮ → 제한된 설정 허용을 확인하세요."
            : MacService.sentOnce ? "최근 상태  ·  Jump Desktop에 키 전송 요청을 보냈습니다."
            : MacService.connectedOnce ? "최근 상태  ·  Jump Desktop의 키보드 입력 연결을 확인했습니다."
            : "맥에서 Alt + A로 전체 선택을 시도하세요. 반응이 없으면 Jump의 키보드 버튼을 눌러 입력을 다시 연결하세요.");
    }

    @Override protected void onResume() {
        super.onResume();
        if (MacService.live != null && !MacService.testing) MacService.live.restoreIme();
        if (mxSetup) {
            mxSetup = false;
            prefs.edit().putBoolean(MouseIme.OPT_IN, MouseIme.available(this)).apply();
        }
        render();
        root.postDelayed(() -> {
            if (!hasWindowFocus() || isFinishing()) return;
            render();
            if (settingsTrip && MacService.live != null && active()) launch();
            settingsTrip = false;
        },450);
    }

    @Override protected void onStop() {
        if (testDialog != null) testDialog.dismiss();
        super.onStop();
    }

    private void launch() {
        for (String pkg : MacService.CLIENTS) {
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if (i != null) { startActivity(i); return; }
        }
        Toast.makeText(this,"갤럭시탭에 Jump Desktop 앱을 설치한 뒤 열어 주세요.",Toast.LENGTH_LONG).show();
    }

    private void showTest() {
        LinearLayout panel = box(false);
        panel.setPadding(dp(24),dp(12),dp(24),dp(8));
        add(label("왼쪽 Alt와 다른 키를 함께 눌러 보세요. 예를 들어 Alt + C를 누르면 ⌘ C가 표시됩니다. 맥의 실제 동작은 Jump에서 확인하세요.",15,SUB,false),panel,0);
        TextView result = label("입력 대기 중",22,GREEN,true);
        result.setGravity(Gravity.CENTER);
        result.setBackground(fill(0xffe8f3e3,12));
        result.setPadding(dp(12),dp(18),dp(12),dp(18));
        add(result,panel,16);
        EditText receiver = new EditText(this);
        receiver.setHint("여기에 입력하세요");
        receiver.setSaveEnabled(false);
        receiver.setShowSoftInputOnFocus(false);
        receiver.setSingleLine(true);
        receiver.setCursorVisible(false);
        receiver.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        receiver.setOnKeyListener((v,k,e) -> {
            if (k == KeyEvent.KEYCODE_BACK || (k == KeyEvent.KEYCODE_ESCAPE && !e.isMetaPressed())) return false;
            if (!e.isMetaPressed() && !e.isAltPressed() && !e.isCtrlPressed()
                    && (e.isPrintingKey() || k == KeyEvent.KEYCODE_DEL || k == KeyEvent.KEYCODE_SPACE)) return false;
            if (e.getAction() == KeyEvent.ACTION_DOWN) {
                String mods = (e.isMetaPressed() ? "⌘  " : "") + (e.isAltPressed() ? "⌥  " : "")
                      + (e.isCtrlPressed() ? "Control  " : "") + (e.isShiftPressed() ? "Shift  " : "");
                if (!KeyEvent.isModifierKey(k)) {
                    String key;
                    switch (k) {
                        case KeyEvent.KEYCODE_A: key = "A"; break;
                        case KeyEvent.KEYCODE_C: key = "C"; break;
                        case KeyEvent.KEYCODE_V: key = "V"; break;
                        case KeyEvent.KEYCODE_LEFT_BRACKET: key = "["; break;
                        case KeyEvent.KEYCODE_RIGHT_BRACKET: key = "]"; break;
                        case KeyEvent.KEYCODE_DPAD_LEFT: key = "←"; break;
                        case KeyEvent.KEYCODE_DPAD_RIGHT: key = "→"; break;
                        case KeyEvent.KEYCODE_DPAD_UP: key = "↑"; break;
                        case KeyEvent.KEYCODE_DPAD_DOWN: key = "↓"; break;
                        case KeyEvent.KEYCODE_ENTER: key = "Return"; break;
                        case KeyEvent.KEYCODE_ESCAPE: key = "Esc"; break;
                        case KeyEvent.KEYCODE_FORWARD_DEL: key = "Delete"; break;
                        case KeyEvent.KEYCODE_DEL: key = "Backspace"; break;
                        case KeyEvent.KEYCODE_SPACE: key = "Space"; break;
                        case KeyEvent.KEYCODE_TAB: key = "Tab"; break;
                        default: key = KeyEvent.keyCodeToString(k).replace("KEYCODE_", "");
                    }
                    result.setText(mods + key);
                } else result.setText(mods);
            }
            return true;
        });
        add(receiver,panel,10);
        MacService.testing = true;
        testDialog = new AlertDialog.Builder(this).setTitle("키 테스트").setView(panel)
                .setPositiveButton("닫기",null).create();
        testDialog.setOnDismissListener(d -> {
            MacService.testing = false;
            if (MacService.live != null) {
                MacService.live.releaseKeys();
                MacService.live.restoreIme();
            }
            testDialog = null;
            render();
        });
        testDialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        testDialog.show();
        receiver.requestFocus();
    }
}
