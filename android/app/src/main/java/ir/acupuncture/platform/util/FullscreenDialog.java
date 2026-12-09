package ir.acupuncture.platform.util;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProviders;
import ir.acupuncture.platform.Model.Force.ForceUpdate;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.persiscode.subscribebazaar.R;

/* JADX INFO: loaded from: classes2.dex */
public class FullscreenDialog extends DialogFragment implements View.OnClickListener {
    static ForceUpdate forceUpdate;
    private Callback callback;
    private MainViewModel mainViewModel;

    public interface Callback {
        void onActionClick(String str);
    }

    public static FullscreenDialog newInstance(ForceUpdate forceUpdate2) {
        forceUpdate = new ForceUpdate();
        forceUpdate = forceUpdate2;
        return new FullscreenDialog();
    }

    public void setCallback(Callback callback) {
        this.callback = callback;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setStyle(0, R.style.FullScreenDialog);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_forceupdate, viewGroup, false);
        Button button = (Button) viewInflate.findViewById(R.id.btn_forceupdate);
        TextView textView = (TextView) viewInflate.findViewById(R.id.skip_force_txt);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.txt_update);
        textView.setPaintFlags(textView.getPaintFlags() | 8);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        if (forceUpdate.getSkipEnable().booleanValue()) {
            textView.setVisibility(0);
            textView.setClickable(true);
            textView.setEnabled(true);
            textView.setFocusable(true);
        } else {
            textView.setVisibility(4);
            textView.setClickable(false);
            textView.setEnabled(false);
            textView.setFocusable(false);
        }
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            textView2.setText(forceUpdate.getMsgFa());
        } else {
            textView2.setText(forceUpdate.getMsgEn());
        }
        button.setOnClickListener(this);
        textView.setOnClickListener(this);
        return viewInflate;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id = view.getId();
        if (id != R.id.btn_forceupdate) {
            if (id != R.id.skip_force_txt) {
                return;
            }
            dismiss();
        } else {
            if (forceUpdate.getLink().isEmpty()) {
                return;
            }
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse(forceUpdate.getLink())));
        }
    }
}
