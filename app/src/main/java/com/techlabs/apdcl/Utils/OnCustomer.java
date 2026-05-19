package com.techlabs.apdcl.Utils;

import com.techlabs.apdcl.models.device.SpotLoad;

import java.util.List;

public interface OnCustomer {
    void onSuccess(List<SpotLoad.Output.CustomerData> updatedList);

    void onError(String message);
}
