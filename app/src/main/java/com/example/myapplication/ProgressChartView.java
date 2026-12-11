package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

/** Bieu do cot don gian, khong can thu vien ben ngoai. */
public class ProgressChartView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int[] values = {3,5,4,7,6,8,5};
    private String[] labels = {"T2","T3","T4","T5","T6","T7","CN"};
    public ProgressChartView(Context c, AttributeSet a) { super(c,a); }
    public void setValues(int[] data, String[] names) { values=data; labels=names; invalidate(); }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas); float w=getWidth(), h=getHeight(); float bottom=h-28, top=18;
        paint.setColor(0xFFE2F2ED); paint.setStrokeWidth(2); canvas.drawLine(18,bottom,w-12,bottom,paint);
        int max=1; for(int v:values) max=Math.max(max,v); float slot=(w-36f)/values.length; float bar=Math.min(28,slot*0.55f);
        for(int i=0;i<values.length;i++) { float bh=(bottom-top-22)*values[i]/(float)max; float x=18+i*slot+(slot-bar)/2;
            paint.setColor(0xFF77B9A9); canvas.drawRoundRect(x,bottom-bh,x+bar,bottom,10,10,paint);
            paint.setColor(0xFF23443F); paint.setTextSize(11); paint.setTextAlign(Paint.Align.CENTER); canvas.drawText(String.valueOf(values[i]),x+bar/2,bottom-bh-5,paint);
            paint.setColor(0xFF718781); canvas.drawText(labels[i],x+bar/2,h-8,paint);
        }
    }
}
