package ir.acupuncture.platform.CustomView;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.widget.AppCompatImageView;

/* JADX INFO: loaded from: classes2.dex */
public class TouchImageView extends AppCompatImageView {
    static final int DRAG = 1;
    static final int NONE = 0;
    private static final String TAG = "Touch";
    static final int ZOOM = 2;
    Context context;
    Matrix matrix;
    PointF mid;
    int mode;
    float oldDist;
    Matrix savedMatrix;
    PointF start;

    public TouchImageView(Context context) {
        super(context);
        this.matrix = new Matrix();
        this.savedMatrix = new Matrix();
        this.mode = 0;
        this.start = new PointF();
        this.mid = new PointF();
        this.oldDist = 1.0f;
        super.setClickable(true);
        this.context = context;
        this.matrix.setTranslate(1.0f, 1.0f);
        setImageMatrix(this.matrix);
        setScaleType(ImageView.ScaleType.MATRIX);
        setOnTouchListener(new View.OnTouchListener() { // from class: ir.acupuncture.platform.CustomView.TouchImageView.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                WrapMotionEvent wrapMotionEventWrap = WrapMotionEvent.wrap(motionEvent);
                int action = wrapMotionEventWrap.getAction() & 255;
                if (action == 0) {
                    TouchImageView.this.savedMatrix.set(TouchImageView.this.matrix);
                    TouchImageView.this.start.set(wrapMotionEventWrap.getX(), wrapMotionEventWrap.getY());
                    TouchImageView.this.mode = 1;
                } else {
                    if (action == 1) {
                        int iAbs = (int) Math.abs(wrapMotionEventWrap.getX() - TouchImageView.this.start.x);
                        int iAbs2 = (int) Math.abs(wrapMotionEventWrap.getY() - TouchImageView.this.start.y);
                        if (iAbs < 8 && iAbs2 < 8) {
                            TouchImageView.this.performClick();
                        }
                    } else if (action != 2) {
                        if (action == 5) {
                            TouchImageView touchImageView = TouchImageView.this;
                            touchImageView.oldDist = touchImageView.spacing(wrapMotionEventWrap);
                            if (TouchImageView.this.oldDist > 10.0f) {
                                TouchImageView.this.savedMatrix.set(TouchImageView.this.matrix);
                                TouchImageView touchImageView2 = TouchImageView.this;
                                touchImageView2.midPoint(touchImageView2.mid, wrapMotionEventWrap);
                                TouchImageView.this.mode = 2;
                            }
                        } else if (action == 6) {
                        }
                    } else if (TouchImageView.this.mode == 1) {
                        TouchImageView.this.matrix.set(TouchImageView.this.savedMatrix);
                        TouchImageView.this.matrix.postTranslate(wrapMotionEventWrap.getX() - TouchImageView.this.start.x, wrapMotionEventWrap.getY() - TouchImageView.this.start.y);
                    } else if (TouchImageView.this.mode == 2) {
                        float fSpacing = TouchImageView.this.spacing(wrapMotionEventWrap);
                        if (fSpacing > 10.0f) {
                            TouchImageView.this.matrix.set(TouchImageView.this.savedMatrix);
                            float f = fSpacing / TouchImageView.this.oldDist;
                            TouchImageView.this.matrix.postScale(f, f, TouchImageView.this.mid.x, TouchImageView.this.mid.y);
                        }
                    }
                    TouchImageView.this.mode = 0;
                }
                TouchImageView touchImageView3 = TouchImageView.this;
                touchImageView3.setImageMatrix(touchImageView3.matrix);
                return true;
            }
        });
    }

    public void setImage(Bitmap bitmap, int i, int i2) {
        float f;
        int height;
        super.setImageBitmap(bitmap);
        if (i2 / bitmap.getHeight() >= i / bitmap.getWidth()) {
            f = i;
            height = bitmap.getWidth();
        } else {
            f = i2;
            height = bitmap.getHeight();
        }
        float f2 = f / height;
        this.savedMatrix.set(this.matrix);
        this.matrix.set(this.savedMatrix);
        this.matrix.postScale(f2, f2, this.mid.x, this.mid.y);
        setImageMatrix(this.matrix);
        float height2 = i2 - (bitmap.getHeight() * f2);
        float width = (i - (f2 * bitmap.getWidth())) / 2.0f;
        this.savedMatrix.set(this.matrix);
        this.matrix.set(this.savedMatrix);
        this.matrix.postTranslate(width, height2 / 2.0f);
        setImageMatrix(this.matrix);
    }

    private void dumpEvent(WrapMotionEvent wrapMotionEvent) {
        int i = 0;
        StringBuilder sb = new StringBuilder();
        int action = wrapMotionEvent.getAction();
        int i2 = action & 255;
        sb.append("event ACTION_").append(new String[]{"DOWN", "UP", "MOVE", "CANCEL", "OUTSIDE", "POINTER_DOWN", "POINTER_UP", "7?", "8?", "9?"}[i2]);
        if (i2 == 5 || i2 == 6) {
            sb.append("(pid ").append(action >> 8);
            sb.append(")");
        }
        sb.append("[");
        while (i < wrapMotionEvent.getPointerCount()) {
            sb.append("#").append(i);
            sb.append("(pid ").append(wrapMotionEvent.getPointerId(i));
            sb.append(")=").append((int) wrapMotionEvent.getX(i));
            sb.append(",").append((int) wrapMotionEvent.getY(i));
            i++;
            if (i < wrapMotionEvent.getPointerCount()) {
                sb.append(";");
            }
        }
        sb.append("]");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float spacing(WrapMotionEvent wrapMotionEvent) {
        float x = wrapMotionEvent.getX(0) - wrapMotionEvent.getX(1);
        wrapMotionEvent.getY(0);
        wrapMotionEvent.getY(1);
        return x;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void midPoint(PointF pointF, WrapMotionEvent wrapMotionEvent) {
        pointF.set((wrapMotionEvent.getX(0) + wrapMotionEvent.getX(1)) / 2.0f, (wrapMotionEvent.getY(0) + wrapMotionEvent.getY(1)) / 2.0f);
    }
}
