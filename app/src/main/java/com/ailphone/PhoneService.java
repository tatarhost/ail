package com.ailphone;

import android.telecom.Call;
import android.telecom.InCallService;
import android.util.Log;

public class PhoneService extends InCallService {
    private static final String TAG = "AILPhone";

    @Override
    public void onCallAdded(Call call) {
        super.onCallAdded(call);
        Log.i(TAG, "Call added; state=" + call.getState());
        call.registerCallback(new Call.Callback() {
            @Override
            public void onStateChanged(Call changedCall, int state) {
                Log.i(TAG, "Call state changed=" + state);
            }
        });
    }

    @Override
    public void onCallRemoved(Call call) {
        Log.i(TAG, "Call removed");
        super.onCallRemoved(call);
    }
}
