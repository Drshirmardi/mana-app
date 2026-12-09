package ir.acupuncture.platform.CustomView;

import android.view.MotionEvent;

/* JADX INFO: loaded from: classes2.dex */
public class EclairMotionEvent extends WrapMotionEvent {
    protected EclairMotionEvent(MotionEvent motionEvent) {
        super(motionEvent);
    }

    @Override // ir.acupuncture.platform.CustomView.WrapMotionEvent
    public float getX(int i) {
        return this.event.getX(i);
    }

    @Override // ir.acupuncture.platform.CustomView.WrapMotionEvent
    public float getY(int i) {
        return this.event.getY(i);
    }

    @Override // ir.acupuncture.platform.CustomView.WrapMotionEvent
    public int getPointerCount() {
        return this.event.getPointerCount();
    }

    @Override // ir.acupuncture.platform.CustomView.WrapMotionEvent
    public int getPointerId(int i) {
        return this.event.getPointerId(i);
    }
}
