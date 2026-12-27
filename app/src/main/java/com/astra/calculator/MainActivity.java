package com.astra.calculator;

import android.app.*;
import android.os.Bundle;
import android.view.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private TextView expression, result;
    private final StringBuilder input = new StringBuilder();
    private final ArrayList<String> history = new ArrayList<>();
    private boolean dark = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        expression = findViewById(R.id.expression);
        result = findViewById(R.id.result);
        GridLayout grid = findViewById(R.id.keypad);
        for (int i=0; i<grid.getChildCount(); i++) {
            View v = grid.getChildAt(i);
            if (v instanceof Button) v.setOnClickListener(view -> press(String.valueOf(view.getTag())));
        }
        findViewById(R.id.historyButton).setOnClickListener(v -> showHistory());
        findViewById(R.id.themeButton).setOnClickListener(v -> toggleTheme());
        findViewById(R.id.converterButton).setOnClickListener(v -> showConverter());
        applyTheme();
    }

    private void press(String key) {
        if (key.equals("AC")) { input.setLength(0); expression.setText(""); result.setText("0"); return; }
        if (key.equals("⌫")) { if (input.length()>0) input.deleteCharAt(input.length()-1); expression.setText(input); return; }
        if (key.equals("=")) {
            try {
                double value = new Parser(input.toString()).parse();
                String formatted = format(value);
                history.add(input + " = " + formatted);
                expression.setText(input.toString());
                result.setText(formatted);
                input.setLength(0); input.append(formatted);
            } catch (Exception e) { result.setText("Error"); }
            return;
        }
        if (result.getText().toString().equals("Error")) { input.setLength(0); result.setText("0"); }
        input.append(key);
        expression.setText(input.toString());
    }

    private String format(double n) {
        if (Double.isNaN(n) || Double.isInfinite(n)) throw new ArithmeticException();
        if (Math.abs(n) < 1e12 && n == Math.rint(n)) return String.format(Locale.US, "%.0f", n);
        return String.format(Locale.US, "%.8g", n);
    }

    private void showHistory() {
        if (history.isEmpty()) { new AlertDialog.Builder(this).setMessage("No calculations yet").setPositiveButton("OK", null).show(); return; }
        StringBuilder b = new StringBuilder();
        for (int i=history.size()-1; i>=0; i--) b.append(history.get(i)).append("\n");
        new AlertDialog.Builder(this).setTitle("Calculation history").setMessage(b.toString())
            .setNeutralButton("Clear", (d,w) -> history.clear()).setPositiveButton("Close", null).show();
    }

    private void showConverter() {
        final String[] units = {"Kilometres → Miles", "Miles → Kilometres", "Celsius → Fahrenheit", "Fahrenheit → Celsius", "Kilograms → Pounds", "Pounds → Kilograms"};
        new AlertDialog.Builder(this).setTitle("Unit converter").setItems(units, (d, which) -> {
            EditText value = new EditText(this); value.setInputType(8194); value.setHint("Enter value");
            new AlertDialog.Builder(this).setTitle(units[which]).setView(value).setPositiveButton("Convert", (x,y) -> {
                try {
                    double n = Double.parseDouble(value.getText().toString()), out;
                    switch(which) {
                        case 0: out=n*0.621371; break; case 1: out=n/0.621371; break;
                        case 2: out=n*9/5+32; break; case 3: out=(n-32)*5/9; break;
                        case 4: out=n*2.20462; break; default: out=n/2.20462;
                    }
                    new AlertDialog.Builder(this).setMessage(format(out)).setPositiveButton("OK",null).show();
                } catch(Exception e) { Toast.makeText(this,"Enter a valid number",Toast.LENGTH_SHORT).show(); }
            }).setNegativeButton("Cancel",null).show();
        }).setNegativeButton("Close",null).show();
    }

    private void toggleTheme() {
        dark = !dark;
        applyTheme();
        Toast.makeText(this, dark ? "Dark theme" : "Light theme", Toast.LENGTH_SHORT).show();
    }

    private GradientDrawable rounded(int color, int radiusDp, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusDp * getResources().getDisplayMetrics().density);
        if (strokeColor != Color.TRANSPARENT) d.setStroke(
            Math.max(1, (int)getResources().getDisplayMetrics().density), strokeColor);
        return d;
    }

    private void applyTheme() {
        int background = dark ? 0xFF101522 : 0xFFF3F5FA;
        int panel = dark ? 0xFF1B2435 : Color.WHITE;
        int number = dark ? 0xFF263249 : Color.WHITE;
        int function = dark ? 0xFF263653 : 0xFFE9EDFF;
        int operator = dark ? 0xFF2B3B5C : 0xFFE2E9FF;
        int primary = dark ? 0xFFF1F5FF : 0xFF1D2942;
        int secondary = dark ? 0xFFB6C3DC : 0xFF5575C7;
        int muted = dark ? 0xFF9BAAC4 : 0xFF8794AD;
        int outline = dark ? 0xFF303B50 : 0xFFE8EBF2;

        findViewById(R.id.screenRoot).setBackgroundColor(background);
        findViewById(R.id.displayPanel).setBackground(rounded(panel, 30, outline));
        findViewById(R.id.keypad).setBackgroundColor(Color.TRANSPARENT);
        findViewById(R.id.converterButton).setBackground(rounded(function, 20, Color.TRANSPARENT));
        findViewById(R.id.historyButton).setBackground(rounded(panel, 50, outline));
        findViewById(R.id.themeButton).setBackground(rounded(panel, 50, outline));
        ((TextView)findViewById(R.id.brandTitle)).setTextColor(primary);
        ((TextView)findViewById(R.id.brandSubtitle)).setTextColor(muted);
        ((TextView)findViewById(R.id.footerLabel)).setTextColor(muted);
        expression.setTextColor(muted);
        result.setTextColor(primary);
        ((TextView)findViewById(R.id.converterButton)).setTextColor(secondary);

        GridLayout grid = findViewById(R.id.keypad);
        for (int i = 0; i < grid.getChildCount(); i++) {
            View view = grid.getChildAt(i);
            if (!(view instanceof Button)) continue;
            Button key = (Button)view;
            String tag = String.valueOf(key.getTag());
            int color, text;
            if (tag.equals("=")) {
                color = 0xFF557CF0; text = Color.WHITE;
            } else if (tag.equals("/") || tag.equals("*") || tag.equals("-") || tag.equals("+") || tag.equals("AC") || tag.equals("⌫")) {
                color = operator; text = secondary;
            } else if (tag.matches("[0-9.]")) {
                color = number; text = primary;
            } else {
                color = function; text = secondary;
            }
            key.setBackground(rounded(color, 22, dark ? Color.TRANSPARENT : outline));
            key.setTextColor(text);
        }
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        getWindow().getDecorView().setSystemUiVisibility(dark ? 0 :
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    private static class Parser {
        private final String s; private int p=0;
        Parser(String s) { this.s=s.replace("π", "pi").replace("×","*").replace("÷","/"); }
        double parse() { double x=add(); if(p<s.length()) throw new RuntimeException(); return x; }
        void ws(){ while(p<s.length() && Character.isWhitespace(s.charAt(p))) p++; }
        boolean eat(char c){ ws(); if(p<s.length() && s.charAt(p)==c){p++;return true;} return false; }
        double add(){ double x=mul(); for(;;){if(eat('+'))x+=mul();else if(eat('-'))x-=mul();else return x;} }
        double mul(){ double x=power(); for(;;){if(eat('*'))x*=power();else if(eat('/'))x/=power();else return x;} }
        double power(){ double x=unary(); if(eat('^')) x=Math.pow(x,power()); return x; }
        double unary(){ if(eat('+'))return unary(); if(eat('-'))return -unary(); return atom(); }
        double atom(){
            ws();
            if(eat('(')){double x=add(); if(!eat(')'))throw new RuntimeException(); return x;}
            int start=p;
            while(p<s.length() && (Character.isLetter(s.charAt(p))))p++;
            if(p>start){
                String f=s.substring(start,p);
                if(f.equals("pi"))return Math.PI;
                if(f.equals("e"))return Math.E;
                if(!eat('('))throw new RuntimeException();
                double x=add(); if(!eat(')'))throw new RuntimeException();
                switch(f){case "sin":return Math.sin(Math.toRadians(x));case "cos":return Math.cos(Math.toRadians(x));case "tan":return Math.tan(Math.toRadians(x));case "sqrt":return Math.sqrt(x);case "ln":return Math.log(x);case "log":return Math.log10(x);default:throw new RuntimeException();}
            }
            p=start;
            while(p<s.length() && (Character.isDigit(s.charAt(p))||s.charAt(p)=='.'))p++;
            if(start==p)throw new RuntimeException();
            return Double.parseDouble(s.substring(start,p));
        }
    }
}
