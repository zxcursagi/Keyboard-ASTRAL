package com.astral.keyboard.v3;
import android.graphics.*;

final class Symbols {
    private static final Path line=new Path();
    private static final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    static boolean draw(Canvas c,String action,RectF rect,int color,float density,boolean lock){
        if(!action.equals("LANG")&&!action.equals("EMOJI")&&!action.equals("DEL")&&!action.equals("SHIFT"))return false;
        c.save();c.translate(rect.centerX(),rect.centerY());
        float scale=Math.min(density,Math.min(rect.width(),rect.height())/27f);
        c.scale(scale,scale);
        pen.setStyle(Paint.Style.STROKE);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
        pen.setStrokeWidth(1.65f);pen.setColor(color);line.reset();
        switch(action){
            case "LANG":
                c.drawCircle(0,0,9,pen);c.drawOval(-4,-9,4,9,pen);
                c.drawLine(-8,-3,8,-3,pen);c.drawLine(-8,3,8,3,pen);break;
            case "EMOJI":
                c.drawCircle(0,0,9,pen);c.drawArc(-4,-3,4,5,27,126,false,pen);
                pen.setStyle(Paint.Style.FILL);c.drawCircle(-3,-2,1.15f,pen);c.drawCircle(3,-2,1.15f,pen);break;
            case "DEL":
                line.moveTo(-11,0);line.lineTo(-5,-7);line.lineTo(8,-7);
                line.quadTo(11,-7,11,-4);line.lineTo(11,4);line.quadTo(11,7,8,7);
                line.lineTo(-5,7);line.close();c.drawPath(line,pen);
                c.drawLine(0,-3,6,3,pen);c.drawLine(0,3,6,-3,pen);break;
            case "SHIFT":
                line.moveTo(0,-9);line.lineTo(10,1);line.lineTo(5,1);line.lineTo(5,7);
                line.lineTo(-5,7);line.lineTo(-5,1);line.lineTo(-10,1);line.close();
                c.drawPath(line,pen);if(lock)c.drawLine(-5,10,5,10,pen);break;
        }
        c.restore();return true;
    }
}
